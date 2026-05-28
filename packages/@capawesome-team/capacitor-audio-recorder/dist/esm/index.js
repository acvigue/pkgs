import { registerPlugin } from '@capacitor/core';
const AudioRecorder = registerPlugin('AudioRecorder', {
    web: () => import('./web').then(m => new m.AudioRecorderWeb()),
});
export * from './definitions';
export { AudioRecorder };
//# sourceMappingURL=index.js.map