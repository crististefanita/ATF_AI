// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/reader/atlas-presentation.mjs');
export const {tableColumns,presentationTable,presentationMarkdown,graphLegend,atlasLayoutProbe,reviewAtlasLayout,validateAtlasLayout}=common;
