import type { PermissionState, PluginListenerHandle } from '@capacitor/core';
export interface PedometerPlugin {
    /**
     * Retrieve the pedometer data (for a specific time range).
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    getMeasurement(options?: GetMeasurementOptions): Promise<GetMeasurementResult>;
    /**
     * Check which features are available on the device.
     *
     * @since 7.0.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Start receiving updates for the pedometer data.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    startMeasurementUpdates(): Promise<void>;
    /**
     * Stop receiving updates for the pedometer data.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    stopMeasurementUpdates(): Promise<void>;
    /**
     * Check permissions for the plugin.
     *
     * @since 7.0.0
     */
    checkPermissions(): Promise<PermissionStatus>;
    /**
     * Request permissions for the plugin.
     *
     * @since 7.0.0
     */
    requestPermissions(): Promise<PermissionStatus>;
    /**
     * Called when the pedometer data is updated.
     *
     * When the app is suspended, the delivery of updates stops temporarily.
     * When the app is resumed, the updates will continue from where they left off.
     *
     * **Note:** The `startMeasurementUpdates` method must be called
     * before this event can be received.
     *
     * Only available on Android and iOS.
     *
     * @since 6.0.0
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
export interface GetMeasurementOptions {
    /**
     * The end date for the query in milliseconds since epoch.
     *
     * On **iOS**, this option must be provided.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     * @example 1748874591694
     */
    end?: number;
    /**
     * The start date for the query in milliseconds since epoch.
     *
     * On **Android**, this is always set to the boot time of the device.
     * On **iOS**, this option must be provided.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     * @example 1748874591694
     */
    start?: number;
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
     * Indicates whether cadence tracking is available on the device.
     *
     * On **Android**, this is always `false` because cadence tracking is not supported.
     *
     * @since 7.0.0
     */
    cadence: boolean;
    /**
     * Indicates whether distance tracking is available on the device.
     *
     * On **Android**, this is always `false` because distance tracking is not supported.
     *
     * @since 7.0.0
     */
    distance: boolean;
    /**
     * Indicates whether floor counting is available on the device.
     *
     * On **Android**, this is always `false` because floor counting is not supported.
     *
     * @since 7.0.0
     */
    floorCounting: boolean;
    /**
     * Indicates whether pace tracking is available on the device.
     *
     * On **Android**, this is always `false` because pace tracking is not supported.
     *
     * @since 7.0.0
     */
    pace: boolean;
    /**
     * Indicates whether step counting is available on the device.
     *
     * @since 7.0.0
     */
    stepCounting: boolean;
}
/**
 * @since 7.0.0
 */
export interface PermissionStatus {
    /**
     * The permission state for the activity recognition feature.
     *
     * @since 7.0.0
     */
    activityRecognition: PermissionState;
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
     * The average pace of the user, measured in seconds per meter.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    averageActivePace?: number;
    /**
     * The rate at which steps are taken, measured in steps per second.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    currentCadence?: number;
    /**
     * The current pace of the user, measured in seconds per meter.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    currentPace?: number;
    /**
     * The estimated distance traveled by the user, measured in meters.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    distance?: number;
    /**
     * The end date of the data in milliseconds since epoch.
     *
     * @since 7.0.0
     * @example 1748874591694
     */
    end: number;
    /**
     * The number of floors ascended by the user.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    floorsAscended?: number;
    /**
     * The number of floors descended by the user.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    floorsDescended?: number;
    /**
     * The number of steps taken by the user.
     *
     * @since 7.0.0
     */
    numberOfSteps: number;
    /**
     * The start date of the data in milliseconds since epoch.
     *
     * @since 7.0.0
     * @example 1748874591694
     */
    start: number;
}
