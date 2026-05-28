/* eslint-disable @typescript-eslint/ban-ts-comment */
import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class MediaSessionWeb extends WebPlugin {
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
        return new CapacitorException('This plugin method is not available on this platform.', ExceptionCode.Unavailable);
    }
}
//# sourceMappingURL=web.js.map