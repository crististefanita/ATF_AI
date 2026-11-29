import test from 'node:test';
import assert from 'node:assert/strict';
import { reviewReadmeRendering } from './readme-rendering.mjs';

function fixture() {
  const modules = ['atf-core', 'atf-api', 'atf-playwright', 'atf-selenium', 'atf-reporting', 'atf-governance', 'atf-tests'];
  const inputs = { pages: [] }, capture = { browser: 'Controlled desktop component fixture', pages: [] }, documents = {};
  for (const module of modules) for (const edition of ['EN', 'RO']) {
    const name = `${edition}-${module}`;
    inputs.pages.push({ module, edition });
    documents[name] = '```mermaid\nflowchart LR\nA["Consumer"] --> B["Provider"]\nB --> C["Engine"]\nC --> D["Session"]\n```\n';
    for (const width of [1000, 1440]) capture.pages.push({ name, width, errors: [], closed: { details: 2, open: 0, pageOverflow: 0 }, expanded: { pageOverflow: 0, sections: [{ title: 'Overview' }] }, diagrams: [{ width: 600, height: 200, containerWidth: 900, overflow: 0, nodes: 4, labels: ['Consumer', 'Provider', 'Engine', 'Session'].map((text, index) => ({ text, font: 16, left: 10 + index * 100, right: 90 + index * 100, top: 20, bottom: 40 })) }], tables: [{ width: 800, overflow: 0, cells: [{ width: 300, height: 24, overflow: 0 }] }] });
  }
  return { inputs, capture, documents };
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
  assert.equal(reviewReadmeRendering(data).status, 'PASSED');
});

test('a real source label change requires new browser evidence', () => {
  const data = fixture(), name = data.capture.pages[0].name;
  data.documents[name] = data.documents[name].replace('Provider', 'Adapter');
  assert.ok(reviewReadmeRendering(data).findings.some(f => f.code === 'README-RENDER-SOURCE'));
  for (const page of data.capture.pages.filter(page => page.name === name)) page.diagrams[0].labels[1].text = 'Adapter';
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
