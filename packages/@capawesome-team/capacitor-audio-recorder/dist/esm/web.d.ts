import { WebPlugin } from '@capacitor/core';
import type { AudioRecorderPlugin, GetRecordingStatusResult, PermissionStatus, StartRecordingOptions, StopRecordingResult } from './definitions';
export declare class AudioRecorderWeb extends WebPlugin implements AudioRecorderPlugin {
    private static errorRecordingNotStarted;
    private static errorUnknown;
    private accumulatedTime;
    private chunks;
    private mediaRecorder;
    private recordingStatus;
    private startTime;
    private mediaStream;
    cancelRecording(): Promise<void>;
    getRecordingStatus(): Promise<GetRecordingStatusResult>;
    pauseRecording(): Promise<void>;
    resumeRecording(): Promise<void>;
    startRecording(_options?: StartRecordingOptions): Promise<void>;
    stopRecording(): Promise<StopRecordingResult>;
    checkPermissions(): Promise<PermissionStatus>;
    requestPermissions(): Promise<PermissionStatus>;
    private notifyRecordingErrorListeners;
    private notifyRecordingPausedListeners;
    private notifyRecordingStoppedListeners;
    private stopMediaRecorder;
}
