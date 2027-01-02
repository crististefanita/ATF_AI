import assert from 'node:assert/strict';
import {spawnSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';
import {mkdtemp, mkdir, readFile, writeFile, rm} from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {classifyStep} from './run.mjs';
import {invocationArgs, invocationMismatch, qualityConfigPath} from './catalog.mjs';
import {collectEditionResult, compareEditionInvocations, editionArguments, verifyEditionQualification} from './edition-qualification.mjs';
import {collectEvidence, evidenceFiles, hasExtentView, requestedStep, selectionFingerprint, verifyRunBundle} from './evidence.mjs';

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

test('coverage and audit each require their own native proof', () => {
  const coverage = {command: 'mvn', kind: 'coverage', modules: ['atf-core']};
  assert.equal(classifyStep(coverage, success, native), 'INCOMPLETE');
  assert.equal(classifyStep(coverage, success, {...native, readers: ['atf-core/report/index.html']}), 'PASSED');
  const quality = {command: 'java', kind: 'quality', outputArgument: '--output'};
  assert.equal(classifyStep(quality, success, native, {status: 'RUNNING'}), 'INCOMPLETE');
  assert.equal(classifyStep(quality, success, native, {status: 'COMPLETE'}), 'ANALYZED');
  assert.equal(classifyStep(quality, {exitCode: 1}, native, {status: 'GOVERNANCE_FAILED'}), 'FAILED');
});

test('the governance verdict requires native TAP points and retains skipped, TODO and cancelled cases', async t => {
  const target = await mkdtemp(path.join(os.tmpdir(), 'atf-node-evidence-'));
  t.after(() => rm(target, {recursive: true, force: true}));
  const step = {command: 'node', kind: 'governance'};
  const nodeLog = path.join(target, 'tool.log');
  const footer = '# tests 1\n# pass 1\n# fail 0\n# cancelled 0\n# skipped 0\n# todo 0\n';
  const original = 'TAP version 13\nok 1 - observed\n1..1\n' + footer;
  const collect = async text => {
    await writeFile(nodeLog, text);
    return collectEvidence({step, target, nodeLog});
  };
  const admitted = await collect(original);
  assert.deepEqual(admitted.tap, {tests: 1, passed: 1, failed: 0, cancelled: 0, skipped: 0, todo: 0});
  assert.equal(classifyStep(step, success, admitted), 'PASSED');
  assert.equal(classifyStep(step, success, native), 'INCOMPLETE');
  assert.equal(classifyStep(step, {exitCode: 0, timedOut: true}, admitted), 'INCOMPLETE');

  for (const invalid of [footer, original.replace('1..1', '1..2'), original.replace('ok 1', 'not ok 1')]) {
    await assert.rejects(collect(invalid), /NATIVE-TAP/);
    assert.equal(await readFile(nodeLog, 'utf8'), invalid);
  }
  const failed = await collect(original.replace('ok 1', 'not ok 1').replace('# pass 1\n# fail 0', '# pass 0\n# fail 1'));
  assert.equal(classifyStep(step, {exitCode: 1}, failed), 'FAILED');
  assert.equal(classifyStep(step, success, failed), 'INCOMPLETE');

  const pending = await collect('TAP version 13\nok 1 - observed\nok 2 - omitted # SKIP disabled\n'
    + 'not ok 3 - pending # TODO future\nnot ok 4 - timed out\n  ---\n  failureType: \'testTimeoutFailure\'\n  ...\n'
    + '1..4\n# tests 4\n# pass 1\n# fail 0\n# cancelled 1\n# skipped 1\n# todo 1\n');
  assert.deepEqual(pending.tap, {tests: 4, passed: 1, failed: 0, cancelled: 1, skipped: 1, todo: 1});
  assert.equal(classifyStep(step, success, pending), 'INCOMPLETE');
  assert.equal(classifyStep(step, {exitCode: 1}, pending), 'INCOMPLETE');
});

test('the native Maven verdict preserves all original reports and refuses contradictory outcomes', async t => {
  const directory = await mkdtemp(path.join(os.tmpdir(), 'atf-surefire-evidence-'));
  t.after(() => rm(directory, {recursive: true, force: true}));
  const workspace = path.join(directory, 'source');
  const target = path.join(directory, 'evidence');
  const module = 'atf-core';
  const from = path.join(workspace, module, 'target/surefire-reports');
  await mkdir(from, {recursive: true});
  const name = 'TEST-First.xml';
  const second = 'TEST-Second.xml';
  const fixture = '<testsuite tests="1" failures="1" errors="0" skipped="0"><testcase name="first" classname="example.SampleTest">'
    + '<failure/></testcase></testsuite>';
  const sibling = '<testsuite tests="1" failures="0" errors="0" skipped="0"><testcase name="second" classname="example.OtherTest"/></testsuite>';
  const step = {...testStep, modules: [module]};
  const broken = fixture.replace('failures="1"', 'failures="0"');
  await writeFile(path.join(from, name), broken);
  await writeFile(path.join(from, second), sibling);
  const argumentsForEvidence = {step, workspace, target, moduleNames: []};
  await assert.rejects(collectEvidence(argumentsForEvidence), /atf-core\/TEST-First\.xml.*NATIVE-SUREFIRE/);
  const retained = path.join(target, 'native', module);
  assert.equal(await readFile(path.join(retained, name), 'utf8'), broken);
  assert.equal(await readFile(path.join(retained, second), 'utf8'), sibling);

  await writeFile(path.join(from, name), fixture);
  const observed = await collectEvidence(argumentsForEvidence);
  assert.equal(classifyStep(step, success, observed), 'FAILED');
  assert.equal(observed.results[0].failures, 1);
  assert.equal(observed.results[0].tests, 2);
  assert.equal(await readFile(path.join(retained, name), 'utf8'), fixture);

  await writeFile(path.join(from, name), fixture.replace(' classname="example.SampleTest"', ''));
  await assert.rejects(collectEvidence(argumentsForEvidence), /TestNG occurrence 1 requires its exact class name/);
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
    await writeFile(path.join(upstream, 'TEST-upstream.xml'), '<testsuite tests="2" errors="0" skipped="0" failures="0">'
      + '<testcase name="source" classname="example.DependencyTest"/>'
      + '<testcase name="source" classname="example.DependencyTest"/></testsuite>');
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
    const log = path.join(unit, 'tool.log');
    const original = 'original test failure';
    await writeFile(log, original);
    const run = {schemaVersion: 1, id: path.basename(bundle), status: 'INCOMPLETE', steps: [
      {id: 'unit', kind: 'unit', status: 'FAILED', directory: 'unit', log: 'unit/tool.log', files: await evidenceFiles(unit)},
    ]};
    await writeFile(path.join(bundle, 'run.json'), JSON.stringify(run));
    await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json) · [Log](unit/tool.log)');
    assert.deepEqual(await verifyRunBundle(bundle), {id: run.id, status: 'INCOMPLETE', steps: 1, files: 1});
    await assert.rejects(verifyRunBundle(bundle, {profile: 'unit', revision: 'a'.repeat(40)}), /Run profile differs from expected unit/);
    await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json)');
    await assert.rejects(verifyRunBundle(bundle), /missing evidence link/i);
    await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json) · [Log](unit/tool.log)');
    await rm(log);
    await assert.rejects(verifyRunBundle(bundle), /Missing registered file unit\/tool\.log/);
    await writeFile(log, original);
    assert.equal((await verifyRunBundle(bundle)).status, 'INCOMPLETE');

    await writeFile(log, 'original test failurE');
    await assert.rejects(verifyRunBundle(bundle), /Changed registered file unit\/tool\.log/);
    await writeFile(log, original);

    await writeFile(path.join(unit, 'unregistered.xml'), '<stale/>');
    await assert.rejects(verifyRunBundle(bundle), /Unexpected file unit\/unregistered\.xml/);
  } finally {
    await rm(bundle, {recursive: true, force: true});
  }
});

