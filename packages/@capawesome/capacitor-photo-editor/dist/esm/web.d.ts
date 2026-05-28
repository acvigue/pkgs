import { WebPlugin } from '@capacitor/core';
import type { EditPhotoOptions, PhotoEditorPlugin } from './definitions';
export declare class PhotoEditorWeb extends WebPlugin implements PhotoEditorPlugin {
    editPhoto(_options: EditPhotoOptions): Promise<void>;
}
