import {spawn, spawnSync} from 'node:child_process';
import {openSync, closeSync} from 'node:fs';
import {lstat, mkdir, mkdtemp, readFile, realpath, rename, rm, writeFile} from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {isDeepStrictEqual} from 'node:util';
import {resolvePlan, sourceDigest} from './catalog.mjs';
import {qualifyEditions, readEditionReceiptEntry, verifyEditionQualification} from './edition-qualification.mjs';
import {collectEvidence, evidenceFiles, nodeStepStatus, requestedStep, selectionFingerprint, verifyRunBundle} from './evidence.mjs';

const projectRoot = fileURLToPath(new URL('../..', import.meta.url));
const qualityConfig = 'atf-governance/target/atf-test-quality.properties';
const minuteMs = 60_000;
const maxTimerMs = 2_147_483_647;
const windows = process.platform === 'win32';
const safeId = /^[a-z][a-z0-9-]+$/;
const successful = new Set(['PASSED', 'ANALYZED', 'PREPARED']);

function git(cwd, ...args) {
  const result = spawnSync('git', args, {cwd, encoding: 'utf8', windowsHide: true});
  if (result.status !== 0) throw new Error('Git ' + args[0] + ' failed: ' + (result.error ?? result.stderr).toString().trim());
  return result.stdout.trim();
}

function toolchain() {
  const environment = {...process.env, MAVEN_SKIP_RC: '1'};
  for (const name of ['MAVEN_ARGS', 'MAVEN_OPTS', 'NODE_OPTIONS', 'JAVA_TOOL_OPTIONS', 'JDK_JAVA_OPTIONS', '_JAVA_OPTIONS']) delete environment[name];
  return environment;
}

function executable(name, environment) {
  if (name === 'node') return process.execPath;
  if (name === 'java') return environment.JAVA_HOME
    ? path.join(environment.JAVA_HOME, 'bin', windows ? 'java.exe' : 'java') : 'java';
  if (name === 'mvn') return environment.MAVEN_HOME
    ? path.join(environment.MAVEN_HOME, 'bin', windows ? 'mvn.cmd' : 'mvn') : (windows ? 'mvn.cmd' : 'mvn');
  throw new Error('Unsupported tool in the approved catalog: ' + name);
}

function spawnTool(command, args, cwd, environment, logfile, timeoutMinutes) {
  const tool = executable(command, environment);
  let launch = tool;
  let launchArgs = args;
  let env = environment;
  if (windows && command === 'mvn') {
    // The script is fixed. Executable and argument array are data, never PowerShell source.
    const script = '$a=ConvertFrom-Json $env:ATF_RUN_MAVEN_ARGS; & $env:ATF_RUN_MAVEN_EXE @a; exit $LASTEXITCODE';
    launch = 'powershell.exe';
    launchArgs = ['-NoProfile', '-NonInteractive', '-EncodedCommand', Buffer.from(script, 'utf16le').toString('base64')];
    env = {...environment, ATF_RUN_MAVEN_ARGS: JSON.stringify(args), ATF_RUN_MAVEN_EXE: tool};
  }
  return new Promise((resolve, reject) => {
    const fd = openSync(logfile, 'wx');
    let child;
    try {
      child = spawn(launch, launchArgs, {cwd, env, windowsHide: true, detached: !windows, stdio: ['ignore', fd, fd]});
    } finally {
      closeSync(fd);
    }
    let timedOut = false;
    const timeout = setTimeout(() => {
      timedOut = true;
      if (windows) spawnSync('taskkill.exe', ['/PID', String(child.pid), '/T', '/F'], {windowsHide: true});
      else {
        try {
          process.kill(-child.pid, 'SIGKILL');
        } catch (error) {
          if (error.code !== 'ESRCH') child.kill('SIGKILL');
        }
      }
    }, timeoutMinutes * minuteMs);
    child.once('error', error => {
      clearTimeout(timeout);
      reject(error);
    });
    child.once('close', (exitCode, signal) => {
      clearTimeout(timeout);
      resolve({exitCode, signal, timedOut});
    });
  });
}

