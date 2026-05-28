import type { ICloudinaryUtils, UploadResourceAsBlobOptions, DownloadResourceAsBlobOptions, DownloadResourceAsBlobResult, UploadResourceAsBlobResult } from './definitions';
export declare class CloudinaryUtils implements ICloudinaryUtils {
    uploadResourceAsBlob(options: UploadResourceAsBlobOptions): Promise<UploadResourceAsBlobResult>;
    downloadResourceAsBlob(options: DownloadResourceAsBlobOptions): Promise<DownloadResourceAsBlobResult>;
    private uploadResourceChunk;
    private generateUniqueId;
}
