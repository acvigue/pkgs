import { registerPlugin } from '@capacitor/core';
const SquareMobilePayments = registerPlugin('SquareMobilePayments', {
    web: () => import('./web').then(m => new m.SquareMobilePaymentsWeb()),
});
export * from './definitions';
export { SquareMobilePayments };
//# sourceMappingURL=index.js.map