test('bundle verification requires native points even when the file inventory matches', async t => {
  const bundle = await mkdtemp(path.join(os.tmpdir(), 'atf-node-run-proof-'));
  t.after(() => rm(bundle, {recursive: true, force: true}));
  const directory = path.join(bundle, 'governance');
  await mkdir(directory);
  await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json) · [Log](governance/tool.log)');
  const footer = '# tests 1\n# pass 1\n# fail 0\n# skipped 0\n# todo 0\n# cancelled 0\n';
  const expected = {profile: 'governance', revision: 'a'.repeat(40)};
  const register = async (log, native, requested) => {
    await writeFile(path.join(directory, 'tool.log'), log);
    const step = {id: 'node', kind: 'governance', directory: 'governance', status: 'PASSED',
      ...requested, args: requested?.requestedArgs, result: success, native, log: 'governance/tool.log', files: await evidenceFiles(directory)};
    await writeFile(path.join(bundle, 'run.json'), JSON.stringify({
      schemaVersion: 1, id: path.basename(bundle), ...expected, status: 'COMPLETE', steps: [step]
    }));
  };
  await register(footer);
  await assert.rejects(verifyRunBundle(bundle), /Node verdict differs from original TAP evidence/);
  const original = 'TAP version 13\nok 1 - retained case\n1..1\n' + footer;
  const counters = {tests: 1, passed: 1, failed: 0, skipped: 0, todo: 0, cancelled: 0};
  await register(original, {tap: {...counters, passed: 2}});
  await assert.rejects(verifyRunBundle(bundle), /Saved Node counters differ from original TAP evidence/);
  await register(original, {tap: counters});
  const verdict = await verifyRunBundle(bundle);
  assert.equal(verdict.status, 'COMPLETE');
  assert.deepEqual(await verifyRunBundle(bundle, expected), {...verdict, ...expected});
  await assert.rejects(verifyRunBundle(bundle, {...expected, profile: 'component'}), /Run profile differs from expected component/);
  await assert.rejects(verifyRunBundle(bundle, {...expected, revision: 'b'.repeat(40)}), /Run commit differs from expected/);
  await assert.rejects(verifyRunBundle(bundle, {profile: 'governance'}), /Supply an expected profile and a full 40-character commit ID/);

  const select = file => requestedStep({id: 'node', kind: 'governance', command: 'node',
    args: ['--test', '--test-reporter=tap', file], modules: [], timeoutMinutes: 60,
    sources: [{path: file, sha256: 'c'.repeat(64)}]});
  const intended = select('tools/testing/catalog.test.mjs');
  const other = select('tools/testing/run.test.mjs');
  const exact = {...expected, selection: selectionFingerprint([intended])};
  assert.match(exact.selection, /^[a-f0-9]{64}$/);
  await assert.rejects(verifyRunBundle(bundle, exact), /Run receipt lacks the recorded selection/);
  await register(original, {tap: counters}, other);
  assert.deepEqual(await verifyRunBundle(bundle, expected), {...verdict, ...expected});
  await assert.rejects(verifyRunBundle(bundle, exact), /Run selection differs from expected/);
  assert.equal((await verifyRunBundle(bundle, {...expected, selection: selectionFingerprint([other])})).status, 'COMPLETE');
  await register(original, {tap: counters}, intended);
  assert.deepEqual(await verifyRunBundle(bundle, exact), {...verdict, ...exact});
});

