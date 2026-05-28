import { registerPlugin } from '@capacitor/core';
const Pedometer = registerPlugin('Pedometer', {
    web: () => import('./web').then(m => new m.PedometerWeb()),
});
export * from './definitions';
export { Pedometer };
//# sourceMappingURL=index.js.map