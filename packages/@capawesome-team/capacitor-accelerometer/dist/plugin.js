var capacitorAccelerometer = (function (exports, core) {
    'use strict';

    const Accelerometer$1 = core.registerPlugin('Accelerometer', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.AccelerometerWeb()),
    });

    /* eslint-disable @typescript-eslint/ban-ts-comment */
    class AccelerometerWeb extends core.WebPlugin {
        constructor() {
            super(...arguments);
            this._isAvailable = 'Accelerometer' in window;
            this.measurementEventStarted = false;
        }
        async getMeasurement() {
            if (!this._isAvailable) {
                throw this.createUnavailableException();
            }
            const accelerometer = this.createOrGetAccelerometer();
            return new Promise((resolve, reject) => {
                accelerometer.onerror = (event) => {
                    console.error(event);
                    reject(event);
                };
                accelerometer.onreading = () => {
                    const measurement = this.readMeasurementFromAccelerometer();
                    accelerometer.stop();
                    resolve(measurement);
                };
                accelerometer.start();
            });
        }
        async isAvailable() {
            let isAvailable = false;
            if (!this._isAvailable) {
                return { isAvailable };
            }
            // According to an article on Chrome Developers (https://developer.chrome.com/docs/capabilities/web-apis/generic-sensor#feature-detection)
            // we also need to connect to the sensor for an actual meaningful feature detection
            const accelerometer = this.createOrGetAccelerometer();
            try {
                await new Promise(resolve => {
                    accelerometer.onerror = (event) => {
                        console.error(event);
                        isAvailable = false;
                        accelerometer.stop();
                        resolve();
                    };
                    accelerometer.onreading = () => {
                        isAvailable = true;
                        accelerometer.stop();
                        resolve();
                    };
                    accelerometer.start();
                });
            }
            catch (error) {
                console.error(error);
                isAvailable = false;
            }
            return { isAvailable };
        }
        async startMeasurementUpdates() {
            if (!this._isAvailable) {
                throw this.createUnavailableException();
            }
            if (this.measurementEventStarted) {
                return;
            }
            this.measurementEventStarted = true;
            const accelerometer = this.createOrGetAccelerometer();
            accelerometer.onreading = () => this.handleMeasurementEvent();
            accelerometer.start();
        }
        async stopMeasurementUpdates() {
            if (!this._isAvailable) {
                throw this.createUnavailableException();
            }
            if (!this.measurementEventStarted) {
                return;
            }
            this.measurementEventStarted = false;
            const accelerometer = this.createOrGetAccelerometer();
            accelerometer.stop();
            accelerometer.onreading = null;
        }
        async checkPermissions() {
            const { state } = await navigator.permissions.query({
                name: 'accelerometer',
            });
            return { accelerometer: state };
        }
        async requestPermissions() {
            const { state } = await navigator.permissions.query({
                name: 'accelerometer',
            });
            return { accelerometer: state };
        }
        async removeAllListeners() {
            await this.startMeasurementUpdates();
        }
        // @ts-ignore
        createOrGetAccelerometer() {
            if (!this._accelerometer) {
                // @ts-ignore
                this._accelerometer = new Accelerometer({
                    frequency: 10,
                });
            }
            return this._accelerometer;
        }
        createUnavailableException() {
            return new core.CapacitorException('This plugin method is not available on this platform.', core.ExceptionCode.Unavailable);
        }
        handleMeasurementEvent() {
            const measurement = this.readMeasurementFromAccelerometer();
            this.notifyListeners('measurement', measurement);
        }
        readMeasurementFromAccelerometer() {
            const accelerometer = this.createOrGetAccelerometer();
            return {
                x: Math.round((accelerometer.x / 9.81) * 100) / 100,
                y: Math.round((accelerometer.y / 9.81) * 100) / 100,
                z: Math.round((accelerometer.z / 9.81) * 100) / 100,
            };
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        AccelerometerWeb: AccelerometerWeb
    });

    exports.Accelerometer = Accelerometer$1;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
