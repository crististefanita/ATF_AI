import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import crypto from 'node:crypto';
import {execFileSync} from 'node:child_process';
import {fileURLToPath} from 'node:url';
import {hasExtentView, verifyRunBundle} from '../testing/evidence.mjs';

const reader = 'report/ATFCoreAggregateExtentReport.html';
const manifest = 'extent/native-aggregate/README.md';
const expectedSteps = [
  ['coverage', 'PASSED'], ['node', 'PASSED'], ['quality-bootstrap', 'PREPARED'],
  ['quality', 'ANALYZED'], ['extent', 'PASSED'],
];
const runIdPattern = /^\d{8}T\d{9}Z-all-[a-z0-9]{6}$/i;
const digest = bytes => crypto.createHash('sha256').update(bytes).digest('hex');
const slash = value => value.split(path.sep).join('/');
const fail = message => { throw new Error('LOCAL-EXTENT · ' + message); };

function safePath(value) {
  return typeof value === 'string' && value.length > 0 && !/[\\:]/.test(value)
    && value.split('/').every(part => part && part !== '.' && part !== '..');
}

function ordinary(root, relative, directory = false) {
  if (!safePath(relative)) fail('Unsafe publication path ' + relative);
  let current = root;
  for (const part of relative.split('/')) {
    current = path.join(current, part);
    const info = fs.lstatSync(current);
    if (info.isSymbolicLink()) fail('Symbolic links are not publication inputs');
  }
  const info = fs.lstatSync(current);
  if (directory ? !info.isDirectory() : !info.isFile()) fail('Expected ordinary ' + relative);
  return current;
}

function files(root, directory = '') {
  const result = [];
  const entries = fs.readdirSync(path.join(root, directory), {withFileTypes: true});
  if (entries.length > 8) fail('Publication directories admit at most eight immediate entries');
  for (const entry of entries) {
    const relative = directory ? directory + '/' + entry.name : entry.name;
    if (entry.isSymbolicLink()) fail('Publication contains a symbolic link');
    if (entry.isDirectory()) result.push(...files(root, relative));
    else if (entry.isFile()) result.push(relative);
    else fail('Publication contains a non-file entry');
  }
  return result.sort();
}

