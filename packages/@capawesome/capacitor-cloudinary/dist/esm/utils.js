export class CloudinaryUtils {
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
//# sourceMappingURL=utils.js.map