import { registerPlugin } from '@capacitor/core';
const ShareTarget = registerPlugin('ShareTarget', {
    web: () => import('./web').then(m => new m.ShareTargetWeb()),
});
export * from './definitions';
export { ShareTarget };
//# sourceMappingURL=index.js.map