// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/publication/atlas-diagnostics.mjs');
export const {AtlasGovernanceError,atlasFailure,requireAtlas,parseAtlasJson}=common;
