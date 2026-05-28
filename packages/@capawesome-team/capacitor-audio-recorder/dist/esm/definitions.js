/**
 * @since 7.0.0
 */
export var RecordingStatus;
(function (RecordingStatus) {
    /**
     * The recording is inactive.
     *
     * @since 7.0.0
     */
    RecordingStatus["Inactive"] = "INACTIVE";
    /**
     * The recording is active.
     *
     * @since 7.0.0
     */
    RecordingStatus["Recording"] = "RECORDING";
    /**
     * The recording is paused.
     *
     * @since 7.0.0
     */
    RecordingStatus["Paused"] = "PAUSED";
})(RecordingStatus || (RecordingStatus = {}));
/**
 * @since 7.5.0
 */
export var AudioSessionCategoryOption;
(function (AudioSessionCategoryOption) {
    /**
     * Option to stream audio from this session to AirPlay devices.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["AllowAirPlay"] = "ALLOW_AIR_PLAY";
    /**
     * Option to make Bluetooth hands-free devices appears as available input routes.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["AllowBluetooth"] = "ALLOW_BLUETOOTH";
    /**
     * Option to stream audio from this session to Bluetooth devices that support the Advanced Audio Distribution Profile (A2DP).
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["AllowBluetoothA2DP"] = "ALLOW_BLUETOOTH_A2DP";
    /**
     * Option to make audio from this session to default to the built-in speaker instead of the receiver.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["DefaultToSpeaker"] = "DEFAULT_TO_SPEAKER";
    /**
     * Option to reduce the audio volume of other active sessions when audio from this session is in play.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["DuckOthers"] = "DUCK_OTHERS";
    /**
     * Option to pause spoken audio of other sessions when audio from this session is in play.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["InterruptSpokenAudioAndMixWithOthers"] = "INTERRUPT_SPOKEN_AUDIO_AND_MIX_WITH_OTHERS";
    /**
     * Option to mix audio with audio from other active sessions in other apps.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["MixWithOthers"] = "MIX_WITH_OTHERS";
    /**
     * Option that indicates if the system interrupts the audio session when it mutes the built-in microphone.
     *
     * @since 7.5.0
     */
    AudioSessionCategoryOption["overrideMutedMicrophoneInterruption"] = "OVERRIDE_MUTED_MICROPHONE_INTERRUPTION";
})(AudioSessionCategoryOption || (AudioSessionCategoryOption = {}));
/**
 * @since 7.4.0
 */
export var AudioSessionMode;
(function (AudioSessionMode) {
    /**
     * Default mode that doesn't enable additional audio session features.
     *
     * @since 7.4.0
     */
    AudioSessionMode["Default"] = "DEFAULT";
    /**
     * Mode for chat communication over VoIP or internet, optimized for low latency.
     *
     * @since 7.4.0
     */
    AudioSessionMode["GameChat"] = "GAME_CHAT";
    /**
     * Mode for high-quality measurement recordings with maximum dynamic range.
     *
     * @since 7.4.0
     */
    AudioSessionMode["Measurement"] = "MEASUREMENT";
    /**
     * Mode for speech recording and transcription with optimized voice processing.
     *
     * @since 7.4.0
     */
    AudioSessionMode["SpokenAudio"] = "SPOKEN_AUDIO";
    /**
     * Mode for two-way video chat communications.
     *
     * @since 7.4.0
     */
    AudioSessionMode["VideoChat"] = "VIDEO_CHAT";
    /**
     * Mode for recording video content with high-quality audio.
     *
     * @since 7.4.0
     */
    AudioSessionMode["VideoRecording"] = "VIDEO_RECORDING";
    /**
     * Mode for voice chat communications.
     *
     * @since 7.4.0
     */
    AudioSessionMode["VoiceChat"] = "VOICE_CHAT";
})(AudioSessionMode || (AudioSessionMode = {}));
//# sourceMappingURL=definitions.js.map