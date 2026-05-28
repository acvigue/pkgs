import { registerPlugin } from '@capacitor/core';
const Oauth = registerPlugin('Oauth', {
    web: () => import('./web').then(m => new m.OauthWeb()),
});
export * from './definitions';
export { Oauth };
//# sourceMappingURL=index.js.map