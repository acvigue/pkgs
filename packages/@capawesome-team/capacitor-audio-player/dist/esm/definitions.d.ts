import type { PluginListenerHandle } from '@capacitor/core';
export interface AudioPlayerPlugin {
    /**
     * Get the current position of the audio playback in milliseconds.
     *
     * @since 0.0.1
     */
    getCurrentPosition(): Promise<GetCurrentPositionResult>;
    /**
     * Get the duration of the audio playback in milliseconds.
     *
     * @since 0.0.1
     */
    getDuration(): Promise<GetDurationResult>;
    /**
     * Check whether the audio is currently playing.
     *
     * @since 0.0.1
     */
    isPlaying(): Promise<IsPlayingResult>;
    /**
     * Pause the audio playback.
     *
     * @since 0.0.1
     */
    pause(): Promise<void>;
    /**
     * Play the audio playback.
     *
     * @since 0.0.1
     */
    play(options: PlayOptions): Promise<void>;
    /**
     * Resume the audio playback.
     *
     * @since 0.0.1
     */
    resume(): Promise<void>;
    /**
     * Seek to a specific position in the audio playback.
     *
     * @since 0.0.1
     */
    seekTo(options: SeekToOptions): Promise<void>;
    /**
     * Set the playback rate for the audio playback.
     *
     * This only affects the current playback session and is not persisted.
     *
     * Only available on Android (SDK 23+), iOS and Web.
     *
     * @since 8.2.0
     */
    setRate(options: SetRateOptions): Promise<void>;
    /**
     * Set the volume level for the audio playback.
     *
     * This only affects the current playback session and is not persisted.
     *
     * @since 0.0.1
     */
    setVolume(options: SetVolumeOptions): Promise<void>;
    /**
     * Stop the audio playback.
     *
     * @since 0.0.1
     */
    stop(options?: StopOptions): Promise<void>;
    /**
     * Called when the audio has stopped playing.
     *
     * @since 0.2.2
     */
    addListener(eventName: 'stop', listenerFunc: () => void): Promise<PluginListenerHandle>;
}
/**
 * @since 0.0.1
 */
export interface GetCurrentPositionResult {
    /**
     * The current position of the audio playback in milliseconds.
     *
     * @since 0.0.1
     * @example 5000
     */
    position: number;
}
/**
 * @since 0.0.1
 */
export interface IsPlayingResult {
    /**
     * Whether the audio is currently playing.
     *
     * @since 0.0.1
     * @example true
     */
    isPlaying: boolean;
}
/**
 * @since 0.0.1
 */
export interface GetDurationResult {
    /**
     * The duration of the audio playback in milliseconds.
     *
     * @since 0.0.1
     * @example 60000
     */
    duration: number;
}
/**
 * @since 0.0.1
 */
export interface PlayOptions {
    /**
     * The audio file to play.
     *
     * If both `blob` and `src` are provided, `blob` takes priority.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     */
    blob?: Blob;
    /**
     * Whether to loop the audio playback.
     *
     * @since 0.0.1
     */
    loop?: boolean;
    /**
     * The position to start playback from (in milliseconds).
     *
     * @since 0.0.1
     * @example 5000
     */
    position?: number;
    /**
     * The playback rate to use.
     *
     * Values between 0.5 and 2.0 are recommended. Other values may not be supported on all devices.
     *
     * Only available on Android (SDK 23+), iOS and Web.
     *
     * @since 8.2.0
     * @default 1.0
     * @example 1.5
     */
    rate?: number;
    /**
     * The path to the web asset file to play.
     *
     * If both `blob` and `src` are provided, `blob` takes priority.
     * If both `uri` and `src` are provided, `uri` takes priority.
     *
     * Both web assets and remote URLs are supported on all platforms.
     *
     * @since 0.1.2
     * @example "public/sound.mp3"
     * @example "/public/sound.mp3"
     * @example "https://example.com/sound.mp3"
     */
    src?: string;
    /**
     * The URI or path of the audio file to play.
     *
     * If both `uri` and `src` are provided, `uri` takes priority.
     *
     * Only available on Android and iOS.
     *
     * @since 0.0.1
     * @example "file:///storage/emulated/0/Download/sound.mp3"
     * @example "content://com.android.providers.downloads.documents/document/123"
     */
    uri?: string;
    /**
     * The volume level to set (0-100).
     *
     * @since 0.0.1
     * @default 100
     * @example 75
     */
    volume?: number;
}
/**
 * @since 0.0.1
 */
export interface SeekToOptions {
    /**
     * The position to seek to (in milliseconds).
     *
     * @since 0.0.1
     * @example 10000
     */
    position: number;
}
/**
 * @since 8.2.0
 */
export interface SetRateOptions {
    /**
     * The playback rate to set.
     *
     * Values between 0.5 and 2.0 are recommended. Other values may not be supported on all devices.
     *
     * @since 8.2.0
     * @example 1.5
     */
    rate: number;
}
/**
 * @since 8.3.0
 */
export interface StopOptions {
    /**
     * Whether to deactivate the audio session when stopping playback.
     *
     * Set to `false` if you intend to call `play()` again shortly after stopping,
     * to avoid `CoreMediaErrorDomain -16042` errors on iOS or audio focus issues on Android.
     *
     * Only available on Android and iOS.
     *
     * @since 8.3.0
     * @default true
     * @example false
     */
    deactivateAudioSession?: boolean;
}
/**
 * @since 0.0.1
 */
export interface SetVolumeOptions {
    /**
     * The volume level to set (0-100).
     *
     * @since 0.0.1
     * @example 75
     */
    volume: number;
}
