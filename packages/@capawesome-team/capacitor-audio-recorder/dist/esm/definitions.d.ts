import type { PermissionState, PluginListenerHandle } from '@capacitor/core';
export interface AudioRecorderPlugin {
    /**
     * Cancel the recording.
     *
     * @since 7.0.0
     */
    cancelRecording(): Promise<void>;
    /**
     * Check if the device supports audio recording.
     *
     * @since 7.0.0
     */
    getRecordingStatus(): Promise<GetRecordingStatusResult>;
    /**
     * Pause the recording.
     *
     * This method is only available on Android (SDK 24+), iOS and Web.
     *
     * @since 7.0.0
     */
    pauseRecording(): Promise<void>;
    /**
     * Resume the recording.
     *
     * This method is only available on Android (SDK 24+), iOS and Web.
     *
     * @since 7.0.0
     */
    resumeRecording(): Promise<void>;
    /**
     * Start recording audio in AAC format.
     *
     * @since 7.0.0
     */
    startRecording(options?: StartRecordingOptions): Promise<void>;
    /**
     * Stop recording audio.
     *
     * @since 7.0.0
     */
    stopRecording(): Promise<StopRecordingResult>;
    /**
     * Check permissions for audio recording.
     *
     * @since 7.0.0
     */
    checkPermissions(): Promise<PermissionStatus>;
    /**
     * Request permissions for audio recording.
     *
     * @since 7.0.0
     */
    requestPermissions(): Promise<PermissionStatus>;
    /**
     * Called when an error occurs during recording. The recording will be cancelled.
     *
     * Only available on iOS.
     *
     * @since 7.0.0
     */
    addListener(eventName: 'recordingError', listenerFunc: (event: RecordingErrorEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when the recording is paused (e.g. when the recording is interrupted by a phone call).
     *
     * @since 7.1.0
     */
    addListener(eventName: 'recordingPaused', listenerFunc: () => void): Promise<PluginListenerHandle>;
    /**
     * Called when the recording is resumed (e.g. after an audio session interruption ends, when `autoResumeAfterInterruption` is enabled).
     *
     * @since 8.2.0
     */
    addListener(eventName: 'recordingResumed', listenerFunc: () => void): Promise<PluginListenerHandle>;
    /**
     * Called when the recording is stopped.
     *
     * **Note**: This will not be called if the recording is cancelled
     * or paused or if an error occurs.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'recordingStopped', listenerFunc: (event: RecordingStoppedEvent) => void): Promise<PluginListenerHandle>;
}
/**
 * @since 7.0.0
 */
export interface GetRecordingStatusResult {
    /**
     * The current recording status.
     *
     * @since 7.0.0
     * @default RecordingStatus.Inactive
     */
    status: RecordingStatus;
}
/**
 * @since 7.1.0
 */
export interface StartRecordingOptions {
    /**
     * Whether the recording should automatically resume after an audio session interruption ends (e.g. after a phone call).
     *
     * The system only resumes the recording if it indicates that resuming is appropriate.
     *
     * Only available on iOS.
     *
     * @since 8.2.0
     * @default false
     */
    autoResumeAfterInterruption?: boolean;
    /**
     * The audio session category options for recording.
     *
     * Only available on iOS.
     *
     * @since 7.5.0
     * @default ['duckOthers']
     */
    audioSessionCategoryOptions?: AudioSessionCategoryOption[];
    /**
     * The audio session mode for recording.
     *
     * Only available on iOS.
     *
     * @since 7.4.0
     * @default AudioSessionMode.Default
     */
    audioSessionMode?: AudioSessionMode;
    /**
     * The audio bitrate in bytes per second.
     *
     * This option is only available on Android and iOS.
     *
     * @since 7.2.0
     * @default 192000
     * @example 256000
     */
    bitRate?: number;
    /**
     * The audio sample rate in Hz.
     *
     * This option is only available on Android and iOS.
     *
     * @since 7.1.0
     * @default 44100
     * @example 16000
     */
    sampleRate?: number;
    /**
     * The URI where the recorded audio should be saved.
     *
     * If not provided, the recording is saved to a temporary location in the cache directory.
     *
     * **Tip:** Generate this path using the `getUri(...)` method of the Capacitor Filesystem plugin.
     *
     * Only available on Android and iOS.
     *
     * @since 8.1.0
     * @example "file:///var/mobile/Containers/Data/Application/F6E874D7-F61C-4C5B-B3E1-7456A3FAF972/Library/recordings/my-recording.aac"
     */
    uri?: string;
}
/**
 * @since 7.0.0
 */
export interface StopRecordingResult {
    /**
     * The recorded audio as a Blob.
     *
     * Only available on Web.
     *
     * @since 7.0.0
     */
    blob?: Blob;
    /**
     * The duration of the recorded audio in milliseconds.
     *
     * @since 7.1.0
     */
    duration: number;
    /**
     * The URI of the recorded audio.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    uri?: string;
}
/**
 * @since 7.0.0
 */
export interface PermissionStatus {
    /**
     * The permission state for audio recording.
     *
     * @since 7.0.0
     */
    recordAudio: PermissionState;
}
/**
 * @since 7.0.0
 */
export declare enum RecordingStatus {
    /**
     * The recording is inactive.
     *
     * @since 7.0.0
     */
    Inactive = "INACTIVE",
    /**
     * The recording is active.
     *
     * @since 7.0.0
     */
    Recording = "RECORDING",
    /**
     * The recording is paused.
     *
     * @since 7.0.0
     */
    Paused = "PAUSED"
}
/**
 * @since 7.5.0
 */
export declare enum AudioSessionCategoryOption {
    /**
     * Option to stream audio from this session to AirPlay devices.
     *
     * @since 7.5.0
     */
    AllowAirPlay = "ALLOW_AIR_PLAY",
    /**
     * Option to make Bluetooth hands-free devices appears as available input routes.
     *
     * @since 7.5.0
     */
    AllowBluetooth = "ALLOW_BLUETOOTH",
    /**
     * Option to stream audio from this session to Bluetooth devices that support the Advanced Audio Distribution Profile (A2DP).
     *
     * @since 7.5.0
     */
    AllowBluetoothA2DP = "ALLOW_BLUETOOTH_A2DP",
    /**
     * Option to make audio from this session to default to the built-in speaker instead of the receiver.
     *
     * @since 7.5.0
     */
    DefaultToSpeaker = "DEFAULT_TO_SPEAKER",
    /**
     * Option to reduce the audio volume of other active sessions when audio from this session is in play.
     *
     * @since 7.5.0
     */
    DuckOthers = "DUCK_OTHERS",
    /**
     * Option to pause spoken audio of other sessions when audio from this session is in play.
     *
     * @since 7.5.0
     */
    InterruptSpokenAudioAndMixWithOthers = "INTERRUPT_SPOKEN_AUDIO_AND_MIX_WITH_OTHERS",
    /**
     * Option to mix audio with audio from other active sessions in other apps.
     *
     * @since 7.5.0
     */
    MixWithOthers = "MIX_WITH_OTHERS",
    /**
     * Option that indicates if the system interrupts the audio session when it mutes the built-in microphone.
     *
     * @since 7.5.0
     */
    overrideMutedMicrophoneInterruption = "OVERRIDE_MUTED_MICROPHONE_INTERRUPTION"
}
/**
 * @since 7.4.0
 */
export declare enum AudioSessionMode {
    /**
     * Default mode that doesn't enable additional audio session features.
     *
     * @since 7.4.0
     */
    Default = "DEFAULT",
    /**
     * Mode for chat communication over VoIP or internet, optimized for low latency.
     *
     * @since 7.4.0
     */
    GameChat = "GAME_CHAT",
    /**
     * Mode for high-quality measurement recordings with maximum dynamic range.
     *
     * @since 7.4.0
     */
    Measurement = "MEASUREMENT",
    /**
     * Mode for speech recording and transcription with optimized voice processing.
     *
     * @since 7.4.0
     */
    SpokenAudio = "SPOKEN_AUDIO",
    /**
     * Mode for two-way video chat communications.
     *
     * @since 7.4.0
     */
    VideoChat = "VIDEO_CHAT",
    /**
     * Mode for recording video content with high-quality audio.
     *
     * @since 7.4.0
     */
    VideoRecording = "VIDEO_RECORDING",
    /**
     * Mode for voice chat communications.
     *
     * @since 7.4.0
     */
    VoiceChat = "VOICE_CHAT"
}
/**
 * @since 7.0.0
 */
export interface RecordingErrorEvent {
    /**
     * The error message.
     *
     * @since 7.0.0
     */
    message: string;
}
/**
 * @since 7.0.0
 */
export interface RecordingStoppedEvent {
    /**
     * The recorded audio as a Blob.
     *
     * Only available on Web.
     *
     * @since 7.0.0
     */
    blob?: Blob;
    /**
     * The duration of the recorded audio in milliseconds.
     *
     * @since 7.1.0
     */
    duration: number;
    /**
     * The URI of the recorded audio.
     *
     * Only available on Android and iOS.
     *
     * @since 7.0.0
     */
    uri?: string;
}
