import {createHash} from 'node:crypto';
import {copyFile, lstat, mkdir, readFile, readdir, stat, writeFile} from 'node:fs/promises';
import path from 'node:path';
import {readNodeTap, readSurefireXml} from '../evidence/native-test-reports.mjs';
import {invocationMismatch} from './catalog.mjs';
import {summarizeCohorts} from './cohorts.mjs';

const slash = value => value.split(path.sep).join('/');

async function exists(file) {
  try {
    return await lstat(file);
  } catch (error) {
    if (error.code === 'ENOENT') return null;
    throw error;
  }
}

async function mirror(source, destination, accept = () => true, parent = '') {
  const info = await exists(source);
  if (!info) return;
  if (info.isSymbolicLink()) throw new Error('Evidence contains a symbolic link: ' + parent);
  if (info.isDirectory()) {
    for (const name of (await readdir(source)).sort()) {
      if (!accept(name, parent)) continue;
      await mirror(path.join(source, name), path.join(destination, name), accept, path.posix.join(parent, name));
    }
  } else if (info.isFile()) {
    await mkdir(path.dirname(destination), {recursive: true});
    await copyFile(source, destination);
  }
}

async function nativeResults(modules, workspace, target, step) {
  const retained = new Map();
  for (const module of modules) {
    const from = path.join(workspace, module, 'target/surefire-reports');
    const reports = (await exists(from)) ? (await readdir(from)).filter(name => /^TEST-.+\.xml$/.test(name)).sort() : [];
    if (!reports.length) continue;
    for (const name of reports) {
      await mirror(path.join(from, name), path.join(target, 'native', module, name));
    }
    retained.set(module, reports);
  }

  const results = [];
  for (const [module, reports] of retained) {
    const counts = {tests: 0, failures: 0, errors: 0, skipped: 0};
    const invocations = new Map();
    for (const name of reports) {
      const file = path.join(target, 'native', module, name);
      const xml = await readFile(file, 'utf8');
      let suite;
      try {
        suite = readSurefireXml(xml);
      } catch (error) {
        throw new Error(module + '/' + name + ' · ' + error.message, {cause: error});
      }
      for (const key of Object.keys(counts)) counts[key] += suite[key];
      for (const {className, occurrence} of suite.testcases) {
        if (!className.trim() || className !== className.trim()) {
          throw new Error(module + '/' + name + ' · TestNG occurrence ' + occurrence + ' requires its exact class name');
        }
        invocations.set(className, (invocations.get(className) ?? 0) + 1);
      }
    }
    const classes = [...invocations.keys()].sort();
    const invocationsByClass = Object.fromEntries(classes.map(name => [name, invocations.get(name)]));
    results.push({module, ...counts, reportCount: reports.length, classes, invocationsByClass});
  }
  const missing = (step.modules ?? []).filter(module => !results.some(result => result.module === module && result.tests > 0));
  const classMismatches = Object.entries(step.expectedClasses ?? {}).filter(([module, expected]) => {
    const actual = results.find(result => result.module === module)?.classes ?? [];
    const fixtures = Object.entries(step.fixtureOwners?.[module] ?? {}).filter(([, owner]) => expected.includes(owner));
    const planned = [...expected, ...fixtures.map(([name]) => name)];
    return actual.length !== planned.length || planned.some(name => !actual.includes(name));
  }).map(([module]) => module);
  return {results, missing, classMismatches};
}

const aggregate = 'atf-reporting/target/atf-core-aggregate-report';
const aggregateReader = 'ATFCoreAggregateExtentReport.html';
const aggregateManifest = 'native-aggregate/README.md';

