import { WebPlugin } from '@capacitor/core';
import type { GetCurrentOrientationResult, LockOptions, ScreenOrientationPlugin } from './definitions';
export declare class ScreenOrientationWeb extends WebPlugin implements ScreenOrientationPlugin {
    private readonly isSupported;
    constructor();
    lock(options: LockOptions): Promise<void>;
    unlock(): Promise<void>;
    getCurrentOrientation(): Promise<GetCurrentOrientationResult>;
    private handleOrientationChange;
    private throwUnsupportedError;
}
