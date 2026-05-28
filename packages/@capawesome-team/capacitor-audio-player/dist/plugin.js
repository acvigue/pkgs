var capacitorAudioPlayer = (function (exports, core) {
    'use strict';

    const AudioPlayer = core.registerPlugin('AudioPlayer', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.AudioPlayerWeb()),
    });

    class AudioPlayerWeb extends core.WebPlugin {
        constructor() {
            super(...arguments);
            this.ctx = null;
            this.gain = null;
            this.source = null;
            this.buffer = null;
            this.startedAtSec = 0;
            this.offsetSec = 0;
            this.playing = false;
            this.looping = false;
            this.playbackRate = 1;
            this.volumeLinear = 1;
            this.playToken = 0;
        }
        async getCurrentPosition() {
            if (!this.ctx || !this.buffer)
                return { position: 0 };
            return { position: Math.round(this.positionSec() * 1000) };
        }
        async getDuration() {
            return { duration: await this.getDurationMsInternal() };
        }
        async isPlaying() {
            return { isPlaying: this.playing };
        }
        async pause() {
            if (!this.ctx || !this.buffer || !this.playing)
                return;
            this.safeStopSource();
            this.offsetSec = this.positionSec();
            this.playing = false;
        }
        async play({ blob, loop, position, rate, src, volume, }) {
            let input;
            if (blob) {
                input = blob;
            }
            else if (src) {
                input = src;
            }
            else {
                throw this.unavailable('blob or src must be provided.');
            }
            await this.ensureAudioGraph();
            const token = ++this.playToken;
            this.safeStopSource();
            const buffer = await this.decodeInput(input);
            if (token !== this.playToken) {
                // in case of concurrent play calls return when tokens don't match
                return;
            }
            this.playToken = 0;
            this.buffer = buffer;
            this.looping = loop !== null && loop !== void 0 ? loop : false;
            if (typeof volume === 'number') {
                this.setGain(volume);
            }
            this.playbackRate = typeof rate === 'number' ? rate : 1;
            this.offsetSec =
                this.clampMs(position !== null && position !== void 0 ? position : 0, 0, await this.getDurationMsInternal()) / 1000;
            await this.startFromOffset();
        }
        async resume() {
            if (!this.ctx || !this.buffer)
                return;
            if (this.playing)
                return;
            await this.startFromOffset();
        }
        async seekTo(options) {
            if (!this.buffer)
                throw this.unavailable('No audio loaded.');
            await this.ensureAudioGraph();
            const durationMs = await this.getDurationMsInternal();
            this.offsetSec = this.clampMs(options.position, 0, durationMs) / 1000;
            if (this.playing) {
                await this.startFromOffset();
            }
        }
        async setRate({ rate }) {
            this.playbackRate = rate;
            if (this.source) {
                this.source.playbackRate.value = rate;
            }
        }
        async setVolume({ volume }) {
            await this.ensureAudioGraph();
            this.setGain(volume);
        }
        async stop(_options) {
            this.safeStopSource();
            this.offsetSec = 0;
            this.playing = false;
            this.buffer = null;
        }
        async ensureAudioGraph() {
            var _a;
            const Ctx = (_a = window.AudioContext) !== null && _a !== void 0 ? _a : window.webkitAudioContext;
            if (!Ctx) {
                throw this.unavailable('Web Audio not supported');
            }
            if (!this.ctx) {
                this.ctx = new Ctx();
            }
            if (!this.gain) {
                this.gain = this.ctx.createGain();
                this.gain.gain.setValueAtTime(this.volumeLinear, this.ctx.currentTime);
                this.gain.connect(this.ctx.destination);
            }
            if (this.ctx.state === 'suspended') {
                try {
                    await this.ctx.resume();
                }
                catch (_b) {
                    /* noop */
                }
            }
        }
        async decodeInput(input) {
            let arrayBuffer;
            if (typeof input === 'string') {
                const url = this.normalizeSrc(input);
                const res = await fetch(url);
                if (!res.ok) {
                    throw new Error('Failed to fetch audio.');
                }
                else {
                    arrayBuffer = await res.arrayBuffer();
                }
            }
            else {
                arrayBuffer = await input.arrayBuffer();
            }
            if (!this.ctx) {
                throw this.unavailable('AudioContext not initialized.');
            }
            return this.ctx.decodeAudioData(arrayBuffer);
        }
        async startFromOffset() {
            if (!this.ctx || !this.buffer || !this.gain) {
                throw this.unavailable('Audio graph not initialized.');
            }
            this.safeStopSource();
            const src = this.ctx.createBufferSource();
            src.buffer = this.buffer;
            src.loop = this.looping;
            src.playbackRate.value = this.playbackRate;
            src.connect(this.gain);
            src.onended = () => {
                if (!src.loop) {
                    this.playing = false;
                    this.source = null;
                    this.startedAtSec = 0;
                    this.offsetSec = this.buffer ? this.buffer.duration : 0;
                    this.notifyStopListeners();
                }
            };
            const offsetSec = this.clampSec(this.offsetSec, 0, this.buffer.duration);
            this.startedAtSec = this.ctx.currentTime;
            this.offsetSec = offsetSec;
            try {
                src.start(0, offsetSec);
            }
            catch (_a) {
                const tiny = Math.max(0, this.buffer.duration - 0.001);
                src.start(0, tiny);
                this.offsetSec = tiny;
            }
            this.source = src;
            this.playing = true;
        }
        safeStopSource() {
            if (this.source) {
                try {
                    this.source.onended = null;
                    this.source.stop();
                }
                catch (_a) {
                    /* noop */
                }
                try {
                    this.source.disconnect();
                }
                catch (_b) {
                    /* noop */
                }
                this.source = null;
            }
        }
        setGain(volume0to100) {
            const volume = this.clamp(volume0to100, 0, 100) / 100;
            this.volumeLinear = volume;
            if (this.gain && this.ctx) {
                const currentTime = this.ctx.currentTime;
                this.gain.gain.cancelScheduledValues(currentTime);
                this.gain.gain.setValueAtTime(this.gain.gain.value, currentTime);
                this.gain.gain.linearRampToValueAtTime(volume, currentTime + 0.01);
            }
        }
        positionSec(now) {
            var _a;
            if (now === void 0) { now = (_a = this.ctx) === null || _a === void 0 ? void 0 : _a.currentTime; }
            if (!this.buffer || !now)
                return 0;
            const elapsed = this.playing ? now - this.startedAtSec : 0;
            let pos = this.offsetSec + elapsed * this.playbackRate;
            if (this.looping && this.buffer.duration > 0) {
                pos = pos % this.buffer.duration;
            }
            return this.clampSec(pos, 0, this.buffer.duration);
        }
        async getDurationMsInternal() {
            if (!this.buffer)
                return 0;
            return Math.round(this.buffer.duration * 1000);
        }
        clamp(value, min, max) {
            return Math.min(max, Math.max(min, value));
        }
        clampSec(valueSec, minSec, maxSec) {
            return Math.min(maxSec, Math.max(minSec, valueSec));
        }
        clampMs(valueMs, minMs, maxMs) {
            return Math.min(maxMs, Math.max(minMs, valueMs));
        }
        normalizeSrc(src) {
            if (/^(https?:|data:|blob:|file:)/i.test(src)) {
                return src;
            }
            if (!src.startsWith('/')) {
                return '/' + src;
            }
            return src;
        }
        notifyStopListeners() {
            this.notifyListeners(AudioPlayerWeb.eventStop, {});
        }
    }
    AudioPlayerWeb.eventStop = 'stop';

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        AudioPlayerWeb: AudioPlayerWeb
    });

    exports.AudioPlayer = AudioPlayer;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
