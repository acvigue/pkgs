var capacitorSecurePreferences = (function (exports, core) {
    'use strict';

    const SecurePreferences = core.registerPlugin('SecurePreferences', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.SecurePreferencesWeb()),
    });

    class SecurePreferencesWeb extends core.WebPlugin {
        async clear() {
            localStorage.clear();
        }
        async get({ key }) {
            return { value: localStorage.getItem(key) };
        }
        async keys() {
            const keys = [];
            for (let i = 0; i < localStorage.length; i += 1) {
                const key = localStorage.key(i);
                if (key) {
                    keys.push(key);
                }
            }
            return { keys };
        }
        async remove({ key }) {
            localStorage.removeItem(key);
        }
        async set({ key, value }) {
            localStorage.setItem(key, value);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        SecurePreferencesWeb: SecurePreferencesWeb
    });

    exports.SecurePreferences = SecurePreferences;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
