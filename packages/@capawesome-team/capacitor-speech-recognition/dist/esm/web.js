import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
export class SpeechRecognitionWeb extends WebPlugin {
    constructor() {
        super(...arguments);
        this._isAvailable = !!SpeechRecognition;
        this.endEventListener = () => {
            this.stopListening();
        };
        this.errorEventListener = (event) => {
            let message;
            switch (event.error) {
                case 'aborted':
                    message = 'The speech recognition service has been aborted.';
                    break;
                case 'audio-capture':
                    message = 'An audio capture error occurred.';
                    break;
                case 'bad-grammar':
                    message = 'A grammar error occurred.';
                    break;
                case 'language-not-supported':
                    message = 'The language is not supported.';
                    break;
                case 'network':
                    message = 'A network error occurred.';
                    break;
                case 'no-speech':
                    // 1. Ignore this error as it is expected when no speech is detected
                    // 2. Stop listening to trigger the end event
                    this.stopListening();
                    return;
                case 'not-allowed':
                    message = 'Permission to use microphone is not allowed.';
                    break;
                case 'service-not-allowed':
                    message = 'The speech recognition service is not allowed.';
                    break;
            }
            this.notifyErrorListeners({
                message,
            });
        };
        this.resultEventListener = (event) => {
            let isFinal = false;
            const transcripts = [];
            for (let i = event.resultIndex; i < event.results.length; i++) {
                const result = event.results[i];
                isFinal = result.isFinal;
                transcripts.push(result[0].transcript);
            }
            if (isFinal) {
                this.notifyResultsListeners({
                    result: transcripts.join(''),
                });
                // Stop listening to trigger the end event
                this.stopListening();
            }
            else {
                this.notifyPartialResultsListeners({
                    result: transcripts.join(''),
                });
            }
        };
        this.speechStartListener = () => {
            this.notifySpeechStartListeners();
        };
        this.speechEndListener = () => {
            this.notifySpeechEndListeners();
            // Stop listening to trigger the end event
            this.stopListening();
        };
    }
    async getLanguages() {
        throw this.createUnimplementedException();
    }
    async getOnDeviceLanguages() {
        throw this.createUnimplementedException();
    }
    async downloadOnDeviceLanguage(_options, _callback) {
        throw this.createUnimplementedException();
    }
    async isAvailable() {
        return { isAvailable: this._isAvailable };
    }
    async isListening() {
        return { isListening: !!this.recognizer };
    }
    async startListening(options) {
        // Check if the plugin is available
        if (!this._isAvailable) {
            throw this.createUnavailableException();
        }
        // Check if the plugin is already listening
        if (this.recognizer) {
            this.stopListening();
        }
        this.recognizer = new SpeechRecognition();
        this.recognizer.addEventListener('end', () => this.endEventListener);
        this.recognizer.addEventListener('error', event => this.errorEventListener(event));
        this.recognizer.addEventListener('result', this.resultEventListener);
        this.recognizer.addEventListener('speechstart', this.speechStartListener);
        this.recognizer.addEventListener('speechend', this.speechEndListener);
        if (options.language) {
            this.recognizer.lang = options.language;
        }
        this.recognizer.continuous = false;
        this.recognizer.interimResults = true;
        // Start listening
        this.recognizer.start();
        // Notify listeners
        this.notifyStartListeners();
    }
    async stopListening() {
        if (this.recognizer) {
            // Stop listening
            this.recognizer.stop();
            this.recognizer.removeEventListener('end', this.endEventListener);
            this.recognizer.removeEventListener('error', this.errorEventListener);
            this.recognizer.removeEventListener('result', this.resultEventListener);
            this.recognizer.removeEventListener('speechstart', this.speechStartListener);
            this.recognizer.removeEventListener('speechend', this.speechEndListener);
            this.recognizer = undefined;
            // Notify listeners
            this.notifyEndListeners();
        }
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
    createUnimplementedException() {
        return new CapacitorException('This plugin method is not implemented on web.', ExceptionCode.Unimplemented);
    }
    createUnavailableException() {
        return new CapacitorException('This plugin method is not available on this platform.', ExceptionCode.Unavailable);
    }
    notifyEndListeners() {
        this.notifyListeners(SpeechRecognitionWeb.eventEnd, {});
    }
    notifyErrorListeners(event) {
        this.notifyListeners(SpeechRecognitionWeb.eventError, event);
    }
    notifyPartialResultsListeners(event) {
        this.notifyListeners(SpeechRecognitionWeb.eventPartialResult, event);
    }
    notifyResultsListeners(event) {
        this.notifyListeners(SpeechRecognitionWeb.eventResult, event);
    }
    notifySpeechStartListeners() {
        this.notifyListeners(SpeechRecognitionWeb.eventSpeechStart, {});
    }
    notifySpeechEndListeners() {
        this.notifyListeners(SpeechRecognitionWeb.eventSpeechEnd, {});
    }
    notifyStartListeners() {
        this.notifyListeners(SpeechRecognitionWeb.eventStart, {});
    }
}
SpeechRecognitionWeb.eventEnd = 'end';
SpeechRecognitionWeb.eventError = 'error';
SpeechRecognitionWeb.eventPartialResult = 'partialResult';
SpeechRecognitionWeb.eventResult = 'result';
SpeechRecognitionWeb.eventSpeechStart = 'speechStart';
SpeechRecognitionWeb.eventSpeechEnd = 'speechEnd';
SpeechRecognitionWeb.eventStart = 'start';
//# sourceMappingURL=web.js.map