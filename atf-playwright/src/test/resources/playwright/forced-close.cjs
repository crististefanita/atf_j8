const assert = require('node:assert/strict');
const { once } = require('node:events');
const { existsSync } = require('node:fs');

const [bundle, executablePath] = process.argv.slice(2);
const { createPlaywright, nullProgress } = require(bundle).server;

async function verifyForcedClose() {
  const trace = [];
  const progress = { ...nullProgress, log: message => trace.push(message) };
  let gracefulRequests = 0;
  const budgetMillis = 500;
  const browser = await createPlaywright({ sdkLanguage: 'java', isServer: true }).chromium.launch(progress, {
    headless: true,
    executablePath: executablePath || undefined,
    __testHookBrowserCloseTimeout: budgetMillis,
    __testHookGracefullyClose: () => {
      gracefulRequests++;
      return new Promise(() => {});
    }
  });
  const child = browser.options.browserProcess.process;
  const exited = once(child, 'close');
  const profile = browser._userDataDirForTest;
  assert.ok(existsSync(profile), 'The browser must start with an owned temporary profile');
  const start = process.hrtime.bigint();
  await browser.close(progress, {});
  const elapsedMillis = Number(process.hrtime.bigint() - start) / 1e6;
  const [exitCode, signal] = await exited;
  assert.equal(gracefulRequests, 1);
  const expected = ['<gracefully close start>', '<will force kill>', '<process did exit:', 'finished temporary directories cleanup'];
  let previous = -1;
  for (const event of expected) {
    const index = trace.findIndex(line => line.includes(event));
    assert.ok(index > previous, `Expected ordered driver event ${event}`);
    previous = index;
  }
  assert.ok(signal || exitCode !== 0, 'Chromium must have been terminated by the fallback');
  assert.ok(!existsSync(profile), 'The driver must remove the owned profile before returning');
  console.log('ATF_PLAYWRIGHT_FORCED_CLOSE ' + JSON.stringify({
    budgetMillis, elapsedMillis, events: expected, exitCode, signal, profileRemoved: true
  }));
}

verifyForcedClose().catch(error => {
  console.error(error);
  process.exitCode = 1;
});
