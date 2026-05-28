import { WebPlugin } from '@capacitor/core';
import type { AssetManagerPlugin, CopyOptions, ListOptions, ListResult, ReadOptions, ReadResult } from './definitions';
export declare class AssetManagerWeb extends WebPlugin implements AssetManagerPlugin {
    copy(_options: CopyOptions): Promise<void>;
    list(_options?: ListOptions): Promise<ListResult>;
    read(_options: ReadOptions): Promise<ReadResult>;
    private createUnimplementedError;
}
