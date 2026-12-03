// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/analysis/atlas-behavior.mjs');
export const {analyzeDirectedBehavior,validateAtlasBehavior}=common;
