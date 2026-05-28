import { registerPlugin } from '@capacitor/core';
const ManagedConfigurations = registerPlugin('ManagedConfigurations', {
    web: () => import('./web').then(m => new m.ManagedConfigurationsWeb()),
});
export * from './definitions';
export { ManagedConfigurations };
//# sourceMappingURL=index.js.map