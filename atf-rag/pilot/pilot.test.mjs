import { execFile } from 'node:child_process';
import assert from 'node:assert/strict';
import { cp, mkdir, mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { dirname, isAbsolute, join, relative, resolve, sep } from 'node:path';
import { fileURLToPath } from 'node:url';
import test from 'node:test';
import { promisify } from 'node:util';
import { review, runProgram } from './pilot.mjs';
import { prepareNative } from './native-review.mjs';
import { fileDigest, inventory } from './review-inputs.mjs';

const managed = dirname(fileURLToPath(import.meta.url));
const exec = promisify(execFile);
const citation = { path: 'example.md', sha256: 'a'.repeat(64), firstLine: 1, lastLine: 2 };

async function fixture(t, status = 'PASS') {
  const directory = await mkdtemp(join(tmpdir(), 'atf-rag-pilot-'));
  t.after(() => rm(directory, { recursive: true, force: true }));
  const checkpoint = join(directory, 'pending.json');
  const file = join(directory, 'original-report.html');
  await writeFile(file, 'original');
  const calls = { retrieval: 0, verification: 0 };
  const capture = async () => ({ source: 'revision', selection: 'original', evidence: await fileDigest(file) });
  const control = {
    checkpoint, capture,
    retrieve: async () => {
      calls.retrieval++;
      return { citations: [{ ...citation, excerpt: 'kept with native retrieval' }] };
    },
    verify: async () => {
      calls.verification++;
      return { verdict: status, exitCode: status === 'PASS' ? 0 : 1, scope: 'native', findings: 0 };
    },
  };
  return {
    calls, checkpoint, file,
    run: async mode => review({ ...control, mode, initial: await capture() }),
  };
}

test('resume reuses settled retrieval and returns one native result', async t => {
  const f = await fixture(t);
  const paused = await f.run('pause');
  assert.deepEqual(paused.citations, [citation]);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 0 });
  const checkpoint = await readFile(f.checkpoint);
  const accepted = await f.run('resume');
  assert.equal(accepted.state, 'HUMAN_REVIEW');
  assert.deepEqual(accepted.citations, paused.citations);
  assert.deepEqual(await f.run('resume'), accepted);
  assert.deepEqual(await readFile(f.checkpoint), checkpoint);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 1 });
});

test('native refusal remains a refusal', async t => {
  const f = await fixture(t, 'BLOCKED');
  await f.run('pause');
  const receipt = await f.run('resume');
  assert.equal(receipt.state, 'NATIVE_REFUSAL');
  assert.equal(receipt.native.verdict, 'BLOCKED');
  assert.equal(receipt.native.exitCode, 1);
});

test('resume preserves the requested execution and forwards it to the native verifier', async t => {
  const directory = await mkdtemp(join(tmpdir(), 'atf-rag-execution-'));
  t.after(() => rm(directory, { recursive: true, force: true }));
  const checkpoint = join(directory, 'pending.json');
  const classes = join(directory, 'atf-governance', 'target', 'classes');
  await mkdir(classes, { recursive: true });
  const classpath = join(directory, 'runtime-classpath.txt');
  await writeFile(classpath, classes);
  const requested = 'a'.repeat(32);
  const invocations = [];
  let response = { exitCode: 1, stdout: '' };
  const runNative = async (_runtime, args) => {
    invocations.push(args.slice(3));
    return response;
  };
  const run = async (mode, execution) => {
    const native = await prepareNative({ classpath, execution }, directory, directory, process.execPath, runNative);
    const capture = async () => ({ source: 'revision', selection: native.selection });
    return review({
      mode, checkpoint, initial: await capture(), capture,
      retrieve: async () => ({ citations: [citation] }), verify: native.verify,
    });
  };

  await assert.rejects(run('pause', ''), /PILOT-EXECUTION/);
  await run('pause', requested);
  await assert.rejects(run('resume', 'b'.repeat(32)), /PILOT-INPUT-CHANGED: selection/);
  await assert.rejects(run('resume'), /PILOT-INPUT-CHANGED: selection/);
  assert.deepEqual(invocations, []);

  for (const stdout of ['', 'warning without verdict', 'null', '{"result":{"status":"BLOCKED"}}']) {
    response = { exitCode: 1, stdout };
    await assert.rejects(run('resume', requested), /PILOT-NATIVE-NO-VERDICT/);
    await assert.rejects(readFile(checkpoint + '.result.json'), { code: 'ENOENT' });
  }
  const call = ['verify-captured', directory, directory, '--execution', requested];
  assert.deepEqual(invocations.splice(0), [call, call, call, call]);
  const checkpointBeforeRefusal = await readFile(checkpoint);
  response = { exitCode: 1, stdout: JSON.stringify({
    scope: 'CAPTURED_EVIDENCE_ONLY',
    result: { status: 'BLOCKED', findings: ['RAG-RUN-EXECUTION: Match the execution ID requested by the caller.'] },
  }) };
  const result = await run('resume', requested);
  assert.equal(result.state, 'NATIVE_REFUSAL');
  assert.equal(result.native.reason, 'EXECUTION_MISMATCH');
  assert.equal(result.native.exitCode, 1);
  assert.deepEqual(await readFile(checkpoint), checkpointBeforeRefusal);
  assert.equal(result.selector.execution, requested);
  assert.deepEqual(await run('resume', requested), result);
  await assert.rejects(run('resume', 'b'.repeat(32)), /PILOT-INPUT-CHANGED: selection/);
  assert.deepEqual(invocations, [call]);
});

