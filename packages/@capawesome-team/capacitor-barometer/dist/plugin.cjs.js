'use strict';

var core = require('@capacitor/core');

const Barometer = core.registerPlugin('Barometer', {
    web: () => Promise.resolve().then(function () { return web; }).then(m => new m.BarometerWeb()),
});

class BarometerWeb extends core.WebPlugin {
    async getMeasurement() {
        throw this.createUnimplementedException();
    }
    async isAvailable() {
        return { isAvailable: false };
    }
    async startMeasurementUpdates() {
        throw this.createUnimplementedException();
    }
    async stopMeasurementUpdates() {
        throw this.createUnimplementedException();
    }
    async checkPermissions() {
        throw this.createUnimplementedException();
    }
    async requestPermissions() {
        throw this.createUnimplementedException();
    }
    createUnimplementedException() {
        return new core.CapacitorException('Not implemented on this platform.', core.ExceptionCode.Unimplemented);
    }
}

var web = /*#__PURE__*/Object.freeze({
    __proto__: null,
    BarometerWeb: BarometerWeb
});

exports.Barometer = Barometer;
//# sourceMappingURL=plugin.cjs.js.map
