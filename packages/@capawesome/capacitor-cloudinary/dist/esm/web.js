import { WebPlugin } from '@capacitor/core';
import { CloudinaryUtils } from './utils';
export class CloudinaryWeb extends WebPlugin {
    constructor() {
        super(...arguments);
        this.cloudinaryUtils = new CloudinaryUtils();
    }
    async initialize(options) {
        this.cloudName = options.cloudName;
    }
    async uploadResource(options) {
        if (!this.cloudName) {
            throw new Error(CloudinaryWeb.ERROR_NOT_INITIALIZED);
        }
        if (!options.blob) {
            throw new Error(CloudinaryWeb.ERROR_FILE_MISSING);
        }
        return this.cloudinaryUtils.uploadResourceAsBlob(Object.assign(Object.assign({}, options), { cloudName: this.cloudName, blob: options.blob }));
    }
    async downloadResource(options) {
        return this.cloudinaryUtils.downloadResourceAsBlob(Object.assign({}, options));
    }
}
CloudinaryWeb.ERROR_NOT_INITIALIZED = 'Plugin is not initialized.';
CloudinaryWeb.ERROR_FILE_MISSING = 'blob must be provided.';
//# sourceMappingURL=web.js.map