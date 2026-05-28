import type { PluginListenerHandle } from '@capacitor/core';
declare module '@capacitor/cli' {
    interface PluginsConfig {
        MediaSession?: {
            /**
             * The name of the drawable resource to use as the small icon in the media notification.
             *
             * The resource name should not include the `R.drawable.` prefix or file extension.
             * For example, if you have `res/drawable/ic_notification.png`, set this to `"ic_notification"`.
             *
             * If the resource is not found, the default Android media play icon will be used.
             *
             * **Attention:** The icon should be white pixels on a transparent background. Otherwise,
             * a white square or circle may be displayed instead of the icon.
             *
             * Only available on Android.
             *
             * @since 8.1.0
             * @default "ic_media_play"
             * @example "ic_notification"
             */
            smallIcon?: string;
        };
    }
}
export interface MediaSessionPlugin {
    /**
     * Register a handler for a media session action.
     *
     * If the action handler is registered, the media session will respond to the action
     * by calling the `action` event listener. If the action handler is not registered,
     * the media session will not respond to the action.
     *
     * Make sure to unregister the action handler when it is no longer needed.
     *
     * @since 0.0.1
     */
    registerActionHandler(options: RegisterActionHandlerOptions): Promise<void>;
    /**
     * Set the camera active state.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     */
    setCameraActive(options: SetCameraActiveOptions): Promise<void>;
    /**
     * Set the metadata for the media session.
     *
     * @since 0.0.1
     */
    setMetadata(options: SetMetadataOptions): Promise<void>;
    /**
     * Set the microphone active state.
     *
     * Only available on Web.
     *
     * @since 0.0.1
     */
    setMicrophoneActive(options: SetMicrophoneActive): Promise<void>;
    /**
     * Set the playback state.
     *
     * @since 0.0.1
     */
    setPlaybackState(options: SetPlaybackStateOptions): Promise<void>;
    /**
     * Set the position state.
     *
     * @since 0.0.1
     */
    setPositionState(options: SetPositionStateOptions): Promise<void>;
    /**
     * Set the seek offset for the `SeekForward` and `SeekBackward` actions.
     *
     * The offset controls both the value emitted in the `action` event's
     * `seekOffset` property and the offset displayed by the OS (e.g., the
     * number badge on the iOS lock-screen skip button).
     *
     * Can be called at any time; the new offset is applied immediately.
     *
     * Only available on Android and iOS.
     *
     * @since 8.3.0
     */
    setSeekOffset(options: SetSeekOffsetOptions): Promise<void>;
    /**
     * Unregister a handler for a media session action.
     *
     * If the action handler is unregistered, the media session will no longer respond to the action
     * and the `action` event listener will no longer be called for the specific action.
     *
     * @since 0.0.1
     */
    unregisterActionHandler(options: UnregisterActionHandlerOptions): Promise<void>;
    /**
     * @since 0.0.1
     */
    addListener(eventName: 'action', listenerFunc: (event: ActionEvent) => void): Promise<PluginListenerHandle>;
    /**
     * Remove all listeners for this plugin.
     *
     * @since 0.0.1
     */
    removeAllListeners(): Promise<void>;
}
/**
 * @since 0.0.1
 */
export interface RegisterActionHandlerOptions {
    /**
     * The action to handle.
     *
     * @since 0.0.1
     * @example MediaSessionAction.Play
     */
    action: MediaSessionAction;
}
/**
 * @since 0.0.1
 */
export interface SetCameraActiveOptions {
    /**
     * Whether or not the camera is active.
     *
     * @since 0.0.1
     * @example true
     */
    active: boolean;
}
/**
 * @since 0.0.1
 */
export interface SetMetadataOptions {
    /**
     * @since 0.0.1
     */
    album: string;
    /**
     * @since 0.0.1
     */
    artist: string;
    /**
     * Only available on iOS and Web.
     *
     * @since 0.0.1
     */
    artwork: MediaMetadataArtwork[];
    /**
     * @since 0.0.1
     */
    title: string;
}
/**
 * @since 0.0.1
 */
export interface SetMicrophoneActive {
    /**
     * Whether or not the microphone is active.
     *
     * @since 0.0.1
     * @example true
     */
    active: boolean;
}
/**
 * @since 0.0.1
 */
