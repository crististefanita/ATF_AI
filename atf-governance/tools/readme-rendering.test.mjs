import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import os from 'node:os';
import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import { reviewReadmeRendering, rendererFingerprint } from './readme-rendering.mjs';

const sha = value => createHash('sha256').update(value).digest('hex');
function bindIdentity(data) {
  data.inputs.schemaVersion = 2;
  data.inputs.assets ??= [{ name: 'markdown-fixture.js', sha256: sha('markdown') }, { name: 'diagram-fixture.js', sha256: sha('diagram') }];
  data.inputs.rendererSha256 = rendererFingerprint(data.inputs.assets);
  for (const page of data.inputs.pages) {
    const name = `${page.edition}-${page.module}`;
    page.sourceSha256 = sha(data.documents[name]);
    page.htmlSha256 ??= sha(`HTML ${name}`);
    for (const capture of data.capture.pages.filter(view => view.name === name)) Object.assign(capture, { sourceSha256: page.sourceSha256, domSourceSha256: page.sourceSha256, htmlSha256: page.htmlSha256 });
  }
  data.inputsSha256 = sha(JSON.stringify(data.inputs));
  Object.assign(data.capture, { schemaVersion: 2, inputsSha256: data.inputsSha256, rendererSha256: data.inputs.rendererSha256 });
  return data;
}

function fixture() {
  const modules = ['atf-core', 'atf-api', 'atf-playwright', 'atf-selenium', 'atf-reporting', 'atf-governance', 'atf-tests'];
  const inputs = { pages: [] }, capture = { browser: 'Controlled desktop component fixture', pages: [] }, documents = {};
  for (const module of modules) for (const edition of ['EN', 'RO']) {
    const name = `${edition}-${module}`;
    inputs.pages.push({ module, edition });
    documents[name] = '```mermaid\nflowchart LR\nA["Consumer"] --> B["Provider"]\nB --> C["Engine"]\nC --> D["Session"]\n```\n';
    for (const width of [1000, 1440]) capture.pages.push({ name, width, errors: [], closed: { details: 2, open: 0, packageAnchors: 1, packageNotesOpen: false, pageOverflow: 0 }, expanded: { pageOverflow: 0, sections: [{ title: 'Overview' }] }, diagrams: [{ width: 600, height: 200, containerWidth: 900, overflow: 0, nodes: 4, labels: ['Consumer', 'Provider', 'Engine', 'Session'].map((text, index) => ({ text, font: 16, left: 10 + index * 100, right: 90 + index * 100, top: 20, bottom: 40 })) }], tables: [{ width: 800, overflow: 0, cells: [{ width: 300, height: 24, overflow: 0 }] }] });
  }
  return bindIdentity({ inputs, capture, documents });
}

test('accepts the full paired desktop matrix and an actual repair clears a failure', () => {
  const data = fixture();
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
  data.capture.pages[0].diagrams[0].labels[0].font = 12;
  assert.ok(reviewReadmeRendering(data).findings.some(f => f.code === 'README-RENDER-TEXT'));
  data.capture.pages[0].diagrams[0].labels[0].font = 16;
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
});

