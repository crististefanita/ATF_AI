// Portable readers are admitted by the project-pinned Toolkit descriptor.
import {loadCommonTools} from '../governance/common-tools.mjs';

export const {readNodeTap, readSurefireXml} = await loadCommonTools('tools/evidence/native-test-reports.mjs');
