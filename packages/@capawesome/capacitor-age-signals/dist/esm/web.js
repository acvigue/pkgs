import { WebPlugin } from '@capacitor/core';
export class AgeSignalsWeb extends WebPlugin {
    async checkAgeSignals(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async checkEligibility() {
        throw this.unimplemented('Not implemented on web.');
    }
    async setUseFakeManager(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async setNextAgeSignalsResult(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
    async setNextAgeSignalsException(_options) {
        throw this.unimplemented('Not implemented on web.');
    }
}
//# sourceMappingURL=web.js.map