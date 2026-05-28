import { registerPlugin } from '@capacitor/core';
const AssetManager = registerPlugin('AssetManager', {
    web: () => import('./web').then(m => new m.AssetManagerWeb()),
});
export * from './definitions';
export { AssetManager };
//# sourceMappingURL=index.js.map