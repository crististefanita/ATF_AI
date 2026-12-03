// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools,projectToolProfile} from './governance/common-tools.mjs';
const common=await loadCommonTools('tools/verify-ui-e2e-audit.mjs');
export const {readSurefireUiResults,verifyUiE2eAudit}=common;
export const retainedUiE2eInventory=projectToolProfile.ui.inventory;
if(process.argv[1]&&new URL(import.meta.url).pathname===new URL((await import('node:url')).pathToFileURL((await import('node:path')).resolve(process.argv[1]))).pathname)common.runCli();