test('changed evidence stops before native verification, including after a prior verdict', async t => {
  const f = await fixture(t);
  await f.run('pause');
  await writeFile(f.file, 'changed');
  await assert.rejects(f.run('resume'), /PILOT-INPUT-CHANGED: evidence/);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 0 });
  await assert.rejects(readFile(f.checkpoint + '.result.json'), { code: 'ENOENT' });
  await writeFile(f.file, 'original');
  await f.run('resume');
  await writeFile(f.file, 'changed after qualification');
  await assert.rejects(f.run('resume'), /PILOT-INPUT-CHANGED: evidence/);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 1 });
});

test('corrupt checkpoints stop before native verification', async t => {
  const f = await fixture(t);
  await f.run('pause');
  await writeFile(f.checkpoint, '{"version":1,"payload":"{}","sha256":"changed"}');
  await assert.rejects(f.run('resume'), /PILOT-CHECKPOINT/);
  assert.deepEqual(f.calls, { retrieval: 1, verification: 0 });
});

const nativeCase = process.env.ATF_PILOT_NATIVE_CASE;
const realNative = { skip: nativeCase ? false : 'Supply the external ATF_PILOT_NATIVE_CASE descriptor.' };

test('real native command agrees after restart and refuses changed inputs', realNative, async t => {
  const proof = JSON.parse(await readFile(nativeCase, 'utf8'));
  const program = join(managed, 'pilot.mjs');
  const run = async (mode, checkpoint, args) => {
    const command = [program, mode, '--checkpoint', checkpoint, ...args];
    const options = { cwd: proof.root, timeout: 360000, maxBuffer: 8_388_608, windowsHide: true };
    const result = await exec(process.execPath, command, options).then(
      ({ stdout, stderr }) => ({ exitCode: 0, stdout, stderr }),
      error => {
        if (error.killed || !Number.isInteger(error.code)) throw error;
        return { exitCode: error.code, stdout: error.stdout, stderr: error.stderr };
      },
    );
    return { exitCode: result.exitCode, receipt: result.stdout ? JSON.parse(result.stdout) : null, stderr: result.stderr };
  };
  const native = await runProgram(proof.runtime, proof.nativeArgs, proof.root);
  assert.equal(native.exitCode, proof.expectedExitCode, native.stderr);
  const paused = await run('pause', proof.checkpoint, proof.pilotArgs);
  assert.equal(paused.exitCode, 0, paused.stderr);
  assert.equal(paused.receipt.state, 'PAUSED');
  assert.ok(paused.receipt.citations.length);
  const resumed = await run('resume', proof.checkpoint, proof.pilotArgs);
  assert.equal(resumed.exitCode, native.exitCode, resumed.stderr);
  assert.equal(resumed.receipt.native.verdict, native.exitCode === 0 ? 'PASS' : 'BLOCKED');
  assert.deepEqual(resumed.receipt.citations, paused.receipt.citations);
  assert.deepEqual((await run('resume', proof.checkpoint, proof.pilotArgs)).receipt, resumed.receipt);

  const copy = await mkdtemp(join(dirname(proof.changedCheckpoint), 'copied-evidence-'));
  t.after(() => rm(copy, { recursive: true, force: true }));
  const cloned = join(copy, 'reports');
  const args = [...proof.pilotArgs];
  const evidenceOption = args.indexOf('--evidence') + 1;
  assert.ok(evidenceOption);
  await cp(args[evidenceOption], cloned, { recursive: true, errorOnExist: true });
  args[evidenceOption] = cloned;
  const changed = await run('pause', proof.changedCheckpoint, args);
  assert.equal(changed.exitCode, 0, changed.stderr);
  const mutable = resolve(cloned, proof.changedFile);
  const local = relative(cloned, mutable);
  assert.ok(local && !isAbsolute(local) && local !== '..' && !local.startsWith('..' + sep));
  const original = await readFile(mutable);
  await writeFile(mutable, Buffer.concat([original, Buffer.from('\nchanged for resume refusal\n')]));
  const rejected = await run('resume', proof.changedCheckpoint, args);
  assert.equal(rejected.exitCode, 2);
  assert.match(rejected.stderr, /PILOT-INPUT-CHANGED: evidence/);
  await assert.rejects(readFile(proof.changedCheckpoint + '.result.json'), { code: 'ENOENT' });
});

