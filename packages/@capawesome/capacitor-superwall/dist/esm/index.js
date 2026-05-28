import { registerPlugin } from '@capacitor/core';
const Superwall = registerPlugin('Superwall', {
    web: () => import('./web').then(m => new m.SuperwallWeb()),
});
export * from './definitions';
export { Superwall };
//# sourceMappingURL=index.js.map