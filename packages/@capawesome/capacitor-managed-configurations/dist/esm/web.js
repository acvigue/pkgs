import { WebPlugin } from '@capacitor/core';
export class ManagedConfigurationsWeb extends WebPlugin {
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
//# sourceMappingURL=web.js.map