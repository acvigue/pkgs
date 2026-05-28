var capacitorCloudinary = (function (exports, core) {
    'use strict';

    /**
     * @since 0.0.1
     */
    exports.ResourceType = void 0;
    (function (ResourceType) {
        /**
         * @since 0.0.1
         */
        ResourceType["Image"] = "image";
        /**
         * @since 0.0.1
         */
        ResourceType["Video"] = "video";
        /**
         * @since 0.0.1
         */
        ResourceType["Raw"] = "raw";
    })(exports.ResourceType || (exports.ResourceType = {}));

    class CloudinaryUtils {
        async uploadResourceAsBlob(options) {
            const uniqueUploadId = this.generateUniqueId();
            const chunkSize = 1024 * 1024 * 10; // 10 Megabytes
            const totalSize = options.blob.size;
            const chunks = [];
            let start = 0;
            let end = Math.min(chunkSize, totalSize);
            while (start < totalSize) {
                const blob = options.blob.slice(start, end);
                chunks.push({ start, end, blob });
                start = end;
                end = Math.min(start + chunkSize, totalSize);
            }
            let response;
            for (const chunk of chunks) {
                const { start, end, blob } = chunk;
                response = await this.uploadResourceChunk(options, uniqueUploadId, start, end - 1, totalSize, blob);
            }
            return {
                assetId: response.asset_id,
                bytes: response.bytes,
                createdAt: response.created_at,
                duration: response.duration,
                format: response.format,
                height: response.height,
                originalFilename: response.original_filename,
                resourceType: response.resource_type,
                publicId: response.public_id,
                url: response.secure_url,
                secureUrl: response.secure_url,
                width: response.width,
            };
        }
        async downloadResourceAsBlob(options) {
            const blob = await fetch(options.url).then(res => res.blob());
            return {
                blob,
            };
        }
        async uploadResourceChunk(options, uniqueUploadId, start, end, size, chunk) {
            const formData = new FormData();
            formData.append('file', chunk);
            formData.append('upload_preset', options.uploadPreset);
            formData.append('cloud_name', options.cloudName);
            if (options.publicId) {
                formData.append('public_id', options.publicId);
            }
            return fetch(`https://api.cloudinary.com/v1_1/${options.cloudName}/${options.resourceType}/upload`, {
                method: 'PUT',
                body: formData,
                headers: {
                    'X-Unique-Upload-Id': uniqueUploadId,
                    'Content-Range': `bytes ${start}-${end}/${size}`,
                },
            }).then(async (response) => {
                if (!response.ok) {
                    throw new Error(`Request failed with status ${response.status}: ${response.statusText}`);
                }
                return response.json();
            });
        }
        generateUniqueId() {
            return Date.now().toString(36) + Math.random().toString(36).substring(2);
        }
    }

    const Cloudinary = core.registerPlugin('Cloudinary', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.CloudinaryWeb()),
    });

    class CloudinaryWeb extends core.WebPlugin {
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

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        CloudinaryWeb: CloudinaryWeb
    });

    exports.Cloudinary = Cloudinary;
    exports.CloudinaryUtils = CloudinaryUtils;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