function argsFor(step, environment) {
  if (step.command === 'mvn') {
    const repository = environment.ATF_MAVEN_REPO;
    return [...(repository ? ['-Dmaven.repo.local=' + path.resolve(repository)] : []), '-V', ...step.args];
  }
  return step.outputArgument ? [...step.args, '--config', qualityConfig] : [...step.args];
}

const interrupted = result => result.timedOut || result.signal || result.exitCode === null;

export function classifyStep(step, result, native, quality) {
  if (interrupted(result)) return 'INCOMPLETE';
  if (step.kind === 'quality') {
    if (!step.outputArgument) return result.exitCode === 0 ? 'PREPARED' : 'INCOMPLETE';
    if (result.exitCode === 1 && quality?.status === 'GOVERNANCE_FAILED') return 'FAILED';
    return result.exitCode === 0 && quality?.status === 'COMPLETE' ? 'ANALYZED' : 'INCOMPLETE';
  }
  if (step.command === 'node') return nodeStepStatus(result, native.tap);
  if (native.results.some(row => row.errors + row.failures > 0)) return 'FAILED';
  if (result.exitCode !== 0 || native.missing.length || native.classMismatches.length || native.cohortMismatches?.length
    || !native.results.some(row => row.tests > 0)
    || native.results.some(row => row.skipped > 0)) return 'INCOMPLETE';
  if (step.kind === 'extent' && native.readers.length !== 1) return 'INCOMPLETE';
  if (step.kind === 'coverage' && (native.readers.length === 0 || (step.modules && native.readers.length !== step.modules.length))) return 'INCOMPLETE';
  return 'PASSED';
}

async function ordinaryDirectory(directory) {
  await mkdir(directory, {recursive: true});
  if (!(await lstat(directory)).isDirectory()) throw new Error('Run output must be an ordinary directory: ' + directory);
}

const localized = {
  en: {heading: 'Test run', profile: 'Profile', revision: 'Revision', status: 'Status', axis: 'Axis', selection: 'Selection',
    observation: 'Observations', evidence: 'Evidence', log: 'Tool log', manifest: 'Run manifest', tests: 'tests',
    failed: 'failed or errored', skipped: 'skipped', follow: 'Reader', extent: 'Extent manifest', awaiting: 'No native test counts',
    cohorts: 'Local Java proof by class owner', cohortReceipt: 'Class and invocation inventory', classes: 'Classes',
    level: {unit: 'Unit', component: 'Component', governance: 'Governance'}},
  ro: {heading: 'Rulare de teste', profile: 'Profil', revision: 'Revizie', status: 'Stare', axis: 'Axă', selection: 'Selecție',
    observation: 'Observații', evidence: 'Dovezi', log: 'Jurnalul uneltei', manifest: 'Manifestul rulării', tests: 'teste',
    failed: 'eșuate sau cu erori', skipped: 'omise', follow: 'Raport', extent: 'Manifest Extent', awaiting: 'Fără număr de teste din sursa nativă',
    cohorts: 'Dovezile Java locale după clasele responsabile', cohortReceipt: 'Inventarul claselor și invocărilor', classes: 'Clase',
    level: {unit: 'Unitar', component: 'Componentă', governance: 'Guvernanță'}},
};

