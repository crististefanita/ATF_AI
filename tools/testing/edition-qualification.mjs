import {copyFile, lstat, mkdir, mkdtemp, readFile, readdir, realpath, rm, writeFile} from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import {standardTimeoutMinutes} from './catalog.mjs';
import {declaredLocalClasses} from './cohorts.mjs';
import {collectEvidence, evidenceFiles} from './evidence.mjs';
import {readSurefireXml} from '../evidence/native-test-reports.mjs';

const moduleName = 'atf-governance';
const suiteFile = moduleName + '/src/test/resources/suites/framework-governance.xml';
const reports = moduleName + '/target/surefire-reports';
const editionFile = 'docs/governance/readme-edition.properties';
const branches = ['main', 'main_RO'];

export function editionArguments(args) {
  const [english, romanian, option] = args;
  if (args.length < 2 || args.length > 3 || !english || !romanian || (option !== undefined && option !== '--offline')) {
    throw new Error('Usage: node tools/testing/run.mjs qualify-editions <main-revision> <main_RO-revision> [--offline]');
  }
  return {revisions: [english, romanian], offline: option === '--offline'};
}

async function outsideCheckout(root, directory, label) {
  const resolved = await realpath(directory);
  const relative = path.relative(root, resolved);
  if (!relative || (!path.isAbsolute(relative) && relative !== '..' && !relative.startsWith('..' + path.sep))) {
    throw new Error(label + ' must be outside the source checkout');
  }
  return resolved;
}

function mavenArgs(repository, offline) {
  return ['-B', '-ntp', '-V', ...(offline ? ['-o'] : []), '-Dmaven.repo.local=' + repository];
}

export async function collectEditionResult(workspace, target, classes) {
  const original = path.join(workspace, reports, 'testng-results.xml');
  const step = {kind: 'governance', command: 'mvn', modules: [moduleName], expectedClasses: {[moduleName]: classes}};
  const native = await collectEvidence({step, workspace, target});
  if (!(await lstat(original)).isFile()) throw new Error('Expected the original TestNG report');
  await copyFile(original, path.join(target, 'testng-results.xml'));
  const filenames = (await readdir(path.dirname(original))).filter(name => /^TEST-.+\.xml$/.test(name));
  const invocations = await Promise.all(filenames.map(async name => {
    const xml = await readFile(path.join(target, 'native', moduleName, name), 'utf8');
    return readSurefireXml(xml).testcases;
  }));
  return {step, native, invocations: invocations.flat()};
}

export function compareEditionInvocations(english, romanian) {
  const cases = new Map();
  for (const [edition, invocations] of [['main', english], ['main_RO', romanian]]) {
    for (const {className, name} of invocations) {
      const key = JSON.stringify([className, name]);
      if (!cases.has(key)) cases.set(key, {className, name, main: 0, main_RO: 0});
      cases.get(key)[edition]++;
    }
  }
  return [...cases.keys()].sort().map(key => cases.get(key)).filter(test => test.main !== test.main_RO);
}

async function qualifyEdition({report, edition, peer, output, repository, offline, tools, environment}) {
  const target = path.join(output, edition.branch);
  const runtime = path.join(target, 'tmp');
  await mkdir(runtime, {recursive: true});
  const env = {...environment, TMP: runtime, TEMP: runtime, TMPDIR: runtime};
  // Apply the temp directory before the Maven and Surefire JVMs initialize their file APIs.
  env.JDK_JAVA_OPTIONS = '-Djava.io.tmpdir="' + runtime + '"';
  const baseArgs = mavenArgs(repository, offline);
  const preparationArgs = [...baseArgs, '-pl', moduleName, '-am', '-DskipTests', 'install'];
  const suiteArgs = [...baseArgs, '-pl', moduleName, '-Dsurefire.rerunFailingTestsCount=0',
    '-Datf.docs.peer.root=' + peer.workspace, '-Datf.governance.testChanges.baseRef=' + edition.base, 'test'];
  const result = {...report, preparationArgs, suiteArgs, status: 'INCOMPLETE'};
  let invocations = [];
  const run = (args, file) => tools.spawnTool('mvn', args, edition.workspace, env, path.join(target, file), standardTimeoutMinutes);

  try {
    console.log(edition.branch + ' · preparing reactor ' + edition.commit);
    result.preparation = await run(preparationArgs, 'prepare.log');
    if (result.preparation.exitCode !== 0 || result.preparation.timedOut) throw new Error('Reactor preparation failed');
    const existing = await readdir(path.join(edition.workspace, reports)).catch(error => {
      if (error.code !== 'ENOENT') throw error;
      return [];
    });
    if (existing.some(file => file === 'testng-results.xml' || /^TEST-.+\.xml$/.test(file))) {
      throw new Error('Preparation produced pre-existing native results');
    }

    console.log(edition.branch + ' · running full governance suite');
    result.execution = await run(suiteArgs, 'governance.log');
    const collected = await collectEditionResult(edition.workspace, target, edition.classes);
    const {step, native} = collected;
    invocations = collected.invocations;
    result.native = native;
    result.status = tools.classifyStep(step, result.execution, native);
    if (tools.git(edition.workspace, 'status', '--porcelain', '--untracked-files=all')) {
      throw new Error('The qualification changed its source checkout');
    }
  } catch (error) {
    result.status = 'INCOMPLETE';
    result.diagnostic = error.message;
  } finally {
    await removeScratch(target, runtime);
  }
  result.files = await evidenceFiles(target);
  console.log(edition.branch + ' · ' + result.status + (result.diagnostic ? ' · ' + result.diagnostic : ''));
  return {result, invocations};
}

