import {loadCommonTools} from './common-tools.mjs';

const shared = await loadCommonTools('tools/governance/project-references.mjs');
export const checkProjectDocumentation = shared.checkProjectDocumentation;
export const checkProjectReferences = shared.checkProjectReferences;
export const decideProjectReference = shared.decideProjectReference;
export const projectDependencies = shared.projectDependencies;
export const unqualifiedLibraryPairs = shared.unqualifiedLibraryPairs;
