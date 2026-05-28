import type { PermissionState, PluginListenerHandle } from '@capacitor/core';
export type BarometerPermissionState = PermissionState | 'limited';
export interface BarometerPlugin {
    /**
     * Get the latest measurement.
     *
     * This method returns the most recent measurement from the barometer sensor.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    getMeasurement(): Promise<GetMeasurementResult>;
    /**
     * Check if the barometer sensor is available on the device.
     *
     * @since 7.0.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Starts emitting `measurement` events.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    startMeasurementUpdates(): Promise<void>;
    /**
     * Stops emitting `measurement` events.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    stopMeasurementUpdates(): Promise<void>;
    /**
     * Check if the app has permission to access the barometer sensor.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    checkPermissions(): Promise<PermissionStatus>;
    /**
     * Request permission to access the barometer sensor.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    requestPermissions(): Promise<PermissionStatus>;
    /**
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    addListener(eventName: 'measurement', listenerFunc: (event: MeasurementEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Remove all listeners for this plugin.
     *
     * @since 7.0.0
     */
    removeAllListeners(): Promise<void>;
}
/**
 * @since 7.0.0
 */
export type GetMeasurementResult = Measurement;
/**
 * @since 7.0.0
 */
export interface IsAvailableResult {
    /**
     * Indicates whether the barometer sensor is available on the device.
     *
     * @since 7.0.0
     */
    isAvailable: boolean;
}
/**
 * @since 7.0.0
 */
export interface PermissionStatus {
    /**
     * The permission status of barometer.
     *
     * @since 7.0.0
     */
    barometer: BarometerPermissionState;
}
/**
 * @since 7.0.0
 */
export type MeasurementEvent = Measurement;
/**
 * @since 7.0.0
 */
export interface Measurement {
    /**
     * The pressure in hPa (hectopascal).
     *
     * @since 7.0.0
     */
    pressure: number;
    /**
     * The relative altitude in meters.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    relativeAltitude?: number;
    /**
     * The timestamp of the measurement in milliseconds since the epoch.
     *
     * @since 7.0.0
     */
    timestamp: number;
}
