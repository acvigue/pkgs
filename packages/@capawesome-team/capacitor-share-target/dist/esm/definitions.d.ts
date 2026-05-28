import type { PluginListenerHandle } from '@capacitor/core';
export interface ShareTargetPlugin {
    /**
     * Called when a share is received.
     *
     * @since 0.1.0
     */
    addListener(eventName: 'shareReceived', listenerFunc: (event: ShareReceivedEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Remove all listeners for this plugin.
     *
     * @since 0.1.0
     */
    removeAllListeners(): Promise<void>;
}
/**
 * @since 0.2.0
 */
export interface SharedFile {
    /**
     * The mime type of the shared file.
     *
     * @since 0.2.0
     * @example "image/png"
     */
    mimeType?: string;
    /**
     * The name of the shared file with or without extension.
     *
     * @since 0.2.0
     * @example "image.png"
     * @example "document"
     */
    name?: string;
    /**
     * The URI of the shared file.
     *
     * On **Android** and **iOS**, this will contain the file paths or base64 encoded data URLs of the shared files.
     * On **Web**, this will contain cached file URLs that can be fetched directly.
     *
     * @since 0.2.0
     * @example ["file:///path/to/file1.png", "file:///path/to/file2.txt"]
     * @example ["data:image/png;base64,..."]
     * @example ["/_share-file/file-123", "/_share-file/file-456"]
     */
    uri: string;
}
/**
 * @since 0.1.0
 */
export interface ShareReceivedEvent {
    /**
     * The title of the shared content.
     *
     * @since 0.1.0
     * @example "Check this out!"
     */
    title: string;
    /**
     * The text content that was shared.
     *
     * @since 0.1.0
     * @example ["CapacitorJS website", "https://capacitorjs.com"]
     */
    texts?: string[];
    /**
     * The files that were shared.
     *
     * @since 0.2.0
     */
    files?: SharedFile[];
}
