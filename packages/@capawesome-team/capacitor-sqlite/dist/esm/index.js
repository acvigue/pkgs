import { registerPlugin } from '@capacitor/core';
const Sqlite = registerPlugin('Sqlite', {
    web: () => import('./web').then(m => new m.SqliteWeb()),
    electron: () => window.CapacitorCustomPlatform.plugins.Sqlite,
});
export * from './definitions';
export * from './sqlite-connection';
export * from './sqlite-key-value-store';
export { Sqlite };
//# sourceMappingURL=index.js.map