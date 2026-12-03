// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../../tools/governance/common-tools.mjs';
const common=await loadCommonTools('atf-atlas/governance/evidence/reading.mjs');
export const {conciseProfile,reviewNarrativeRepetition,failureScopeLabel,readingProjection,referenceTable,renderReadingGuide,renderConfidenceReview,reviewConfidenceReview,reviewReaderFrame,renderCaseTable,reviewConciseReading,reviewConciseReadingPath,reviewPrimaryBand}=common;
