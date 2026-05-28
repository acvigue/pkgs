import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class AssetManagerWeb extends WebPlugin {
    async copy(_options) {
        throw this.createUnimplementedError();
    }
    async list(_options) {
        throw this.createUnimplementedError();
    }
    async read(_options) {
        throw this.createUnimplementedError();
    }
    createUnimplementedError() {
        return new CapacitorException('This plugin method is not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map