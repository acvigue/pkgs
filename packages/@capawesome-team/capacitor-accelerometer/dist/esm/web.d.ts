import { WebPlugin } from '@capacitor/core';
import type { AccelerometerPlugin, IsAvailableResult, Measurement, PermissionStatus } from './definitions';
export declare class AccelerometerWeb extends WebPlugin implements AccelerometerPlugin {
    private readonly _isAvailable;
    private _accelerometer;
    private measurementEventStarted;
    getMeasurement(): Promise<Measurement>;
    isAvailable(): Promise<IsAvailableResult>;
    startMeasurementUpdates(): Promise<void>;
    stopMeasurementUpdates(): Promise<void>;
    checkPermissions(): Promise<PermissionStatus>;
    requestPermissions(): Promise<PermissionStatus>;
    removeAllListeners(): Promise<void>;
    private createOrGetAccelerometer;
    private createUnavailableException;
    private handleMeasurementEvent;
    private readMeasurementFromAccelerometer;
}
