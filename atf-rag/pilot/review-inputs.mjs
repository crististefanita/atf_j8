import { createHash } from 'node:crypto';
import { createReadStream } from 'node:fs';
import { link, lstat, mkdtemp, open, readFile, readdir, realpath, rmdir, unlink } from 'node:fs/promises';
import { basename, dirname, isAbsolute, join, relative, resolve, sep } from 'node:path';
import { isDeepStrictEqual } from 'node:util';

export const sha256 = value => createHash('sha256').update(value).digest('hex');

export async function fileDigest(file) {
  const hash = createHash('sha256');
  for await (const chunk of createReadStream(file)) hash.update(chunk);
  return hash.digest('hex');
}

export async function regularFile(path) {
  const absolute = resolve(path);
  if (!(await lstat(absolute)).isFile()) throw new Error('Expected a regular file: ' + basename(absolute));
  return realpath(absolute);
}

export async function inventory(root) {
  const files = [];
  let bytes = 0;
  let entries = 0;
  async function visit(directory) {
    for (const name of (await readdir(directory)).sort()) {
      if (++entries > 10000) throw new Error('Input inventory exceeds 10,000 entries.');
      const path = join(directory, name);
      const entry = await lstat(path);
      if (entry.isDirectory()) {
        await visit(path);
      } else {
        bytes += entry.size;
        if (!entry.isFile() || bytes > 1_073_741_824) {
          throw new Error('Use regular input files within the 1 GiB inventory limit.');
        }
        files.push([relative(root, path).split(sep).join('/'), await fileDigest(path)]);
      }
    }
  }
  await visit(root);
  return files;
}

function contains(root, path) {
  const linkPath = relative(root, path);
  return !isAbsolute(linkPath) && linkPath !== '..' && !linkPath.startsWith('..' + sep);
}

export async function checkpointFile(path, excluded) {
  const absolute = resolve(path);
  const parent = await realpath(dirname(absolute));
  if (excluded.some(root => contains(root, parent))) {
    throw new Error('Keep the checkpoint outside source, evidence and native runtime directories.');
  }
  for (let directory = parent; ; directory = dirname(directory)) {
    const gitMarker = await lstat(join(directory, '.git')).catch(error => {
      if (error.code !== 'ENOENT') throw error;
      return null;
    });
    if (gitMarker) throw new Error('Keep the checkpoint outside Git checkouts.');
    if (dirname(directory) === directory) break;
  }
  return join(parent, basename(absolute));
}

export async function saveRecord(path, binding, value) {
  const payload = JSON.stringify({ binding, value });
  const staging = await mkdtemp(join(dirname(path), '.rag-pilot-'));
  const temporary = join(staging, 'record.json');
  try {
    const handle = await open(temporary, 'wx', 0o600);
    try {
      await handle.writeFile(JSON.stringify({ version: 1, payload, sha256: sha256(payload) }) + '\n');
      await handle.sync();
    } finally {
      await handle.close();
    }
    await link(temporary, path);
  } finally {
    await unlink(temporary).catch(error => { if (error.code !== 'ENOENT') throw error; });
    await rmdir(staging);
  }
}

export function requireSameInputs(original, current) {
  for (const key of Object.keys(current)) {
    if (!isDeepStrictEqual(original?.[key], current[key])) {
      throw new Error('PILOT-INPUT-CHANGED: ' + key + '. Start a new checkpoint after reviewing the inputs.');
    }
  }
}

export async function loadRecord(path, binding) {
  const file = await regularFile(path);
  if ((await lstat(file)).size > 8_388_608) throw new Error('PILOT-CHECKPOINT: Record exceeds the size limit.');
  let record;
  try {
    const envelope = JSON.parse(await readFile(file, 'utf8'));
    if (envelope.version !== 1 || typeof envelope.payload !== 'string'
      || envelope.sha256 !== sha256(envelope.payload)) throw new Error('Unexpected schema or checksum.');
    record = JSON.parse(envelope.payload);
  } catch (error) {
    throw new Error('PILOT-CHECKPOINT: Invalid checkpoint or result record.', { cause: error });
  }
  requireSameInputs(record.binding, binding);
  return record.value;
}
