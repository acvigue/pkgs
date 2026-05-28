import { WebPlugin } from '@capacitor/core';
export class ShareTargetWeb extends WebPlugin {
    constructor() {
        super();
        this.initializeShareTarget();
    }
    initializeShareTarget() {
        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', () => {
                this.handleGetShareTarget();
            });
        }
        else {
            this.handleGetShareTarget();
        }
    }
    handleGetShareTarget() {
        const url = new URL(window.location.href);
        const title = url.searchParams.get('title') || '';
        const texts = [];
        let textIndex = 0;
        while (url.searchParams.has(`text${textIndex}`)) {
            const text = url.searchParams.get(`text${textIndex}`);
            if (text) {
                texts.push(text);
            }
            textIndex++;
        }
        const files = [];
        let fileIndex = 0;
        while (url.searchParams.has(`fileUri${fileIndex}`)) {
            const fileUri = url.searchParams.get(`fileUri${fileIndex}`);
            const fileName = url.searchParams.get(`fileName${fileIndex}`);
            const fileMimeType = url.searchParams.get(`fileMimeType${fileIndex}`);
            if (fileUri) {
                files.push({
                    uri: fileUri,
                    name: fileName || undefined,
                    mimeType: fileMimeType || undefined,
                });
            }
            fileIndex++;
        }
        if (title || texts.length > 0 || files.length > 0) {
            const event = {
                title,
                texts: texts.length > 0 ? texts : undefined,
                files: files.length > 0 ? files : undefined,
            };
            this.notifyListeners('shareReceived', event, true);
            window.history.replaceState(null, '', url.pathname);
        }
    }
}
//# sourceMappingURL=web.js.map