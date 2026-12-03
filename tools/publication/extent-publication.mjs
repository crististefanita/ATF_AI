// Native project entrypoint; reusable algorithms belong to the pinned common tools artifact.
import {loadCommonTools} from '../governance/common-tools.mjs';
const common=await loadCommonTools('tools/publication/extent-publication.mjs');
export const {validateExtentPublication}=common;
