import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { mkdir, mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { fileURLToPath } from 'node:url';
import { resolvePlan, sourceDigest, testingProfiles } from './catalog.mjs';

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
    'unit', 'component', 'local', 'node', 'coverage', 'quality-bootstrap', 'quality', 'extent',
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
  assert.ok(selected('extent').args.includes('-Paggregate'));
  assert.ok(selected('extent').sources.some(source => source.path.endsWith('/framework-aggregate.xml')));
  assert.ok(steps.every(step => !step.args.includes('-Pbrowser')));
  const { steps: [browser] } = await planAtRoot('browser');
  assert.ok(browser.args.includes('-o') && browser.args.includes('-Pbrowser'));
  assert.equal(browser.requiresPreflight, 'prepared-browsers');
});

test('focused profiles identify the expected classes and Node uses explicit test paths', async () => {
  for (const profile of ['unit', 'component']) {
    const { steps: [step] } = await planAtRoot(profile);
    for (const name of Object.values(step.expectedClasses).flat()) {
      assert.ok(step.args.find(arg => arg.startsWith('-Dtest=')).includes(name.split('.').at(-1)));
      assert.ok(step.sources.some(source => source.path.endsWith(`${name.replaceAll('.', '/')}.java`)));
    }
  }
  const { steps } = await planAtRoot('local');
  const node = steps.find(step => step.id === 'node');
  assert.deepEqual(node.args.slice(0, 2), ['--test', '--test-reporter=tap']);
  assert.ok(node.args.includes('tools/testing/catalog.test.mjs'));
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
