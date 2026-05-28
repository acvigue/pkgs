import { WebPlugin } from '@capacitor/core';
import type { GetOptions, GetResult, KeysResult, RemoveOptions, SecurePreferencesPlugin, SetOptions } from './definitions';
export declare class SecurePreferencesWeb extends WebPlugin implements SecurePreferencesPlugin {
    clear(): Promise<void>;
    get({ key }: GetOptions): Promise<GetResult>;
    keys(): Promise<KeysResult>;
    remove({ key }: RemoveOptions): Promise<void>;
    set({ key, value }: SetOptions): Promise<void>;
}
