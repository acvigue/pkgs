import { WebPlugin } from '@capacitor/core';
import type { FormbricksPlugin, SetAttributeOptions, SetAttributesOptions, SetLanguageOptions, SetUserIdOptions, SetupOptions, TrackOptions } from './definitions';
export declare class FormbricksWeb extends WebPlugin implements FormbricksPlugin {
    logout(): Promise<void>;
    setAttribute(options: SetAttributeOptions): Promise<void>;
    setAttributes(options: SetAttributesOptions): Promise<void>;
    setLanguage(options: SetLanguageOptions): Promise<void>;
    setUserId(options: SetUserIdOptions): Promise<void>;
    setup(options: SetupOptions): Promise<void>;
    track(options: TrackOptions): Promise<void>;
}