export interface SetPlaybackStateOptions {
    /**
     * The playback state to set.
     *
     * @since 0.0.1
     * @example MediaSessionPlaybackState.Playing
     */
    playbackState: MediaSessionPlaybackState;
}
/**
 * @since 0.0.1
 */
export interface SetPositionStateOptions {
    /**
     * The duration of the media in seconds.
     *
     * @since 0.0.1
     * @example 120
     */
    duration?: number;
    /**
     * The playback rate of the media.
     *
     * @since 0.0.1
     * @example 1.0
     */
    playbackRate?: number;
    /**
     * The current position of the media in seconds.
     *
     * @since 0.0.1
     * @example 30
     */
    position?: number;
}
/**
 * @since 8.3.0
 */
export interface SetSeekOffsetOptions {
    /**
     * The offset in seconds for the `SeekBackward` action.
     *
     * Must be greater than `0`. If not provided, the current value is kept.
     *
     * @since 8.3.0
     * @default 10
     * @example 15
     */
    seekBackwardOffset?: number;
    /**
     * The offset in seconds for the `SeekForward` action.
     *
     * Must be greater than `0`. If not provided, the current value is kept.
     *
     * @since 8.3.0
     * @default 10
     * @example 30
     */
    seekForwardOffset?: number;
}
/**
 * @since 0.0.1
 */
export interface UnregisterActionHandlerOptions {
    /**
     * The action to unregister.
     *
     * @since 0.0.1
     * @example MediaSessionAction.Play
     */
    action: MediaSessionAction;
}
/**
 * @since 0.0.1
 */
export interface ActionEvent {
    /**
     * The action that was handled.
     *
     * @since 0.0.1
     * @example MediaSessionAction.Play
     */
    action: MediaSessionAction;
    /**
     * Whether or not the action was a fast seek.
     *
     * @since 0.0.1
     * @example true
     */
    fastSeek?: boolean;
    /**
     * The offset in seconds to seek to.
     *
     * @since 0.0.1
     * @example 30
     */
    seekOffset?: number;
    /**
     * The time in seconds to seek to.
     *
     * @since 0.0.1
     * @example 30
     */
    seekTime?: number;
}
/**
 * @since 0.0.1
 */
export type CallbackId = string;
/**
 * @since 0.0.1
 */
export interface MediaMetadataArtwork {
    /**
     * The size of the artwork.
     *
     * @since 0.0.1
     * @example "96x96"
     */
    sizes?: string;
    /**
     * The URL from which the user agent fetches the image's data.
     *
     * @since 0.0.1
     * @example "https://dummyimage.com/96x96"
     */
    src: string;
    /**
     * The MIME type hint for the user agent.
     *
     * @since 0.0.1
     * @example "image/png"
     */
    type?: string;
}
/**
 * @since 0.0.1
 */
export declare enum MediaSessionAction {
    /**
     * @since 0.0.1
     */
    Play = "PLAY",
    /**
     * @since 0.0.1
     */
    Pause = "PAUSE",
    /**
     * @since 0.0.1
     */
    SeekBackward = "SEEK_BACKWARD",
    /**
     * @since 0.0.1
     */
    SeekForward = "SEEK_FORWARD",
    /**
     * @since 0.0.1
     */
    PreviousTrack = "PREVIOUS_TRACK",
    /**
     * @since 0.0.1
     */
    NextTrack = "NEXT_TRACK",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    SkipAd = "SKIP_AD",
    /**
     * @since 0.0.1
     */
    Stop = "STOP",
    /**
     * @since 0.0.1
     */
    SeekTo = "SEEK_TO",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    ToggleMicrophone = "TOGGLE_MICROPHONE",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    ToggleCamera = "TOGGLE_CAMERA",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    ToggleScreenShare = "TOGGLE_SCREEN_SHARE",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    HangUp = "HANG_UP",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    PreviousSlide = "PREVIOUS_SLIDE",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    NextSlide = "NEXT_SLIDE",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    EnterPictureInPicture = "ENTER_PICTURE_IN_PICTURE",
    /**
     * Only available on Web.
     *
     * @since 0.0.1
     */
    VoiceActivity = "VOICE_ACTIVITY"
}
/**
 * @since 0.0.1
 */
export declare enum MediaSessionPlaybackState {
    /**
     * @since 0.0.1
     */
    None = "NONE",
    /**
     * @since 0.0.1
     */
    Paused = "PAUSED",
    /**
     * @since 0.0.1
     */
    Playing = "PLAYING"
}
