/**
 * @since 6.0.0
 */
export var AudioSessionCategory;
(function (AudioSessionCategory) {
    /**
     * The audio session category for ambient sound.
     *
     * Audio from other apps mixes with your audio. Screen locking and
     * the Silent switch silence your audio.
     *
     * @since 6.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616560-ambient
     */
    AudioSessionCategory["Ambient"] = "AMBIENT";
    /**
     * The audio session category for routing distinct streams to different outputs.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616484-multiroute
     */
    AudioSessionCategory["MultiRoute"] = "MULTI_ROUTE";
    /**
     * The audio session category for recording or playback.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616568-playandrecord
     */
    AudioSessionCategory["PlayAndRecord"] = "PLAY_AND_RECORD";
    /**
     * The audio session category for playback.
     *
     * App audio continues with the Silent switch set to silent or when
     * the screen locks.
     *
     * @since 6.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616509-playback
     */
    AudioSessionCategory["Playback"] = "PLAYBACK";
    /**
     * The audio session category for recording.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616451-record
     */
    AudioSessionCategory["Record"] = "RECORD";
    /**
     * The default audio session category.
     *
     * Audio from other apps is silenced. Screen locking and the Silent switch silence your audio.
     *
     * @since 8.0.0
     * @see https://developer.apple.com/documentation/avfaudio/avaudiosession/category/1616560-soloambient
     */
    AudioSessionCategory["SoloAmbient"] = "SOLO_AMBIENT";
})(AudioSessionCategory || (AudioSessionCategory = {}));
/**
 * @since 6.0.0
 */
export var QueueStrategy;
(function (QueueStrategy) {
    /**
     * Add the utterance to the end of the queue.
     *
     * @since 6.0.0
     */
    QueueStrategy[QueueStrategy["Add"] = 0] = "Add";
    /**
     * Flush the queue and add the utterance to the beginning of the queue.
     *
     * @since 6.0.0
     */
    QueueStrategy[QueueStrategy["Flush"] = 1] = "Flush";
})(QueueStrategy || (QueueStrategy = {}));
//# sourceMappingURL=definitions.js.map