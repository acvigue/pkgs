import { registerPlugin } from '@capacitor/core';
const AgeSignals = registerPlugin('AgeSignals', {
    web: () => import('./web').then(m => new m.AgeSignalsWeb()),
});
export * from './definitions';
export { AgeSignals };
//# sourceMappingURL=index.js.map