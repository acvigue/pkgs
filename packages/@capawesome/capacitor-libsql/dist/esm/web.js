import { WebPlugin } from '@capacitor/core';
export class LibsqlWeb extends WebPlugin {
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
//# sourceMappingURL=web.js.map