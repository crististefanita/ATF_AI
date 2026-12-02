import assert from 'node:assert/strict';
import {mkdtemp, mkdir, readFile, writeFile, rm} from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {classifyStep} from './run.mjs';
import {collectEvidence, evidenceFiles, hasExtentView, surefireCounts, verifyRunBundle} from './evidence.mjs';

const native = {results: [{tests: 2, failures: 0, errors: 0, skipped: 0}], missing: [], classMismatches: [], readers: []};
const success = {exitCode: 0};
const testStep = {kind: 'unit', command: 'mvn'};
const reportFile = 'ATFCoreAggregateExtentReport.html';
const aggregate = 'atf-reporting/target/atf-core-aggregate-report/extent';
const view = '<div class="test-view"><ul class="test-list"><li class="test-item">One</li></ul></div>';

test('native cases determine verdict even when the process exits successfully', () => {
  assert.equal(classifyStep(testStep, success, native), 'PASSED');
  const controls = [
    [{...native, missing: ['atf-core']}, 'INCOMPLETE'],
    [{...native, classMismatches: ['atf-core']}, 'INCOMPLETE'],
    [{...native, results: [{tests: 2, errors: 0, failures: 0, skipped: 1}]}, 'INCOMPLETE'],
    [{...native, results: [{tests: 2, errors: 0, failures: 1, skipped: 0}]}, 'FAILED'],
    [{...native, results: []}, 'INCOMPLETE'],
  ];
  for (const [result, status] of controls) assert.equal(classifyStep(testStep, success, result), status);
  assert.equal(classifyStep(testStep, {exitCode: 0, timedOut: true}, native), 'INCOMPLETE');
});

test('coverage, audit and TAP each require their own native proof', () => {
  const coverage = {command: 'mvn', kind: 'coverage', modules: ['atf-core']};
  assert.equal(classifyStep(coverage, success, native), 'INCOMPLETE');
  assert.equal(classifyStep(coverage, success, {...native, readers: ['atf-core/report/index.html']}), 'PASSED');
  const quality = {command: 'java', kind: 'quality', outputArgument: '--output'};
  assert.equal(classifyStep(quality, success, native, {status: 'RUNNING'}), 'INCOMPLETE');
  assert.equal(classifyStep(quality, success, native, {status: 'COMPLETE'}), 'ANALYZED');
  assert.equal(classifyStep(quality, {exitCode: 1}, native, {status: 'GOVERNANCE_FAILED'}), 'FAILED');
  const governance = {command: 'node', kind: 'governance'};
  const tap = '# tests 1\n# pass 1\n# fail 0\n# cancelled 0\n# skipped 0\n# todo 0';
  assert.equal(classifyStep(governance, success, native, undefined, tap), 'PASSED');
  assert.equal(classifyStep(governance, success, native, undefined, tap.replace('skipped 0', 'skipped 1')), 'INCOMPLETE');
  assert.equal(classifyStep(governance, success, native, undefined, '# pass 1'), 'INCOMPLETE');
});

test('Surefire count reading rejects incomplete or impossible summaries', () => {
  const xml = '<?xml version="1.0"?><testsuite tests="2" errors="0" skipped="0" failures="1"></testsuite>';
  assert.deepEqual(surefireCounts(xml), {tests: 2, errors: 0, skipped: 0, failures: 1});
  assert.throws(() => surefireCounts(xml.replace('</testsuite>', '')), /Invalid Surefire/);
  assert.throws(() => surefireCounts(xml.replace('tests="2"', 'tests="0"')), /Inconsistent/);
  assert.throws(() => surefireCounts(xml.replace(' tests="2"', '')), /no valid tests/);
});

