var capacitorAudioRecorder = (function (exports, core) {
    'use strict';

    /**
     * @since 7.0.0
     */
    exports.RecordingStatus = void 0;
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
    })(exports.RecordingStatus || (exports.RecordingStatus = {}));
    /**
     * @since 7.5.0
     */
    exports.AudioSessionCategoryOption = void 0;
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
    })(exports.AudioSessionCategoryOption || (exports.AudioSessionCategoryOption = {}));
    /**
     * @since 7.4.0
     */
    exports.AudioSessionMode = void 0;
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
    })(exports.AudioSessionMode || (exports.AudioSessionMode = {}));

    const AudioRecorder = core.registerPlugin('AudioRecorder', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.AudioRecorderWeb()),
    });

    class AudioRecorderWeb extends core.WebPlugin {
        constructor() {
            super(...arguments);
            this.accumulatedTime = 0;
            this.chunks = [];
            this.recordingStatus = exports.RecordingStatus.Inactive;
            this.startTime = null;
        }
        async cancelRecording() {
            this.stopMediaRecorder();
        }
        async getRecordingStatus() {
            return {
                status: this.recordingStatus,
            };
        }
        async pauseRecording() {
            if (this.mediaRecorder) {
                this.mediaRecorder.pause();
            }
            this.recordingStatus = exports.RecordingStatus.Paused;
        }
        async resumeRecording() {
            if (this.mediaRecorder) {
                this.mediaRecorder.resume();
            }
            this.recordingStatus = exports.RecordingStatus.Recording;
        }
        async startRecording(_options) {
            if (this.recordingStatus !== exports.RecordingStatus.Inactive) {
                this.cancelRecording();
            }
            this.mediaStream = await navigator.mediaDevices.getUserMedia({
                audio: true,
            });
            this.mediaRecorder = new MediaRecorder(this.mediaStream);
            this.chunks = [];
            this.recordingStatus = exports.RecordingStatus.Recording;
            this.mediaRecorder.ondataavailable = event => {
                if (event.data.size > 0) {
                    this.chunks.push(event.data);
                }
            };
            this.mediaRecorder.onerror = event => {
                var _a;
                this.notifyRecordingErrorListeners({
                    message: ((_a = event === null || event === void 0 ? void 0 : event.error) === null || _a === void 0 ? void 0 : _a.message) || AudioRecorderWeb.errorUnknown,
                });
            };
            this.mediaRecorder.onpause = () => {
                if (!this.startTime) {
                    return;
                }
                this.accumulatedTime += performance.now() - this.startTime;
                this.startTime = null;
                this.notifyRecordingPausedListeners();
            };
            this.mediaRecorder.onresume = () => {
                this.startTime = performance.now();
            };
            this.mediaRecorder.start();
            this.accumulatedTime = 0;
            this.startTime = performance.now();
        }
        async stopRecording() {
            if (this.recordingStatus === exports.RecordingStatus.Inactive) {
                throw new Error(AudioRecorderWeb.errorRecordingNotStarted);
            }
            return new Promise(resolve => {
                if (this.mediaRecorder) {
                    this.mediaRecorder.onstop = () => {
                        if (this.startTime) {
                            this.accumulatedTime += performance.now() - this.startTime;
                        }
                        const duration = this.accumulatedTime;
                        const blob = new Blob(this.chunks, { type: 'audio/aac' });
                        this.recordingStatus = exports.RecordingStatus.Inactive;
                        resolve({ blob, duration });
                        // Notify listeners that the recording has stopped
                        this.notifyRecordingStoppedListeners({
                            blob,
                            duration,
                        });
                    };
                    this.stopMediaRecorder();
                }
            });
        }
        async checkPermissions() {
            const permissionName = 'microphone';
            try {
                const status = await navigator.permissions.query({
                    name: permissionName,
                });
                return { recordAudio: status.state };
            }
            catch (_a) {
                return { recordAudio: 'denied' };
            }
        }
        async requestPermissions() {
            try {
                // Get the user media stream to request the permission
                const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
                // Stop the stream because we don't need it
                stream.getTracks().forEach(track => track.stop());
                return { recordAudio: 'granted' };
            }
            catch (_a) {
                return { recordAudio: 'denied' };
            }
        }
        notifyRecordingErrorListeners(event) {
            this.notifyListeners('recordingError', event);
        }
        notifyRecordingPausedListeners() {
            this.notifyListeners('recordingPaused', null);
        }
        notifyRecordingStoppedListeners(event) {
            this.notifyListeners('recordingStopped', event);
        }
        stopMediaRecorder() {
            if (this.mediaRecorder) {
                this.mediaRecorder.stop();
            }
            if (this.mediaStream) {
                this.mediaStream.getTracks().forEach(track => track.stop());
            }
            this.chunks = [];
            this.recordingStatus = exports.RecordingStatus.Inactive;
        }
    }
    AudioRecorderWeb.errorRecordingNotStarted = 'Recording has not been started.';
    AudioRecorderWeb.errorUnknown = 'An unknown error has occurred.';

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        AudioRecorderWeb: AudioRecorderWeb
    });

    exports.AudioRecorder = AudioRecorder;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
