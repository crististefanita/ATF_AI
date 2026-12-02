import fs from 'node:fs';
import path from 'node:path';
import {validateLocalExtent} from './local-extent.mjs';

/** Checks selected Extent readers. The test runner owns evidence under runs. */
export function validateExtentPublication({artifactRoot}) {
  const fail = (observed, meaning) => { throw new Error('ARTIFACT-PUBLICATION\nObserved: ' + observed
    + '\nFailure meaning: ' + meaning
    + '\nRepair hint: Keep only Extent readers and their required assets under reports/current. Preserve native test and tool evidence in its run bundle. Keep Atlas and review history in the external evidence archive.'
    + '\nOwner: artifacts/README.md#ownership\nRecheck: node tools/collect-artifacts.mjs --check-layout <artifact-root>'); };
  if (typeof artifactRoot !== 'string' || !artifactRoot) fail('<artifact-root>', 'Supply an existing artifact root.');
  const root = path.resolve(artifactRoot), readers = [], assets = [], requiredAssets = new Set();
  const publishedMarkup = html => html.replace(/<!--[\s\S]*?(?:-->|$)|<(script|style)\b[^>]*>[\s\S]*?<\/\1\s*>/gi, '');
  const inside = file => file.startsWith(root + path.sep);
  const entries = relative => {
    const directory = path.join(root, relative);
    if (!fs.existsSync(directory) || fs.lstatSync(directory).isSymbolicLink() || !fs.statSync(directory).isDirectory()) fail(relative || '.', 'Use an ordinary directory without links.');
    return fs.readdirSync(directory, {withFileTypes:true});
  };
  const regular = relative => {
    const file = path.join(root, relative);
    if (!fs.existsSync(file) || fs.lstatSync(file).isSymbolicLink() || !fs.statSync(file).isFile()) fail(relative, 'Use an existing ordinary file without links.');
    return file;
  };
  const owner = (relative, allowed) => {
    for (const entry of entries(relative)) if (!allowed.includes(entry.name) || entry.isSymbolicLink()) fail(path.join(relative, entry.name), 'This output does not belong to the Extent publication.');
  };
  owner('', ['README.md', 'reports', 'runs']); regular('README.md');
  const runs = path.join(root, 'runs');
  if (fs.existsSync(runs) && !fs.lstatSync(runs).isDirectory()) fail('runs', 'Use an ordinary directory for generated run evidence.');
  owner('reports', ['README.md', 'current', 'local']); regular('reports/README.md');
  const local = path.join(root, 'reports/local');
  const selectedLocal = fs.existsSync(local) ? validateLocalExtent({publicationRoot:local}) : null;
  const current = path.join(root, 'reports/current');
  if (!fs.existsSync(current)) return selectedLocal
    ? {status:'LOCAL_EXTENT', reports:1, assets:selectedLocal.assets}
    : {status:'SOURCE_ONLY', reports:0, assets:0};
  regular('reports/current/index.html');
  const walk = relative => {
    for (const entry of entries(relative)) {
      const location = path.join(relative, entry.name);
      if (entry.isSymbolicLink()) fail(location, 'Publication paths cannot contain links.');
      if (entry.isDirectory()) {
        if (!/^[a-z0-9][a-z0-9_-]*$/i.test(entry.name) || /^(?:target|runs|history|archive|temp|tmp|atlas|reviews)$/i.test(entry.name)) fail(location, 'Use subject directories; historical, Atlas and temporary trees stay external.');
        walk(location); continue;
      }
      regular(location);
      if (relative === 'reports/current' && entry.name === 'index.html') continue;
      if (entry.name === 'ExtentReport.html') {
        const html = fs.readFileSync(path.join(root, location), 'utf8');
        const markup = publishedMarkup(html);
        if (!/<div\b[^>]*class=["'][^"']*\btest-view\b/i.test(markup)
            || !/<(?:div|ul)\b[^>]*class=["'][^"']*\btest-list\b/i.test(markup)) fail(location, 'The selected HTML must contain published Extent test views, not marker text inside scripts or comments.');
        const resourceMarkup = html.replace(/<!--[\s\S]*?(?:-->|$)|(<(script|style)\b[^>]*>)[\s\S]*?<\/\2\s*>/gi,
          (_, opening, tag) => opening ? opening + '</' + tag + '>' : '');
        const readerRoot = path.dirname(path.join(root, location));
        for (const match of resourceMarkup.matchAll(/\b(src|href)=(["'])(.*?)\2/gi)) {
          const href = match[3]; if (!href || /^(?:[a-z][a-z0-9+.-]*:|\/\/|#)/i.test(href)) continue;
          let decoded;try { decoded = decodeURIComponent(href.split(/[?#]/, 1)[0]); } catch { fail(location, 'An asset reference has invalid URL encoding.'); }
          const resource = path.resolve(readerRoot, decoded);
          if (!inside(resource) || !fs.existsSync(resource) || !fs.statSync(resource).isFile()) fail(location, 'A required local report asset is missing or escapes the publication.');
          if (path.relative(root, resource).split(path.sep)[0].toLowerCase() === 'runs') fail(location, 'Selected readers must be independent of generated run files.');
          const asset = match[1].toLowerCase() === 'src' || /\.(?:png|jpe?g|gif|webp|svg|css|js|woff2?|ttf)$/i.test(resource);
          if (asset && !resource.startsWith(readerRoot + path.sep)) fail(location, 'Local assets must belong to this reader; another report cannot supply its image, script or stylesheet.');
          requiredAssets.add(resource);
        }
        readers.push(location);continue;
      }
      if (location.split(path.sep).includes('assets') && /\.(?:png|jpe?g|gif|webp|svg|css|js|woff2?|ttf)$/i.test(entry.name)) {assets.push(location);continue;}
      fail(location, 'Only ExtentReport.html, its required assets and the current index belong here.');
    }
  };
  walk('reports/current');
  if (!readers.length) fail('reports/current', 'An empty publication is not a report; omit current until readers are selected.');
  for (const asset of assets) if (!requiredAssets.has(path.join(root, asset))
      || !readers.some(reader => asset.startsWith(path.dirname(reader) + path.sep))) fail(asset, 'Assets must be required by a selected reader.');
  const index = publishedMarkup(fs.readFileSync(path.join(current, 'index.html'), 'utf8'));
  const links = new Set([...index.matchAll(/<a\b[^>]*\bhref=(["'])(.*?)\1/gi)].map(match=>match[2]));
  for (const reader of readers) {
    const href = path.relative(current, path.join(root, reader)).split(path.sep).map(encodeURIComponent).join('/');
    if (!links.has(href)) fail(reader, 'The current index must visibly link every selected reader.');
  }
  return {status:'EXTENT_ONLY', reports:readers.length + (selectedLocal ? 1 : 0), assets:assets.length + (selectedLocal?.assets ?? 0)};
}
