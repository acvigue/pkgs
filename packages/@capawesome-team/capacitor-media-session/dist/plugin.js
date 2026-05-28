var capacitorMediaSession = (function (exports, core) {
    'use strict';

    /// <reference types="@capacitor/cli" />
    /**
     * @since 0.0.1
     */
    exports.MediaSessionAction = void 0;
    (function (MediaSessionAction) {
        /**
         * @since 0.0.1
         */
        MediaSessionAction["Play"] = "PLAY";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["Pause"] = "PAUSE";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["SeekBackward"] = "SEEK_BACKWARD";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["SeekForward"] = "SEEK_FORWARD";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["PreviousTrack"] = "PREVIOUS_TRACK";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["NextTrack"] = "NEXT_TRACK";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["SkipAd"] = "SKIP_AD";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["Stop"] = "STOP";
        /**
         * @since 0.0.1
         */
        MediaSessionAction["SeekTo"] = "SEEK_TO";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["ToggleMicrophone"] = "TOGGLE_MICROPHONE";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["ToggleCamera"] = "TOGGLE_CAMERA";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["ToggleScreenShare"] = "TOGGLE_SCREEN_SHARE";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["HangUp"] = "HANG_UP";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["PreviousSlide"] = "PREVIOUS_SLIDE";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["NextSlide"] = "NEXT_SLIDE";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["EnterPictureInPicture"] = "ENTER_PICTURE_IN_PICTURE";
        /**
         * Only available on Web.
         *
         * @since 0.0.1
         */
        MediaSessionAction["VoiceActivity"] = "VOICE_ACTIVITY";
    })(exports.MediaSessionAction || (exports.MediaSessionAction = {}));
    /**
     * @since 0.0.1
     */
    exports.MediaSessionPlaybackState = void 0;
    (function (MediaSessionPlaybackState) {
        /**
         * @since 0.0.1
         */
        MediaSessionPlaybackState["None"] = "NONE";
        /**
         * @since 0.0.1
         */
        MediaSessionPlaybackState["Paused"] = "PAUSED";
        /**
         * @since 0.0.1
         */
        MediaSessionPlaybackState["Playing"] = "PLAYING";
    })(exports.MediaSessionPlaybackState || (exports.MediaSessionPlaybackState = {}));

    const MediaSession = core.registerPlugin('MediaSession', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.MediaSessionWeb()),
    });

    /* eslint-disable @typescript-eslint/ban-ts-comment */
    class MediaSessionWeb extends core.WebPlugin {
        async registerActionHandler({ action, }) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.setActionHandler(
                // @ts-ignore
                action.replace(/_/g, '').toLowerCase(), 
                // @ts-ignore
                event => this.actionHandler(event, action));
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        async setCameraActive({ active }) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.setCameraActive(active);
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        async setMetadata(options) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.metadata = new MediaMetadata({
                    album: options.album,
                    artist: options.artist,
                    artwork: options.artwork,
                    title: options.title,
                });
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        async setMicrophoneActive({ active }) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.setMicrophoneActive(active);
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        async setPlaybackState({ playbackState, }) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.playbackState = playbackState.toLowerCase();
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        async setPositionState({ duration, playbackRate, position, }) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.setPositionState({
                    duration,
                    playbackRate,
                    position,
                });
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        async setSeekOffset(_options) {
            throw this.throwUnavailableError();
        }
        async unregisterActionHandler({ action, }) {
            if ('mediaSession' in navigator) {
                // @ts-ignore
                navigator.mediaSession.setActionHandler(
                // @ts-ignore
                action.replace(/_/g, '').toLowerCase(), null);
            }
            else {
                throw this.throwUnavailableError();
            }
        }
        actionHandler(event, action) {
            var _a, _b, _c;
            const fastSeek = (_a = event['fastSeek']) !== null && _a !== void 0 ? _a : undefined;
            const seekOffset = (_b = event['seekOffset']) !== null && _b !== void 0 ? _b : undefined;
            const seekTime = (_c = event['seekTime']) !== null && _c !== void 0 ? _c : undefined;
            this.notifyListeners('action', { action, fastSeek, seekOffset, seekTime });
        }
        throwUnavailableError() {
            return new core.CapacitorException('This plugin method is not available on this platform.', core.ExceptionCode.Unavailable);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        MediaSessionWeb: MediaSessionWeb
    });

    exports.MediaSession = MediaSession;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
