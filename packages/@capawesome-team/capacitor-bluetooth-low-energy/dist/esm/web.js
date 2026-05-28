import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class BluetoothLowEnergyWeb extends WebPlugin {
    async connect(_options) {
        throw this.createUnimplementedException();
    }
    async createBond(_options) {
        throw this.createUnimplementedException();
    }
    async disconnect() {
        throw this.createUnimplementedException();
    }
    async discoverServices() {
        throw this.createUnimplementedException();
    }
    async getConnectedDevices() {
        throw this.createUnimplementedException();
    }
    async getServices(_options) {
        throw this.createUnimplementedException();
    }
    async isAvailable() {
        return { isAvailable: false };
    }
    async isBonded(_options) {
        throw this.createUnimplementedException();
    }
    async isEnabled() {
        throw this.createUnimplementedException();
    }
    async isLocationEnabled() {
        throw this.createUnimplementedException();
    }
    async initialize() {
        throw this.createUnimplementedException();
    }
    async openAppSettings() {
        throw this.createUnimplementedException();
    }
    async openBluetoothSettings() {
        throw this.createUnimplementedException();
    }
    async openLocationSettings() {
        throw this.createUnimplementedException();
    }
    async readCharacteristic(_options) {
        throw this.createUnimplementedException();
    }
    async readDescriptor(_options) {
        throw this.createUnimplementedException();
    }
    async readRssi(_options) {
        throw this.createUnimplementedException();
    }
    async requestConnectionPriority(_options) {
        throw this.createUnimplementedException();
    }
    async requestMtu(_options) {
        throw this.createUnimplementedException();
    }
    async setCharacteristicValue(_options) {
        throw this.createUnimplementedException();
    }
    async startAdvertising(_options) {
        throw this.createUnimplementedException();
    }
    async startCharacteristicNotifications(_options) {
        throw this.createUnimplementedException();
    }
    async startScan() {
        throw this.createUnimplementedException();
    }
    async startForegroundService(_options) {
        throw this.createUnimplementedException();
    }
    async stopAdvertising() {
        throw this.createUnimplementedException();
    }
    async stopCharacteristicNotifications(_options) {
        throw this.createUnimplementedException();
    }
    async stopForegroundService() {
        throw this.createUnimplementedException();
    }
    async stopScan() {
        throw this.createUnimplementedException();
    }
    async writeCharacteristic(_options) {
        throw this.createUnimplementedException();
    }
    async writeDescriptor(_options) {
        throw this.createUnimplementedException();
    }
    async checkPermissions() {
        throw this.createUnimplementedException();
    }
    async requestPermissions() {
        throw this.createUnimplementedException();
    }
    createUnimplementedException() {
        return new CapacitorException('Not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map