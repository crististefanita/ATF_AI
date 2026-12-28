import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { mkdir, mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { fileURLToPath } from 'node:url';
import { resolvePlan, sourceDigest, testingProfiles } from './catalog.mjs';
import { declaredLocalClasses, validateClassification } from './cohorts.mjs';
import { collectEvidence } from './evidence.mjs';

const root = fileURLToPath(new URL('../..', import.meta.url));
const plans = new Map();
const planAtRoot = profile => {
  if (!plans.has(profile)) plans.set(profile, resolvePlan(root, profile));
  return plans.get(profile);
};

test('named profiles resolve to owned commands and reproducible source hashes', async () => {
  const resolved = await Promise.all(testingProfiles.map(planAtRoot));
  assert.deepEqual(resolved.map(plan => plan.profile), testingProfiles);
  const hashes = new Map();
  for (const plan of resolved) {
    for (const step of plan.steps) {
      assert.ok(['mvn', 'node', 'java'].includes(step.command));
      assert.equal(step.timeoutMinutes, step.id === 'quality' ? 130 : 60, step.id);
      assert.ok(step.sources.length > 0);
      assert.ok(step.sources.some(source => source.path === 'docs/testing/ATF_TestingStrategy.md'));
      assert.ok(step.sources.every(source => source.path !== 'docs/testing/Testing.md'));
      assert.equal(new Set(step.sources.map(source => source.path)).size, step.sources.length);
      for (const source of step.sources) {
        assert.ok(!path.isAbsolute(source.path) && !source.path.includes('\\'));
        assert.equal(hashes.get(source.path) ?? source.sha256, source.sha256);
        hashes.set(source.path, source.sha256);
      }
    }
  }
  await Promise.all([...hashes].map(async ([relative, hash]) => {
    const contents = await readFile(path.join(root, relative), 'utf8');
    assert.equal(hash, createHash('sha256').update(contents.replace(/\r\n/g, '\n')).digest('hex'));
  }));
});

test('checkout line endings do not change citation identities', () => {
  assert.equal(sourceDigest(Buffer.from('evidence\r\n')), sourceDigest(Buffer.from('evidence\n')));
  assert.notEqual(sourceDigest(Buffer.from('evidence\n')), sourceDigest(Buffer.from('changed evidence\n')));
});

test('all runs the existing safe checks and isolates the advisory tools and Extent', async () => {
  const { steps } = await planAtRoot('all');
  assert.deepEqual(steps.map(step => step.id), [
    'coverage', 'node', 'quality-bootstrap', 'quality', 'extent',
  ]);
  const selected = id => steps.find(step => step.id === id);
  assert.equal(selected('quality').requiresStep, 'quality-bootstrap');
  assert.equal(selected('quality').outputArgument, '--output');
  const descriptor=JSON.parse(await readFile(path.join(root,'lib/library-provenance.json'),'utf8')).governanceLibrary;
  assert.deepEqual(selected('quality').args,['-cp',[
    'atf-governance/target/classes',descriptor.jar,...descriptor.dependencies.map(dependency=>dependency.jar),
  ].join(path.delimiter),'com.atf.governance.QualityAudit']);
  assert.ok(selected('quality').sources.some(source=>source.path==='lib/library-provenance.json'));
  assert.ok(selected('coverage').args.includes('-Pcoverage-audit'));
  assert.equal(Object.values(selected('coverage').expectedClasses).flat().length, 71);
  assert.ok(selected('coverage').sources.some(source => source.path.endsWith('/local-test-classification.json')));
  assert.ok(selected('extent').args.includes('-Paggregate'));
  assert.ok(selected('extent').sources.some(source => source.path.endsWith('/framework-aggregate.xml')));
  assert.ok(steps.every(step => !step.args.includes('-Pbrowser')));
  const { steps: [browser] } = await planAtRoot('browser');
  assert.ok(browser.args.includes('-o') && browser.args.includes('-Pbrowser'));
  assert.equal(browser.requiresPreflight, 'prepared-browsers');
});

test('focused profiles identify the expected classes and Node uses explicit test paths', async () => {
  for (const [profile, count] of [['unit', 13], ['component', 58]]) {
    const { steps: [step] } = await planAtRoot(profile);
    const names = Object.values(step.expectedClasses).flat();
    assert.equal(names.length, count);
    assert.deepEqual(step.args.find(arg => arg.startsWith('-Dtest=')).slice(7).split(','), names);
    for (const name of names) {
      assert.ok(step.sources.some(source => source.path.endsWith(`${name.replaceAll('.', '/')}.java`)));
    }
  }
  const { steps } = await planAtRoot('local');
  const node = steps.find(step => step.id === 'node');
  assert.deepEqual(node.args.slice(0, 2), ['--test', '--test-reporter=tap']);
  assert.ok(node.args.includes('tools/testing/catalog.test.mjs'));
  for (const native of [node, steps.find(step => step.id === 'local')]) {
    assert.ok(native.sources.some(source => source.path === 'tools/evidence/native-test-reports.mjs'));
    assert.ok(native.sources.some(source => source.path === 'lib/library-provenance.json'));
  }
  assert.ok(node.args.slice(2).every(argument => argument.endsWith('.test.mjs') && !argument.includes('*')));
});

test('invalid selectors and unresolved or live suite sources stop planning', async t => {
  await assert.rejects(resolvePlan(root, 'local -Dtest=RegistrationTests'), /Unknown testing profile/);
  const copy = await mkdtemp(path.join(os.tmpdir(), 'atf-testing-catalog-'));
  t.after(() => rm(copy, { recursive: true, force: true }));
  await assert.rejects(resolvePlan(copy, 'extent'), /Cannot retrieve testing source/);

  const { steps: [extent] } = await planAtRoot('extent');
  await Promise.all(extent.sources.map(async source => {
    const target = path.join(copy, source.path);
    await mkdir(path.dirname(target), { recursive: true });
    const original = await readFile(path.join(root, source.path), 'utf8');
    const contents = source.path.endsWith('/framework-aggregate.xml')
      ? original.replace('<classes>', '<classes><class name="com.ui.tests.RegistrationTests"/>')
      : original;
    await writeFile(target, contents);
  }));
  await assert.rejects(resolvePlan(copy, 'extent'), /Unreviewed selection in .*framework-aggregate\.xml/);
});

test('quality planning refuses altered shared dependencies and restores its portable pinned classpath after repair',async t=>{
  const plan=await planAtRoot('quality'),copy=await mkdtemp(path.join(os.tmpdir(),'atf-quality-plan-'));
  t.after(()=>rm(copy,{recursive:true,force:true}));
  const descriptor=JSON.parse(await readFile(path.join(root,'lib/library-provenance.json'),'utf8')).governanceLibrary;
  const dependencies=[descriptor,...descriptor.dependencies];
  const paths=new Set([...plan.steps.flatMap(step=>step.sources.map(source=>source.path)),...dependencies.map(dependency=>dependency.jar)]);
  await Promise.all([...paths].map(async relative=>{
    const target=path.join(copy,relative);await mkdir(path.dirname(target),{recursive:true});
    await writeFile(target,await readFile(path.join(root,relative)));
  }));
  const jar=path.join(copy,descriptor.dependencies[0].jar),original=await readFile(jar);
  await writeFile(jar,Buffer.concat([original,Buffer.from('changed')]));
  await assert.rejects(resolvePlan(copy,'quality'),/QUALITY-CLASSPATH: restore the published dependency bytes/);
  await writeFile(jar,original);
  const repaired=(await resolvePlan(copy,'quality')).steps.find(step=>step.id==='quality');
  assert.deepEqual(repaired.args,plan.steps.find(step=>step.id==='quality').args);
});

test('local classification rejects selection drift, duplicate owners and missing rationale', () => {
  const name = 'com.example.ValueContractTest';
  const module = 'atf-core';
  const row = {className: name, level: 'unit', rationale: 'Observes the returned value of a pure operation.'};
  const declared = declaredLocalClasses('<suite><test><classes><class name="' + name + '"/></classes></test></suite>', 'local.xml');
  assert.deepEqual(validateClassification({[module]: [row]}, {[module]: declared}), {
    levelsByModule: {[module]: {[name]: 'unit'}}, fixtureOwners: {[module]: {}},
  });
  assert.throws(() => validateClassification({[module]: [{...row, nativeFixtures: ['Nested', 'Nested']}]},
    {[module]: declared}), /Invalid nested fixtures/);
  assert.throws(() => validateClassification({[module]: []}, {[module]: declared}), /missing .*ValueContractTest.*Owner/);
  assert.throws(() => validateClassification({[module]: [row, row]}, {[module]: declared}), /Duplicate class ownership/);
  assert.throws(() => validateClassification({[module]: [{...row, rationale: ''}]}, {[module]: declared}), /missing rationale/);
  assert.throws(() => validateClassification({[module]: [{...row, level: 'browser'}]}, {[module]: declared}), /Invalid proof level/);
  assert.throws(() => validateClassification({[module]: [{...row, className: 'com.example.RemovedContractTest'}]}, {[module]: declared}), /extra .*RemovedContractTest/);
  assert.throws(() => declaredLocalClasses('<suite><classes><class name="' + name + '"><methods/></class></classes></suite>', 'local.xml'), /direct class selection changed/);
});

test('native case reconciliation partitions invocations without counting logged testcase markup', async t => {
  const temporary = await mkdtemp(path.join(os.tmpdir(), 'atf-cohorts-proof-'));
  t.after(() => rm(temporary, {recursive: true, force: true}));
  const workspace = path.join(temporary, 'workspace');
  const target = path.join(temporary, 'evidence');
  const module = 'atf-core';
  const native = path.join(workspace, module, 'target/surefire-reports');
  await mkdir(native, {recursive: true});
  const first = 'com.example.ValueContractTest', second = 'com.example.ModuleContractTest';
  const nested = second + '$ExpectedFailure';
  const writeOriginal = extra => writeFile(path.join(native, 'TEST-TestSuite.xml'),
    '<testsuite tests="' + (extra ? 5 : 4) + '" failures="0" errors="0" skipped="0">'
    + '<testcase name="first" classname="' + first + '"/>'
    + '<testcase name="first" classname="' + first + '"/>'
    + '<testcase name="expected fixture" classname="' + nested + '"/>'
    + '<testcase name="second" classname="' + second + '"><system-out><![CDATA['
    + '<testcase classname="com.example.LoggedOnly"/>]]></system-out></testcase>'
    + extra + '</testsuite>');
  await writeOriginal('');
  const step = {kind: 'local', command: 'mvn', modules: [module], expectedClasses: {[module]: [first, second]},
    classification: {[module]: {[first]: 'unit', [second]: 'component'}}, fixtureOwners: {[module]: {[nested]: second}}};
  const report = await collectEvidence({step, workspace, target, moduleNames: []});
  assert.deepEqual(report.cohorts, {unit: {classes: 1, tests: 2}, component: {classes: 1, tests: 2}, governance: {classes: 0, tests: 0}});
  assert.deepEqual(report.cohortMismatches, []);
  assert.equal(report.results[0].invocationsByClass[first], 2);
  const receipt = JSON.parse(await readFile(path.join(target, 'cohorts.json'), 'utf8'));
  assert.deepEqual(receipt.totals, report.cohorts);
  assert.deepEqual(receipt.classes.find(row => row.className === nested),
    {module, className: nested, ownerClass: second, level: 'component', tests: 1});
  await writeOriginal('<testcase name="unexpected" classname="com.example.UnregisteredContractTest"/>');
  const changed = await collectEvidence({step, workspace, target, moduleNames: []});
  assert.ok(changed.cohortMismatches.includes('atf-core/com.example.UnregisteredContractTest'));
  assert.deepEqual(changed.classMismatches, [module]);
});
