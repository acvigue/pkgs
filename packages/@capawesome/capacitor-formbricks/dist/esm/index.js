import { registerPlugin } from '@capacitor/core';
const Formbricks = registerPlugin('Formbricks', {
    web: () => import('./web').then(m => new m.FormbricksWeb()),
});
export * from './definitions';
export { Formbricks };
//# sourceMappingURL=index.js.map