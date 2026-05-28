import { WebPlugin } from '@capacitor/core';
export class PrinterWeb extends WebPlugin {
    async printBase64(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async printFile(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async printHtml(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async printPdf(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async printWebView(_options) {
        window.print();
    }
}
//# sourceMappingURL=web.js.map