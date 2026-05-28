import { WebPlugin } from '@capacitor/core';
import type { GetOptions, GetResult, ManagedConfigurationsPlugin } from './definitions';
export declare class ManagedConfigurationsWeb extends WebPlugin implements ManagedConfigurationsPlugin {
    getString(_options: GetOptions): Promise<GetResult<string>>;
    getNumber(_options: GetOptions): Promise<GetResult<number>>;
    getBoolean(_options: GetOptions): Promise<GetResult<boolean>>;
}
