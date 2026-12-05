import { execFile } from 'node:child_process';
import { realpath } from 'node:fs/promises';
import { dirname, join, relative, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { parseArgs, promisify } from 'node:util';
import { checkpointFile, fileDigest, inventory, loadRecord, regularFile, requireSameInputs, saveRecord, sha256 } from './review-inputs.mjs';
import { nativeOptions, prepareNative } from './native-review.mjs';

const exec = promisify(execFile);
const source = dirname(fileURLToPath(import.meta.url));
const pilotFiles = ['native-review.mjs', 'package-lock.json', 'pilot.mjs', 'review-inputs.mjs'];

export async function runProgram(executable, args, cwd) {
  const env = { ...process.env };
  for (const name of ['GIT_DIR', 'GIT_WORK_TREE', 'GIT_INDEX_FILE', 'JAVA_TOOL_OPTIONS', 'JDK_JAVA_OPTIONS', '_JAVA_OPTIONS']) {
    delete env[name];
  }
  try {
    const { stdout, stderr } = await exec(executable, args, { cwd, env, timeout: 120000, maxBuffer: 8_388_608, windowsHide: true });
    return { exitCode: 0, stdout, stderr };
  } catch (error) {
    if (Number.isInteger(error.code) && !error.killed) {
      return { exitCode: error.code, stdout: error.stdout, stderr: error.stderr };
    }
    throw new Error('PILOT-NATIVE-PROCESS: Check the prepared runtime and its execution budget.', { cause: error });
  }
}

async function sourceIdentity(root) {
  const result = await runProgram('git', ['--no-optional-locks', 'rev-parse', '--show-toplevel', 'HEAD'], root);
  const [location, commit] = result.stdout.trim().split(/\r?\n/);
  const status = await runProgram('git', ['--no-optional-locks', 'status', '--porcelain', '--untracked-files=normal'], root);
  if (result.exitCode || !location || relative(root, await realpath(location)) || !/^(?:[a-f0-9]{40}|[a-f0-9]{64})$/.test(commit)
    || status.exitCode || status.stdout.trim()) {
    throw new Error('PILOT-SOURCE: Use the root of a clean, committed checkout.');
  }
  return commit;
}

function sourceCitations(receipt) {
  if (!Array.isArray(receipt.citations)) throw new Error('Expected native retrieval citations.');
  return receipt.citations.map(({ path, sha256: digest, firstLine, lastLine }) => {
    if (typeof path !== 'string' || !/^[a-f0-9]{64}$/.test(digest) || !Number.isInteger(firstLine)
      || !Number.isInteger(lastLine) || firstLine < 1 || lastLine < firstLine) {
      throw new Error('Expected exact path, digest and line ranges from native retrieval.');
    }
    return { path, sha256: digest, firstLine, lastLine };
  });
}

export async function review({ mode, checkpoint, initial, capture, retrieve, verify }) {
  // Keep the pilot local even on workstations configured to trace LangChain runs.
  process.env.LANGSMITH_TRACING = 'false';
  process.env.LANGCHAIN_TRACING_V2 = 'false';
  const { Annotation, END, MemorySaver, START, StateGraph } = await import('@langchain/langgraph');
  const saver = new MemorySaver();
  const state = Annotation.Root({ citations: Annotation(), native: Annotation(), disposition: Annotation() });
  const graph = new StateGraph(state)
    .addNode('retrieve', async () => ({ citations: sourceCitations(await retrieve()) }))
    .addNode('verify', async () => {
      const native = await verify();
      return { native, disposition: native.verdict === 'PASS' ? 'HUMAN_REVIEW' : 'NATIVE_REFUSAL' };
    })
    .addEdge(START, 'retrieve')
    .addEdge('retrieve', 'verify')
    .addEdge('verify', END)
    .compile({ checkpointer: saver });
  const options = { configurable: { thread_id: sha256(JSON.stringify(initial)) }, durability: 'sync' };
  const expected = async () => requireSameInputs(initial, await capture());

  if (mode === 'pause') {
    await graph.invoke({}, { ...options, interruptBefore: ['verify'] });
    const snapshot = await graph.getState(options);
    const tuple = await saver.getTuple(snapshot.config);
    assertBoundary(snapshot, tuple);
    await expected();
    await saveRecord(checkpoint, initial, { checkpoint: tuple.checkpoint, metadata: tuple.metadata });
    return { state: 'PAUSED', next: 'verify', commit: initial.source, citations: snapshot.values.citations };
  }

  const saved = await loadRecord(checkpoint, initial);
  if (!saved?.checkpoint?.channel_versions || !saved.metadata) throw new Error('PILOT-CHECKPOINT: Missing graph state.');
  const resultPath = checkpoint + '.result.json';
  const retained = await loadRecord(resultPath, initial).catch(error => {
    if (error.code === 'ENOENT') return null;
    throw error;
  });
  if (retained) return retained;

  await saver.put(options, saved.checkpoint, saved.metadata, saved.checkpoint.channel_versions);
  const snapshot = await graph.getState(options);
  assertBoundary(snapshot, await saver.getTuple(snapshot.config));
  const result = await graph.invoke(null, options);
  if (!result.native || (await graph.getState(options)).next.length) {
    throw new Error('PILOT-CHECKPOINT: Native verification did not finish.');
  }
  await expected();
  const receipt = {
    state: result.disposition,
    commit: initial.source,
    selector: initial.selection,
    citations: result.citations,
    native: result.native,
  };
  try {
    await saveRecord(resultPath, initial, receipt);
    return receipt;
  } catch (error) {
    if (error.code !== 'EEXIST') throw error;
    return loadRecord(resultPath, initial);
  }
}

function assertBoundary(snapshot, tuple) {
  if (snapshot.next.length !== 1 || snapshot.next[0] !== 'verify' || !tuple?.checkpoint
    || tuple.pendingWrites?.length || snapshot.values.native || !Array.isArray(snapshot.values.citations)) {
    throw new Error('PILOT-CHECKPOINT: Expected a complete retrieval checkpoint before native verification.');
  }
}

export async function main(args) {
  const [mode, ...rest] = args;
  if (!['pause', 'resume'].includes(mode)) throw new Error('Choose pause or resume with an external checkpoint.');
  const parsed = parseArgs({ args: rest, options: {
    root: { type: 'string', default: '.' }, evidence: { type: 'string' }, runtime: { type: 'string' },
    checkpoint: { type: 'string' }, query: { type: 'string' }, ...nativeOptions,
  } }).values;
  if (!parsed.evidence || !parsed.runtime || !parsed.checkpoint || !parsed.query?.trim()) {
    throw new Error('Supply --evidence, --runtime, --checkpoint and --query.');
  }
  const root = await realpath(parsed.root);
  const evidence = await realpath(parsed.evidence);
  const runtime = await regularFile(await realpath(parsed.runtime));
  const native = await prepareNative(parsed, root, evidence, runtime, runProgram);
  const checkpoint = await checkpointFile(parsed.checkpoint, [root, evidence, dirname(runtime), ...native.excluded]);
  const capture = async () => ({
    source: await sourceIdentity(root),
    root,
    evidence: { directory: evidence, files: await inventory(evidence), ...await native.evidence() },
    selection: native.selection,
    policy: await Promise.all(native.policy.map(async path => [path, await fileDigest(join(root, path))])),
    querySha256: sha256(parsed.query),
    runtime: [runtime, await fileDigest(runtime)],
    native: await native.fingerprint(),
    pilot: await Promise.all(pilotFiles.map(async file => [file, await fileDigest(join(source, file))])),
  });
  return review({
    mode, checkpoint, initial: await capture(), capture,
    retrieve: () => native.retrieve(parsed.query), verify: native.verify,
  });
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  try {
    const result = await main(process.argv.slice(2));
    console.log(JSON.stringify(result));
    if (result.state === 'NATIVE_REFUSAL') process.exitCode = 1;
  } catch (error) {
    console.error(error.message);
    process.exitCode = 2;
  }
}
