import { lstat, readFile, realpath } from 'node:fs/promises';
import { delimiter, join, resolve } from 'node:path';
import { fileDigest, inventory, regularFile } from './review-inputs.mjs';

export const nativeOptions = { classpath: { type: 'string' }, execution: { type: 'string' } };

function capturedVerdict({ stdout, exitCode }, scope) {
  const missing = 'PILOT-NATIVE-NO-VERDICT: Check that the Java verifier emitted a captured-evidence verdict.';
  let receipt;
  try {
    receipt = JSON.parse(stdout);
  } catch (cause) {
    throw new Error(missing, { cause });
  }
  const result = receipt?.result;
  if (receipt?.scope !== scope || !Array.isArray(result?.findings)
    || !((exitCode === 0 && result.status === 'PASS') || (exitCode === 1 && result.status === 'BLOCKED'))) {
    throw new Error(missing);
  }
  return result;
}

export async function prepareNative(options, root, evidence, runtime, runProgram) {
  if (!options.classpath) throw new Error('Supply --classpath with the generated Maven runtime classpath file.');
  const scope = 'CAPTURED_EVIDENCE_ONLY';
  const selection = { command: 'verify-captured', scope };
  const executionArgs = [];
  if (options.execution !== undefined) {
    if (options.execution.length !== 32 || /[^a-f0-9]/.test(options.execution)) {
      throw new Error('PILOT-EXECUTION: Supply the expected 32-character lowercase hexadecimal execution ID.');
    }
    selection.execution = options.execution;
    executionArgs.push('--execution', options.execution);
  }
  const classpathFile = await regularFile(options.classpath);
  const ownClasses = join(root, 'atf-governance', 'target', 'classes');
  const dependencyPaths = (await readFile(classpathFile, 'utf8')).replace(/^\uFEFF/, '').trim().split(delimiter);
  if (dependencyPaths.some(path => !path || path.includes('*'))) throw new Error('Supply an explicit Maven runtime classpath.');
  const entries = await Promise.all([ownClasses, ...dependencyPaths.map(path => resolve(root, path))].map(path => realpath(path)));
  const directories = [];
  for (const entry of entries) if ((await lstat(entry)).isDirectory()) directories.push(entry);
  const invoke = (mode, input, ...args) => runProgram(runtime,
    ['-cp', entries.join(delimiter), 'com.atf.governance.review.GovernanceReview', mode, root, input, ...args], root);
  return {
    policy: ['config/review-policy.json','atf-governance/contracts/shop/evidence-contract.json'],
    selection,
    excluded: directories,
    evidence: async () => ({}),
    fingerprint: async () => ({
      classpath: [classpathFile, await fileDigest(classpathFile)],
      files: await Promise.all(entries.map(async path => [path, directories.includes(path)
        ? await inventory(path) : await fileDigest(await regularFile(path))])),
    }),
    retrieve: async query => {
      const result = await invoke('retrieve', query);
      if (result.exitCode) throw new Error('PILOT-NATIVE-RETRIEVAL: Check the Java retrieval command.');
      const receipt = JSON.parse(result.stdout);
      if (receipt.mode !== 'ADVISORY_CONTEXT') throw new Error('Expected the native advisory citation format.');
      return receipt;
    },
    verify: async () => {
      const result = await invoke(selection.command, evidence, ...executionArgs);
      const { status, findings } = capturedVerdict(result, scope);
      const summary = { verdict: status, exitCode: result.exitCode, scope, findings: findings.length };
      if (status === 'BLOCKED' && selection.execution && findings.some(finding =>
        typeof finding === 'string' && finding.startsWith('RAG-RUN-EXECUTION: '))) {
        summary.reason = 'EXECUTION_MISMATCH';
      }
      return summary;
    },
  };
}
