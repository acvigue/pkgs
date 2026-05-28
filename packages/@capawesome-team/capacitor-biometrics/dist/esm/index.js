import { registerPlugin } from '@capacitor/core';
const Biometrics = registerPlugin('Biometrics', {
    web: () => import('./web').then(m => new m.BiometricsWeb()),
});
export * from './definitions';
export { Biometrics };
//# sourceMappingURL=index.js.map