test('Extent preserves the original reader, contained assets and reconciled producer manifest', async () => {
  const temp = await mkdtemp(path.join(os.tmpdir(), 'atf-evidence-fixture-'));
  try {
    const workspace = path.join(temp, 'source');
    const target = path.join(temp, 'run/extent');
    const report = path.join(workspace, aggregate, reportFile);
    await mkdir(path.dirname(report), {recursive: true});
    assert.equal(hasExtentView('<script>' + view + '</script>'), false);
    await writeFile(report, '<style>' + view + '</style>');
    const args = {step: {kind: 'extent', command: 'mvn', modules: []}, workspace, target, moduleNames: []};
    await assert.rejects(collectEvidence(args), /no executed test view/);
    const absoluteAsset = 'file:' + '/outside.png';
    await writeFile(report, view + '<img src="' + absoluteAsset + '">');
    await assert.rejects(collectEvidence(args), /originating filesystem/);
    await writeFile(report, view + '<img src="../missing.png">');
    await assert.rejects(collectEvidence(args), /escapes/);
    await writeFile(report, view + '<img src="local.png">');
    await writeFile(path.join(path.dirname(report), 'local.png'), 'original fixture bytes');
    await assert.rejects(collectEvidence(args), /native aggregate manifest/);

    const manifestPath = path.join(workspace, aggregate, '..', 'README.md');
    const manifest = [
      '| Engine | `extent` |', '| Total test cases | `3` |', '| Passed | `1` |',
      '| Failed | `1` |', '| Skipped | `1` |', '| Extent final artifact | `extent/' + reportFile + '` |',
    ].join('\r\n') + '\r\n';
    await writeFile(manifestPath, manifest.replace('`3`', '`4`'));
    await assert.rejects(collectEvidence(args), /inconsistent test case totals/);
    await writeFile(manifestPath, manifest.replace(reportFile, 'DifferentReport.html'));
    await assert.rejects(collectEvidence(args), /does not describe the original/);
    await writeFile(manifestPath, manifest);

    const upstream = path.join(workspace, 'atf-core/target/surefire-reports');
    await mkdir(upstream, {recursive: true});
    await writeFile(path.join(upstream, 'TEST-upstream.xml'), '<testsuite tests="2" errors="0" skipped="0" failures="0"></testsuite>');
    args.step.modules = ['atf-core'];
    const result = await collectEvidence(args);
    assert.deepEqual(result.readers, ['report/' + reportFile]);
    assert.equal(result.results[0].tests, 2);
    assert.deepEqual(result.extentSummary, {total: 3, passed: 1, failed: 1, skipped: 1, manifest: 'native-aggregate/README.md'});
    assert.equal(await readFile(path.join(target, result.extentSummary.manifest), 'utf8'), manifest);
    const files = await evidenceFiles(target);
    assert.deepEqual(files.map(file => file.path).sort(), [
      'native-aggregate/README.md', 'native/atf-core/TEST-upstream.xml', 'report/' + reportFile, 'report/local.png',
    ]);
    assert.ok(files.every(file => /^[a-f0-9]{64}$/.test(file.sha256) && file.bytes > 0));
  } finally {
    await rm(temp, {recursive: true, force: true});
  }
});

test('run verification accepts failed evidence and detects later damage', async () => {
  const bundle = await mkdtemp(path.join(os.tmpdir(), 'atf-run-proof-'));
  try {
    const unit = path.join(bundle, 'unit');
    await mkdir(unit);
    await writeFile(path.join(unit, 'tool.log'), 'original test failure');
    const run = {schemaVersion: 1, id: path.basename(bundle), status: 'INCOMPLETE', steps: [
      {id: 'unit', kind: 'unit', status: 'FAILED', directory: 'unit', log: 'unit/tool.log', files: await evidenceFiles(unit)},
    ]};
    await writeFile(path.join(bundle, 'run.json'), JSON.stringify(run));
    await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json) · [Log](unit/tool.log)');
    assert.deepEqual(await verifyRunBundle(bundle), {id: run.id, status: 'INCOMPLETE', steps: 1, files: 1});
    await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json)');
    await assert.rejects(verifyRunBundle(bundle), /missing evidence link/i);
    await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json) · [Log](unit/tool.log)');
    await writeFile(path.join(unit, 'tool.log'), 'stale replacement log');
    await assert.rejects(verifyRunBundle(bundle), /changed file/);
    await writeFile(path.join(unit, 'unregistered.xml'), '<stale/>');
    await assert.rejects(verifyRunBundle(bundle), /file counts differ/);
  } finally {
    await rm(bundle, {recursive: true, force: true});
  }
});