test('exact verification refuses a change confined to the second executed step', async t => {
  const bundle = await mkdtemp(path.join(os.tmpdir(), 'atf-invocation-proof-'));
  t.after(() => rm(bundle, {recursive: true, force: true}));
  const plan = [
    {id: 'unit', kind: 'unit', command: 'mvn', args: ['-B', '-Dtest=OneTest', 'test']},
    {id: 'node', kind: 'governance', command: 'node', args: ['--test', '--test-reporter=tap', 'tools/testing/catalog.test.mjs']},
  ].map(step => ({...step, modules: [], timeoutMinutes: 60, sources: [{path: 'pom.xml', sha256: 'c'.repeat(64)}]}));
  const requested = plan.map(requestedStep);
  const scope = {profile: 'governance', revision: 'a'.repeat(40)};
  const expected = {...scope, selection: selectionFingerprint(requested)};
  const tap = 'TAP version 13\nok 1 - original\n1..1\n# tests 1\n# pass 1\n# fail 0\n# cancelled 0\n# skipped 0\n# todo 0\n';
  const steps = [];
  for (const [index, step] of requested.entries()) {
    const directory = path.join(bundle, step.kind);
    await mkdir(directory);
    await writeFile(path.join(directory, 'tool.log'), index === 0 ? 'Original unit evidence' : tap);
    steps.push({...step, directory: step.kind, status: 'PASSED', result: success,
      args: invocationArgs(step, step.requestedArgs, path.resolve(os.tmpdir(), 'atf cache')), log: step.kind + '/tool.log',
      files: await evidenceFiles(directory)});
  }
  await writeFile(path.join(bundle, 'README.md'), '[Manifest](run.json) · [Unit](unit/tool.log) · [Node](governance/tool.log)');
  const receipt = {schemaVersion: 1, id: path.basename(bundle), ...scope, status: 'COMPLETE', steps};
  const save = () => writeFile(path.join(bundle, 'run.json'), JSON.stringify(receipt));
  await save();
  assert.equal((await verifyRunBundle(bundle, expected)).status, 'COMPLETE');
  steps[1].args[2] = 'tools/testing/run.test.mjs';
  await save();
  assert.equal((await verifyRunBundle(bundle, scope)).status, 'COMPLETE');
  await assert.rejects(verifyRunBundle(bundle, expected), /step 2 \(node\), argument 3/);
  delete steps[1].args;
  await save();
  await assert.rejects(verifyRunBundle(bundle, expected), /step 2 \(node\), argument 1/);
  delete steps[1].result;
  steps[1].status = 'INCOMPLETE';
  receipt.status = 'INCOMPLETE';
  await save();
  assert.equal((await verifyRunBundle(bundle, expected)).status, 'INCOMPLETE');
});

