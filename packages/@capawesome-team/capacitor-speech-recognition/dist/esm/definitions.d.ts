import type { PermissionState, PluginListenerHandle } from '@capacitor/core';
export type CallbackId = string;
export type SpeechRecognitionPermissionType = 'audioRecording' | 'speechRecognition';
export interface SpeechRecognitionPluginPermission {
    permissions: SpeechRecognitionPermissionType[];
}
export interface SpeechRecognitionPlugin {
    /**
     * Get the available languages for speech recognition.
     *
     * **Attention**: On Android, this method is unfortunately not supported
     * by all devices. If the method is not supported, the promise will never resolve.
     * It's recommended to set a timeout for the promise.
     *
     * Only available on Android and iOS.
     *
     * @since 6.0.0
     */
    getLanguages(): Promise<GetLanguagesResult>;
    /**
     * Get the available on-device languages for speech recognition.
     *
     * Only available on Android (SDK 33+) and iOS (26+).
     *
     * @since 8.1.0
     */
    getOnDeviceLanguages(): Promise<GetOnDeviceLanguagesResult>;
    /**
     * Download an on-device language model for speech recognition.
     *
     * **Note**: On Android, this might trigger user interaction to approve the download.
     *
     * **Note**: On Android (SDK 33), the `callback` is never invoked because
     * progress tracking is only available on SDK 34+. Use {@link getOnDeviceLanguages}
     * to verify when the download completes.
     *
     * Only available on Android (SDK 33+) and iOS (26+).
     *
     * @since 8.1.0
     */
    downloadOnDeviceLanguage(options: DownloadOnDeviceLanguageOptions, callback: DownloadOnDeviceLanguageCallback): Promise<CallbackId>;
    /**
     * Check if the speech recognizer is available on the device.
     *
     * @since 6.0.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Check if the speech recognizer is currently listening.
     *
     * @since 6.0.0
     */
    isListening(): Promise<IsListeningResult>;
    /**
     * Start listening for speech.
     *
     * @since 6.0.0
     */
    startListening(options?: StartListeningOptions): Promise<void>;
    /**
     * Stop listening for speech.
     *
     * @since 6.0.0
     */
    stopListening(options?: StopListeningOptions): Promise<void>;
    /**
     * Check permissions for the plugin.
     *
     * @since 6.0.0
     */
    checkPermissions(): Promise<PermissionStatus>;
    /**
     * Request permissions for the plugin.
     *
     * @since 6.0.0
     * @example ['audioRecording', 'speechRecognition']
     * @default ['speechRecognition']
     */
    requestPermissions(permissions?: SpeechRecognitionPluginPermission): Promise<PermissionStatus>;
    /**
     * Called when the speech recognizer has stopped listening.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'end', listenerFunc: () => void): Promise<PluginListenerHandle>;
    /**
     * Called when an error occurs.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'error', listenerFunc: (event: ErrorEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when a partial result is available.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'partialResult', listenerFunc: (event: PartialResultEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when the final results are available.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'result', listenerFunc: (event: ResultEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when the user has stopped speaking.
     *
     * Only available on Android and Web.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'speechEnd', listenerFunc: () => void): Promise<PluginListenerHandle>;
    /**
     * Called when the user has started to speak.
     *
     * Only available on Android and Web.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'speechStart', listenerFunc: () => void): Promise<PluginListenerHandle>;
    /**
     * Called when the speech recognizer has started listening.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'start', listenerFunc: () => void): Promise<PluginListenerHandle>;
    /**
     * Called when the sound level changes during speech recognition.
     *
     * **Attention**: There is no guarantee that this method will be called.
     *
     * Only available on Android and iOS.
     *
     * @since 7.5.0
     */
    addListener(eventName: 'soundLevel', listenerFunc: (event: SoundLevelEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Remove all listeners for this plugin.
     *
     * @since 6.0.0
     */
    removeAllListeners(): Promise<void>;
}
/**
 * @since 6.0.0
 */
export interface GetLanguagesResult {
    /**
     * The supported languages for speech recognition as BCP-47 language tags.
     *
     * @since 6.0.0
     */
    languages: string[];
}
/**
 * @since 8.1.0
 */
export interface GetOnDeviceLanguagesResult {
    /**
     * The installed on-device languages as BCP-47 language tags.
     *
     * @since 8.1.0
     */
    installedLanguages: string[];
    /**
     * The on-device languages whose download is scheduled or in progress
     * as BCP-47 language tags.
     *
     * Only available on Android.
     *
     * @since 8.1.0
     */
    pendingLanguages?: string[];
    /**
     * The supported on-device languages as BCP-47 language tags.
     *
     * These languages can be downloaded for on-device use
     * using the {@link downloadOnDeviceLanguage} method.
     *
     * @since 8.1.0
     */
    supportedLanguages: string[];
}
/**
 * @since 8.1.0
 */
export interface DownloadOnDeviceLanguageOptions {
    /**
     * The BCP-47 language tag for the language to download.
     *
     * @since 8.1.0
     * @example 'en-US'
     */
    language: string;
}
/**
 * @since 8.1.0
 */
export type DownloadOnDeviceLanguageCallback = (event: DownloadOnDeviceLanguageCallbackEvent | null, error: any) => void;
/**
 * @since 8.1.0
 */
export interface DownloadOnDeviceLanguageCallbackEvent {
    /**
     * The download progress, as a percentage between 0 and 1.
     *
     * @since 8.1.0
     * @example 0.5
     */
    progress: number;
    /**
     * Whether the download is completed or not.
     *
     * @since 8.1.0
     * @example true
     */
    completed: boolean;
}
/**
 * @since 6.0.0
 */
export interface IsAvailableResult {
    /**
     * Whether or not the speech recognizer is available on the device.
     *
     * @since 6.0.0
     */
    isAvailable: boolean;
}
/**
 * @since 6.0.0
 */
export interface IsListeningResult {
    /**
     * Whether or not the speech recognizer is currently listening.
     *
     * @since 6.0.0
     */
    isListening: boolean;
}
/**
 * @since 6.0.0
 */
export interface StartListeningOptions {
    /**
     * The audio session category to use for speech recognition.
     *
     * Only available on iOS.
     *
     * @since 7.2.0
     * @default AudioSessionCategory.Record
     */
    audioSessionCategory?: AudioSessionCategory;
    /**
     * The audio session mode for speech recognition.
     *
     * Only available on iOS.
     *
     * @since 8.1.0
     * @default AudioSessionMode.Measurement
     */
    audioSessionMode?: AudioSessionMode;
    /**
     * An array of phrases that should be recognized,
     * even if they are not in the system vocabulary.
     *
     * Only available on Android (SDK 33+) and iOS.
     *
     * @since 7.3.0
     * @see https://developer.apple.com/documentation/speech/sfspeechrecognitionrequest/contextualstrings
     * @see https://developer.android.com/reference/android/speech/RecognizerIntent#EXTRA_BIASING_STRINGS
     */
    contextualStrings?: string[];
    /**
     * Whether or not to deactivate your app's audio session on stop.
     *
     * Only available on iOS.
     *
     * @since 7.2.0
     * @default true
     */
    deactivateAudioSessionOnStop?: boolean;
    /**
     * Whether to add punctuation to speech recognition results.
     *
     * **Note**: On Android, this option does not work reliably
     * as it varies depending on the device and TTS engine.
     *
     * Only available on Android (SDK 33+) and iOS (+16).
     *
     * @since 7.4.0
     * @default false
     */
    enableFormatting: boolean;
    /**
     * The BC-47 language tag for the language to use for speech recognition.
     *
     * @since 6.0.0
     * @example 'en-US'
     */
    language?: string;
    /**
     * The number of milliseconds of silence before the speech recognition ends.
     *
     * **Attention**: This option may not work reliably on all devices and platforms
     * as it depends on the underlying speech recognition service. This is a limitation
     * of the platform and not the plugin itself. Continuous listening by setting an
     * extremely high value will not work.
     *
     * Only available on Android (SDK 33+) and iOS.
     *
     * @since 6.0.0
     * @default 2000
     */
    silenceThreshold?: number;
    /**
     * The type of task for which the speech recognition is being used for.
     *
     * Only available on iOS.
     *
     * @since 7.5.0
     * @default TaskHint.Unspecified
     */
    taskHint?: TaskHint;
    /**
     * Whether to require on-device speech recognition.
     *
     * If `true`, speech recognition will only use on-device models.
     * If the on-device model is not available, the call will fail with an error.
     *
     * Only available on Android (SDK 33+) and iOS.
     *
     * @since 8.1.0
     * @default false
     */
    requireOnDeviceRecognition?: boolean;
    /**
     * Whether to use the `SpeechTranscriber` API for on-device speech recognition.
     *
     * This avoids the "Speech data from this app will be sent to Apple" permission dialog
     * and only requires microphone permission.
     * On-device recognition is used implicitly when this option is set to `true`,
     * so `requireOnDeviceRecognition` does not need to be set separately.
     *
     * Only available on iOS (26+).
     *
     * @since 8.1.0
     * @default false
     */
    useSpeechTranscriber?: boolean;
}
/**
 * @since 7.2.0
 */
export interface StopListeningOptions {
    /**
     * Whether or not to deactivate your app's audio session.
     *
     * Only available on iOS.
     *
     * @since 7.2.0
     * @default true
     */
    deactivateAudioSession?: boolean;
}
/**
 * @since 6.0.0
 */
export interface PermissionStatus {
    /**
     * Permission state for recording audio.
     *
     * @since 7.1.0
     */
    audioRecording?: PermissionState;
    /**
     * Permission state for speech recognition.
     *
     * @since 6.0.0
     * @deprecated Use `speechRecognition` instead.
     */
    recordAudio?: PermissionState;
    /**
     * Permission state for speech recognition.
     *
     * Only available on iOS.
     *
     * @since 7.1.0
     */
    speechRecognition?: PermissionState;
}
/**
 * @since 6.0.0
 */
export interface ErrorEvent {
    /**
     * The error message.
     *
     * @since 6.0.0
     */
    message: string;
}
/**
 * @since 6.0.0
 */
export interface PartialResultEvent {
    /**
     * The partial result of the speech recognition.
     *
     * @since 6.0.0
     */
    result: string;
}
/**
 * @since 6.0.0
 */
export interface ResultEvent {
    /**
     * The final result of the speech recognition.
     *
     * @since 6.0.0
     */
    result: string;
}
/**
 * @since 7.5.0
 */
export interface SoundLevelEvent {
    /**
     * The sound level of the audio signal.
     *
     * The value is normalized across platforms to a range of 0-100,
     * where 0 represents minimum detected sound and 100 represents maximum sound level.
     *
     * @since 7.5.0
     */
    level: number;
}
/**
 * @since 7.2.0
 */
export declare enum AudioSessionCategory {
    /**
     * The category for recording audio while also silencing playback audio.
     *
     * @since 7.2.0
     */
    Record = "RECORD",
    /**
     * The category for recording (input) and playback (output) of audio.
     *
     * @since 7.2.0
     */
    PlayAndRecord = "PLAY_AND_RECORD"
}
/**
 * @since 8.1.0
 */
export declare enum AudioSessionMode {
    /**
     * Default mode that doesn't enable additional audio session features.
     *
     * @since 8.1.0
     */
    Default = "DEFAULT",
    /**
     * Mode for chat communication over VoIP or internet, optimized for low latency.
     *
     * @since 8.1.0
     */
    GameChat = "GAME_CHAT",
    /**
     * Mode for high-quality measurement recordings with maximum dynamic range.
     *
     * @since 8.1.0
     */
    Measurement = "MEASUREMENT",
    /**
     * Mode for speech recording and transcription with optimized voice processing.
     *
     * @since 8.1.0
     */
    SpokenAudio = "SPOKEN_AUDIO",
    /**
     * Mode for two-way video chat communications.
     *
     * @since 8.1.0
     */
    VideoChat = "VIDEO_CHAT",
    /**
     * Mode for recording video content with high-quality audio.
     *
     * @since 8.1.0
     */
    VideoRecording = "VIDEO_RECORDING",
    /**
     * Mode for voice chat communications.
     *
     * @since 8.1.0
     */
    VoiceChat = "VOICE_CHAT"
}
/**
 * @since 7.5.0
 */
export declare enum TaskHint {
    /**
     * @since 7.5.0
     */
    Confirmation = "CONFIRMATION",
    /**
     * @since 7.5.0
     */
    Dictation = "DICTATION",
    /**
     * @since 7.5.0
     */
    Search = "SEARCH",
    /**
     * @since 7.5.0
     */
    Unspecified = "UNSPECIFIED"
}
