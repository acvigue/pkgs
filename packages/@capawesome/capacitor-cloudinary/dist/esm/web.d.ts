import { WebPlugin } from '@capacitor/core';
import type { CloudinaryPlugin, DownloadResourceOptions, DownloadResourceResult, InitializeOptions, UploadResourceOptions, UploadResourceResult } from './definitions';
export declare class CloudinaryWeb extends WebPlugin implements CloudinaryPlugin {
    static readonly ERROR_NOT_INITIALIZED = "Plugin is not initialized.";
    static readonly ERROR_FILE_MISSING = "blob must be provided.";
    private readonly cloudinaryUtils;
    private cloudName?;
    initialize(options: InitializeOptions): Promise<void>;
    uploadResource(options: UploadResourceOptions): Promise<UploadResourceResult>;
    downloadResource(options: DownloadResourceOptions): Promise<DownloadResourceResult>;
}
