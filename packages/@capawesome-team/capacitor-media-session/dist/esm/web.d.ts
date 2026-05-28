import { WebPlugin } from '@capacitor/core';
import type { MediaSessionPlugin, RegisterActionHandlerOptions, SetCameraActiveOptions, SetMetadataOptions, SetMicrophoneActive, SetPlaybackStateOptions, SetPositionStateOptions, SetSeekOffsetOptions, UnregisterActionHandlerOptions } from './definitions';
export declare class MediaSessionWeb extends WebPlugin implements MediaSessionPlugin {
    registerActionHandler({ action, }: RegisterActionHandlerOptions): Promise<void>;
    setCameraActive({ active }: SetCameraActiveOptions): Promise<void>;
    setMetadata(options: SetMetadataOptions): Promise<void>;
    setMicrophoneActive({ active }: SetMicrophoneActive): Promise<void>;
    setPlaybackState({ playbackState, }: SetPlaybackStateOptions): Promise<void>;
    setPositionState({ duration, playbackRate, position, }: SetPositionStateOptions): Promise<void>;
    setSeekOffset(_options: SetSeekOffsetOptions): Promise<void>;
    unregisterActionHandler({ action, }: UnregisterActionHandlerOptions): Promise<void>;
    private actionHandler;
    private throwUnavailableError;
}
