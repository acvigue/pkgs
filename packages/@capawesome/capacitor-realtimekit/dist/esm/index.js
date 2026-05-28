import { registerPlugin } from '@capacitor/core';
const RealtimeKit = registerPlugin('RealtimeKit', {
    web: () => import('./web').then(m => new m.RealtimeKitWeb()),
});
export * from './definitions';
export { RealtimeKit };
//# sourceMappingURL=index.js.map