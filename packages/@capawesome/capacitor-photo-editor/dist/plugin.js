var capacitorPhotoEditor = (function (exports, core) {
    'use strict';

    const PhotoEditor = core.registerPlugin('PhotoEditor', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.PhotoEditorWeb()),
    });

    class PhotoEditorWeb extends core.WebPlugin {
        async editPhoto(_options) {
            throw new Error('Not available on web.');
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        PhotoEditorWeb: PhotoEditorWeb
    });

    exports.PhotoEditor = PhotoEditor;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
