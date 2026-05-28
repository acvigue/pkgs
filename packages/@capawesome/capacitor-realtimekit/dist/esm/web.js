import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
export class RealtimeKitWeb extends WebPlugin {
    async initialize() {
        throw this.createUnimplementedException();
    }
    async startMeeting(_options) {
        throw this.createUnimplementedException();
    }
    createUnimplementedException() {
        return new CapacitorException('Not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
//# sourceMappingURL=web.js.map