import { WebPlugin } from '@capacitor/core';
import type { BarometerPlugin, IsAvailableResult, Measurement, PermissionStatus } from './definitions';
export declare class BarometerWeb extends WebPlugin implements BarometerPlugin {
    getMeasurement(): Promise<Measurement>;
    isAvailable(): Promise<IsAvailableResult>;
    startMeasurementUpdates(): Promise<void>;
    stopMeasurementUpdates(): Promise<void>;
    checkPermissions(): Promise<PermissionStatus>;
    requestPermissions(): Promise<PermissionStatus>;
    private createUnimplementedException;
}
