import { WebPlugin } from '@capacitor/core';
export class SquareMobilePaymentsWeb extends WebPlugin {
    async initialize(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async authorize(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async isAuthorized() {
        throw this.unimplemented('Not implemented on web.');
    }
    async deauthorize() {
        throw this.unimplemented('Not implemented on web.');
    }
    async showSettings() {
        throw this.unimplemented('Not implemented on web.');
    }
    async showMockReader() {
        throw this.unimplemented('Not implemented on web.');
    }
    async hideMockReader() {
        throw this.unimplemented('Not implemented on web.');
    }
    async getSettings() {
        throw this.unimplemented('Not implemented on web.');
    }
    async startPairing() {
        throw this.unimplemented('Not implemented on web.');
    }
    async stopPairing() {
        throw this.unimplemented('Not implemented on web.');
    }
    async isPairingInProgress() {
        throw this.unimplemented('Not implemented on web.');
    }
    async getReaders() {
        throw this.unimplemented('Not implemented on web.');
    }
    async forgetReader(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async retryConnection(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async startPayment(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async cancelPayment() {
        throw this.unimplemented('Not implemented on web.');
    }
    async getAvailableCardInputMethods() {
        throw this.unimplemented('Not implemented on web.');
    }
    async linkAppleAccount() {
        throw this.unimplemented('Not implemented on web.');
    }
    async relinkAppleAccount() {
        throw this.unimplemented('Not implemented on web.');
    }
    async isAppleAccountLinked() {
        throw this.unimplemented('Not implemented on web.');
    }
    async isDeviceCapable() {
        throw this.unimplemented('Not implemented on web.');
    }
    async checkPermissions() {
        throw this.unimplemented('Not implemented on web.');
    }
    async requestPermissions() {
        throw this.unimplemented('Not implemented on web.');
    }
}
//# sourceMappingURL=web.js.map