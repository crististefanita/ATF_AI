// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../../tools/governance/common-tools.mjs';
const common=await loadCommonTools('atf-atlas/governance/diagrams/diagram-layout.mjs');
export const {layoutFittedDiagram,reviewFittedDiagramMetrics,reviewDiagramSpacing,reviewLabelSurfaces,reviewForeignLabelRoutes}=common;