test('invocation checks preserve only the launcher additions', () => {
  const maven = {id: 'unit', command: 'mvn', requestedArgs: ['-B', 'test']};
  assert.deepEqual(invocationArgs(maven, maven.requestedArgs), ['-V', '-B', 'test']);
  for (const cache of [path.resolve(os.tmpdir(), 'atf cache'), path.posix.join(path.posix.sep, 'atf cache')]) {
    assert.equal(invocationMismatch({...maven, args: ['-Dmaven.repo.local=' + cache, '-V', '-B', 'test']}), undefined);
  }
  assert.equal(invocationMismatch({...maven, args: ['-Dmaven.repo.local=relative', '-V', '-B', 'test']}), 1);
  assert.equal(invocationMismatch({...maven, args: ['-B', 'test']}), 1);
  assert.equal(invocationMismatch({...maven, args: ['-V', '-B', 'test', '-DskipTests']}), 4);
  const java = {id: 'quality', command: 'java', requestedArgs: ['-cp', 'classes', 'com.atf.governance.QualityAudit']};
  assert.equal(invocationMismatch({...java, args: [...java.requestedArgs, '--config', qualityConfigPath]}), undefined);
  assert.equal(invocationMismatch({...java, args: [...java.requestedArgs, '--config', 'other.properties']}), 5);
  assert.equal(invocationMismatch({...java, args: [...java.requestedArgs, '--config', qualityConfigPath, '--skip']}), 6);
});


test('paired qualification accepts two explicit revisions and the offline mode only', () => {
  assert.deepEqual(editionArguments(['origin/main', 'origin/main_RO']), {revisions: ['origin/main', 'origin/main_RO'], offline: false});
  assert.equal(editionArguments(['abc', 'def', '--offline']).offline, true);
  for (const invalid of [[], ['main'], ['main', 'main_RO', '--plan'], ['main', 'main_RO', '--offline', '--extra']]) {
    assert.throws(() => editionArguments(invalid), /qualify-editions/);
  }
});

