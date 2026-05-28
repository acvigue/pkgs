import type { PermissionState, PluginListenerHandle } from '@capacitor/core';
export type AccelerometerPermissionState = PermissionState | 'limited';
export interface AccelerometerPlugin {
    /**
     * Get the latest measurement.
     *
     * This method returns the most recent measurement from the accelerometer sensor.
     *
     * @since 0.1.0
     */
    getMeasurement(): Promise<GetMeasurementResult>;
    /**
     * Check if the accelerometer sensor is available on the device.
     *
     * @since 0.1.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Starts emitting `measurement` events.
     *
     * @since 0.1.0
     */
    startMeasurementUpdates(): Promise<void>;
    /**
     * Stops emitting `measurement` events.
     *
     * @since 0.1.0
     */
    stopMeasurementUpdates(): Promise<void>;
    /**
     * Check if the app has permission to access the accelerometer sensor.
     *
     * @since 0.1.0
     */
    checkPermissions(): Promise<PermissionStatus>;
    /**
     * Request permission to access the accelerometer sensor.
     *
     * @since 0.1.0
     */
    requestPermissions(): Promise<PermissionStatus>;
    /**
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    addListener(eventName: 'measurement', listenerFunc: (event: MeasurementEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Remove all listeners for this plugin.
     *
     * @since 0.1.0
     */
    removeAllListeners(): Promise<void>;
}
/**
 * @since 0.1.0
 */
export type GetMeasurementResult = Measurement;
/**
 * @since 0.1.0
 */
export interface IsAvailableResult {
    /**
     * Whether the accelerometer sensor is available on the device.
     *
     * @since 0.1.0
     */
    isAvailable: boolean;
}
/**
 * @since 0.1.0
 */
export type MeasurementEvent = Measurement;
/**
 * @since 0.1.0
 */
export interface Measurement {
    /**
     * The x-axis acceleration in G's (gravitational force).
     *
     * @since 0.1.0
     */
    x: number;
    /**
     * The y-axis acceleration in G's (gravitational force).
     *
     * @since 0.1.0
     */
    y: number;
    /**
     * The z-axis acceleration in G's (gravitational force).
     *
     * @since 0.1.0
     */
    z: number;
}
/**
 * @since 0.1.0
 */
export interface PermissionStatus {
    /**
     * The permission status of accelerometer.
     *
     * @since 0.1.0
     */
    accelerometer: AccelerometerPermissionState;
}
