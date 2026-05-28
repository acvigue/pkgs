var capacitorGrafanaFaro = (function (exports, core, faroWebSdk) {
    'use strict';

    const GrafanaFaro = core.registerPlugin('GrafanaFaro', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.GrafanaFaroWeb()),
    });

    const ERROR_ALREADY_INITIALIZED = 'GrafanaFaro: already initialized.';
    const ERROR_NOT_INITIALIZED = 'GrafanaFaro: not initialized. Call `initialize(...)` first.';

    class GrafanaFaroWeb extends core.WebPlugin {
        async getSession() {
            const faro = this.requireFaro();
            const session = faro.api.getSession();
            if (!session) {
                return {};
            }
            return {
                attributes: session.attributes,
                id: session.id,
            };
        }
        async getView() {
            const faro = this.requireFaro();
            const view = faro.api.getView();
            return { name: view === null || view === void 0 ? void 0 : view.name };
        }
        async initialize(options) {
            if (this.faro) {
                throw new Error(ERROR_ALREADY_INITIALIZED);
            }
            const config = {
                apiKey: options.apiKey,
                app: {
                    environment: options.app.environment,
                    name: options.app.name,
                    namespace: options.app.namespace,
                    version: options.app.version,
                },
                ignoreErrors: options.ignoreErrors,
                ignoreUrls: options.ignoreUrls,
                instrumentations: this.buildInstrumentations(options),
                paused: options.paused,
                sessionTracking: {
                    samplingRate: options.sessionSamplingRate,
                },
                url: options.url,
                user: options.user,
                view: options.view,
            };
            this.faro = faroWebSdk.initializeFaro(config);
            if (options.sessionAttributes) {
                this.faro.api.setSession({
                    attributes: options.sessionAttributes,
                });
            }
        }
        async pause() {
            const faro = this.requireFaro();
            faro.pause();
        }
        async pushError(options) {
            const faro = this.requireFaro();
            const error = this.buildSyntheticError(options);
            faro.api.pushError(error, {
                context: options.context,
                stackFrames: this.mapStackFrames(options.stackFrames),
                type: options.type,
            });
        }
        async pushEvent(options) {
            var _a;
            const faro = this.requireFaro();
            faro.api.pushEvent(options.name, options.attributes, (_a = options.domain) !== null && _a !== void 0 ? _a : 'web');
        }
        async pushLog(options) {
            const faro = this.requireFaro();
            faro.api.pushLog([options.message], {
                context: options.context,
                level: options.level,
            });
        }
        async pushMeasurement(options) {
            const faro = this.requireFaro();
            faro.api.pushMeasurement({
                context: options.context,
                type: options.type,
                values: options.values,
            });
        }
        async resetSession() {
            const faro = this.requireFaro();
            faro.api.resetSession();
        }
        async resetUser() {
            const faro = this.requireFaro();
            faro.api.resetUser();
        }
        async setSession(options) {
            const faro = this.requireFaro();
            faro.api.setSession({
                attributes: options.attributes,
                id: options.id,
            });
        }
        async setUser(options) {
            const faro = this.requireFaro();
            faro.api.setUser({
                attributes: options.attributes,
                email: options.email,
                fullName: options.fullName,
                id: options.id,
                username: options.username,
            });
        }
        async setView(options) {
            const faro = this.requireFaro();
            faro.api.setView({ name: options.name });
        }
        async unpause() {
            const faro = this.requireFaro();
            faro.unpause();
        }
        buildInstrumentations(options) {
            var _a;
            const toggles = (_a = options.instrumentations) !== null && _a !== void 0 ? _a : {};
            const all = faroWebSdk.getWebInstrumentations({
                captureConsole: toggles.console !== false,
            });
            return all.filter(instrumentation => {
                switch (instrumentation.name) {
                    case '@grafana/faro-web-sdk:instrumentation-errors':
                        return toggles.errors !== false;
                    case '@grafana/faro-web-sdk:instrumentation-console':
                        return toggles.console !== false;
                    case '@grafana/faro-web-sdk:instrumentation-web-vitals':
                        return toggles.webVitals !== false;
                    case '@grafana/faro-web-sdk:instrumentation-view':
                        return toggles.view !== false;
                    case '@grafana/faro-web-sdk:instrumentation-performance':
                        return toggles.performance !== false;
                    default:
                        return true;
                }
            });
        }
        buildSyntheticError(options) {
            const error = new Error(options.value);
            error.name = options.type;
            return error;
        }
        mapStackFrames(frames) {
            if (!frames || frames.length === 0) {
                return undefined;
            }
            return frames.map(frame => {
                var _a, _b;
                return ({
                    colno: frame.columnNumber,
                    filename: (_a = frame.fileName) !== null && _a !== void 0 ? _a : '',
                    function: (_b = frame.functionName) !== null && _b !== void 0 ? _b : '',
                    lineno: frame.lineNumber,
                });
            });
        }
        requireFaro() {
            if (!this.faro) {
                throw new Error(ERROR_NOT_INITIALIZED);
            }
            return this.faro;
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        GrafanaFaroWeb: GrafanaFaroWeb
    });

    exports.GrafanaFaro = GrafanaFaro;

    return exports;

})({}, capacitorExports, grafanaFaroWebSdk);
//# sourceMappingURL=plugin.js.map
