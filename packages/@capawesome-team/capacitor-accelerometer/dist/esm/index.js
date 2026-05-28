import { registerPlugin } from '@capacitor/core';
const Accelerometer = registerPlugin('Accelerometer', {
    web: () => import('./web').then(m => new m.AccelerometerWeb()),
});
export * from './definitions';
export { Accelerometer };
//# sourceMappingURL=index.js.map