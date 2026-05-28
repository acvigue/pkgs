import { registerPlugin } from '@capacitor/core';
const Geocoder = registerPlugin('Geocoder', {
    web: () => import('./web').then(m => new m.GeocoderWeb()),
});
export * from './definitions';
export { Geocoder };
//# sourceMappingURL=index.js.map