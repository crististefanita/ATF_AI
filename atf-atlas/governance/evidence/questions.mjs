// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../../tools/governance/common-tools.mjs';
const common=await loadCommonTools('atf-atlas/governance/evidence/questions.mjs');
export const {questionDispositions,reviewQuestionSources,questionProjection,questionHeading}=common;
