var capacitorAssetManager = (function (exports, core) {
    'use strict';

    /**
     * @since 7.0.0
     */
    exports.Encoding = void 0;
    (function (Encoding) {
        /**
         * @since 7.0.0
         */
        Encoding["Base64"] = "base64";
        /**
         * @since 7.0.0
         */
        Encoding["Utf8"] = "utf8";
    })(exports.Encoding || (exports.Encoding = {}));

    const AssetManager = core.registerPlugin('AssetManager', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.AssetManagerWeb()),
    });

    class AssetManagerWeb extends core.WebPlugin {
        async copy(_options) {
            throw this.createUnimplementedError();
        }
        async list(_options) {
            throw this.createUnimplementedError();
        }
        async read(_options) {
            throw this.createUnimplementedError();
        }
        createUnimplementedError() {
            return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        AssetManagerWeb: AssetManagerWeb
    });

    exports.AssetManager = AssetManager;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
