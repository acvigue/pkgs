var capacitorPrinter = (function (exports, core) {
    'use strict';

    const Printer = core.registerPlugin('Printer', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.PrinterWeb()),
    });

    class PrinterWeb extends core.WebPlugin {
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

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        PrinterWeb: PrinterWeb
    });

    exports.Printer = Printer;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
