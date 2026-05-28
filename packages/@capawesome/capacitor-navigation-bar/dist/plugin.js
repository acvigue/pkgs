var capacitorNavigationBar = (function (exports, core) {
    'use strict';

    /// <reference types="@capacitor/cli" />
    /**
     * @since 8.0.0
     */
    exports.Style = void 0;
    (function (Style) {
        /**
         * Light icons on a dark background.
         *
         * @since 8.0.0
         */
        Style["Dark"] = "DARK";
        /**
         * Resolved from the current device appearance.
         *
         * @since 8.0.0
         */
        Style["Default"] = "DEFAULT";
        /**
         * Dark icons on a light background.
         *
         * @since 8.0.0
         */
        Style["Light"] = "LIGHT";
    })(exports.Style || (exports.Style = {}));

    const NavigationBar = core.registerPlugin('NavigationBar', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.NavigationBarWeb()),
    });

    class NavigationBarWeb extends core.WebPlugin {
        async getColor() {
            throw this.createUnimplementedError();
        }
        async getStyle() {
            throw this.createUnimplementedError();
        }
        async hide() {
            throw this.createUnimplementedError();
        }
        async setColor(_options) {
            throw this.createUnimplementedError();
        }
        async setStyle(_options) {
            throw this.createUnimplementedError();
        }
        async show() {
            throw this.createUnimplementedError();
        }
        createUnimplementedError() {
            return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        NavigationBarWeb: NavigationBarWeb
    });

    exports.NavigationBar = NavigationBar;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