test('edition audit verifies the pinned pair and refuses changed or substituted original evidence', async t => {
  const root = await mkdtemp(path.join(os.tmpdir(), 'atf-edition-audit-'));
  t.after(() => rm(root, {recursive: true, force: true}));
  const commits = ['a'.repeat(40), 'b'.repeat(40)];
  const className = 'com.atf.One';
  const nativePath = 'native/atf-governance/TEST-TestSuite.xml';
  const xml = '<testsuite tests="1" failures="0" errors="0" skipped="0"><testcase classname="' + className + '" name="smoke"/></testsuite>';
  const editions = [];
  for (const [index, branch] of ['main', 'main_RO'].entries()) {
    const directory = path.join(root, branch);
    await mkdir(path.join(directory, path.dirname(nativePath)), {recursive: true});
    await writeFile(path.join(directory, nativePath), xml);
    for (const name of ['prepare.log', 'governance.log', 'testng-results.xml']) {
      await writeFile(path.join(directory, name), 'retained proof\n');
    }
    const native = {results: [{module: 'atf-governance', tests: 1, failures: 0, errors: 0, skipped: 0,
      reportCount: 1, classes: [className], invocationsByClass: {[className]: 1}}]};
    editions.push({branch, commit: commits[index], peer: commits[1 - index], status: 'PASSED',
      classes: [className], native, files: await evidenceFiles(directory)});
  }
  const receipt = {schemaVersion: 1, status: 'PASSED', editions, invocationComparison: {status: 'MATCHED', differences: []}};
  const save = () => writeFile(path.join(root, 'qualification.json'), JSON.stringify(receipt));
  await save();
  const verdict = await verifyEditionQualification(root, ...commits);
  assert.equal(verdict.status, 'VERIFIED');
  assert.deepEqual(verdict.editions.map(edition => edition.cases), [1, 1]);
  await assert.rejects(verifyEditionQualification(root, ...commits.toReversed()), /match both expected commits and peers/);
  const auditPath = path.join(root, 'audit.json');
  await writeFile(auditPath, JSON.stringify(verdict));
  const auditCli = (...extra) => spawnSync(process.execPath,
    [fileURLToPath(new URL('./run.mjs', import.meta.url)), 'verify-editions', root, ...commits, ...extra],
    {encoding: 'utf8', windowsHide: true});
  const matching = auditCli(auditPath);
  assert.equal(matching.status, 0, matching.stderr);
  assert.deepEqual(JSON.parse(matching.stdout), verdict);

  // The same cases and commits in a separate retained receipt need their own audit.
  receipt.finished = '2026-01-01T00:00:00.000Z';
  await save();
  const substituted = await verifyEditionQualification(root, ...commits);
  assert.deepEqual(substituted.editions, verdict.editions);
  assert.notEqual(substituted.qualificationSha256, verdict.qualificationSha256);
  const staleAudit = auditCli(auditPath);
  assert.equal(staleAudit.status, 1);
  assert.match(JSON.parse(staleAudit.stdout).diagnostic, /Saved audit does not match/);

  const lookup = branch => spawnSync(process.execPath,
    [fileURLToPath(new URL('./run.mjs', import.meta.url)), 'read-edition-receipt', root, branch],
    {encoding: 'utf8', windowsHide: true});
  for (const [index, branch] of ['main', 'main_RO'].entries()) {
    const entry = lookup(branch);
    assert.equal(entry.status, 0, entry.stderr);
    assert.deepEqual(JSON.parse(entry.stdout), {
      qualificationStatus: 'PASSED', qualificationSha256: substituted.qualificationSha256, edition: editions[index]
    });
  }
  const wrongSelector = lookup('TIMEOUT');
  assert.equal(wrongSelector.status, 1);
  assert.match(wrongSelector.stderr, /Edition branch must be main or main_RO/);
  editions.push(editions[0]);
  await save();
  const duplicate = lookup('main');
  assert.equal(duplicate.status, 1);
  assert.match(duplicate.stderr, /Expected one edition entry/);
  editions.pop();
  await save();


  const report = path.join(root, 'main_RO', nativePath);
  await rm(report);
  await assert.rejects(verifyEditionQualification(root, ...commits), {
    message: 'main_RO · Missing registered file ' + nativePath
  });
  await writeFile(report, xml);
  assert.deepEqual(await verifyEditionQualification(root, ...commits), substituted);

  const extraPath = 'control-extra.txt';
  const extraFile = path.join(root, 'main_RO', extraPath);
  await writeFile(extraFile, 'unregistered evidence');
  await assert.rejects(verifyEditionQualification(root, ...commits), {
    message: 'main_RO · Unexpected file ' + extraPath
  });
  await rm(extraFile);
  assert.deepEqual(await verifyEditionQualification(root, ...commits), substituted);

  await writeFile(report, xml.replace('smoke', 'other'));
  await assert.rejects(verifyEditionQualification(root, ...commits), /Unregistered or changed file/);
  const cli = auditCli();
  assert.equal(cli.status, 1);
  assert.match(cli.stderr, /Unregistered or changed file/);
  assert.deepEqual(JSON.parse(cli.stdout), {
    status: 'REJECTED',
    expected: {main: commits[0], main_RO: commits[1]},
    diagnostic: 'main_RO · Unregistered or changed file ' + nativePath
  });
  editions[1].files = await evidenceFiles(path.join(root, 'main_RO'));
  await save();
  await assert.rejects(verifyEditionQualification(root, ...commits), /comparison differs from original Surefire cases/);
});

