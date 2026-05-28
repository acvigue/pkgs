var capacitorLibsql = (function (exports, core) {
    'use strict';

    const Libsql = core.registerPlugin('Libsql', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.LibsqlWeb()),
    });

    class LibsqlWeb extends core.WebPlugin {
        async beginTransaction(options) {
            console.log('beginTransaction', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async commitTransaction(options) {
            console.log('commitTransaction', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async connect(options) {
            console.log('connect', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async execute(options) {
            console.log('execute', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async executeBatch(options) {
            console.log('executeBatch', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async query(options) {
            console.log('query', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async rollbackTransaction(options) {
            console.log('rollbackTransaction', options);
            throw this.unimplemented('Not implemented on web.');
        }
        async sync(options) {
            console.log('sync', options);
            throw this.unimplemented('Not implemented on web.');
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        LibsqlWeb: LibsqlWeb
    });

    exports.Libsql = Libsql;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
