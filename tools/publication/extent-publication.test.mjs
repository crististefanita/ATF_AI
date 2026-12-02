import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {validateExtentPublication} from './extent-publication.mjs';

const reader = '<html><body><div class="test-wrapper test-view"><div class="test-list">Executed subjects</div></div></body></html>';
function fixture(t) {
  const temporary = fs.realpathSync(os.tmpdir()), root = fs.mkdtempSync(path.join(temporary, 'atf-extent-publication-'));
  t.after(() => {assert.equal(path.dirname(root), temporary);fs.rmSync(root, {recursive:true,force:true});});
  const write = (relative, text = '') => {const file=path.join(root,relative);fs.mkdirSync(path.dirname(file),{recursive:true});fs.writeFileSync(file,text);return file;};
  write('README.md');write('reports/README.md');
  const publish = () => {write('reports/current/index.html','<a href="e2e/playwright/ExtentReport.html">Playwright</a>');write('reports/current/e2e/playwright/ExtentReport.html', reader);};
  return {root,write,publish,check:()=>validateExtentPublication({artifactRoot:root})};
}
const rejected = f => assert.throws(f, error => error.message.startsWith('ARTIFACT-PUBLICATION\nObserved:')
  && error.message.includes('Repair hint:') && error.message.includes('Owner: artifacts/README.md#ownership') && error.message.includes('Recheck:'));

test('clean checkout and selected Extent readers have distinct states',t=>{
  const f=fixture(t);assert.equal(f.check().status,'SOURCE_ONLY');f.publish();assert.deepEqual(f.check(),{status:'EXTENT_ONLY',reports:1,assets:0});
});
test('run evidence stays separate and does not change the Extent publication state', t => {
  const f = fixture(t);
  f.write('runs/qa-pass/component/results.tap', 'TAP version 13');
  f.write('runs/qa-pass/coverage/jacoco.xml', '<report/>');
  f.write('runs/qa-pass/extent/ExtentReport.html', reader);
  assert.deepEqual(f.check(), {status:'SOURCE_ONLY', reports:0, assets:0});
  f.publish();
  assert.deepEqual(f.check(), {status:'EXTENT_ONLY', reports:1, assets:0});
  f.write('reports/current/e2e/playwright/ExtentReport.html', reader.replace('</body>',
    '<a href="../../../../runs/qa-pass/component/results.tap">Run data</a></body>'));
  assert.throws(f.check, /Selected readers must be independent of generated run files/);
});
test('a run lane cannot be a file or linked directory', t => {
  const f = fixture(t);
  const runs = f.write('runs');
  rejected(f.check);
  fs.unlinkSync(runs);
  fs.symlinkSync(path.join(f.root, 'reports'), runs, 'junction');
  rejected(f.check);
});
test('native proof, translation, Atlas and review payloads cannot enter the Extent publication',t=>{
  const f=fixture(t);f.publish();
  for(const name of['native.xml','source.json','audit.json','results.tap','README.md','atlas.html','ExtentReport.html.json']){
    const file=f.write('reports/current/e2e/playwright/'+name,'Retained externally');rejected(f.check);fs.unlinkSync(file);assert.equal(f.check().reports,1);
  }
  for(const name of['publication.json','atlas/current/index.html','reviews/history.zip']){const file=f.write(name,'external');rejected(f.check);fs.unlinkSync(file);}
});
test('scripts and comments cannot counterfeit a reader; an actual source repair clears refusal',t=>{
  const f=fixture(t);f.publish();
  for(const html of['<!--'+reader+'-->','<script>'+reader+'</script>','<html>Extent</html>']){f.write('reports/current/e2e/playwright/ExtentReport.html',html);rejected(f.check);}
  f.write('reports/current/e2e/playwright/ExtentReport.html',reader);assert.equal(f.check().reports,1);
});
test('local report assets must exist inside the selected reader and the index must expose it',t=>{
  const f=fixture(t);f.publish();f.write('reports/current/e2e/playwright/ExtentReport.html',reader.replace('</body>','<img src="assets/capture.png"></body>'));rejected(f.check);
  f.write('reports/current/e2e/playwright/assets/capture.png','image');assert.equal(f.check().assets,1);
  f.write('reports/current/index.html','No selected reader');rejected(f.check);
  for(const decoy of['<!--<a href="e2e/playwright/ExtentReport.html">Hidden</a>-->','<script>const link=\'<a href="e2e/playwright/ExtentReport.html">Hidden</a>\'</script>']){
    f.write('reports/current/index.html',decoy);rejected(f.check);
  }
  f.write('reports/current/index.html',"<a href='e2e/playwright/ExtentReport.html'>Playwright</a>");assert.equal(f.check().reports,1);
  f.write('reports/current/index.html','<a href="e2e/playwright/ExtentReport.html">Playwright</a>');assert.equal(f.check().reports,1);
  f.write('reports/current/e2e/playwright/ExtentReport.html',reader.replace('</body>','<img src="../../../../../outside.png"></body>'));rejected(f.check);
  assertReaderAssetOwnership(f);
});

function assertReaderAssetOwnership(f) {
  fs.unlinkSync(path.join(f.root,'reports/current/e2e/playwright/assets/capture.png'));
  f.write('reports/current/index.html','<a href="e2e/playwright/ExtentReport.html">PW</a><a href="e2e/selenium/ExtentReport.html">SE</a>');
  f.write('reports/current/e2e/selenium/ExtentReport.html',reader.replace('</body>','<img src="assets/capture.png"></body>'));
  f.write('reports/current/e2e/selenium/assets/capture.png','image');
  f.write('reports/current/e2e/playwright/ExtentReport.html',reader.replace('</body>','<img src="../selenium/assets/capture.png"></body>'));rejected(f.check);
  f.write('reports/current/e2e/playwright/ExtentReport.html',reader.replace('</body>','<script src="assets/runtime.js"></script>'));rejected(f.check);
  f.write('reports/current/e2e/playwright/assets/runtime.js','const note = \'<img src="missing.png">\';');
  assert.equal(f.check().reports,2);
  f.write('reports/current/e2e/playwright/ExtentReport.html',reader.replace('</body>','<script src="assets/runtime.js">const note = \'<img src="missing.png">\';</script></body>'));
  assert.equal(f.check().reports,2,'Script payload is literal; its actual dependency is still required.');
}
test('empty current output, temporary folders and symbolic links are rejected',t=>{
  const f=fixture(t);f.write('reports/current/index.html','Empty');rejected(f.check);f.publish();
  f.write('reports/current/tmp/data.json','data');rejected(f.check);fs.rmSync(path.join(f.root,'reports/current/tmp'),{recursive:true});
  const linked=path.join(f.root,'reports/current/linked');fs.symlinkSync(path.join(f.root,'reports'),linked,'junction');rejected(f.check);
});
