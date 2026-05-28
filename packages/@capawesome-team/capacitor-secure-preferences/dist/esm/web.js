import { WebPlugin } from '@capacitor/core';
export class SecurePreferencesWeb extends WebPlugin {
    async clear() {
        localStorage.clear();
    }
    async get({ key }) {
        return { value: localStorage.getItem(key) };
    }
    async keys() {
        const keys = [];
        for (let i = 0; i < localStorage.length; i += 1) {
            const key = localStorage.key(i);
            if (key) {
                keys.push(key);
            }
        }
        return { keys };
    }
    async remove({ key }) {
        localStorage.removeItem(key);
    }
    async set({ key, value }) {
        localStorage.setItem(key, value);
    }
}
//# sourceMappingURL=web.js.map