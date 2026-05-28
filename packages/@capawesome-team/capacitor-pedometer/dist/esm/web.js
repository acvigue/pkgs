import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class PedometerWeb extends WebPlugin {
    async getMeasurement(_options) {
        throw this.createUnimplementedException();
    }
    async isAvailable() {
        return {
            cadence: false,
            distance: false,
            pace: false,
            floorCounting: false,
            stepCounting: false,
        };
    }
    async startMeasurementUpdates() {
        throw this.createUnimplementedException();
    }
    async stopMeasurementUpdates() {
        throw this.createUnimplementedException();
    }
    async checkPermissions() {
        return { activityRecognition: 'denied' };
    }
    async requestPermissions() {
        return { activityRecognition: 'denied' };
    }
    createUnimplementedException() {
        return new CapacitorException('Not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map