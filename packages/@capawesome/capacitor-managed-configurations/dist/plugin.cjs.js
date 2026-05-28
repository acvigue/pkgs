'use strict';

var core = require('@capacitor/core');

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
//# sourceMappingURL=plugin.cjs.js.map