function aggregateCounts(markdown) {
  const rows = [...markdown.matchAll(/^\| ([^|]+?) \| `([^`]+)` \|\r?$/gm)];
  const field = label => {
    const matches = rows.filter(([, name]) => name === label);
    if (matches.length !== 1) throw new Error('Extent native manifest requires one field for ' + label);
    return matches[0][2];
  };
  if (field('Engine') !== 'extent' || field('Extent final artifact') !== 'extent/' + aggregateReader) {
    throw new Error('Extent native manifest does not describe the original aggregate reader');
  }
  const labels = {total: 'Total test cases', passed: 'Passed', failed: 'Failed', skipped: 'Skipped'};
  const counts = Object.fromEntries(Object.entries(labels).map(([key, label]) => {
    const value = field(label);
    if (!/^\d+$/.test(value) || !Number.isSafeInteger(Number(value))) {
      throw new Error('Extent native manifest has no valid count for ' + label);
    }
    return [key, Number(value)];
  }));
  if (!counts.total || counts.passed + counts.failed + counts.skipped !== counts.total) {
    throw new Error('Extent native manifest has inconsistent test case totals');
  }
  return counts;
}

export function hasExtentView(html) {
  const markup = html.replace(/<!--[\s\S]*?(?:-->|$)|<(script|style)\b[^>]*>[\s\S]*?<\/\1\s*>/gi, '');
  return /<div\b[^>]*class=["'][^"']*\btest-view\b/i.test(markup)
    && /<(?:div|ul)\b[^>]*class=["'][^"']*\btest-list\b/i.test(markup)
    && /<li\b[^>]*class=["'][^"']*\btest-item\b/i.test(markup);
}

async function collectExtent(workspace, target) {
  const from = path.join(workspace, aggregate);
  const report = path.join(from, 'extent', aggregateReader);
  if (!(await exists(report))) return {readers: [], extentSummary: null};
  const info = await lstat(report);
  if (info.isSymbolicLink() || !info.isFile()) throw new Error('Extent reader must be a regular file');
  const html = await readFile(report, 'utf8');
  if (!hasExtentView(html)) throw new Error('Native Extent reader has no executed test view');
  const reportDir = path.join(target, 'report');
  const markup = html.replace(/<!--[\s\S]*?(?:-->|$)|(<(script|style)\b[^>]*>)[\s\S]*?<\/\2\s*>/gi,
    (_, opening, tag) => opening ? opening + '</' + tag + '>' : '');
  const assets = [];
  for (const [, href] of markup.matchAll(/\b(?:src|href)=(?:["'])([^"']+)(?:["'])/gi)) {
    if (href.toLowerCase().startsWith('file:')) throw new Error('Extent asset must not reference the originating filesystem');
    if (/^(?:[a-z][a-z0-9+.-]*:|\/\/|#)/i.test(href)) continue;
    const relative = decodeURIComponent(href.split(/[?#]/, 1)[0]);
    if (!relative || relative.includes('\\') || path.posix.isAbsolute(relative)
      || relative.split('/').some(part => part === '..' || part === '.')) throw new Error('Extent asset escapes its report directory');
    let candidate = path.dirname(report);
    for (const part of relative.split('/')) {
      candidate = path.join(candidate, part);
      if ((await lstat(candidate)).isSymbolicLink()) throw new Error('Extent asset path contains a symbolic link');
    }
    if (!(await stat(candidate)).isFile()) throw new Error('Extent local asset is not a file: ' + relative);
    assets.push({candidate, relative});
  }
  const manifest = path.join(from, 'README.md');
  if (!(await exists(manifest))?.isFile()) throw new Error('Extent native aggregate manifest must be a regular file');
  const counts = aggregateCounts(await readFile(manifest, 'utf8'));
  for (const asset of assets) await mirror(asset.candidate, path.join(reportDir, asset.relative));
  await mirror(report, path.join(reportDir, aggregateReader));
  await mirror(manifest, path.join(target, aggregateManifest));
  return {readers: ['report/' + aggregateReader], extentSummary: {...counts, manifest: aggregateManifest}};
}

async function collectCoverage(modules, workspace, target) {
  const readers = [];
  for (const module of modules) {
    const from = path.join(workspace, module, 'target/coverage');
    const required = ['jacoco.exec', 'report/jacoco.xml', 'report/index.html'];
    const entries = await Promise.all(required.map(file => exists(path.join(from, file))));
    if (!entries.some(Boolean)) continue;
    await mirror(from, path.join(target, module));
    if (entries.every(info => info?.isFile() && info.size > 0)) readers.push(module + '/report/index.html');
  }
  return readers;
}

export async function collectEvidence({step, workspace, target, qualitySource, moduleNames, nodeLog}) {
  const supported = step.command === 'mvn' && step.kind !== 'quality';
  const reportModules = step.classification ? [...new Set([...step.modules, ...Object.keys(step.classification)])] : (step.modules ?? moduleNames);
  const native = supported ? await nativeResults(reportModules, workspace, target, step) : {results: [], missing: [], classMismatches: []};
  if (nodeLog) {
    const {tests, passed, failed, cancelled, skipped, todo} = readNodeTap(await readFile(nodeLog, 'utf8'));
    native.tap = {tests, passed, failed, cancelled, skipped, todo};
  }
  if (step.classification) {
    const cohorts = summarizeCohorts(native.results, step.classification, step.fixtureOwners);
    native.cohorts = cohorts.totals;
    native.cohortMismatches = cohorts.mismatches;
    native.cohortReceipt = 'cohorts.json';
    await writeFile(path.join(target, native.cohortReceipt), JSON.stringify(cohorts, null, 2) + '\n');
  }
  if (step.kind === 'extent') return {...native, ...await collectExtent(workspace, target)};
  let readers = [];
  if (step.kind === 'coverage') readers = await collectCoverage(step.modules ?? moduleNames, workspace, target);
  if (qualitySource) {
    await mirror(qualitySource, path.join(target, 'audit'), name => !['source', 'preexisting'].includes(name));
    if (await exists(path.join(target, 'audit/run.json'))) readers = ['audit/run.json'];
  }
  return {...native, readers};
}

export async function evidenceFiles(root, directory = root) {
  const files = [];
  for (const entry of (await readdir(directory, {withFileTypes: true})).sort((a, b) => a.name.localeCompare(b.name))) {
    const filename = path.join(directory, entry.name);
    if (entry.isDirectory()) {
      files.push(...await evidenceFiles(root, filename));
    } else if (entry.isFile()) {
      const file = await readFile(filename);
      files.push({path: slash(path.relative(root, filename)), bytes: file.length,
        sha256: createHash('sha256').update(file).digest('hex')});
    } else {
      throw new Error('Run evidence must contain only directories and regular files');
    }
  }
  return files;
}

export function nodeStepStatus(result, tap) {
  if (!tap || !Number.isInteger(result?.exitCode) || result.timedOut || result.signal) return 'INCOMPLETE';
  if (result.exitCode !== 0) return tap.failed > 0 ? 'FAILED' : 'INCOMPLETE';
  return tap.tests > 0 && tap.passed === tap.tests ? 'PASSED' : 'INCOMPLETE';
}

export function requestedStep({id, kind, command, args, sources, modules, expectedClasses, fixtureOwners, requiresStep, timeoutMinutes}) {
  return {id, kind, command, requestedArgs: args, sources, modules, expectedClasses, fixtureOwners, requiresStep, timeoutMinutes};
}

export function selectionFingerprint(steps) {
  if (!steps.length || !steps.every(step => Array.isArray(step.requestedArgs)
    && step.requestedArgs.every(arg => typeof arg === 'string') && Array.isArray(step.modules)
    && Array.isArray(step.sources) && step.sources.length > 0 && Number.isSafeInteger(step.timeoutMinutes))) return undefined;
  const selection = steps.map(step => requestedStep({...step, args: step.requestedArgs}));
  return createHash('sha256').update(JSON.stringify(selection)).digest('hex');
}

export async function verifyRunBundle(root, expectedScope) {
  const fail = message => { throw new Error('ATF-RUN-EVIDENCE · ' + message + '. Inspect the run and its original files. Owner: artifacts/README.md#governed-test-runs'); };
  const {profile, revision, selection} = expectedScope ?? {};
  if (expectedScope !== undefined && (typeof profile !== 'string' || !/^[a-z][a-z0-9-]*$/.test(profile)
    || typeof revision !== 'string' || !/^[a-f0-9]{40}$/.test(revision))) {
    fail('Supply an expected profile and a full 40-character commit ID');
  }
  if (selection !== undefined && (typeof selection !== 'string' || !/^[a-f0-9]{64}$/.test(selection))) {
    fail('Supply the expected 64-character selection fingerprint from the plan');
  }
  if (!(await lstat(root)).isDirectory()) fail('Run bundle must be an ordinary directory');
  for (const name of ['run.json', 'README.md']) {
    if (!(await lstat(path.join(root, name))).isFile()) fail(name + ' must be a regular file');
  }
  const run = JSON.parse(await readFile(path.join(root, 'run.json'), 'utf8'));
  const index = await readFile(path.join(root, 'README.md'), 'utf8');
  if (run.schemaVersion !== 1 || run.id !== path.basename(root) || !Array.isArray(run.steps) || !run.steps.length
    || !['COMPLETE', 'INCOMPLETE'].includes(run.status) || !index.includes('](run.json)')) fail('Invalid or unfinished run receipt');
  if (expectedScope && run.profile !== profile) fail('Run profile differs from expected ' + profile);
  if (expectedScope && run.revision !== revision) fail('Run commit differs from expected ' + revision);
  if (selection !== undefined) {
    const recorded = selectionFingerprint(run.steps);
    if (recorded === undefined) fail('Run receipt lacks the recorded selection');
    if (recorded !== selection) fail('Run selection differs from expected ' + selection);
  }
  const expected = new Map();
  const allowedStates = ['PASSED', 'ANALYZED', 'PREPARED', 'FAILED', 'INCOMPLETE', 'BLOCKED'];
  const positive = ['PASSED', 'ANALYZED', 'PREPARED'];
  if (run.steps.every(step => positive.includes(step.status)) !== (run.status === 'COMPLETE')) fail('Run and step statuses disagree');
  const ids = new Set();
  for (const [stepIndex, step] of run.steps.entries()) {
    if (!/^[a-z][a-z0-9-]+$/.test(step.id) || !/^[a-z][a-z0-9-]+$/.test(step.kind)
      || ids.has(step.id) || !allowedStates.includes(step.status)) fail('Invalid step identity or status');
    ids.add(step.id);
    const beforeLaunch = (step.status === 'BLOCKED' || step.status === 'INCOMPLETE')
      && step.args === undefined && step.result === undefined;
    if (selection !== undefined && !beforeLaunch) {
      const difference = invocationMismatch(step);
      if (difference !== undefined) {
        fail(`Executed arguments differ from the plan at step ${stepIndex + 1} (${step.id}), argument ${difference}`);
      }
    }
    const directory = run.steps.filter(peer => peer.kind === step.kind).length === 1 ? step.kind : step.kind + '/' + step.id;
    if (step.directory !== directory) fail('Step directory differs from its owned location');
    if (!Array.isArray(step.files) && step.status !== 'BLOCKED') fail('Missing file inventory for ' + step.id);
    const files = step.files ?? [];
    for (const file of files) {
      const parts = file.path?.split('/') ?? [];
      if (parts.length === 0 || parts.some(part => !part || part === '.' || part === '..' || /[\\:]/.test(part))) {
        fail('Invalid registered path for ' + step.id);
      }
      const relative = directory + '/' + file.path;
      if (expected.has(relative)) fail('Duplicate evidence path ' + relative);
      expected.set(relative, file);
    }
    const links = [...(step.log ? [step.log] : []), ...(step.native?.readers ?? []).map(reader => directory + '/' + reader)];
    if (step.native?.extentSummary?.manifest) links.push(directory + '/' + step.native.extentSummary.manifest);
    if (step.native?.cohortReceipt) links.push(directory + '/' + step.native.cohortReceipt);
    for (const target of links) {
      if (!expected.has(target) || !index.includes('](' + target + ')')) fail('Missing evidence link ' + target);
    }
  }
  const observed = (await evidenceFiles(root)).filter(file => !['run.json', 'README.md'].includes(file.path));
  for (const file of observed) {
    const registered = expected.get(file.path);
    if (!registered) fail('Unexpected file ' + file.path);
    if (registered.sha256 !== file.sha256 || registered.bytes !== file.bytes) fail('Changed registered file ' + file.path);
    expected.delete(file.path);
  }
  if (expected.size) fail('Missing registered file ' + expected.keys().next().value);
  for (const step of run.steps) {
    if (step.id !== 'node' || !['PASSED', 'FAILED'].includes(step.status)) continue;
    if (step.log !== step.directory + '/tool.log') fail('Missing original Node test log');
    let tap;
    try {
      tap = readNodeTap(await readFile(path.join(root, step.log), 'utf8'));
    } catch (error) {
      if (error.code === 'NATIVE-TAP') fail('Node verdict differs from original TAP evidence');
      throw error;
    }
    if (nodeStepStatus(step.result, tap) !== step.status) fail('Node verdict differs from original TAP evidence');
    const saved = step.native?.tap;
    if (saved && ['tests', 'passed', 'failed', 'cancelled', 'skipped', 'todo'].some(key => saved[key] !== tap[key])) {
      fail('Saved Node counters differ from original TAP evidence');
    }
  }
  const verdict = {id: run.id, status: run.status, steps: run.steps.length, files: observed.length};
  if (selection !== undefined) return {...verdict, profile, revision, selection};
  return expectedScope ? {...verdict, profile: run.profile, revision: run.revision} : verdict;
}
