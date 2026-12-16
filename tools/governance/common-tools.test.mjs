import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import os from 'node:os';
import {createHash} from 'node:crypto';
import {spawnSync} from 'node:child_process';
import {fileURLToPath,pathToFileURL} from 'node:url';
import {loadCommonTools,verifyCommonFacade,projectToolProfile} from './common-tools.mjs';

const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'../..');
const sha=bytes=>createHash('sha256').update(bytes).digest('hex');
const git=(cwd,...args)=>{
  const result=spawnSync('git',args,{cwd,encoding:'utf8',windowsHide:true});
  assert.equal(result.status,0,result.stderr);return result.stdout.trim();
};

test('the pinned standalone loader survives a real autocrlf checkout with the maintained consumer attributes',t=>{
  const descriptor=JSON.parse(fs.readFileSync(path.join(root,'config/atf-documentation-tools.json'),'utf8'));
  assert.match(descriptor.loader,/^lib\/[^/]+-tools-loader\.mjs$/);
  const original=fs.readFileSync(path.join(root,descriptor.loader));
  assert.equal(sha(original),descriptor.loaderSha256);
  assert.ok(git(root,'check-attr','text','--',descriptor.loader).endsWith(': text: unset'),
    'GOV-TOOLS-BYTES: mark the actual published loader -text; a platform checkout must preserve its pinned SHA-256.');
  const temporary=fs.realpathSync(os.tmpdir()),directory=fs.mkdtempSync(path.join(temporary,'atf-loader-checkout-'));
  t.after(()=>{
    assert.equal(path.dirname(path.resolve(directory)),temporary);
    assert.ok(path.basename(directory).startsWith('atf-loader-checkout-'));
    fs.rmSync(directory,{recursive:true,force:true});
  });
  fs.writeFileSync(path.join(directory,'.gitattributes'),fs.readFileSync(path.join(root,'.gitattributes')));
  const file=path.join(directory,descriptor.loader);fs.mkdirSync(path.dirname(file),{recursive:true});fs.writeFileSync(file,original);
  git(directory,'init','-q');
  git(directory,'-c','core.autocrlf=true','add','.');
  git(directory,'-c','core.autocrlf=true','-c','user.name=Loader Fixture','-c','user.email=loader@example.invalid',
    '-c','commit.gpgsign=false','commit','-qm','Pin exact consumer loader');
  fs.unlinkSync(file);
  git(directory,'-c','core.autocrlf=true','checkout','--',descriptor.loader);
  assert.deepEqual(fs.readFileSync(file),original);
  assert.equal(sha(fs.readFileSync(file)),descriptor.loaderSha256);
});

test('all maintained tool facades export actual shared bindings and reject a copied local engine through repair',async()=>{
  const descriptor=JSON.parse(fs.readFileSync(path.join(root,'config/atf-documentation-tools.json'),'utf8'));
  const archiveModule=await import(pathToFileURL(path.join(root,descriptor.loader)).href);
  const members=archiveModule.readToolkitArchive(fs.readFileSync(path.join(root,descriptor.archive)));
  const manifest=JSON.parse(members.get('manifest.json').toString('utf8'));
  assert.ok(manifest.entrypoints.includes('tools/evidence/evidence-inventory.mjs'),
    'Select the complete producer toolkit with the evidence inventory entrypoint.');
  let admitted=0;
  for(const entry of manifest.entrypoints){
    const file=path.join(root,...entry.split('/'));
    if(!fs.existsSync(file))continue;
    const facade=await import(pathToFileURL(file).href);
    const local=entry==='tools/verify-ui-e2e-audit.mjs'
      ? {retainedUiE2eInventory:projectToolProfile.ui.inventory}:{};
    for(const [name,value]of Object.entries(local))assert.strictEqual(facade[name],value,'Keep subject inventories in the explicit local profile.');
    const executable=Object.fromEntries(Object.entries(facade).filter(([name])=>!Object.hasOwn(local,name)));
    assert.equal((await verifyCommonFacade(entry,executable)).status,'ADMITTED',entry);admitted++;
  }
  assert.equal(admitted,manifest.entrypoints.length,'Maintain every published entry-point facade, rather than silently shrinking adoption.');
  const entry='tools/publication/extent-publication.mjs',engine=await loadCommonTools(entry);
  assert.strictEqual(await loadCommonTools(entry),engine);
  const copied={validateExtentPublication:()=>({status:'SOURCE_ONLY',reports:0,assets:0})};
  await assert.rejects(()=>verifyCommonFacade(entry,copied),/GOV-TOOLS-DELEGATION/);
  assert.equal((await verifyCommonFacade(entry,engine)).status,'ADMITTED');
});

test('the released quality profile reproduces the project rules and detects a different PMD package', async () => {
  const {checkQualityProfile} = await import('../quality/rulesets.mjs');
  const directory = path.join(root, 'config', 'quality');
  const expectedPackage = 'com.atf.governance';
  assert.deepEqual(checkQualityProfile(directory, expectedPackage), []);
  assert.deepEqual(checkQualityProfile(directory, 'example.quality').map(item => item.file), ['pmd.xml']);
  assert.deepEqual(checkQualityProfile(directory, expectedPackage), []);
});
