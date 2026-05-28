import { WebPlugin } from '@capacitor/core';
import type { GetMeasurementOptions, IsAvailableResult, Measurement, PedometerPlugin, PermissionStatus } from './definitions';
export declare class PedometerWeb extends WebPlugin implements PedometerPlugin {
    getMeasurement(_options?: GetMeasurementOptions): Promise<Measurement>;
    isAvailable(): Promise<IsAvailableResult>;
    startMeasurementUpdates(): Promise<void>;
    stopMeasurementUpdates(): Promise<void>;
    checkPermissions(): Promise<PermissionStatus>;
    requestPermissions(): Promise<PermissionStatus>;
    private createUnimplementedException;
}
