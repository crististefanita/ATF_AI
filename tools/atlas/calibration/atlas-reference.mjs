// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/calibration/atlas-reference.mjs');
export const {referenceProfile,referencePresentationProjection,referenceBusinessText,renderReferenceScores,renderReferenceRationale,renderPrimaryProof}=common;
