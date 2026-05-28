var capacitorManagedConfigurations = (function (exports, core) {
    'use strict';

    const ManagedConfigurations = core.registerPlugin('ManagedConfigurations', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.ManagedConfigurationsWeb()),
    });

    class ManagedConfigurationsWeb extends core.WebPlugin {
        async getString(_options) {
            throw new Error('Not available on web.');
        }
        async getNumber(_options) {
            throw new Error('Not available on web.');
        }
        async getBoolean(_options) {
            throw new Error('Not available on web.');
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        ManagedConfigurationsWeb: ManagedConfigurationsWeb
    });

    exports.ManagedConfigurations = ManagedConfigurations;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
