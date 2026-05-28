var capacitorPedometer = (function (exports, core) {
    'use strict';

    const Pedometer = core.registerPlugin('Pedometer', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.PedometerWeb()),
    });

    class PedometerWeb extends core.WebPlugin {
        async getMeasurement(_options) {
            throw this.createUnimplementedException();
        }
        async isAvailable() {
            return {
                cadence: false,
                distance: false,
                pace: false,
                floorCounting: false,
                stepCounting: false,
            };
        }
        async startMeasurementUpdates() {
            throw this.createUnimplementedException();
        }
        async stopMeasurementUpdates() {
            throw this.createUnimplementedException();
        }
        async checkPermissions() {
            return { activityRecognition: 'denied' };
        }
        async requestPermissions() {
            return { activityRecognition: 'denied' };
        }
        createUnimplementedException() {
            return new core.CapacitorException('Not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        PedometerWeb: PedometerWeb
    });

    exports.Pedometer = Pedometer;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
