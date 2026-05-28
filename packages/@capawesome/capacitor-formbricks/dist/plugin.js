var capacitorFormbricks = (function (exports, core, formbricks) {
    'use strict';

    const Formbricks = core.registerPlugin('Formbricks', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.FormbricksWeb()),
    });

    class FormbricksWeb extends core.WebPlugin {
        async logout() {
            await formbricks.logout();
        }
        async setAttribute(options) {
            await formbricks.setAttribute(options.key, options.value);
        }
        async setAttributes(options) {
            await formbricks.setAttributes(options.attributes);
        }
        async setLanguage(options) {
            await formbricks.setLanguage(options.language);
        }
        async setUserId(options) {
            await formbricks.setUserId(options.userId);
        }
        async setup(options) {
            await formbricks.setup({
                appUrl: options.appUrl,
                environmentId: options.environmentId,
            });
        }
        async track(options) {
            await formbricks.track(options.action);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        FormbricksWeb: FormbricksWeb
    });

    exports.Formbricks = Formbricks;

    return exports;

})({}, capacitorExports, formbricks);
//# sourceMappingURL=plugin.js.map