function dependencies(root) {
  const required = new Set([reader]);
  const visit = relative => {
    const filename = ordinary(root, relative);
    const bytes = fs.readFileSync(filename);
    if (!/\.(?:html|css)$/i.test(relative)) return;
    const source = bytes.toString('utf8');
    const markup = relative.endsWith('.html')
      ? source.replace(/<!--[\s\S]*?(?:-->|$)|(<(script|style)\b[^>]*>)[\s\S]*?<\/\2\s*>/gi,
        (_, opening, tag) => opening ? opening + '</' + tag + '>' : '') : source;
    const refs = relative.endsWith('.html')
      ? [...markup.matchAll(/\b(?:src|href)=["']([^"']+)["']/gi)].map(match => match[1])
      : [...markup.matchAll(/url\(\s*["']?([^\s"')]+)["']?\s*\)|@import\s+["']([^"']+)["']/gi)].map(match => match[1] ?? match[2]);
    for (const ref of refs) {
      if (ref.toLowerCase().startsWith('file:')) fail('Report references the originating filesystem');
      if (/^(?:[a-z][a-z0-9+.-]*:|\/\/|#)/i.test(ref)) continue;
      let decoded;
      try { decoded = decodeURIComponent(ref.split(/[?#]/, 1)[0]); } catch { fail('Invalid report URL encoding'); }
      if (!decoded) continue;
      if (!safePath(decoded) || decoded.startsWith('/')) fail('Report asset escapes its owned reader');
      const target = slash(path.posix.join(path.posix.dirname(relative), decoded));
      if (!target.startsWith('report/') || !/\.(?:png|jpe?g|gif|webp|svg|ico|css|js|woff2?|ttf)$/i.test(target)) {
        fail('Report links an unsupported or foreign asset: ' + target);
      }
      if (!required.has(target)) { required.add(target); visit(target); }
    }
  };
  visit(reader);
  return [...required].sort();
}

function indexHtml(receipt) {
  return '<!doctype html>\n<html lang="en"><meta charset="utf-8"><title>Local Extent reporting evidence</title>'
    + '<h1>Local Extent reporting evidence</h1><p>Run ' + receipt.source.runId + ' · source '
    + receipt.source.revision + ' · extent ' + receipt.step.status + '</p>'
    + '<p>The reader covers the reporting-owned selection in this all run.</p>'
    + '<ul><li><a href="' + reader + '">Original native Extent report</a></li>'
    + '<li><a href="receipt.json">Source, scope and file hashes</a></li></ul></html>\n';
}

/** Offline validation keeps tracked reports usable without the ignored source bundle. */
export function validateLocalExtent({publicationRoot}) {
  const root = path.resolve(publicationRoot);
  if (!fs.lstatSync(root).isDirectory()) fail('Local publication must be an ordinary directory');
  const receipt = JSON.parse(fs.readFileSync(ordinary(root, 'receipt.json'), 'utf8'));
  if (receipt.schemaVersion !== 1 || receipt.kind !== 'ATF_LOCAL_EXTENT'
      || receipt.source?.profile !== 'all' || receipt.source.status !== 'COMPLETE'
      || !runIdPattern.test(receipt.source.runId) || !/^[a-f0-9]{40}$/.test(receipt.source.revision)
      || !/^[a-f0-9]{64}$/.test(receipt.source.manifestSha256)
      || !['en', 'ro'].includes(receipt.source.edition) || !Number.isFinite(Date.parse(receipt.source.ended))
      || receipt.step?.id !== 'extent' || receipt.step.kind !== 'extent' || receipt.step.status !== 'PASSED'
      || receipt.step.nativeManifest?.path !== manifest
      || !/^[a-f0-9]{64}$/.test(receipt.step.nativeManifest.sha256)
      || !Number.isSafeInteger(receipt.step.nativeManifest.bytes) || receipt.step.nativeManifest.bytes <= 0
      || !Array.isArray(receipt.files)) fail('Invalid source, run or native step receipt');
  const counts = receipt.step.counts;
  if (!counts || !['total', 'passed', 'failed', 'skipped'].every(key => Number.isSafeInteger(counts[key]) && counts[key] >= 0)
      || !counts.total || counts.passed + counts.failed + counts.skipped !== counts.total) fail('Invalid native report counts');
  const expected = dependencies(root), observed = files(root);
  const identities = new Set();
  for (const file of receipt.files) {
    if (!safePath(file.path) || !expected.includes(file.path) || file.source !== 'extent/' + file.path
        || identities.has(file.path.toLowerCase())) fail('Duplicate or foreign publication identity');
    identities.add(file.path.toLowerCase());
    const bytes = fs.readFileSync(ordinary(root, file.path));
    if (file.bytes !== bytes.length || file.sha256 !== digest(bytes)) fail('Changed native file ' + file.path);
  }
  if (receipt.files.length !== expected.length || observed.join('\n') !== ['index.html', 'receipt.json', ...expected].sort().join('\n')) {
    fail('Publication contains missing, unregistered or stale files');
  }
  if (!hasExtentView(fs.readFileSync(path.join(root, reader), 'utf8'))) fail('Native reader has no executed Extent test view');
  if (fs.readFileSync(ordinary(root, 'index.html'), 'utf8') !== indexHtml(receipt)) fail('Index differs from its single-run receipt');
  return {status: 'LOCAL_EXTENT', reports: 1, assets: expected.length - 1, runId: receipt.source.runId};
}

/** Compose the project receipt with the admitted shared checker for the retained lane. */
export function validateExtentLayout({artifactRoot, validateCurrent}) {
  const root = path.resolve(artifactRoot);
  const reports = path.join(root, 'reports');
  if (!fs.lstatSync(reports, {throwIfNoEntry:false})?.isDirectory()
      || !fs.readdirSync(reports).includes('local')) return validateCurrent({artifactRoot});

  const admitEntries = (directory, allowed) => {
    for (const entry of fs.readdirSync(directory, {withFileTypes:true})) {
      if (!allowed.includes(entry.name) || entry.isSymbolicLink()) {
        fail('Unexpected publication entry ' + slash(path.relative(root, path.join(directory, entry.name))));
      }
    }
  };
  if (!fs.lstatSync(root).isDirectory()) fail('Artifacts must be an ordinary directory');
  admitEntries(root, ['README.md', 'reports', 'runs']);
  admitEntries(reports, ['README.md', 'current', 'local']);
  const local = validateLocalExtent({publicationRoot:ordinary(root, 'reports/local', true)});
  const readme = ordinary(root, 'README.md');
  const reportGuide = ordinary(root, 'reports/README.md');
  if (fs.existsSync(path.join(root, 'runs'))) ordinary(root, 'runs', true);
  if (!fs.existsSync(path.join(reports, 'current'))) return {status:local.status, reports:local.reports, assets:local.assets};

  // The pinned shared checker accepts only its own reports/current lane. Check a temporary,
  // link-free view of that lane without editing or hiding entries in the actual artifact root.
  const current = ordinary(root, 'reports/current', true);
  const temporary = fs.realpathSync(os.tmpdir());
  const view = fs.mkdtempSync(path.join(temporary, 'atf-extent-layout-'));
  try {
    fs.mkdirSync(path.join(view, 'reports'));
    fs.copyFileSync(readme, path.join(view, 'README.md'));
    fs.copyFileSync(reportGuide, path.join(view, 'reports/README.md'));
    fs.cpSync(current, path.join(view, 'reports/current'), {recursive:true, filter:source => {
      const entry = fs.lstatSync(source);
      if (!entry.isDirectory() && !entry.isFile()) fail('Retained publication must contain ordinary entries');
      return true;
    }});
    const retained = validateCurrent({artifactRoot:view});
    return {...retained, reports:retained.reports + local.reports, assets:retained.assets + local.assets};
  } finally {
    if (path.dirname(view) === temporary) fs.rmSync(view, {recursive:true, force:true});
  }
}

export async function publishLocalExtent({root, runId}) {
  root = path.resolve(root);
  if (!runIdPattern.test(runId)) fail('Supply one generated all run ID');
  ordinary(root, 'artifacts/runs', true);
  ordinary(root, 'artifacts/reports', true);
  const bundle = ordinary(root, 'artifacts/runs/' + runId, true);
  await verifyRunBundle(bundle);
  const runBytes = fs.readFileSync(path.join(bundle, 'run.json'));
  const run = JSON.parse(runBytes);
  if (run.profile !== 'all' || run.status !== 'COMPLETE' || run.id !== runId || run.steps.length !== expectedSteps.length
      || expectedSteps.some(([id, status], index) => run.steps[index].id !== id || run.steps[index].status !== status)) {
    fail('Publication requires the complete maintained all selection');
  }
  if (run.steps[0].native?.cohortReceipt !== 'cohorts.json' || !run.steps[0].native.cohorts) {
    fail('The all run lacks its reconciled native cohort receipt');
  }
  const head = execFileSync('git', ['rev-parse', 'HEAD'], {cwd: root, encoding: 'utf8'}).trim();
  if (head !== run.revision) fail('Run source differs from the current committed checkout');
  const dirty = execFileSync('git', ['status', '--porcelain', '--untracked-files=all'], {cwd: root, encoding: 'utf8'});
  if (dirty.split(/\r?\n/).some(line => line && !line.slice(3).replaceAll('\\', '/').startsWith('artifacts/reports/local/'))) {
    fail('Commit intended source changes before publishing its run');
  }
  const step = run.steps.find(item => item.id === 'extent');
  if (step.kind !== 'extent' || step.status !== 'PASSED' || step.directory !== 'extent'
      || step.native?.readers?.join(',') !== reader || step.native?.extentSummary?.manifest !== 'native-aggregate/README.md') {
    fail('Run does not own one passing native Extent publication');
  }
  const summary = step.native.extentSummary;
  const required = dependencies(path.join(bundle, 'extent'));
  const inventory = new Map(step.files.map(file => [file.path, file]));
  const nativeManifest = inventory.get('native-aggregate/README.md');
  if (!nativeManifest) fail('Run omits its native aggregate manifest');
  const receipt = {schemaVersion: 1, kind: 'ATF_LOCAL_EXTENT', source: {
    runId, profile: run.profile, status: run.status, revision: run.revision, edition: run.edition,
    ended: run.ended, manifestSha256: digest(runBytes)}, step: {id: 'extent', kind: 'extent', status: step.status,
    counts: Object.fromEntries(['total', 'passed', 'failed', 'skipped'].map(key => [key, summary[key]])),
    nativeManifest: {path: manifest, bytes: nativeManifest.bytes, sha256: nativeManifest.sha256}},
    files: required.map(relative => {
      const registered = inventory.get(relative);
      if (!registered) fail('Run omits required native asset ' + relative);
      return {path: relative, source: 'extent/' + relative, bytes: registered.bytes, sha256: registered.sha256};
    })};
  const reports = path.join(root, 'artifacts/reports'), target = path.join(reports, 'local');
  const stage = fs.mkdtempSync(path.join(reports, '.local-stage-'));
  const backup = stage + '-previous';
  let previous = false;
  try {
    for (const file of receipt.files) {
      const destination = path.join(stage, file.path);
      fs.mkdirSync(path.dirname(destination), {recursive: true});
      fs.copyFileSync(ordinary(bundle, file.source), destination);
    }
    fs.writeFileSync(path.join(stage, 'receipt.json'), JSON.stringify(receipt, null, 2) + '\n');
    fs.writeFileSync(path.join(stage, 'index.html'), indexHtml(receipt));
    validateLocalExtent({publicationRoot: stage});
    if (fs.existsSync(target)) {
      validateLocalExtent({publicationRoot: target});
      fs.renameSync(target, backup); previous = true;
    }
    fs.renameSync(stage, target);
    if (previous) fs.rmSync(backup, {recursive: true});
    return validateLocalExtent({publicationRoot: target});
  } catch (error) {
    if (previous && !fs.existsSync(target)) fs.renameSync(backup, target);
    throw error;
  } finally {
    // Both paths are newly owned, immediate children of the validated reports directory.
    if (path.dirname(stage) === reports && fs.existsSync(stage)) fs.rmSync(stage, {recursive: true});
  }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
  try {
    if (process.argv.length !== 3) fail('Usage: node tools/publication/local-extent.mjs <run-id>');
    console.log(JSON.stringify(await publishLocalExtent({root, runId: process.argv[2]}), null, 2));
  } catch (error) { console.error(error.message); process.exitCode = 1; }
}
