import { registerPlugin } from '@capacitor/core';
const Cloudinary = registerPlugin('Cloudinary', {
    web: () => import('./web').then(m => new m.CloudinaryWeb()),
});
export * from './definitions';
export * from './utils';
export { Cloudinary };
//# sourceMappingURL=index.js.map