test('a real JVM without a verdict can retry the same checkpoint', realNative, async t => {
  const proof = JSON.parse(await readFile(nativeCase, 'utf8'));
  const directory = await mkdtemp(join(tmpdir(), 'atf-rag-native-retry-'));
  t.after(() => rm(directory, { recursive: true, force: true }));
  const checkpoint = join(directory, 'pending.json');
  const noVerdict = join(directory, 'NoVerdict.java');
  await writeFile(noVerdict, [
    'class NoVerdict {',
    '  public static void main(String[] args) { System.exit(17); }',
    '}',
  ].join('\n'));

  const option = name => {
    const index = proof.pilotArgs.indexOf(name);
    return index < 0 ? undefined : proof.pilotArgs[index + 1];
  };
  const evidence = option('--evidence');
  const calls = { retrieval: 0, verification: 0 };
  const native = await prepareNative({
    classpath: option('--classpath'), execution: option('--execution'),
  }, proof.root, evidence, proof.runtime, async (runtime, args, cwd) => {
    if (args[3] !== 'verify-captured' || ++calls.verification !== 1) {
      return runProgram(runtime, args, cwd);
    }
    const interrupted = await runProgram(runtime, [noVerdict], cwd);
    assert.equal(interrupted.exitCode, 17, interrupted.stderr);
    assert.equal(interrupted.stdout, '');
    return interrupted;
  });
  const capture = async () => ({
    source: proof.root, selection: native.selection, evidence: await inventory(evidence),
  });
  const initial = await capture();
  const run = mode => review({
    mode, checkpoint, initial, capture, verify: native.verify,
    retrieve: async () => {
      calls.retrieval++;
      return native.retrieve(option('--query'));
    },
  });

  const paused = await run('pause');
  assert.equal(paused.state, 'PAUSED');
  assert.ok(paused.citations.length);
  const saved = await readFile(checkpoint);
  await assert.rejects(run('resume'), /PILOT-NATIVE-NO-VERDICT/);
  await assert.rejects(readFile(checkpoint + '.result.json'), { code: 'ENOENT' });
  assert.deepEqual(await readFile(checkpoint), saved);
  assert.deepEqual(calls, { retrieval: 1, verification: 1 });

  const resumed = await run('resume');
  assert.equal(resumed.native.exitCode, proof.expectedExitCode);
  assert.equal(resumed.state, proof.expectedExitCode === 0 ? 'HUMAN_REVIEW' : 'NATIVE_REFUSAL');
  assert.deepEqual(resumed.citations, paused.citations);
  assert.deepEqual(await readFile(checkpoint), saved);
  assert.deepEqual(await run('resume'), resumed);
  assert.deepEqual(calls, { retrieval: 1, verification: 2 });
});
