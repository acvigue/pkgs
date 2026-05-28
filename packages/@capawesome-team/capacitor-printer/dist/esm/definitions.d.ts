export interface PrinterPlugin {
    /**
     * Present the printing user interface to print files encoded as base64 strings.
     *
     * **Attention**: Large files can lead to app crashes. It's therefore recommended to use the `printFile` method instead.
     *
     * Only available on Android and iOS.
     *
     * @since 7.1.0
     */
    printBase64(options: PrintBase64Options): Promise<void>;
    /**
     * Present the printing user interface to print files.
     *
     * Only available on Android and iOS.
     *
     * @since 7.1.0
     */
    printFile(options: PrintFileOptions): Promise<void>;
    /**
     * Present the printing user interface to print a html document.
     *
     * Only available on Android and iOS.
     *
     * @since 5.0.0
     */
    printHtml(options: PrintHtmlOptions): Promise<void>;
    /**
     * Present the printing user interface to print a pdf document.
     *
     * Only available on Android and iOS.
     *
     * @since 5.1.0
     */
    printPdf(options: PrintPdfOptions): Promise<void>;
    /**
     * Present the printing user interface to print the web view content.
     *
     * You can use a print style sheet to customize the print
     * output (see https://developer.mozilla.org/en-US/docs/Web/CSS/CSS_media_queries/Printing).
     *
     * @since 5.0.0
     */
    printWebView(options?: PrintWebViewOptions): Promise<void>;
}
/**
 * @since 5.0.0
 */
export interface PrintOptions {
    /**
     * The name of the print job.
     *
     * @since 5.0.0
     * @default 'Document'
     */
    name?: string;
}
/**
 * @since 7.1.0
 */
export interface PrintBase64Options extends PrintOptions {
    /**
     * A valid base 64 encoded string.
     *
     * @since 7.1.0
     */
    data: string;
    /**
     * The mime type of the data.
     *
     * The following mime types are supported: `application/pdf`, `image/gif`, `image/heic`, `image/heif`, `image/jpeg`, `image/png`.
     *
     * @since 7.1.0
     * @example 'application/pdf'
     */
    mimeType: string;
}
/**
 * @since 7.1.0
 */
export interface PrintFileOptions extends PrintOptions {
    /**
     * The mime type of the file.
     *
     * Only available on Android.
     *
     * @since 7.1.0
     * @example 'application/pdf'
     */
    mimeType?: string;
    /**
     * The path to the file.
     *
     * @since 7.1.0
     * @example '/data/user/0/com.example.plugin/cache/1738315112070.pdf'
     */
    path: string;
}
/**
 * @since 5.0.0
 */
export interface PrintHtmlOptions extends PrintOptions {
    /**
     * The HTML content to print.
     *
     * @since 5.0.0
     */
    html: string;
}
/**
 * @since 5.1.0
 */
export interface PrintPdfOptions extends PrintOptions {
    /**
     * The path to the pdf document on the device.
     *
     * @since 5.1.0
     */
    path: string;
}
/**
 * @since 5.0.0
 */
export type PrintWebViewOptions = PrintOptions;
