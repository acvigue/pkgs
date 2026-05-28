import { WebPlugin } from '@capacitor/core';
import { RecordingStatus } from './definitions';
export class AudioRecorderWeb extends WebPlugin {
    constructor() {
        super(...arguments);
        this.accumulatedTime = 0;
        this.chunks = [];
        this.recordingStatus = RecordingStatus.Inactive;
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
        this.recordingStatus = RecordingStatus.Paused;
    }
    async resumeRecording() {
        if (this.mediaRecorder) {
            this.mediaRecorder.resume();
        }
        this.recordingStatus = RecordingStatus.Recording;
    }
    async startRecording(_options) {
        if (this.recordingStatus !== RecordingStatus.Inactive) {
            this.cancelRecording();
        }
        this.mediaStream = await navigator.mediaDevices.getUserMedia({
            audio: true,
        });
        this.mediaRecorder = new MediaRecorder(this.mediaStream);
        this.chunks = [];
        this.recordingStatus = RecordingStatus.Recording;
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
        if (this.recordingStatus === RecordingStatus.Inactive) {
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
                    this.recordingStatus = RecordingStatus.Inactive;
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
        this.recordingStatus = RecordingStatus.Inactive;
    }
}
AudioRecorderWeb.errorRecordingNotStarted = 'Recording has not been started.';
AudioRecorderWeb.errorUnknown = 'An unknown error has occurred.';
//# sourceMappingURL=web.js.map