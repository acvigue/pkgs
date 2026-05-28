import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class PurchasesWeb extends WebPlugin {
    async finishTransaction(_options) {
        throw this.createUnimplementedError();
    }
    async getAllTransactions() {
        throw this.createUnimplementedError();
    }
    async getCurrentTransactions() {
        throw this.createUnimplementedError();
    }
    async getProductById(_options) {
        throw this.createUnimplementedError();
    }
    async getProductsByIds(_options) {
        throw this.createUnimplementedError();
    }
    async getUnfinishedTransactions() {
        throw this.createUnimplementedError();
    }
    async isAvailable() {
        return {
            isAvailable: false,
        };
    }
    async isIntroOfferAvailableForProduct(_options) {
        throw this.createUnimplementedError();
    }
    async purchaseProduct(_options) {
        throw this.createUnimplementedError();
    }
    async syncTransactions() {
        throw this.createUnimplementedError();
    }
    createUnimplementedError() {
        return new CapacitorException('This plugin method is not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map