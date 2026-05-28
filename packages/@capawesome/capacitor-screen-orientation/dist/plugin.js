var capacitorScreenOrientation = (function (exports, core) {
    'use strict';

    exports.OrientationType = void 0;
    (function (OrientationType) {
        /**
         * The orientation is either landscape-primary or landscape-secondary.
         */
        OrientationType["LANDSCAPE"] = "landscape";
        /**
         * The orientation is in the primary landscape mode.
         */
        OrientationType["LANDSCAPE_PRIMARY"] = "landscape-primary";
        /**
         * The orientation is in the secondary landscape mode.
         */
        OrientationType["LANDSCAPE_SECONDARY"] = "landscape-secondary";
        /**
         * The orientation is either portrait-primary or portrait-secondary.
         */
        OrientationType["PORTRAIT"] = "portrait";
        /**
         * The orientation is in the primary portrait mode.
         */
        OrientationType["PORTRAIT_PRIMARY"] = "portrait-primary";
        /**
         * The orientation is in the secondary portrait mode.
         */
        OrientationType["PORTRAIT_SECONDARY"] = "portrait-secondary";
    })(exports.OrientationType || (exports.OrientationType = {}));

    const ScreenOrientation = core.registerPlugin('ScreenOrientation', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.ScreenOrientationWeb()),
    });

    class ScreenOrientationWeb extends core.WebPlugin {
        constructor() {
            super();
            this.handleOrientationChange = async () => {
                const result = await this.getCurrentOrientation();
                const changeEvent = {
                    type: result.type,
                };
                this.notifyListeners('screenOrientationChange', changeEvent);
            };
            try {
                this.isSupported = 'orientation' in screen;
            }
            catch (_a) {
                this.isSupported = false;
            }
            if (this.isSupported) {
                screen.orientation.addEventListener('change', this.handleOrientationChange);
            }
        }
        async lock(options) {
            var _a;
            if (!this.isSupported) {
                this.throwUnsupportedError();
            }
            const type = (_a = options === null || options === void 0 ? void 0 : options.type) !== null && _a !== void 0 ? _a : screen.orientation.type;
            await screen.orientation.lock(type);
        }
        async unlock() {
            if (!this.isSupported) {
                this.throwUnsupportedError();
            }
            screen.orientation.unlock();
        }
        async getCurrentOrientation() {
            if (!this.isSupported) {
                this.throwUnsupportedError();
            }
            switch (screen.orientation.type) {
                case 'landscape-primary':
                    return { type: exports.OrientationType.LANDSCAPE_PRIMARY };
                case 'landscape-secondary':
                    return { type: exports.OrientationType.LANDSCAPE_SECONDARY };
                case 'portrait-secondary':
                    return { type: exports.OrientationType.PORTRAIT_SECONDARY };
                default:
                    return { type: exports.OrientationType.PORTRAIT_PRIMARY };
            }
        }
        throwUnsupportedError() {
            throw this.unavailable('Screen Orientation API not available in this browser.');
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        ScreenOrientationWeb: ScreenOrientationWeb
    });

    exports.ScreenOrientation = ScreenOrientation;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
