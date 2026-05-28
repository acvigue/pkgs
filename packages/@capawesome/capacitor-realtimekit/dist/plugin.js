var capacitorRealtimeKit = (function (exports, core) {
    'use strict';

    const RealtimeKit = core.registerPlugin('RealtimeKit', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.RealtimeKitWeb()),
    });

    class RealtimeKitWeb extends core.WebPlugin {
        async initialize() {
            throw this.createUnimplementedException();
        }
        async startMeeting(_options) {
            throw this.createUnimplementedException();
        }
        createUnimplementedException() {
            return new core.CapacitorException('Not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        RealtimeKitWeb: RealtimeKitWeb
    });

    exports.RealtimeKit = RealtimeKit;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
