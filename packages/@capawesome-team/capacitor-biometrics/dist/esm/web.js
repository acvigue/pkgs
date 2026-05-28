import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class BiometricsWeb extends WebPlugin {
    async authenticate(_options) {
        throw this.createUnimplementedError();
    }
    async cancelAuthentication() {
        throw this.createUnimplementedError();
    }
    async enroll() {
        throw this.createUnimplementedError();
    }
    async getAuthenticationType() {
        throw this.createUnimplementedError();
    }
    async getBiometricStrengthLevel() {
        throw this.createUnimplementedError();
    }
    async getBiometricType() {
        throw this.createUnimplementedError();
    }
    async hasDeviceCredential() {
        throw this.createUnimplementedError();
    }
    async isEnrolled() {
        throw this.createUnimplementedError();
    }
    async isAvailable() {
        throw this.createUnimplementedError();
    }
    createUnimplementedError() {
        return new CapacitorException('This plugin method is not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map