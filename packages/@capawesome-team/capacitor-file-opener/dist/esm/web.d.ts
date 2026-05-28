import { WebPlugin } from '@capacitor/core';
import type { FileOpenerPlugin, OpenFileOptions } from './definitions';
export declare class FileOpenerWeb extends WebPlugin implements FileOpenerPlugin {
    static readonly ERROR_BLOB_MISSING = "blob must be provided.";
    openFile(options: OpenFileOptions): Promise<void>;
}
