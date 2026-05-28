var capacitorSpeechSynthesis = (function (exports, core) {
    'use strict';

    /**
     * @since 6.0.0
     */
    exports.AudioSessionCategory = void 0;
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
    })(exports.AudioSessionCategory || (exports.AudioSessionCategory = {}));
    /**
     * @since 6.0.0
     */
    exports.QueueStrategy = void 0;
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
    })(exports.QueueStrategy || (exports.QueueStrategy = {}));

    const SpeechSynthesis = core.registerPlugin('SpeechSynthesis', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.SpeechSynthesisWeb()),
    });

    class SpeechSynthesisWeb extends core.WebPlugin {
        constructor() {
            super(...arguments);
            this._isAvailable = 'speechSynthesis' in window;
            this.beforeunloadListener = () => {
                this.cancel();
            };
        }
        async activateAudioSession(_options) {
            throw this.createUnimplementedException();
        }
        async cancel() {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            // Cancel all utterances
            window.speechSynthesis.cancel();
            // Remove the beforeunload listener
            window.removeEventListener('beforeunload', this.beforeunloadListener);
        }
        async deactivateAudioSession() {
            throw this.createUnimplementedException();
        }
        async getLanguages() {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            const voices = await this.getSpeechSynthesisVoices();
            const languages = [...new Set(voices.map(voice => voice.lang))];
            return {
                languages,
            };
        }
        async getVoices() {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            const voices = await this.getSpeechSynthesisVoices();
            const voicesResult = [];
            for (const voice of voices) {
                voicesResult.push({
                    id: voice.voiceURI,
                    language: voice.lang,
                    isNetworkConnectionRequired: !voice.localService,
                    name: voice.name,
                    default: voice.default,
                });
            }
            return {
                voices: voicesResult,
            };
        }
        async initialize() {
            throw this.createUnimplementedException();
        }
        async isAvailable() {
            return {
                isAvailable: this._isAvailable,
            };
        }
        async isSpeaking() {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            return {
                isSpeaking: window.speechSynthesis.speaking,
            };
        }
        async isLanguageAvailable(options) {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            const { languages } = await this.getLanguages();
            const isAvailable = languages.includes(options.language);
            return {
                isAvailable,
            };
        }
        async isVoiceAvailable(options) {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            const { voices } = await this.getVoices();
            const isAvailable = voices.some(voice => voice.id === options.voiceId);
            return {
                isAvailable,
            };
        }
        async pause() {
            window.speechSynthesis.pause();
        }
        async resume() {
            window.speechSynthesis.resume();
        }
        async speak(options) {
            if (!window.speechSynthesis) {
                throw this.createUnavailableException();
            }
            // Flush the queue if the strategy is flush
            if (options.queueStrategy === exports.QueueStrategy.Flush) {
                this.cancel();
            }
            // Generate the utterance ID
            const utteranceId = '' + new Date().getTime();
            // Create the utterance
            const utterance = await this.createSpeechSynthesisUtterance(Object.assign(Object.assign({}, options), { utteranceId }));
            // Speak the utterance
            window.speechSynthesis.speak(utterance);
            // Add the beforeunload listener
            window.addEventListener('beforeunload', this.beforeunloadListener);
            // Return the result
            return {
                utteranceId,
            };
        }
        async synthesizeToFile(_options) {
            throw this.createUnimplementedException();
        }
        async createSpeechSynthesisUtterance(options) {
            const utterance = new SpeechSynthesisUtterance();
            if (options.language) {
                utterance.lang = options.language;
            }
            if (options.pitch) {
                utterance.pitch = options.pitch;
            }
            if (options.rate) {
                utterance.rate = options.rate;
            }
            if (options.voiceId) {
                const voices = await this.getSpeechSynthesisVoices();
                const foundVoice = voices.find(voice => voice.voiceURI === options.voiceId);
                if (foundVoice) {
                    utterance.voice = foundVoice;
                }
            }
            if (options.volume) {
                utterance.volume = options.volume;
            }
            utterance.text = options.text;
            utterance.onboundary = event => {
                const word = this.getWordAtIndex(options.text, event.charIndex);
                this.notifyBoundaryListeners({
                    endIndex: event.charIndex + word.length,
                    startIndex: event.charIndex,
                    utteranceId: options.utteranceId,
                    word,
                });
            };
            utterance.onend = () => {
                this.notifyEndListeners({
                    utteranceId: options.utteranceId,
                });
            };
            utterance.onerror = event => {
                let message;
                switch (event.error) {
                    case 'audio-busy':
                        message = 'The audio playback is busy.';
                        break;
                    case 'audio-hardware':
                        message = 'The audio hardware is not available.';
                        break;
                    case 'canceled':
                        message = 'The utterance was canceled.';
                        break;
                    case 'interrupted':
                        // Do not notify the error listeners if the utterance was canceled
                        return;
                    case 'invalid-argument':
                        message = 'An invalid argument was provided.';
                        break;
                    case 'language-unavailable':
                        message = 'The language is not available.';
                        break;
                    case 'network':
                        message = 'A network error occurred.';
                        break;
                    case 'not-allowed':
                        message = 'Permission to use speech synthesis is not allowed.';
                        break;
                    case 'synthesis-unavailable':
                        message = 'Speech synthesis is not available.';
                        break;
                    case 'synthesis-failed':
                        message = 'Speech synthesis failed.';
                        break;
                    case 'text-too-long':
                        message = 'The text is too long.';
                        break;
                    case 'voice-unavailable':
                        message = 'The voice is not available.';
                        break;
                }
                this.notifyErrorListeners({
                    message,
                    utteranceId: options.utteranceId,
                });
            };
            utterance.onstart = () => {
                this.notifyStartListeners({
                    utteranceId: options.utteranceId,
                });
            };
            return utterance;
        }
        createUnavailableException() {
            return new core.CapacitorException('This plugin method is not available on this platform.', core.ExceptionCode.Unavailable);
        }
        createUnimplementedException() {
            return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
        async getSpeechSynthesisVoices() {
            const voices = window.speechSynthesis.getVoices();
            if (voices.length === 0) {
                // Wait for the browser to load the voices
                await this.wait(10);
                return this.getSpeechSynthesisVoices();
            }
            return voices;
        }
        getWordAtIndex(text, index) {
            const words = text.split(' ');
            let currentIndex = 0;
            for (const word of words) {
                const wordLength = word.length;
                if (index >= currentIndex && index < currentIndex + wordLength) {
                    return word;
                }
                currentIndex += wordLength + 1;
            }
            return '';
        }
        notifyBoundaryListeners(event) {
            this.notifyListeners(SpeechSynthesisWeb.eventBoundary, event);
        }
        notifyEndListeners(event) {
            this.notifyListeners(SpeechSynthesisWeb.eventEnd, event);
        }
        notifyErrorListeners(event) {
            this.notifyListeners(SpeechSynthesisWeb.eventError, event);
        }
        notifyStartListeners(event) {
            this.notifyListeners(SpeechSynthesisWeb.eventStart, event);
        }
        async wait(ms) {
            return new Promise(resolve => {
                setTimeout(resolve, ms);
            });
        }
    }
    SpeechSynthesisWeb.eventBoundary = 'boundary';
    SpeechSynthesisWeb.eventEnd = 'end';
    SpeechSynthesisWeb.eventError = 'error';
    SpeechSynthesisWeb.eventStart = 'start';

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        SpeechSynthesisWeb: SpeechSynthesisWeb
    });

    exports.SpeechSynthesis = SpeechSynthesis;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
