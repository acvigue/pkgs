import { WebPlugin } from '@capacitor/core';
import formbricks from '@formbricks/js';
export class FormbricksWeb extends WebPlugin {
    async logout() {
        await formbricks.logout();
    }
    async setAttribute(options) {
        await formbricks.setAttribute(options.key, options.value);
    }
    async setAttributes(options) {
        await formbricks.setAttributes(options.attributes);
    }
    async setLanguage(options) {
        await formbricks.setLanguage(options.language);
    }
    async setUserId(options) {
        await formbricks.setUserId(options.userId);
    }
    async setup(options) {
        await formbricks.setup({
            appUrl: options.appUrl,
            environmentId: options.environmentId,
        });
    }
    async track(options) {
        await formbricks.track(options.action);
    }
}
//# sourceMappingURL=web.js.map