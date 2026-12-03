import { createHash } from 'node:crypto';
import { readFile, readdir, realpath, lstat } from 'node:fs/promises';
import path from 'node:path';

const modules = [
  'atf-core', 'atf-api', 'atf-playwright', 'atf-selenium',
  'atf-reporting', 'atf-governance', 'atf-tests',
];
const browserModules = ['atf-playwright', 'atf-selenium', 'atf-reporting', 'atf-tests'];
const reportingReactor = ['atf-core', 'atf-playwright', 'atf-selenium', 'atf-reporting'];
const governanceReactor = modules.filter(module => module !== 'atf-tests');
const nodeRoots = ['tools', 'atf-governance/tools', 'atf-atlas/governance'];
const testingStrategy = 'docs/testing/Testing.md';
const commandCookbook = 'docs/testing/Testing_Commands.md';
const governanceModule = 'atf-governance';
const qualityClass = 'com.atf.governance.QualityAudit';
const qualitySource = `${governanceModule}/src/main/java/${qualityClass.replaceAll('.', '/')}.java`;
const libraryDescriptor = 'lib/library-provenance.json';
const catalogSource = 'tools/testing/catalog.mjs';
const standardTimeoutMinutes = 60;
const qualityTimeoutMinutes = 130;
const suite = (module, selection) => `${module}/src/test/resources/suites/framework-${selection}.xml`;
const localSuite = module => suite(module, module === governanceModule ? 'governance' : 'local');

const focus = {
  unit: {
    'atf-core': [
      'com.support.contract.yaml.YamlScalarListsContractTest',
      'com.support.contract.yaml.YamlScalarsContractTest',
      'com.ui.engine.window.UIWindowSizeResolverContractTest',
    ],
  },
  component: {
    'atf-core': ['com.ui.runtime.BaseTestUIContractTest'],
    'atf-api': [
      'com.api.contract.ApiCollectionValidationContractTest',
      'com.api.contract.ApiCoreExecutionArchitectureContractTest',
      'com.api.contract.ApiResponseRejectionContractTest',
    ],
  },
};

const profiles = Object.freeze({
  unit: ['unit'],
  component: ['component'],
  local: ['local', 'node'],
  governance: ['governance', 'node'],
  coverage: ['coverage'],
  quality: ['quality-bootstrap', 'quality'],
  extent: ['extent'],
  browser: ['browser'],
  all: ['unit', 'component', 'local', 'node', 'coverage', 'quality-bootstrap', 'quality', 'extent'],
});

export const testingProfiles = Object.freeze(Object.keys(profiles));

const pom = module => `${module}/pom.xml`;
const commonEvidence = stepModules => [catalogSource, 'pom.xml', testingStrategy, commandCookbook, ...stepModules.map(pom)];
const maven = (id, kind, args, stepModules, evidence, extra = {}) => ({
  id, kind, command: 'mvn', args: ['-B', '-ntp', ...args], modules: stepModules,
  timeoutMinutes: standardTimeoutMinutes, evidence: [...commonEvidence(stepModules), ...evidence], ...extra,
});

function focusedStep(id) {
  const expectedClasses = focus[id];
  const stepModules = Object.keys(expectedClasses);
  const selectors = Object.values(expectedClasses).flat().map(name => name.split('.').at(-1));
  const testSources = Object.entries(expectedClasses).flatMap(([module, classes]) =>
    classes.map(name => `${module}/src/test/java/${name.replaceAll('.', '/')}.java`));
  return maven(id, id, [
    '-pl', stepModules.join(','), '-am', `-Dtest=${selectors.join(',')}`,
    '-Dsurefire.failIfNoSpecifiedTests=false', 'test',
  ], stepModules, testSources, { expectedClasses });
}

const steps = {
  unit: focusedStep('unit'),
  component: focusedStep('component'),
  local: maven('local', 'local', ['test'], modules, modules.map(localSuite)),
  governance: maven('governance', 'governance', ['-pl', governanceModule, '-am', 'test'],
    governanceReactor, [...governanceReactor.map(localSuite), 'docs/governance/README.md']),
  coverage: maven('coverage', 'coverage', ['-Pcoverage-audit', 'clean', 'verify'],
    modules, [...modules.map(localSuite), 'docs/quality/Test_Coverage.md']),
  'quality-bootstrap': maven('quality-bootstrap', 'quality', ['-DskipTests', '-pl', governanceModule, '-am', 'package'],
    [], [pom(governanceModule), qualitySource, 'docs/quality/Static_Analysis.md']),
  quality: {
    id: 'quality', kind: 'quality', command: 'java',
    args: ['-cp', `${governanceModule}/target/classes`, qualityClass], modules: [],
    outputArgument: '--output', requiresStep: 'quality-bootstrap', timeoutMinutes: qualityTimeoutMinutes,
    evidence: [...commonEvidence([governanceModule]), qualitySource, localSuite(governanceModule),
      'docs/quality/Static_Analysis.md', 'config/quality/pmd.xml', 'config/quality/checkstyle.xml'],
  },
  extent: maven('extent', 'extent', ['-pl', 'atf-reporting', '-am', '-Paggregate', 'test'], reportingReactor,
    [...reportingReactor.filter(module => module !== 'atf-reporting').map(localSuite),
      suite('atf-reporting', 'aggregate'), 'artifacts/reports/README.md',
      'atf-reporting/src/main/java/com/reporting/aggregate/artifact/AggregateReportFiles.java',
      'atf-reporting/src/test/java/com/reporting/contract/config/AtfCoreAggregateConfig.java']),
  browser: maven('browser', 'browser', ['-o', '-Pbrowser', 'test'], modules,
    modules.map(module => browserModules.includes(module) ? suite(module, 'browser') : localSuite(module)),
    { requiresPreflight: 'prepared-browsers' }),
};

