import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';

const attribute = 'linguist-detectable';
const releaseRule = 'release/** -linguist-detectable';
const releaseReport = 'release/framework/nested/ExtentReport.html';
const runReport = 'artifacts/runs/20261202-001/extent/ExtentReport.html';
const livingHtml = 'docs/Living_Architecture_UI_API_doc_v1_0.html';
const repair = 'Repair hint: scope .gitattributes to release/** and the Extent output paths documented in artifacts/reports/README.md.';
const attributes = new URL('../../.gitattributes', import.meta.url);

function rules() {
  assert.ok(fs.existsSync(attributes), `Missing project .gitattributes. ${repair}`);
  return fs.readFileSync(attributes, 'utf8');
}

function gitFixture(t) {
  const temporary = fs.realpathSync(os.tmpdir());
  const root = fs.mkdtempSync(path.join(temporary, 'atf-linguist-'));
  t.after(() => {
    assert.equal(path.dirname(fs.realpathSync(root)), temporary);
    fs.rmSync(root, {recursive: true, force: true});
  });
  const emptyConfig = path.join(root, 'empty-config');
  fs.writeFileSync(emptyConfig, '');
  const env = Object.fromEntries(Object.entries(process.env).filter(([key]) => !key.toUpperCase().startsWith('GIT_')));
  Object.assign(env, {GIT_ATTR_NOSYSTEM: '1', GIT_CONFIG_NOSYSTEM: '1', GIT_CONFIG_GLOBAL: emptyConfig});

  const git = (...args) => execFileSync('git', ['-c', `core.attributesFile=${emptyConfig}`, ...args], {
    cwd: root, env, encoding: 'utf8', timeout: 15000
  });
  git('init', '--quiet', '--template=');
  return {git, root};
}

function gitAttributes(t, contents) {
  const {git, root} = gitFixture(t);
  fs.writeFileSync(path.join(root, '.gitattributes'), contents);
  return expected => {
    const subjects = Object.keys(expected);
    const observed = git('check-attr', '-z', attribute, '--', ...subjects).split('\0');
    const tuples = subjects.flatMap(subject => [subject, attribute, expected[subject]]);
    assert.deepEqual(observed, [...tuples, ''], repair);
  };
}

test('Linguist excludes Extent output while keeping authored HTML and Java detectable', t => {
  const contents = rules();
  assert.ok(contents.split(/\r?\n/).some(line => line.trim() === releaseRule), `Missing ${releaseRule}. ${repair}`);
  gitAttributes(t, contents)({
    [releaseReport]: 'unset',
    'release/framework/report-manifest.json': 'unset',
    'target/reports/ExtentReport.html': 'unset',
    'atf-tests/target/reports/ExtentReport-20261202.html': 'unset',
    'atf-reporting/target/atf-core-aggregate-report/extent/ATFCoreAggregateExtentReport.html': 'unset',
    'atf-reporting/target/atf-core-aggregate-report-extent/extent/ATFCoreAggregateExtentReport.html': 'unset',
    'atf-reporting/target/atf-core-published-validation/framework-under-test/framework-under-test_atf-core-aggregate-extent-report.html': 'unset',
    'artifacts/reports/current/index.html': 'unset',
    'artifacts/reports/current/e2e/playwright/ExtentReport.html': 'unset',
    'artifacts/reports/current/e2e/selenium/ExtentReport.html': 'unset',
    'artifacts/reports/local/index.html': 'unset',
    'artifacts/reports/local/report/ATFCoreAggregateExtentReport.html': 'unset',
    'artifacts/reports/local/receipt.json': 'unspecified',
    'artifacts/reports/local/report/assets/theme.css': 'unspecified',
    'docs/artifacts/reports/local/report.html': 'unspecified',
    'atf-core/src/main/resources/artifacts/reports/local/report.html': 'unspecified',
    [runReport]: 'unset',
    'artifacts/runs/20261202-001/extent/ui/playwright/ExtentReport.html': 'unset',
    'artifacts/runs/20261202-001/coverage/index.html': 'unspecified',
    'artifacts/runs/20261202-001/extent/manifest.json': 'unspecified',
    'artifacts/reports/README.md': 'unspecified',
    [livingHtml]: 'unspecified',
    'atf-api/src/main/java/com/api/client/execution/ApiExecutionReporter.java': 'unspecified'
  });
});

test('Git ignores generated runs and keeps maintained artifact guides visible', t => {
  const {git, root} = gitFixture(t);
  fs.copyFileSync(new URL('../../.gitignore', import.meta.url), path.join(root, '.gitignore'));
  const runManifest = 'artifacts/runs/20261202-001/manifest.json';
  const observed = git('check-ignore', '--', runReport, runManifest, 'artifacts/README.md', 'artifacts/reports/README.md');
  assert.deepEqual(observed.trim().split(/\r?\n/), [runReport, runManifest],
    'Repair hint: Ignore /artifacts/runs/ in .gitignore while preserving the maintained artifact guides.');
});

test('Linguist governance catches a missing release rule and a blanket HTML exclusion', t => {
  const contents = rules();
  const withoutReleaseRule = contents.split(/\r?\n/).filter(line => line.trim() !== releaseRule).join('\n');
  gitAttributes(t, withoutReleaseRule)({[releaseReport]: 'unspecified'});
  gitAttributes(t, `${contents}\n*.html -${attribute}\n`)({[livingHtml]: 'unset'});
});

test('tracked local publication preserves native Git bytes without broad source exclusions', t => {
  const {git, root} = gitFixture(t);
  fs.copyFileSync(new URL('../../.gitignore', import.meta.url), path.join(root, '.gitignore'));
  fs.writeFileSync(path.join(root, '.gitattributes'), rules());
  const native = 'artifacts/reports/local/report/ATFCoreAggregateExtentReport.html';
  const css = 'artifacts/reports/local/report/assets/theme.css';
  const authored = 'docs/example.html';
  const values = git('check-attr', '-z', 'text', '--', native, css, authored).split('\0');
  assert.deepEqual(values, [native, 'text', 'unset', css, 'text', 'unset', authored, 'text', 'unspecified', '']);
  assert.throws(() => git('check-ignore', '--', native, css), error => error.status === 1);
  const bytes = Buffer.from('native\r\ncontent\n');
  fs.mkdirSync(path.dirname(path.join(root, native)), {recursive:true});
  fs.writeFileSync(path.join(root, native), bytes);
  git('-c', 'core.autocrlf=true', 'add', '--', '.gitattributes', native);
  const blob = execFileSync('git', ['show', ':' + native], {cwd:root});
  assert.deepEqual(blob, bytes);
});
