// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../../governance/common-tools.mjs';
const common=await loadCommonTools('tools/atlas/reader/atlas-reader.mjs');
export const {businessSections,readerComparisonProjection,readerCaptureProjection,inspectBusinessReaderHtml,validateBusinessReader,renderBusinessReader}=common;
