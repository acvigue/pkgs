import { registerPlugin } from '@capacitor/core';
const GrafanaFaro = registerPlugin('GrafanaFaro', {
    web: () => import('./web').then(m => new m.GrafanaFaroWeb()),
});
export * from './definitions';
export { GrafanaFaro };
//# sourceMappingURL=index.js.map