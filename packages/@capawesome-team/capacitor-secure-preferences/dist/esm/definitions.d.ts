export interface SecurePreferencesPlugin {
    /**
     * Clear all stored keys and values.
     *
     * @since 7.0.0
     */
    clear(): Promise<void>;
    /**
     * Get the value associated with a key.
     *
     * @since 7.0.0
     */
    get(options: GetOptions): Promise<GetResult>;
    /**
     * Get a list of all stored keys.
     *
     * @since 7.0.0
     */
    keys(): Promise<KeysResult>;
    /**
     * Remove a value given its key.
     *
     * @since 7.0.0
     */
    remove(options: RemoveOptions): Promise<void>;
    /**
     * Set a value given its key.
     *
     * On **Web**, the value is stored unencrypted in `localStorage`.
     * This is for development purposes only and should not be used in production.
     *
     * @since 7.0.0
     */
    set(options: SetOptions): Promise<void>;
}
/**
 * @since 7.0.0
 */
export interface GetOptions {
    /**
     * The key associated with the stored value.
     *
     * @since 7.0.0
     */
    key: string;
}
/**
 * @since 7.0.0
 */
export interface RemoveOptions {
    /**
     * The key to remove.
     *
     * @since 7.0.0
     */
    key: string;
}
/**
 * @since 7.0.0
 */
export interface SetOptions {
    /**
     * The key associated with the stored value.
     *
     * @since 7.0.0
     */
    key: string;
    /**
     * The value to store.
     *
     * @since 7.0.0
     */
    value: string;
}
/**
 * @since 7.0.0
 */
export interface GetResult {
    /**
     * The retrieved value.
     *
     * @since 7.0.0
     */
    value: string | null;
}
/**
 * @since 7.0.0
 */
export interface KeysResult {
    /**
     * The available stored keys.
     *
     * @since 7.0.0
     */
    keys: string[];
}
