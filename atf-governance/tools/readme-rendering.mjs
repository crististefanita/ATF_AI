// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../tools/governance/common-tools.mjs';
const common=await loadCommonTools('atf-governance/tools/readme-rendering.mjs');
export const {rendererFingerprint,reviewReadmeRendering}=common;
if(process.argv[1]&&new URL(import.meta.url).pathname===new URL((await import('node:url')).pathToFileURL((await import('node:path')).resolve(process.argv[1]))).pathname)common.runCli();