const controls = [
  ['missing view', data => data.capture.pages.pop(), 'README-RENDER-DATA'],
  ['duplicate view', data => data.capture.pages.push(structuredClone(data.capture.pages[0])), 'README-RENDER-DATA'],
  ['unmeasured width', data => data.capture.pages[0].width = 800, 'README-RENDER-DATA'],
  ['missing source', data => delete data.documents[data.capture.pages[0].name], 'README-RENDER-DATA'],
  ['browser error', data => data.capture.pages[0].errors.push('Parse error'), 'README-RENDER-DATA'],
  ['default-open detail', data => data.capture.pages[0].closed.open = 1, 'README-RENDER-DATA'],
  ['expanded overflow', data => data.capture.pages[0].expanded.pageOverflow = 30, 'README-RENDER-OVERFLOW'],
  ['escaping diagram', data => data.capture.pages[0].diagrams[0].width = 1200, 'README-RENDER-OVERFLOW'],
  ['small label', data => data.capture.pages[0].diagrams[0].labels[0].font = 12, 'README-RENDER-TEXT'],
  ['nonfinite label', data => data.capture.pages[0].diagrams[0].labels[0].font = NaN, 'README-RENDER-TEXT'],
  ['clipped label', data => data.capture.pages[0].diagrams[0].labels[0].right = 700, 'README-RENDER-CLIP'],
  ['missing label geometry', data => delete data.capture.pages[0].diagrams[0].labels[0].left, 'README-RENDER-CLIP'],
  ['mismatched source label', data => data.capture.pages[0].diagrams[0].labels[0].text = 'Unrelated source', 'README-RENDER-SOURCE'],
  ['missing diagram', data => data.capture.pages[0].diagrams.pop(), 'README-RENDER-DATA'],
  ['missing node', data => data.capture.pages[0].diagrams[0].nodes = 3, 'README-RENDER-DATA'],
  ['missing table', data => data.capture.pages[0].tables = [], 'README-RENDER-DATA'],
  ['wide table', data => data.capture.pages[0].tables[0].width = 1200, 'README-RENDER-TABLE'],
  ['clipped cell', data => data.capture.pages[0].tables[0].cells[0].overflow = 3, 'README-RENDER-TABLE'],
  ['missing diagram overflow', data => delete data.capture.pages[0].diagrams[0].overflow, 'README-RENDER-OVERFLOW'],
  ['malformed desktop view', data => data.capture.pages[0] = null, 'README-RENDER-DATA'],
  ['malformed diagram', data => data.capture.pages[0].diagrams[0] = null, 'README-RENDER-DATA'],
  ['malformed label', data => data.capture.pages[0].diagrams[0].labels[0] = null, 'README-RENDER-DATA'],
  ['malformed table', data => data.capture.pages[0].tables[0] = null, 'README-RENDER-DATA'],
  ['malformed cell', data => data.capture.pages[0].tables[0].cells[0] = null, 'README-RENDER-TABLE']
];
for (const [name, change, code] of controls) test(`rejects ${name} with constructive owned guidance`, () => {
  const data = fixture(); change(data);
  const result = reviewReadmeRendering(data), finding = result.findings.find(f => f.code === code);
  assert.equal(result.status, 'FAILED');
  assert.ok(finding, JSON.stringify(result));
  assert.match(finding.repair, /\S/);
  assert.match(finding.owner, /#module-diagram-rendering$/);
});

test('source inventory ignores commented and fenced Mermaid examples', () => {
  const data = fixture(), name = data.capture.pages[0].name;
  data.documents[name] += '\n<!--\n```mermaid\nflowchart LR\nFake["Ignored"]\n```\n-->\n````text\n```mermaid\nFake["Ignored"]\n```\n````\n';
  bindIdentity(data);
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
});

test('a real source label change requires new browser evidence', () => {
  const data = fixture(), name = data.capture.pages[0].name;
  data.documents[name] = data.documents[name].replace('Provider', 'Adapter');
  assert.ok(reviewReadmeRendering(data).findings.some(f => f.code === 'README-RENDER-SOURCE'));
  for (const page of data.capture.pages.filter(page => page.name === name)) page.diagrams[0].labels[1].text = 'Adapter';
  bindIdentity(data);
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
});

test('accepts the real one-pixel collapsed-border measurement without hiding overflow', () => {
  const data = fixture();
  data.capture.pages[0].tables[0].width = 573.9375;
  data.capture.pages[0].tables[0].overflow = -1;
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
  data.capture.pages[0].tables[0].overflow = 2;
  assert.ok(reviewReadmeRendering(data).findings.some(f => f.code === 'README-RENDER-TABLE'));
});

test('rejects an impossible negative table delta beyond border rounding', () => {
  const data = fixture();
  data.capture.pages[0].tables[0].overflow = -2;
  assert.ok(reviewReadmeRendering(data).findings.some(f => f.code === 'README-RENDER-TABLE'));
});

const identityControls = [
  ['legacy capture schema', data => delete data.capture.schemaVersion],
  ['legacy input schema', data => delete data.inputs.schemaVersion],
  ['different input manifest', data => data.capture.inputsSha256 = sha('old inputs')],
  ['different renderer', data => data.capture.rendererSha256 = sha('old renderer')],
  ['duplicate renderer asset', data => data.inputs.assets.push(structuredClone(data.inputs.assets[0]))],
  ['different captured Markdown', data => data.capture.pages[0].sourceSha256 = sha('old source')],
  ['different captured HTML', data => data.capture.pages[0].htmlSha256 = sha('old HTML')],
  ['different loaded DOM source', data => data.capture.pages[0].domSourceSha256 = sha('wrong document')],
  ['unbound input digest', data => delete data.inputsSha256]
];
for (const [name, change] of identityControls) test(`rejects ${name} without relabelling historical evidence`, () => {
  const data = fixture(); change(data);
  const result = reviewReadmeRendering(data), issue = result.findings.find(f => f.code === 'README-RENDER-IDENTITY');
  assert.equal(result.status, 'FAILED'); assert.ok(issue);
  assert.match(issue.repair, /fresh schema-2 browser evidence/);
  assert.match(issue.observed, /expected|captured|capture|inputs/);
});

test('a changed relationship with identical labels rejects stale geometry until recaptured', () => {
  const data = fixture(), name = data.capture.pages[0].name;
  data.documents[name] = data.documents[name].replace('B --> C', 'B -.-> C');
  const source = data.inputs.pages.find(page => `${page.edition}-${page.module}` === name);
  source.sourceSha256 = sha(data.documents[name]);
  const stale = reviewReadmeRendering(data);
  assert.equal(stale.status, 'FAILED');
  assert.ok(stale.findings.some(f => f.code === 'README-RENDER-IDENTITY'));
  assert.equal(stale.findings.some(f => f.code === 'README-RENDER-SOURCE'), false, 'Unchanged labels alone cannot detect this relationship change.');
  bindIdentity(data);
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
});

test('table and label findings expose exact location and measured values', () => {
  const data = fixture();
  data.capture.pages[0].tables[0].cells[0].overflow = 17;
  data.capture.pages[0].diagrams[0].labels[1].right = 700;
  const result = reviewReadmeRendering(data);
  assert.ok(result.findings.some(f => f.subject.endsWith('/table-1/cell-1') && f.observed.includes('overflow=17') && f.observed.includes('width=300')));
  assert.ok(result.findings.some(f => f.subject.endsWith('/diagram-1/label-2') && f.observed.includes('right=700') && f.observed.includes('Provider')));
});

for (const [name, change] of [['missing package anchor', page => page.closed.packageAnchors = 0], ['exposed package notes', page => page.closed.packageNotesOpen = true]]) test(`rejects ${name} in the actual closed-state measurement`, () => {
  const data = fixture(); change(data.capture.pages[0]);
  assert.ok(reviewReadmeRendering(data).findings.some(f => f.code === 'README-RENDER-DATA' && f.observed.includes('Verification-package disclosure')));
});

function diskFixture(callback) {
  const base = path.resolve(process.env.ATF_README_TEST_ROOT || path.join(os.tmpdir(), 'atf-readme-components'));
  fs.mkdirSync(base, { recursive: true });
  const root = fs.mkdtempSync(path.join(base, 'capture-'));
  try {
    const data = fixture();
    for (const asset of data.inputs.assets) { asset.path = path.join(root, asset.name); fs.writeFileSync(asset.path, asset.name); asset.sha256 = sha(fs.readFileSync(asset.path)); }
    for (const page of data.inputs.pages) {
      const name = `${page.edition}-${page.module}`; page.html = name + '.html';
      fs.writeFileSync(path.join(root, name + '.md'), data.documents[name]);
      fs.writeFileSync(path.join(root, page.html), `<html lang="en"><body>${name}</body></html>`);
      page.htmlSha256 = sha(fs.readFileSync(path.join(root, page.html)));
    }
    bindIdentity(data);
    const inputs = path.join(root, 'inputs.json'), capture = path.join(root, 'capture.json'), output = path.join(root, 'review.json');
    fs.writeFileSync(inputs, JSON.stringify(data.inputs));
    data.capture.inputsSha256 = sha(fs.readFileSync(inputs));
    fs.writeFileSync(capture, JSON.stringify(data.capture));
    const run = args => {
      const result = spawnSync(process.execPath, [fileURLToPath(new URL('./readme-rendering.mjs', import.meta.url)), ...args], { encoding: 'utf8', windowsHide: true });
      assert.equal(result.error, undefined);
      return { ...result, report: JSON.parse(result.stdout) };
    };
    callback({ root, data, inputs, capture, output, run, args: ['--inputs', inputs, '--capture', capture, '--out', output] });
  } finally {
    const resolved = fs.realpathSync(root), boundary = fs.realpathSync(base);
    assert.ok(resolved.startsWith(boundary + path.sep) && path.basename(resolved).startsWith('capture-'));
    fs.rmSync(resolved, { recursive: true });
  }
}

test('CLI accepts exact files and keeps input/capture digests in its immutable report', () => diskFixture(({ inputs, capture, output, run, args }) => {
  const result = run(args); assert.equal(result.status, 0); assert.equal(result.report.status, 'PASSED');
  assert.equal(result.report.inputSha256, sha(fs.readFileSync(inputs))); assert.equal(result.report.captureSha256, sha(fs.readFileSync(capture)));
  assert.deepEqual(JSON.parse(fs.readFileSync(output, 'utf8')), result.report);
}));

for (const [name, change] of [
  ['malformed JSON', context => fs.writeFileSync(context.inputs, '{bad')],
  ['changed source bytes', context => fs.appendFileSync(path.join(context.root, 'EN-atf-core.md'), '\nChanged.')],
  ['changed HTML bytes', context => fs.appendFileSync(path.join(context.root, 'EN-atf-core.html'), 'Changed.')],
  ['changed pinned asset', context => fs.appendFileSync(context.data.inputs.assets[0].path, 'Changed.')],
  ['unsafe reader name', context => { context.data.inputs.pages[0].html = '../escape.html'; fs.writeFileSync(context.inputs, JSON.stringify(context.data.inputs)); }]
]) test(`CLI diagnoses ${name} with an owner and real repair guidance`, () => diskFixture(context => {
  change(context); const result = context.run(context.args);
  assert.equal(result.status, 1); assert.equal(result.report.status, 'FAILED');
  assert.equal(result.report.findings[0].code, 'README-RENDER-INPUT'); assert.match(result.report.findings[0].repair, /Correct the named/); assert.equal(result.stderr, '');
}));

test('CLI rejects duplicate/unknown flags and preserves an existing output byte-for-byte', () => diskFixture(({ output, run, args }) => {
  for (const bad of [['--unknown', 'value'], [...args, '--inputs', 'other'], ['--inputs']]) {
    const result = run(bad); assert.equal(result.status, 1); assert.equal(result.report.findings[0].code, 'README-RENDER-INPUT');
  }
  // Invalid invocations may have created a failed result; preserve it before checking the overwrite boundary.
  const before = fs.existsSync(output) ? fs.readFileSync(output) : Buffer.from('Original failed result.');
  if (!fs.existsSync(output)) fs.writeFileSync(output, before);
  const result = run(args); assert.equal(result.status, 1); assert.equal(result.report.findings[0].code, 'README-RENDER-OUTPUT');
  assert.deepEqual(fs.readFileSync(output), before);
}));