function runReadme(run) {
  const t = localized[run.edition] ?? localized.en;
  const rows = run.steps.map(step => {
    const records = step.native?.results ?? [];
    const sum = key => records.reduce((total, record) => total + record[key], 0);
    const observed = records.length ? sum('tests') + ' ' + t.tests + ', ' + (sum('failures') + sum('errors')) + ' ' + t.failed
      + ', ' + sum('skipped') + ' ' + t.skipped : (step.tap ?? t.awaiting);
    const links = step.log ? ['[' + t.log + '](' + step.log + ')'] : [];
    for (const reader of step.native?.readers ?? []) {
      const label = step.kind === 'coverage' ? reader.split('/')[0] : t.follow;
      links.push('[' + label + '](' + step.directory + '/' + reader + ')');
    }
    const aggregate = step.native?.extentSummary;
    if (aggregate) links.push('[' + t.extent + '](' + step.directory + '/' + aggregate.manifest + ')');
    return '| ' + step.kind + ' | ' + step.id + ' | ' + step.status + ' | ' + observed + ' | ' + links.join(' · ') + ' |';
  });
  const classified = run.steps.find(step => step.native?.cohortReceipt);
  const cohortSection = classified ? ['## ' + t.cohorts, '',
    '[' + t.cohortReceipt + '](' + classified.directory + '/' + classified.native.cohortReceipt + ')', '',
    '| ' + [t.axis, t.classes, t.tests].join(' | ') + ' |', '|---|---:|---:|',
    ...Object.entries(classified.native.cohorts).filter(([, counts]) => counts.classes > 0)
      .map(([level, counts]) => '| ' + [t.level[level], counts.classes, counts.tests].join(' | ') + ' |'), ''] : [];
  return ['# ' + t.heading + ' ' + run.id, '', '- ' + t.profile + ' · ' + run.profile, '- ' + t.revision + ' · ' + run.revision,
    '- ' + t.status + ' · ' + run.status, '', '[' + t.manifest + '](run.json)', '',
    '| ' + [t.axis, t.selection, t.status, t.observation, t.evidence].join(' | ') + ' |',
    '|---|---|---|---|---|', ...rows, '', ...cohortSection].join('\n');
}

async function writeReceipt(output, run) {
  for (const [filename, body] of [['run.json', JSON.stringify(run, null, 2) + '\n'], ['README.md', runReadme(run)]]) {
    const destination = path.join(output, filename);
    await writeFile(destination + '.tmp', body);
    await rename(destination + '.tmp', destination);
  }
}

function isolate(root, revision, workspace) {
  git(root, '-c', 'core.hooksPath=' + path.join(workspace, 'disabled-hooks'), 'clone', '--local',
    '--quiet', '--no-hardlinks', '--no-checkout', root, workspace);
  git(workspace, '-c', 'core.hooksPath=' + path.join(workspace, '.git/disabled-hooks'), 'checkout', '--quiet', '--detach', revision);
  if (git(workspace, 'status', '--porcelain', '--untracked-files=all')) throw new Error('Isolated source checkout is not clean');
}

async function runStep({root, temporary, revision, output, step, record, environment, moduleNames}) {
  const workspace = path.join(temporary, step.kind === 'quality' ? 'quality-checkout' : step.id);
  const target = path.join(output, record.directory);
  const qualitySource = step.outputArgument ? path.join(temporary, 'quality-output') : null;
  await mkdir(target, {recursive: true});
  const logfile = path.join(output, record.directory, 'tool.log');
  try {
    if (step.kind !== 'quality' || !step.outputArgument) isolate(root, revision, workspace);
    for (const citation of step.sources) {
      const bytes = await readFile(path.join(workspace, citation.path));
      if (sourceDigest(bytes) !== citation.sha256) throw new Error('Retrieved source changed before execution: ' + citation.path);
    }
    if (qualitySource) {
      const values = {output: qualitySource};
      if (environment.ATF_MAVEN_REPO) values['maven-repo'] = path.resolve(environment.ATF_MAVEN_REPO);
      const config = Object.entries(values).map(([key, value]) => {
        if (/[\r\n]/.test(value)) throw new Error('Quality audit paths must fit on one configuration line');
        return key + '=' + value.split(path.sep).join('/');
      }).join('\n') + '\n';
      await writeFile(path.join(workspace, qualityConfig), config, {flag: 'wx'});
      record.qualityConfig = values;
    }
    record.args = argsFor(step, environment);
    record.executable = executable(step.command, environment);
    record.result = await spawnTool(step.command, record.args, workspace, environment, logfile, step.timeoutMinutes);
    const nodeLog = step.command === 'node' && !interrupted(record.result) ? logfile : undefined;
    record.native = await collectEvidence({step, workspace, target, qualitySource, moduleNames, nodeLog});
    const quality = qualitySource && record.native.readers.length ? JSON.parse(await readFile(path.join(qualitySource, 'run.json'), 'utf8')) : null;
    if (record.native.tap) record.tap = 'tests ' + record.native.tap.tests;
    record.status = classifyStep(step, record.result, record.native, quality);
  } catch (error) {
    record.status = 'INCOMPLETE';
    record.error = error.message;
  } finally {
    if (!successful.has(record.status)) {
      record.hint = 'Check the original tool log and native evidence before retrying with a new run. '
        + 'Owner: docs/testing/ATF_TestingStrategy.md#governed-test-runs';
    }
    record.files = await evidenceFiles(target);
    if (record.files.some(file => file.path === 'tool.log')) record.log = record.directory + '/tool.log';
  }
}

