import { WebPlugin } from '@capacitor/core';
import type { ShareTargetPlugin } from './definitions';
export declare class ShareTargetWeb extends WebPlugin implements ShareTargetPlugin {
    constructor();
    private initializeShareTarget;
    private handleGetShareTarget;
}
