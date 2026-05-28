import { registerPlugin } from '@capacitor/core';
const Libsql = registerPlugin('Libsql', {
    web: () => import('./web').then(m => new m.LibsqlWeb()),
});
export * from './definitions';
export { Libsql };
//# sourceMappingURL=index.js.map