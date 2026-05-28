import type { PluginListenerHandle } from '@capacitor/core';
export interface SpeechSynthesisPlugin {
    /**
     * Activate the audio session. This method is not mandatory.
     * It can be used to set the audio session category before speaking.
     *
     * Only available on iOS.
     *
     * @deprecated Use the `audioSessionCategory` option in `speak()` instead.
     * @since 6.0.0
     */
    activateAudioSession(options: ActivateAudioSessionOptions): Promise<void>;
    /**
     * Remove all utterances from the utterance queue.
     *
     * @since 6.0.0
     */
    cancel(): Promise<void>;
    /**
     * Deactivate the audio session.
     *
     * Only available on iOS.
     *
     * @deprecated Audio session is now automatically managed.
     * @since 6.0.0
     */
    deactivateAudioSession(): Promise<void>;
    /**
     * Get the available languages for speech synthesis.
     *
     * @since 6.0.0
     */
    getLanguages(): Promise<GetLanguagesResult>;
    /**
     * Get the available voices for speech synthesis.
     *
     * @since 6.0.0
     */
    getVoices(): Promise<GetVoicesResult>;
    /**
     * Initialize the plugin before any other method is called.
     *
     * Use this method to warm up the speech synthesis engine.
     * If this method is not called, the plugin will be automatically
     * initialized on the first call to any other method.
     *
     * Only available on Android and iOS.
     *
     * @since 6.0.0
     */
    initialize(): Promise<void>;
    /**
     * Check if speech synthesis is available on the current device.
     *
     * @since 6.0.0
     */
    isAvailable(): Promise<IsAvailableResult>;
    /**
     * Check if speech synthesis is currently speaking.
     *
     * @since 6.0.0
     */
    isSpeaking(): Promise<IsSpeakingResult>;
    /**
     * Check if a language is available for speech synthesis.
     *
     * @since 6.0.0
     */
    isLanguageAvailable(options: IsLanguageAvailableOption): Promise<IsLanguageAvailableResult>;
    /**
     * Check if a voice is available for speech synthesis.
     *
     * @since 6.0.0
     */
    isVoiceAvailable(options: IsVoiceAvailableOption): Promise<IsVoiceAvailableResult>;
    /**
     * Pause speech immediately.
     *
     * @since 7.2.0
     */
    pause(): Promise<void>;
    /**
     * Resume speech.
     *
     * @since 7.2.0
     */
    resume(): Promise<void>;
    /**
     * Add an utterance to the utterance queue to be spoken.
     *
     * The `end` event will be emitted when the utterance has finished.
     *
     * @since 6.0.0
     */
    speak(options: SpeakOptions): Promise<SpeakResult>;
    /**
     * Add an utterance to the utterance queue to be synthesized to a file.
     *
     * The `end` event will be emitted when the utterance has finished.
     *
     * Only available on Android and iOS.
     *
     * @since 7.1.0
     */
    synthesizeToFile(options: SynthesizeToFileOptions): Promise<SynthesizeToFileResult>;
    /**
     * Called hen the spoken utterance reaches a word boundary.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'boundary', listenerFunc: (event: BoundaryEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when the spoken utterance has finished.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'end', listenerFunc: (event: EndEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when an error occurs during speech synthesis.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'error', listenerFunc: (event: ErrorEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Called when the spoken utterance has started.
     *
     * @since 6.0.0
     */
    addListener(eventName: 'start', listenerFunc: (event: StartEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Remove all listeners for the plugin.
     *
     * @since 6.0.0
     */
    removeAllListeners(): Promise<void>;
}
/**
 * @since 6.0.0
 */
export interface ActivateAudioSessionOptions {
    /**
     * The audio session category to set.
     *
     * @since 6.0.0
     */
    category: AudioSessionCategory;
}
/**
 * @since 6.0.0
 */
export interface GetLanguagesResult {
    /**
     * The available languages as BC-47 language tags.
     *
     * @since 6.0.0
     * @example ["en-US", "de-DE"]
     */
    languages: string[];
}
/**
 * @since 6.0.0
 */
export interface GetVoicesResult {
    /**
     * The available voices.
     *
     * @since 6.0.0
     */
    voices: Voice[];
}
/**
 * @since 6.0.0
 */
export interface IsAvailableResult {
    /**
     * Whether or not speech synthesis is available on the current device.
     *
     * @since 6.0.0
     * @example true
     */
    isAvailable: boolean;
}
/**
 * @since 6.0.0
 */
export interface IsSpeakingResult {
    /**
     * Whether or not an utterance is currently being spoken.
     *
     * @since 6.0.0
     * @example true
     */
    isSpeaking: boolean;
}
/**
 * @since 6.0.0
 */
export interface Voice {
    /**
     * Whether or not the voice is the default voice.
     *
     * Only available on Web.
     *
     * @since 6.0.0
     * @example true
     */
    default?: boolean;
    /**
     * The gender of the voice.
     *
     * Only available on iOS.
     *
     * @since 6.0.0
     * @example "female"
     */
    gender?: 'female' | 'male';
    /**
     * The identifier of the voice.
     *
     * @since 6.0.0
     */
    id: string;
    /**
     * Whether or not the voice is available via a local or remote service.
     *
     * @since 6.0.0
     * @example true
     */
    isNetworkConnectionRequired: boolean;
    /**
     * The BC-47 language tag for the language of the voice.
     *
     * @since 6.0.0
     * @example "en-US"
     */
    language: string;
    /**
     * The name of the voice.
     *
     * @since 6.0.0
     */
    name: string;
}
/**
 * @since 6.0.0
 */
export interface IsLanguageAvailableOption {
    /**
     * The BC-47 language tag for the language to check.
     *
     * @since 6.0.0
     * @example 'en-US'
     */
    language: string;
}
/**
 * @since 6.0.0
 */
export interface IsLanguageAvailableResult {
    /**
     * Whether or not the language is available for speech synthesis.
     *
     * @since 6.0.0
     */
    isAvailable: boolean;
}
/**
 * @since 6.0.0
 */
export interface IsVoiceAvailableOption {
    /**
     * The identifier of the voice to check.
     *
     * @since 6.0.0
     */
    voiceId: string;
}
/**
 * @since 6.0.0
 */
export interface IsVoiceAvailableResult {
    /**
     * Whether or not the voice is available for speech synthesis.
     *
     * @since 6.0.0
     */
    isAvailable: boolean;
}
/**
 * @since 6.0.0
 */
export interface SpeakOptions {
    /**
     * The audio session category to use for speech synthesis.
     * The audio session will be automatically activated with this category when speech starts
     * and deactivated when speech ends, restoring the previous audio session state.
     *
     * Only available on iOS.
     *
     * @since 8.0.0
     * @default AudioSessionCategory.SoloAmbient
     * @example AudioSessionCategory.Playback
     */
    audioSessionCategory?: AudioSessionCategory;
    /**
     * The BC-47 language tag for the language to use for speech synthesis.
     *
     * On **iOS**, this option is only used when the `voiceId` option is not provided.
     *
     * @since 6.0.0
     * @example 'en-US'
     */
    language?: string;
    /**
     * The pitch that the utterance will be spoken at.
     *
     * @since 6.0.0
     * @default 1.0
     * @example 1.5
     */
    pitch?: number;
    /**
     * The queue strategy to use for the utterance.
     *
     * @since 6.0.0
     * @default QueueStrategy.Add
     * @example QueueStrategy.Flush
     */
    queueStrategy?: QueueStrategy;
    /**
     * The speed at which the utterance will be spoken at.
     *
     * @since 6.0.0
     * @default 1.0
     * @example 1.2
     */
    rate?: number;
    /**
     * The text that will be synthesized when the utterance is spoken.
     *
     * @since 6.0.0
     * @example 'Hello, World!'
     */
    text: string;
    /**
     * The identifier of the voice to use for speech synthesis.
     *
     * @since 6.0.0
     */
    voiceId?: string;
    /**
     * The volume that the utterance will be spoken at.
     *
     * @since 6.0.0
     * @default 1.0
     * @example 0.8
     */
    volume?: number;
}
/**
 * @since 6.0.0
 */
export interface SpeakResult {
    /**
     * The identifier of the utterance that is being spoken.
     *
     * @since 6.0.0
     */
    utteranceId: string;
}
/**
 * @since 7.1.0
 */
export type SynthesizeToFileOptions = SpeakOptions;
/**
 * @since 7.1.0
 */
export interface SynthesizeToFileResult extends SpeakResult {
    /**
     * The path to which the synthesized audio file will be saved.
     * The file is available as soon as the `end` event is emitted.
     *
     * Only available on Android and iOS.
     *
     * @since 7.1.0
     * @example '/data/user/0/com.example.plugin/cache/1738315112070.wav'
     */
    path?: string;
}
/**
 * @since 6.0.0
 */
export interface BoundaryEvent {
    /**
     * The index of the last character in the word.
     *
     * @since 6.0.0
     * @example 5
     */
    endIndex: number;
    /**
     * The index of the first character in the word.
     *
     * @since 6.0.0
     * @example 0
     */
    startIndex: number;
    /**
     * The identifier of the utterance that is being spoken.
     *
     * @since 6.0.0
     */
    utteranceId: string;
    /**
     * The word that was spoken.
     *
     * @since 6.0.0
     */
    word: string;
}
/**
 * @since 6.0.0
 */
export interface EndEvent {
    /**
     * The identifier of the utterance that has finished.
     *
     * @since 6.0.0
     */
    utteranceId: string;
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
    /**
     * The identifier of the utterance that caused the error.
     *
     * @since 6.0.0
     */
    utteranceId: string;
}
/**
 * @since 6.0.0
 */
export interface StartEvent {
    /**
     * The identifier of the utterance that has started.
     *
     * @since 6.0.0
     */
    utteranceId: string;
}
/**
 * @since 6.0.0
 */
export declare enum AudioSessionCategory {
    /**
     * The audio session category for ambient sound.
     *
     * Audio from other apps mixes with your audio. Screen locking and
     * the Silent switch silence your audio.
     *
     * @since 6.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616560-ambient
     */
    Ambient = "AMBIENT",
    /**
     * The audio session category for routing distinct streams to different outputs.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616484-multiroute
     */
    MultiRoute = "MULTI_ROUTE",
    /**
     * The audio session category for recording or playback.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616568-playandrecord
     */
    PlayAndRecord = "PLAY_AND_RECORD",
    /**
     * The audio session category for playback.
     *
     * App audio continues with the Silent switch set to silent or when
     * the screen locks.
     *
     * @since 6.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616509-playback
     */
    Playback = "PLAYBACK",
    /**
     * The audio session category for recording.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616451-record
     */
    Record = "RECORD",
    /**
     * The default audio session category.
     *
     * Audio from other apps is silenced. Screen locking and the Silent switch silence your audio.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616560-soloambient
     */
    SoloAmbient = "SOLO_AMBIENT"
}
/**
 * @since 6.0.0
 */
export declare enum QueueStrategy {
    /**
     * Add the utterance to the end of the queue.
     *
     * @since 6.0.0
     */
    Add = 0,
    /**
     * Flush the queue and add the utterance to the beginning of the queue.
     *
     * @since 6.0.0
     */
    Flush = 1
}