async function removeScratch(parent, scratch) {
  if (await realpath(scratch) !== scratch || path.dirname(scratch) !== parent) {
    throw new Error('The owned scratch directory moved before cleanup');
  }
  await rm(scratch, {recursive: true, force: true, maxRetries: 3});
}

async function checkoutEditions(root, source, revisions, tools) {
  const commits = revisions.map(revision => tools.git(root, 'rev-parse', '--verify', '--end-of-options', revision + '^{commit}'));
  if (commits[0] === commits[1]) throw new Error('Select two distinct edition commits');
  const [english, romanian] = branches.map(branch => path.join(source, branch));
  tools.isolate(root, commits[0], english);
  tools.git(english, '-c', 'core.hooksPath=' + path.join(source, 'disabled-hooks'), 'worktree', 'add', '--quiet', '--detach', romanian, commits[1]);
  return Promise.all([english, romanian].map(async (workspace, index) => {
    const branch = branches[index];
    const commit = tools.git(workspace, 'rev-parse', 'HEAD');
    const language = (await readFile(path.join(workspace, editionFile), 'utf8')).trim();
    if (commit !== commits[index] || language !== 'language=' + ['en', 'ro'][index]) {
      throw new Error(branch + ' does not identify the expected edition');
    }
    const classes = declaredLocalClasses(await readFile(path.join(workspace, suiteFile), 'utf8'), suiteFile);
    return {branch, commit, base: tools.git(workspace, 'rev-parse', 'HEAD^'), classes, workspace};
  }));
}

export async function qualifyEditions(root, args, tools) {
  const {revisions, offline} = editionArguments(args);
  const environment = tools.toolchain();
  const project = await realpath(root);
  const scratch = await outsideCheckout(project,
    path.resolve(root, environment.ATF_WORK_ROOT || os.tmpdir()), 'ATF_WORK_ROOT');
  const output = await mkdtemp(path.join(scratch, 'atf-editions-'));
  const source = path.join(output, 'source');
  await mkdir(source);
  const receipt = {schemaVersion: 1, started: new Date().toISOString(), status: 'INCOMPLETE', editions: []};
  console.log('Edition evidence: ' + output);
  try {
    const repository = environment.ATF_MAVEN_REPO
      ? await outsideCheckout(project, path.resolve(root, environment.ATF_MAVEN_REPO), 'ATF_MAVEN_REPO')
      : path.join(source, 'maven');
    const editions = await checkoutEditions(project, source, revisions, tools);
    const invocations = [];
    for (const [index, edition] of editions.entries()) {
      const peer = editions[1 - index];
      const report = {branch: edition.branch, commit: edition.commit, base: edition.base, peer: peer.commit, classes: edition.classes};
      const qualification = await qualifyEdition({report, edition, peer, output, repository, offline, tools, environment});
      receipt.editions.push(qualification.result);
      invocations.push(qualification.invocations);
    }
    if (receipt.editions.every(edition => edition.status === 'PASSED')) {
      const differences = compareEditionInvocations(...invocations);
      receipt.invocationComparison = {status: differences.length ? 'DIFFERENT' : 'MATCHED', differences};
      if (differences.length) receipt.diagnostic = 'Surefire testcase identities or invocation counts differ between editions.';
      else receipt.status = 'PASSED';
    }
  } catch (error) {
    receipt.diagnostic = error.message;
  } finally {
    receipt.finished = new Date().toISOString();
    await writeFile(path.join(output, 'qualification.json'), JSON.stringify(receipt, null, 2) + '\n');
    await removeScratch(output, source);
  }
  if (receipt.diagnostic) console.error(receipt.diagnostic);
  return receipt.status === 'PASSED' ? 0 : 1;
}
