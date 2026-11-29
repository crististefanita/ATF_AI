import fs from 'node:fs';
import path from 'node:path';
import { createHash } from 'node:crypto';
import { pathToFileURL } from 'node:url';

const modules = ['atf-core', 'atf-api', 'atf-playwright', 'atf-selenium', 'atf-reporting', 'atf-governance', 'atf-tests'];
const names = modules.flatMap(module => ['EN', 'RO'].map(edition => `${edition}-${module}`));
const finite = value => typeof value === 'number' && Number.isFinite(value);
const normal = value => value.replace(/<[^>]*>/g, '').replace(/\s+/g, '');

function sourceDiagrams(source) {
  const graphs = [];
  let fence = null, graph = null, comment = false;
  for (const raw of source.split(/\r?\n/)) {
    const line = raw.trim();
    if (comment) { if (line.includes('-->')) comment = false; continue; }
    if (!fence && line.startsWith('<!--')) { comment = !line.includes('-->'); continue; }
    const marker = /^(`{3,}|~{3,})(.*)$/.exec(line);
    if (fence) {
      if (marker && marker[1][0] === fence[0] && marker[1].length >= fence.length && !marker[2].trim()) {
        if (graph) graphs.push(graph);
        fence = null; graph = null;
      } else if (graph && !line.startsWith('%%')) {
        for (const node of line.matchAll(/\b([A-Za-z_]\w*)\s*(?:\[|\{)\s*"([^"\r\n]+)"\s*(?:\]|\})/g)) graph.set(node[1], normal(node[2]));
      }
    } else if (marker) { fence = marker[1]; graph = marker[2].trim() === 'mermaid' ? new Map() : null; }
  }
  return graphs;
}

/** Browser measurements complement source policy; they do not establish business semantics. */
export function reviewReadmeRendering({ inputs, capture, documents }) {
  const findings = [];
  const add = (code, subject, observed, repair) => findings.push({ code, subject, observed, meaning: 'The captured module guide does not meet the declared desktop readability boundary.', repair, owner: 'docs/governance/Code_And_Documentation_Policy.md#module-diagram-rendering' });
  const invalid = (subject, observed) => add('README-RENDER-DATA', subject, observed, 'Capture all seven modules in EN and RO at both declared widths. Retain original source, HTML, browser result and renderer identities; do not substitute a passing summary for missing measurements.');
  if (!Array.isArray(inputs?.pages) || !Array.isArray(capture?.pages) || !capture.browser || !documents) {
    invalid('capture', 'Missing page inventory, browser identity or exact source documents.');
    return { status: 'FAILED', findings };
  }
  const declared = new Set();
  for (const page of inputs.pages) {
    if (!page || typeof page !== 'object') { invalid('inputs', 'Malformed source page.'); continue; }
    const name = `${page.edition}-${page.module}`;
    if (!names.includes(name) || declared.has(name) || typeof documents[name] !== 'string') invalid(name, 'Unexpected, duplicate or missing source document.');
    declared.add(name);
  }
  if (declared.size !== names.length || names.some(name => !declared.has(name))) invalid('inputs', 'Expected exactly 14 module/edition sources.');
  const seen = new Set();
  for (const page of capture.pages) {
    if (!page || typeof page !== 'object') { invalid('capture', 'Malformed desktop view.'); continue; }
    const subject = `${page.name}@${page.width}`, key = subject;
    if (!names.includes(page.name) || ![1000, 1440].includes(page.width) || seen.has(key)) invalid(subject, 'Unexpected or duplicate desktop view.');
    seen.add(key);
    if (!Array.isArray(page.errors) || page.errors.length || !finite(page.closed?.details) || page.closed.details < 1 || page.closed.open !== 0) invalid(subject, 'Browser errors or missing/default-open disclosures.');
    for (const [state, value] of [['closed', page.closed?.pageOverflow], ['expanded', page.expanded?.pageOverflow]]) {
      if (!finite(value) || value < 0 || value > 1) add('README-RENDER-OVERFLOW', subject, `${state} page overflow=${value}`, 'Shorten or reflow the offending content. Recapture the real closed and expanded states; hiding page overflow does not repair the source.');
    }
    if (!Array.isArray(page.expanded?.sections) || !page.expanded.sections.length) invalid(subject, 'Missing expanded section measurements.');
    const expected = sourceDiagrams(typeof documents[page.name] === 'string' ? documents[page.name] : '');
    if (!Array.isArray(page.diagrams) || !expected.length || page.diagrams.length !== expected.length) {
      invalid(subject, 'Rendered diagrams do not match the exact source inventory.');
    } else page.diagrams.forEach((diagram, index) => {
      const graph = `${subject}/diagram-${index + 1}`;
      if (!diagram || typeof diagram !== 'object') { invalid(graph, 'Malformed diagram geometry.'); return; }
      if (!finite(diagram.width) || !finite(diagram.height) || diagram.width <= 0 || diagram.height <= 0 || !finite(diagram.containerWidth) || diagram.width > diagram.containerWidth + 1 || diagram.containerWidth > page.width || !finite(diagram.overflow) || diagram.overflow < 0 || diagram.overflow > 1) add('README-RENDER-OVERFLOW', graph, 'Invalid or escaping diagram geometry.', 'Recapture the full visible SVG and its container. Repair the source layout without clipping or artificial expansion.');
      if (!Array.isArray(diagram.labels) || diagram.labels.length === 0 || diagram.nodes !== expected[index].size) invalid(graph, 'Missing labels or mismatched native node count.');
      const labels = Array.isArray(diagram.labels) ? diagram.labels : [];
      for (const text of expected[index].values()) if (!labels.some(label => label && typeof label.text === 'string' && normal(label.text) === text)) add('README-RENDER-SOURCE', graph, `Missing live source label: ${text}`, 'Render the exact reviewed Markdown and preserve every node meaning. Do not reuse screenshots or metrics from another source revision.');
      for (const label of labels) {
        if (!label || typeof label !== 'object') { invalid(graph, 'Malformed label geometry.'); continue; }
        if (typeof label.text !== 'string' || !label.text.trim() || !finite(label.font) || label.font < 12.99) add('README-RENDER-TEXT', graph, `Effective label size=${label.font}: ${label.text}`, 'Shorten the responsibility name, wrap at a word boundary or simplify the map. Keep the meaning in the legend; recapture at 1000 and 1440 with labels of at least 13 px.');
        if (!['left', 'right', 'top', 'bottom'].every(key => finite(label[key])) || label.left < -1 || label.top < -1 || label.right < label.left || label.bottom < label.top || label.right > diagram.width + 1 || label.bottom > diagram.height + 1) add('README-RENDER-CLIP', graph, `Clipped or unmeasured label: ${label.text}`, 'Retain the complete label and SVG bounds. Repair the real layout, then inspect the capture rather than masking the overflow.');
      }
    });
    if (!Array.isArray(page.tables) || !page.tables.length) invalid(subject, 'Missing expanded technology/owner tables.');
    else page.tables.forEach((table, index) => {
      if (!table || typeof table !== 'object') { invalid(subject, 'Malformed table geometry.'); return; }
      // Collapsed borders can make the integer scrollWidth-clientWidth delta -1 without any overflow.
      if (!finite(table.width) || table.width <= 0 || table.width > page.width - 24 || !finite(table.overflow) || table.overflow < -1 || table.overflow > 1 || !Array.isArray(table.cells) || !table.cells.length) add('README-RENDER-TABLE', `${subject}/table-${index + 1}`, 'Missing or escaping table geometry.', 'Open the real disclosure, balance concise columns and retain the measured table and cells.');
      for (const cell of Array.isArray(table.cells) ? table.cells : []) if (!cell || !finite(cell.width) || !finite(cell.height) || cell.width <= 0 || cell.height <= 0 || !finite(cell.overflow) || cell.overflow < -1 || cell.overflow > 1) add('README-RENDER-TABLE', `${subject}/table-${index + 1}`, 'Clipped or unmeasured cell.', 'Shorten the cell or move secondary explanation below the table. Recapture the expanded table.');
    });
  }
  for (const name of names) for (const width of [1000, 1440]) if (!seen.has(`${name}@${width}`)) invalid(`${name}@${width}`, 'Missing required desktop view.');
  return { status: findings.length ? 'FAILED' : 'PASSED', views: seen.size, findings };
}

if (process.argv[1] && import.meta.url === pathToFileURL(path.resolve(process.argv[1])).href) {
  const flags = new Map();
  for (let index = 2; index < process.argv.length; index += 2) flags.set(process.argv[index], process.argv[index + 1]);
  if (!['--inputs', '--capture', '--out'].every(key => flags.get(key))) throw new Error('Use --inputs <reader inputs.json> --capture <native capture.json> --out <new review.json>.');
  const inputFile = path.resolve(flags.get('--inputs')), inputRoot = path.dirname(inputFile), inputs = JSON.parse(fs.readFileSync(inputFile, 'utf8')), documents = {};
  const sha = bytes => createHash('sha256').update(bytes).digest('hex');
  for (const page of inputs.pages) {
    const name = `${page.edition}-${page.module}`;
    if (!names.includes(name) || page.html !== name + '.html') throw new Error('Unsafe or unowned reader source.');
    const bytes = fs.readFileSync(path.join(inputRoot, name + '.md')), html = fs.readFileSync(path.join(inputRoot, page.html));
    if (sha(bytes) !== page.sourceSha256 || sha(html) !== page.htmlSha256) throw new Error(`Reader source identity changed: ${name}`);
    documents[name] = bytes.toString('utf8');
  }
  const captureFile = path.resolve(flags.get('--capture')), result = reviewReadmeRendering({ inputs, capture: JSON.parse(fs.readFileSync(captureFile, 'utf8')), documents });
  fs.writeFileSync(flags.get('--out'), JSON.stringify({ ...result, inputSha256: sha(fs.readFileSync(inputFile)), captureSha256: sha(fs.readFileSync(captureFile)) }, null, 2) + '\n', { flag: 'wx' });
  console.log(JSON.stringify({ status: result.status, views: result.views, findings: result.findings.length }));
  process.exitCode = result.status === 'PASSED' ? 0 : 1;
}
