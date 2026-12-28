export const classificationSource = 'tools/testing/local-test-classification.json';
const className = /^com\.[a-zA-Z][a-zA-Z0-9_]*(?:\.[a-zA-Z][a-zA-Z0-9_]*)+$/;
const proofLevels = new Set(['unit', 'component']);

function invalid(detail) {
  throw new Error('ATF-LOCAL-CLASSIFICATION · ' + detail
    + ' · Review the suite, its owner and the executed collaborators. Owner: docs/testing/ATF_TestingStrategy.md#local-test-classification');
}

export function declaredLocalClasses(xml, source) {
  const selection = xml.replace(/<!--[\s\S]*?-->/g, '');
  if (/<\s*(?:groups?|methods?|includes?|excludes?|listeners?|packages?|suite-files?|selector-class|script)\b/i.test(selection)) {
    invalid('The direct class selection changed in ' + source);
  }
  const names = [...selection.matchAll(/<class\b[^>]*>/g)].map(([tag]) => tag.match(/^<class\s+name=["']([^"']+)["']\s*\/>$/)?.[1]);
  if (!names.length || names.some(name => !className.test(name ?? '')) || names.length !== new Set(names).size) {
    invalid('Invalid or duplicate classes in ' + source);
  }
  return names;
}

export function validateClassification(inventory, selectedByModule) {
  if (!inventory || typeof inventory !== 'object' || Array.isArray(inventory)) invalid('Expected an inventory keyed by module');
  const required = Object.keys(selectedByModule);
  const supplied = Object.keys(inventory);
  if (required.length !== supplied.length || required.some(module => !Object.hasOwn(inventory, module))) {
    invalid('Inventory and default suites have different module owners');
  }
  const levelsByModule = {};
  const fixtureOwners = {};
  const declared = new Set();
  for (const [module, expected] of Object.entries(selectedByModule)) {
    const rows = inventory[module];
    if (!Array.isArray(rows)) invalid('Expected class entries for ' + module);
    const levels = {};
    const fixtures = {};
    for (const row of rows) {
      if (!row || typeof row.className !== 'string' || !className.test(row.className) || !proofLevels.has(row.level)
        || typeof row.rationale !== 'string' || row.rationale.trim().length === 0) {
        invalid('Invalid proof level or missing rationale in ' + module);
      }
      if (declared.has(row.className)) invalid('Duplicate class ownership ' + row.className);
      declared.add(row.className);
      levels[row.className] = row.level;
      const nativeFixtures = row.nativeFixtures ?? [];
      if (!Array.isArray(nativeFixtures) || nativeFixtures.some(name => typeof name !== 'string' || !/^[a-z][a-z0-9_]*$/i.test(name))
        || nativeFixtures.length !== new Set(nativeFixtures).size) invalid('Invalid nested fixtures in ' + row.className);
      for (const name of nativeFixtures) fixtures[row.className + '$' + name] = row.className;
    }
    const missing = expected.filter(name => !Object.hasOwn(levels, name));
    const extra = Object.keys(levels).filter(name => !expected.includes(name));
    if (missing.length || extra.length) invalid(module + ' missing [' + missing.join(', ') + '] extra [' + extra.join(', ') + ']');
    levelsByModule[module] = levels;
    fixtureOwners[module] = fixtures;
  }
  return {levelsByModule, fixtureOwners};
}

export function summarizeCohorts(results, levelsByModule, fixtureOwners = {}) {
  const totals = {unit: {classes: 0, tests: 0}, component: {classes: 0, tests: 0}, governance: {classes: 0, tests: 0}};
  const classes = [];
  const mismatches = [];
  for (const row of results) {
    const levels = levelsByModule[row.module];
    let observed = 0;
    for (const [name, tests] of Object.entries(row.invocationsByClass)) {
      observed += tests;
      const ownerClass = fixtureOwners[row.module]?.[name] ?? name;
      const level = row.module === 'atf-governance' ? 'governance' : levels?.[ownerClass];
      if (!level) {
        mismatches.push(row.module + '/' + name);
        continue;
      }
      if (ownerClass === name) totals[level].classes++;
      totals[level].tests += tests;
      classes.push({module: row.module, className: name, ownerClass, level, tests});
    }
    if (observed !== row.tests) mismatches.push(row.module + ' native testcase count ' + observed + '/' + row.tests);
  }
  return {totals, classes, mismatches};
}
