// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {loadCommonTools} from './governance/common-tools.mjs';
import {validateExtentPublication} from './publication/extent-publication.mjs';
import {validateExtentLayout} from './publication/local-extent.mjs';
const common=await loadCommonTools('tools/collect-artifacts.mjs');
export const {artifactKinds,validateArtifactPublication,collectArtifacts}=common;
if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  if (process.argv[2] !== '--check-layout') common.runCli();
  else try {
    if (process.argv.length !== 4) throw new Error('Use --check-layout <artifact-root> without collection options');
    const result = validateExtentLayout({artifactRoot:process.argv[3], validateCurrent:validateExtentPublication});
    process.stdout.write(JSON.stringify(result) + '\n');
  } catch (error) {
    process.stderr.write(error.message + '\n');
    process.exitCode = 1;
  }
}
