// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/analysis/atlas-knowledge.mjs');
export const {ATLAS_MANDATORY_KNOWLEDGE_IDS,validateAtlasKnowledge,loadAtlasKnowledge,retrieveAtlasKnowledge,verifyAtlasKnowledgeArchive}=common;