async function execute(root, plan) {
  const revision = git(root, 'rev-parse', 'HEAD');
  if (git(root, 'status', '--porcelain', '--untracked-files=all')) {
    throw new Error('Commit the intended source and start this run from a clean checkout. Use --plan to inspect a draft.');
  }
  if (path.resolve(git(root, 'rev-parse', '--show-toplevel')) !== path.resolve(root)) throw new Error('Use the ATF repository root');
  const environment = toolchain();
  if (plan.steps.some(step => step.requiresPreflight === 'prepared-browsers')) {
    const binary = environment.ATF_CHROME_BINARY;
    if (!binary || !(await lstat(binary)).isFile()) throw new Error('Set ATF_CHROME_BINARY to a prepared real Chrome binary and follow the browser cookbook.');
    environment.SE_BROWSER_PATH = path.resolve(binary);
    environment.SE_OFFLINE = 'true';
    environment.PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD = '1';
  }
  const modules = [...(await readFile(path.join(root, 'pom.xml'), 'utf8')).matchAll(/<module>(atf-[a-z-]+)<\/module>/g)].map(match => match[1]);
  const editionProperties = await readFile(path.join(root, 'docs/governance/readme-edition.properties'), 'utf8');
  const edition = /^[^#\r\n=]+=\s*ro\s*$/mi.test(editionProperties) ? 'ro' : 'en';
  const kinds = plan.steps.map(step => step.kind);
  if (!modules.length || plan.steps.some(step => !safeId.test(step.id) || !safeId.test(step.kind))
    || new Set(plan.steps.map(step => step.id)).size !== plan.steps.length) throw new Error('Invalid approved execution plan');
  if (plan.steps.some(({timeoutMinutes}) => !Number.isSafeInteger(timeoutMinutes)
    || timeoutMinutes < 1 || timeoutMinutes * minuteMs > maxTimerMs)) throw new Error('Invalid approved execution timeout');

  const artifacts = path.join(root, 'artifacts');
  const runs = path.join(artifacts, 'runs');
  await ordinaryDirectory(artifacts);
  await ordinaryDirectory(runs);
  const scratch = await realpath(environment.ATF_WORK_ROOT ? path.resolve(root, environment.ATF_WORK_ROOT) : os.tmpdir());
  const relativeScratch = path.relative(await realpath(root), scratch);
  if (!relativeScratch || (!path.isAbsolute(relativeScratch) && relativeScratch !== '..' && !relativeScratch.startsWith('..' + path.sep))) {
    throw new Error('ATF_WORK_ROOT must be outside the source checkout');
  }
  const output = await mkdtemp(path.join(runs, new Date().toISOString().replaceAll(/[-:.]/g, '') + '-' + plan.profile + '-'));
  const temporary = await mkdtemp(path.join(scratch, 'atf-test-'));
  const run = {schemaVersion: 1, id: path.basename(output), profile: plan.profile, edition, revision,
    started: new Date().toISOString(), status: 'RUNNING', node: process.version, git: git(root, '--version'),
    steps: plan.steps.map(step => ({
      ...requestedStep(step),
      directory: kinds.filter(axis => axis === step.kind).length === 1 ? step.kind : step.kind + '/' + step.id,
      status: 'PENDING'}))};
  console.log('Run evidence: ' + output);
  try {
    await writeReceipt(output, run);
    for (const [index, step] of plan.steps.entries()) {
      const record = run.steps[index];
      record.started = new Date().toISOString();
      record.status = 'RUNNING';
      await writeReceipt(output, run);
      if (step.requiresStep && !run.steps.some(previous => previous.id === step.requiresStep && successful.has(previous.status))) {
        record.status = 'BLOCKED';
      } else {
        await runStep({root, temporary, revision, output, step, record, environment, moduleNames: modules});
      }
      record.ended = new Date().toISOString();
      console.log(record.id + ' ' + record.status + (record.error ? ' · ' + record.error : ''));
      await writeReceipt(output, run);
    }
    run.status = run.steps.every(record => successful.has(record.status)) ? 'COMPLETE' : 'INCOMPLETE';
  } finally {
    if (run.status === 'RUNNING') run.status = 'INCOMPLETE';
    run.ended = new Date().toISOString();
    await writeReceipt(output, run);
    // Only the fresh OS-owned scratch directory can be removed.
    if (path.dirname(temporary) === scratch && path.basename(temporary).startsWith('atf-test-')) {
      await rm(temporary, {recursive: true, force: true, maxRetries: 3});
    }
  }
  return run.status === 'COMPLETE' ? 0 : 1;
}

async function main(args) {
  const [profile, mode] = args;
  if (profile === 'qualify-editions') {
    return qualifyEditions(projectRoot, args.slice(1), {git, isolate, spawnTool, toolchain, classifyStep});
  }
  if (profile === 'read-edition-receipt') {
    if (args.length !== 3) {
      throw new Error('Usage: node tools/testing/run.mjs read-edition-receipt <directory> <main|main_RO>');
    }
    console.log(JSON.stringify(await readEditionReceiptEntry(mode, args[2]), null, 2));
    return 0;
  }
  if (profile === 'verify-editions') {
    if (args.length < 4 || args.length > 5) {
      throw new Error('Usage: node tools/testing/run.mjs verify-editions <directory> <main-commit> <main_RO-commit> [audit.json]');
    }
    const [, , english, romanian, savedAudit] = args;
    try {
      const audit = await verifyEditionQualification(mode, english, romanian);
      if (savedAudit !== undefined && !isDeepStrictEqual(audit, JSON.parse(await readFile(savedAudit, 'utf8')))) {
        throw new Error('Saved audit does not match the verified qualification receipt.');
      }
      console.log(JSON.stringify(audit, null, 2));
      return 0;
    } catch (error) {
      console.log(JSON.stringify({
        status: 'REJECTED',
        expected: {main: english, main_RO: romanian},
        diagnostic: error.message
      }, null, 2));
      throw error;
    }
  }
  if (profile === '--verify') {
    if (!/^\d{8}T\d{9}Z-[a-z]+-[a-z0-9]{6}$/i.test(mode)) throw new Error('Supply a generated run ID to --verify');
    let expected;
    if (args.length > 2) {
      const flags = new Map();
      for (let index = 2; index < args.length; index += 2) flags.set(args[index], args[index + 1]);
      if (args.length !== 2 + 2 * flags.size || !flags.has('--profile') || !flags.has('--commit')
        || flags.size !== (flags.has('--selection') ? 3 : 2)) {
        throw new Error('Supply --profile <expected-profile> and --commit <full-commit> together after the run ID'
          + ', with optional --selection <plan-fingerprint>');
      }
      expected = {profile: flags.get('--profile'), revision: flags.get('--commit').toLowerCase()};
      if (flags.has('--selection')) expected.selection = flags.get('--selection').toLowerCase();
    }
    const runs = path.join(projectRoot, 'artifacts/runs');
    for (const parent of [path.dirname(runs), runs]) {
      if (!(await lstat(parent)).isDirectory()) throw new Error('Run evidence must be inside an ordinary artifacts/runs directory');
    }
    console.log(JSON.stringify(await verifyRunBundle(path.join(runs, mode), expected), null, 2));
    return 0;
  }
  if (!profile || args.length > 2 || (mode !== undefined && mode !== '--plan')) {
    throw new Error('Usage: node tools/testing/run.mjs <unit|component|local|governance|coverage|quality|extent|browser|all> [--plan]');
  }
  const root = path.resolve(projectRoot);
  const plan = await resolvePlan(root, profile);
  if (mode === '--plan') {
    const selection = selectionFingerprint(plan.steps.map(requestedStep));
    console.log(JSON.stringify({...plan, selection}, null, 2));
    return 0;
  }
  return execute(root, plan);
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  main(process.argv.slice(2)).then(code => { process.exitCode = code; }).catch(error => {
    console.error('ATF-TEST-RUN · ' + error.message);
    process.exitCode = 1;
  });
}
