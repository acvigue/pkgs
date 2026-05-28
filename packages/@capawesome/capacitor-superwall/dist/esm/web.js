import { WebPlugin } from '@capacitor/core';
export class SuperwallWeb extends WebPlugin {
    async configure(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async register(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async getPresentationResult(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async identify(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async reset() {
        throw this.unimplemented('Not implemented on web.');
    }
    async getUserId() {
        throw this.unimplemented('Not implemented on web.');
    }
    async getIsLoggedIn() {
        throw this.unimplemented('Not implemented on web.');
    }
    async setUserAttributes(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async handleDeepLink(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async getSubscriptionStatus() {
        throw this.unimplemented('Not implemented on web.');
    }
}
//# sourceMappingURL=web.js.map