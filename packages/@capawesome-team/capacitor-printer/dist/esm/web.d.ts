import { WebPlugin } from '@capacitor/core';
import type { PrintHtmlOptions, PrintOptions, PrintPdfOptions, PrinterPlugin, PrintBase64Options, PrintFileOptions } from './definitions';
export declare class PrinterWeb extends WebPlugin implements PrinterPlugin {
    printBase64(_options: PrintBase64Options): Promise<void>;
    printFile(_options: PrintFileOptions): Promise<void>;
    printHtml(_options: PrintHtmlOptions): Promise<void>;
    printPdf(_options: PrintPdfOptions): Promise<void>;
    printWebView(_options?: PrintOptions | undefined): Promise<void>;
}
