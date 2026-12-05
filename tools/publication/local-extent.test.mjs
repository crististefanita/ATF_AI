import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {execFileSync} from 'node:child_process';
import test from 'node:test';
import {publishLocalExtent, validateExtentLayout, validateLocalExtent} from './local-extent.mjs';
import {validateExtentPublication} from './extent-publication.mjs';

const id = '20261203T010203456Z-all-abcdef';
const reader = 'report/ATFCoreAggregateExtentReport.html';
const sha = bytes => crypto.createHash('sha256').update(bytes).digest('hex');
const html = Buffer.from('<!doctype html>\r\n<div class="test-view"><ul class="test-list"><li class="test-item">Original PASS</li></ul></div>\n');

function fixture(t) {
  const temporary = fs.realpathSync(os.tmpdir());
  const root = fs.mkdtempSync(path.join(temporary, 'atf-local-extent-'));
  t.after(() => {assert.equal(path.dirname(root), temporary);fs.rmSync(root, {recursive:true, force:true});});
  const write = (relative, bytes) => {const target = path.join(root, relative);fs.mkdirSync(path.dirname(target), {recursive:true});fs.writeFileSync(target, bytes);};
  write('.gitignore', '/artifacts/runs/\n');
  write('artifacts/README.md', '# Artifacts\n');write('artifacts/reports/README.md', '# Readers\n');
  const git = (...args) => execFileSync('git', args, {cwd:root, encoding:'utf8'}).trim();
  git('init', '--quiet');git('add', '.');
  git('-c', 'user.name=Fixture', '-c', 'user.email=fixture@example.invalid', 'commit', '--quiet', '-m', 'Fixture source');
  const run = {schemaVersion:1, id, profile:'all', edition:'en', revision:git('rev-parse', 'HEAD'),
    status:'COMPLETE', ended:'2026-12-03T01:03:00.000Z', steps:[]};
  const index = ['[Manifest](run.json)'];
  for (const stepId of ['coverage', 'node', 'quality-bootstrap', 'quality', 'extent']) {
    const kind = stepId === 'quality-bootstrap' ? 'quality' : stepId === 'node' ? 'governance' : stepId;
    const directory = kind === 'quality' ? kind + '/' + stepId : kind;
    const status = stepId === 'quality-bootstrap' ? 'PREPARED' : stepId === 'quality' ? 'ANALYZED' : 'PASSED';
    const step = {id:stepId, kind, directory, status, files:[], native:{readers:[]}};
    const add = (relative, bytes) => {
      bytes = Buffer.from(bytes);write('artifacts/runs/' + id + '/' + directory + '/' + relative, bytes);
      step.files.push({path:relative, bytes:bytes.length, sha256:sha(bytes)});
    };
    const log = stepId === 'node' ? 'TAP version 13\nok 1 - governance contract\n1..1\n'
      + '# tests 1\n# pass 1\n# fail 0\n# cancelled 0\n# skipped 0\n# todo 0\n' : 'Original log\n';
    if (stepId === 'node') {
      step.result = {exitCode:0};
      step.native.tap = {tests:1, passed:1, failed:0, cancelled:0, skipped:0, todo:0};
    }
    add('tool.log', log);step.log = directory + '/tool.log';index.push('[Log](' + step.log + ')');
    if (stepId === 'coverage') {
      const cohorts = {unit:{classes:1, tests:1}, component:{classes:1, tests:1}, governance:{classes:1, tests:1}};
      add('cohorts.json', JSON.stringify({totals:cohorts}));
      step.native = {readers:[], cohortReceipt:'cohorts.json', cohorts};
      index.push('[Cohorts](coverage/cohorts.json)');
    }
    if (stepId === 'extent') {
      add(reader, html);
      add('native-aggregate/README.md', '# Original aggregate\n');
      step.native = {readers:[reader], extentSummary:{total:1, passed:1, failed:0, skipped:0, manifest:'native-aggregate/README.md'}};
      index.push('[Reader](extent/' + reader + ')', '[Native manifest](extent/native-aggregate/README.md)');
    }
    run.steps.push(step);
  }
  const save = () => {
    write('artifacts/runs/' + id + '/run.json', JSON.stringify(run));
    write('artifacts/runs/' + id + '/README.md', index.join('\n'));
  };
  save();
  return {root, run, write, save, git, publish:()=>publishLocalExtent({root, runId:id}),
    check:()=>validateLocalExtent({publicationRoot:path.join(root, 'artifacts/reports/local')})};
}

test('one verified all run publishes unchanged native bytes and leaves current untouched', async t => {
  const f = fixture(t);
  f.write('artifacts/reports/current/retained.dat', 'Old retained bytes');
  // The retained tree is generated data, as in the actual repository.
  fs.appendFileSync(path.join(f.root, '.gitignore'), '/artifacts/reports/current/\n');
  f.git('add', '.gitignore');f.git('-c','user.name=Fixture','-c','user.email=fixture@example.invalid','commit','--quiet','-m','Ignore retained readers');
  f.run.revision = f.git('rev-parse','HEAD');f.save();
  assert.equal((await f.publish()).status, 'LOCAL_EXTENT');
  assert.deepEqual(fs.readFileSync(path.join(f.root, 'artifacts/reports/local', reader)), html);
  assert.equal(fs.readFileSync(path.join(f.root,'artifacts/reports/current/retained.dat'),'utf8'), 'Old retained bytes');
  assert.equal(f.check().reports,1);
  await f.publish();assert.equal(f.check().reports,1, 'Re-publication replaces only the selected local lane');
});