function within(root, target) {
  const relative = path.relative(root, target);
  return relative !== '..' && !relative.startsWith(`..${path.sep}`) && !path.isAbsolute(relative);
}

async function nodeTests(root, directory) {
  const realDirectory = await realpath(path.join(root, directory));
  if (!within(root, realDirectory)) throw new Error(`Node test directory escapes the checkout: ${directory}`);
  const entries = await readdir(realDirectory, { withFileTypes: true });
  const paths = await Promise.all(entries.map(entry => {
    const relative = `${directory}/${entry.name}`;
    if (entry.isDirectory()) return nodeTests(root, relative);
    return entry.isFile() && entry.name.endsWith('.test.mjs') ? [relative] : [];
  }));
  return paths.flat();
}

async function resolveNodeStep(root) {
  const tests = (await Promise.all(nodeRoots.map(directory => nodeTests(root, directory)))).flat().sort();
  if (tests.length === 0) throw new Error('Node selection is empty. Restore test files under the maintained tool roots.');
  return {
    id: 'node', kind: 'governance', command: 'node', args: ['--test', '--test-reporter=tap', ...tests], modules: [],
    timeoutMinutes: standardTimeoutMinutes, evidence: [catalogSource, testingStrategy, ...tests],
  };
}

export function sourceDigest(bytes) {
  return createHash('sha256').update(bytes.toString('utf8').replaceAll('\r\n', '\n')).digest('hex');
}

async function readEvidence(root, relative) {
  const actual = await realpath(path.join(root, relative)).catch(error => {
    throw new Error(`Cannot retrieve testing source ${relative}. Restore the maintained source before running.`, { cause: error });
  });
  if (!within(root, actual)) throw new Error(`Testing source escapes the checkout: ${relative}`);
  const bytes = await readFile(actual);
  if (relative.includes('/suites/')) {
    const xml = bytes.toString('utf8');
    const unsafeSelection = /<\s*(packages?|suite-files?|script|selector-class)\b|name\s*=\s*["']com\.(ui|api)\.tests\.(?!component\.)/iu;
    if (!xml.includes('<suite ') || unsafeSelection.test(xml)) {
      throw new Error(`Unreviewed selection in ${relative}. Keep live journeys and indirect test selections out of this catalog.`);
    }
  }
  return { path: relative, sha256: sourceDigest(bytes) };
}

async function qualityClasspath(root) {
  const record=JSON.parse(await readFile(path.join(root,libraryDescriptor),'utf8')).governanceLibrary;
  if(!record||!Array.isArray(record.dependencies)||!record.dependencies.length)
    throw new Error('QUALITY-CLASSPATH: declare the pinned governance library and its dependencies.');
  const artifacts=[record,...record.dependencies],names=new Set();
  const paths=await Promise.all(artifacts.map(async artifact=>{
    const relative=artifact.jar;
    if(typeof relative!=='string'||!/^lib\/[^/]+\.jar$/.test(relative)||names.has(relative)||!/^[a-f0-9]{64}$/.test(artifact.jarSha256||''))
      throw new Error('QUALITY-CLASSPATH: use unique pinned library JAR paths and SHA-256 values.');
    names.add(relative);
    const file=path.join(root,relative),actual=await realpath(file);
    if(!within(root,actual)||(await lstat(file)).isSymbolicLink()||!(await lstat(file)).isFile()
        ||createHash('sha256').update(await readFile(file)).digest('hex')!==artifact.jarSha256)
      throw new Error('QUALITY-CLASSPATH: restore the published dependency bytes: '+relative);
    return relative;
  }));
  return [`${governanceModule}/target/classes`,...paths].join(path.delimiter);
}

export async function resolvePlan(projectRoot, profile) {
  if (!testingProfiles.includes(profile)) {
    throw new Error(`Unknown testing profile ${JSON.stringify(profile)}. Choose ${testingProfiles.join(', ')}.`);
  }
  const root = await realpath(projectRoot);
  const sources = new Map();
  const resolveSource = relative => {
    if (!sources.has(relative)) sources.set(relative, readEvidence(root, relative));
    return sources.get(relative);
  };
  const resolved = await Promise.all(profiles[profile].map(async id => {
    const { evidence, ...step } = id === 'node' ? await resolveNodeStep(root) : steps[id];
    const selected=structuredClone(step);
    if(id==='quality')selected.args=['-cp',await qualityClasspath(root),qualityClass];
    const citations = await Promise.all([...new Set([...evidence,...(id==='quality'?[libraryDescriptor]:[])])].map(resolveSource));
    return { ...selected, sources: citations };
  }));
  return { profile, steps: resolved };
}
