import type { Sqlite } from './index';
/**
 * @since 0.3.1
 */
export interface SqliteKeyValueStoreSetOptions {
    /**
     * The key to set the value for.
     *
     * @since 0.3.1
     * @example "username"
     */
    key: string;
    /**
     * The value to set.
     *
     * @since 0.3.1
     * @example "Alice"
     */
    value: string;
}
/**
 * @since 0.3.1
 */
export interface SqliteKeyValueStoreGetOptions {
    /**
     * The key to get the value for.
     *
     * @since 0.3.1
     * @example "username"
     */
    key: string;
}
/**
 * @since 0.3.1
 */
export interface SqliteKeyValueStoreGetResult {
    /**
     * The value for the given key, or `null` if the key does not exist.
     *
     * @since 0.3.1
     * @example "Alice"
     */
    value: string | null;
}
/**
 * @since 0.3.1
 */
export interface SqliteKeyValueStoreRemoveOptions {
    /**
     * The key to remove.
     *
     * @since 0.3.1
     * @example "username"
     */
    key: string;
}
/**
 * @since 0.3.1
 */
export interface SqliteKeyValueStoreKeysResult {
    /**
     * The keys in the store.
     *
     * @since 0.3.1
     */
    keys: string[];
}
/**
 * A simple key-value store backed by SQLite.
 *
 * @since 0.3.1
 */
export declare class SqliteKeyValueStore {
    private sqlite;
    private databaseId;
    private openPromise;
    constructor(sqlite: typeof Sqlite);
    /**
     * Set a value for the given key.
     *
     * @since 0.3.1
     */
    set(options: SqliteKeyValueStoreSetOptions): Promise<void>;
    /**
     * Get the value for the given key.
     *
     * @since 0.3.1
     */
    get(options: SqliteKeyValueStoreGetOptions): Promise<SqliteKeyValueStoreGetResult>;
    /**
     * Remove the value for the given key.
     *
     * @since 0.3.1
     */
    remove(options: SqliteKeyValueStoreRemoveOptions): Promise<void>;
    /**
     * Get all keys in the store.
     *
     * @since 0.3.1
     */
    keys(): Promise<SqliteKeyValueStoreKeysResult>;
    /**
     * Remove all key-value pairs from the store.
     *
     * @since 0.3.1
     */
    clear(): Promise<void>;
    private getDatabaseId;
    private ensureOpen;
    private initialize;
}
