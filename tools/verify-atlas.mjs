// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from './governance/common-tools.mjs';
const common=await loadCommonTools('tools/verify-atlas.mjs');
export const {validateAtlasCaptureDeclaration,surefireSummary,nodeTestSummary,verifyAtlas}=common;
if(process.argv[1]&&new URL(import.meta.url).pathname===new URL((await import('node:url')).pathToFileURL((await import('node:path')).resolve(process.argv[1]))).pathname)common.runCli();
