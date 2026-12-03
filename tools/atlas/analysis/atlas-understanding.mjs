// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/analysis/atlas-understanding.mjs');
export const {understandingFacets,validateAtlasOrigins,validateCurrentUnderstandingProfiles,reviewAtlasAssessment,validateAtlasUnderstanding}=common;