test('local layout integrates with source-only and legacy reader layouts', async t => {
  const f = fixture(t);
  const artifactRoot = path.join(f.root, 'artifacts');
  const check = () => validateExtentLayout({artifactRoot, validateCurrent:validateExtentPublication});
  assert.deepEqual(check(), {status:'SOURCE_ONLY', reports:0, assets:0});
  await f.publish();
  assert.deepEqual(check(), {status:'LOCAL_EXTENT', reports:1, assets:0});

  f.write('artifacts/reports/current/ui/ExtentReport.html', html);
  f.write('artifacts/reports/current/index.html', '<a href="ui/ExtentReport.html">Retained reader</a>');
  assert.deepEqual(check(), {status:'EXTENT_ONLY', reports:2, assets:0});
  assert.deepEqual(fs.readFileSync(path.join(artifactRoot, 'reports/current/ui/ExtentReport.html')), html);
  f.write('artifacts/reports/current/index.html', '<a href="other.html">Wrong index</a>');
  assert.throws(check, /index must visibly link/);
  f.write('artifacts/reports/misplaced.xml', 'Foreign file');
  assert.throws(check, /Unexpected publication entry reports\/misplaced.xml/);
  fs.unlinkSync(path.join(artifactRoot, 'reports/misplaced.xml'));
  f.write('artifacts/reports/local/stale.xml','native');
  assert.throws(check,/missing, unregistered or stale/);
});

test('publisher rejects stale source, incomplete runs and omitted all axes', async t => {
  const f = fixture(t);
  const original = f.run.revision;
  f.run.revision = '0'.repeat(40);f.save();await assert.rejects(f.publish,/source differs/);
  f.run.revision = original;f.run.status='INCOMPLETE';f.run.steps[0].status='FAILED';f.save();
  await assert.rejects(f.publish,/complete maintained all/);
  f.run.status='COMPLETE';f.run.steps[0].status='PREPARED';f.save();
  await assert.rejects(f.publish,/complete maintained all/);
  f.run.steps[0].status='PASSED';
  const coverage = f.run.steps[0].native;
  f.run.steps[0].native={readers:[]};f.save();await assert.rejects(f.publish,/reconciled native cohort receipt/);
  f.run.steps[0].native=coverage;f.run.steps.shift();
  fs.rmSync(path.join(f.root,'artifacts/runs',id,'coverage'),{recursive:true});
  f.save();await assert.rejects(f.publish);
});

test('changed native bytes and synthetic marker text never publish', async t => {
  const f = fixture(t);
  f.write('artifacts/runs/'+id+'/extent/'+reader,'changed');
  await assert.rejects(f.publish,/changed file/);
  const fake = Buffer.from('<script>'+html.toString()+'</script>');
  f.write('artifacts/runs/'+id+'/extent/'+reader,fake);
  const entry=f.run.steps.at(-1).files.find(file=>file.path===reader);entry.bytes=fake.length;entry.sha256=sha(fake);f.save();
  await assert.rejects(f.publish,/executed Extent/);
});

test('required assets are byte-preserved and changed or linked assets fail offline validation', async t => {
  const f=fixture(t), bytes=Buffer.from(html.toString().replace('</div>','<img src="assets/capture.png"></div>'));
  const step=f.run.steps.at(-1), entry=step.files.find(file=>file.path===reader);
  f.write('artifacts/runs/'+id+'/extent/'+reader,bytes);entry.bytes=bytes.length;entry.sha256=sha(bytes);
  const image=Buffer.from([1,2,3,4]);f.write('artifacts/runs/'+id+'/extent/report/assets/capture.png',image);
  step.files.push({path:'report/assets/capture.png',bytes:image.length,sha256:sha(image)});f.save();
  assert.equal((await f.publish()).assets,1);
  const imagePath=path.join(f.root,'artifacts/reports/local/report/assets/capture.png');
  fs.writeFileSync(imagePath,'changed');assert.throws(f.check,/Changed native file/);
  fs.unlinkSync(imagePath);fs.rmdirSync(path.dirname(imagePath));
  fs.symlinkSync(path.join(f.root,'.git'),path.dirname(imagePath),'junction');assert.throws(f.check,/Symbolic links/);
});

test('foreign assets, duplicate receipt paths and missing index links are rejected', async t => {
  const f=fixture(t);await f.publish();
  const receiptPath=path.join(f.root,'artifacts/reports/local/receipt.json');
  const receipt=JSON.parse(fs.readFileSync(receiptPath,'utf8'));
  receipt.files.push(receipt.files[0]);fs.writeFileSync(receiptPath,JSON.stringify(receipt));
  assert.throws(f.check,/Duplicate/);receipt.files.pop();fs.writeFileSync(receiptPath,JSON.stringify(receipt));
  f.write('artifacts/reports/local/index.html','Missing reader');assert.throws(f.check,/Index differs/);
});
