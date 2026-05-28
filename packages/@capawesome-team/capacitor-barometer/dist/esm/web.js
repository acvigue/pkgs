import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class BarometerWeb extends WebPlugin {
    async getMeasurement() {
        throw this.createUnimplementedException();
    }
    async isAvailable() {
        return { isAvailable: false };
    }
    async startMeasurementUpdates() {
        throw this.createUnimplementedException();
    }
    async stopMeasurementUpdates() {
        throw this.createUnimplementedException();
    }
    async checkPermissions() {
        throw this.createUnimplementedException();
    }
    async requestPermissions() {
        throw this.createUnimplementedException();
    }
    createUnimplementedException() {
        return new CapacitorException('Not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map