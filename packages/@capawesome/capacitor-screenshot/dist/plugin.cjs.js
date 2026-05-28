'use strict';

var core = require('@capacitor/core');
var html2canvas = require('html2canvas');

const Screenshot = core.registerPlugin('Screenshot', {
    web: () => Promise.resolve().then(function () { return web; }).then(m => new m.ScreenshotWeb()),
});

class ScreenshotWeb extends core.WebPlugin {
    async take() {
        const canvas = await html2canvas(document.body);
        return { uri: canvas.toDataURL() };
    }
}

var web = /*#__PURE__*/Object.freeze({
    __proto__: null,
    ScreenshotWeb: ScreenshotWeb
});

exports.Screenshot = Screenshot;
//# sourceMappingURL=plugin.cjs.js.map
