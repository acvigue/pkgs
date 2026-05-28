/**
 * @since 7.2.0
 */
export var AudioSessionCategory;
(function (AudioSessionCategory) {
    /**
     * The category for recording audio while also silencing playback audio.
     *
     * @since 7.2.0
     */
    AudioSessionCategory["Record"] = "RECORD";
    /**
     * The category for recording (input) and playback (output) of audio.
     *
     * @since 7.2.0
     */
    AudioSessionCategory["PlayAndRecord"] = "PLAY_AND_RECORD";
})(AudioSessionCategory || (AudioSessionCategory = {}));
/**
 * @since 8.1.0
 */
export var AudioSessionMode;
(function (AudioSessionMode) {
    /**
     * Default mode that doesn't enable additional audio session features.
     *
     * @since 8.1.0
     */
    AudioSessionMode["Default"] = "DEFAULT";
    /**
     * Mode for chat communication over VoIP or internet, optimized for low latency.
     *
     * @since 8.1.0
     */
    AudioSessionMode["GameChat"] = "GAME_CHAT";
    /**
     * Mode for high-quality measurement recordings with maximum dynamic range.
     *
     * @since 8.1.0
     */
    AudioSessionMode["Measurement"] = "MEASUREMENT";
    /**
     * Mode for speech recording and transcription with optimized voice processing.
     *
     * @since 8.1.0
     */
    AudioSessionMode["SpokenAudio"] = "SPOKEN_AUDIO";
    /**
     * Mode for two-way video chat communications.
     *
     * @since 8.1.0
     */
    AudioSessionMode["VideoChat"] = "VIDEO_CHAT";
    /**
     * Mode for recording video content with high-quality audio.
     *
     * @since 8.1.0
     */
    AudioSessionMode["VideoRecording"] = "VIDEO_RECORDING";
    /**
     * Mode for voice chat communications.
     *
     * @since 8.1.0
     */
    AudioSessionMode["VoiceChat"] = "VOICE_CHAT";
})(AudioSessionMode || (AudioSessionMode = {}));
/**
 * @since 7.5.0
 */
export var TaskHint;
(function (TaskHint) {
    /**
     * @since 7.5.0
     */
    TaskHint["Confirmation"] = "CONFIRMATION";
    /**
     * @since 7.5.0
     */
    TaskHint["Dictation"] = "DICTATION";
    /**
     * @since 7.5.0
     */
    TaskHint["Search"] = "SEARCH";
    /**
     * @since 7.5.0
     */
    TaskHint["Unspecified"] = "UNSPECIFIED";
})(TaskHint || (TaskHint = {}));
//# sourceMappingURL=definitions.js.map