test('paired qualification rejects substitutions and multiplicity drift with equal suite totals', () => {
  const check = name => ({className: 'com.atf.One', name});
  const smoke = check('smoke');
  const review = check('review');
  const foreign = check('foreign');
  assert.deepEqual(compareEditionInvocations([smoke, review, smoke], [review, smoke, smoke]), []);
  assert.deepEqual(compareEditionInvocations([smoke, review], [smoke, foreign]), [
    {...foreign, main: 0, main_RO: 1},
    {...review, main: 1, main_RO: 0}
  ]);
  assert.deepEqual(compareEditionInvocations([smoke, review, smoke], [review, smoke, review]), [
    {...review, main: 1, main_RO: 2},
    {...smoke, main: 2, main_RO: 1}
  ]);
});

test('paired qualification retains original XML and rejects incomplete class execution', async t => {
  const root = await mkdtemp(path.join(os.tmpdir(), 'atf-edition-evidence-'));
  t.after(() => rm(root, {recursive: true, force: true}));
  const reports = path.join(root, 'atf-governance', 'target', 'surefire-reports');
  await mkdir(reports, {recursive: true});
  const native = '<testsuite tests="1" failures="0" errors="0" skipped="0"><testcase classname="com.atf.One" name="smoke"/></testsuite>';
  await writeFile(path.join(reports, 'TEST-com.atf.One.xml'), native);
  const missing = path.join(root, 'missing');
  await assert.rejects(collectEditionResult(root, missing, ['com.atf.One']), /Expected the original TestNG report/);
  assert.equal(await readFile(path.join(missing, 'native', 'atf-governance', 'TEST-com.atf.One.xml'), 'utf8'), native);
  const raw = '<testng-results total="1" passed="1" failed="0" skipped="0"/>';
  await writeFile(path.join(reports, 'testng-results.xml'), raw);
  const evidence = path.join(root, 'result');
  const incomplete = await collectEditionResult(root, evidence, ['com.atf.One', 'com.atf.Two']);
  assert.equal(classifyStep(incomplete.step, success, incomplete.native), 'INCOMPLETE');
  const complete = await collectEditionResult(root, evidence, ['com.atf.One']);
  assert.equal(classifyStep(complete.step, success, complete.native), 'PASSED');
  assert.deepEqual(complete.invocations.map(({className, name}) => ({className, name})), [{className: 'com.atf.One', name: 'smoke'}]);
  assert.equal(await readFile(path.join(evidence, 'testng-results.xml'), 'utf8'), raw);
});

test('edition qualification retains TestNG and all Surefire originals when a report is truncated', async t => {
  const root = await mkdtemp(path.join(os.tmpdir(), 'atf-edition-truncated-'));
  t.after(() => rm(root, {recursive: true, force: true}));
  const reports = path.join(root, 'atf-governance', 'target', 'surefire-reports');
  await mkdir(reports, {recursive: true});
  const summary = '<testng-results total="1" passed="1" failed="0" skipped="0"/>\n';
  const truncated = '<testsuite tests="1">\n';
  const complete = '<testsuite tests="1" failures="0" errors="0" skipped="0"><testcase classname="com.atf.One" name="smoke"/></testsuite>';
  await writeFile(path.join(reports, 'testng-results.xml'), summary);
  await writeFile(path.join(reports, 'TEST-A.xml'), truncated);
  await writeFile(path.join(reports, 'TEST-B.xml'), complete);

  const evidence = path.join(root, 'retained');
  await assert.rejects(collectEditionResult(root, evidence, ['com.atf.One']), /TEST-A\.xml · NATIVE-SUREFIRE/);
  const retained = path.join(evidence, 'native', 'atf-governance');
  assert.equal(await readFile(path.join(evidence, 'testng-results.xml'), 'utf8'), summary);
  assert.equal(await readFile(path.join(retained, 'TEST-A.xml'), 'utf8'), truncated);
  assert.equal(await readFile(path.join(retained, 'TEST-B.xml'), 'utf8'), complete);
});
