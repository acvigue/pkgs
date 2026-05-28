/**
 * A simple key-value store backed by SQLite.
 *
 * @since 0.3.1
 */
export class SqliteKeyValueStore {
    constructor(sqlite) {
        this.sqlite = sqlite;
    }
    /**
     * Set a value for the given key.
     *
     * @since 0.3.1
     */
    async set(options) {
        await this.ensureOpen();
        await this.sqlite.execute({
            databaseId: this.getDatabaseId(),
            statement: 'INSERT OR REPLACE INTO _key_value_store (key, value) VALUES (?, ?)',
            values: [options.key, options.value],
            returnChanges: false,
            returnRowId: false,
        });
    }
    /**
     * Get the value for the given key.
     *
     * @since 0.3.1
     */
    async get(options) {
        await this.ensureOpen();
        const result = await this.sqlite.query({
            databaseId: this.getDatabaseId(),
            statement: 'SELECT value FROM _key_value_store WHERE key = ?',
            values: [options.key],
        });
        const value = result.rows.length > 0 ? result.rows[0][0] : null;
        return { value };
    }
    /**
     * Remove the value for the given key.
     *
     * @since 0.3.1
     */
    async remove(options) {
        await this.ensureOpen();
        await this.sqlite.execute({
            databaseId: this.getDatabaseId(),
            statement: 'DELETE FROM _key_value_store WHERE key = ?',
            values: [options.key],
            returnChanges: false,
            returnRowId: false,
        });
    }
    /**
     * Get all keys in the store.
     *
     * @since 0.3.1
     */
    async keys() {
        await this.ensureOpen();
        const result = await this.sqlite.query({
            databaseId: this.getDatabaseId(),
            statement: 'SELECT key FROM _key_value_store',
        });
        const keys = result.rows.map(row => row[0]);
        return { keys };
    }
    /**
     * Remove all key-value pairs from the store.
     *
     * @since 0.3.1
     */
    async clear() {
        await this.ensureOpen();
        await this.sqlite.execute({
            databaseId: this.getDatabaseId(),
            statement: 'DELETE FROM _key_value_store',
            returnChanges: false,
            returnRowId: false,
        });
    }
    getDatabaseId() {
        if (!this.databaseId) {
            throw new Error('Database is not open.');
        }
        return this.databaseId;
    }
    async ensureOpen() {
        if (this.databaseId)
            return;
        if (!this.openPromise) {
            this.openPromise = this.initialize();
        }
        try {
            await this.openPromise;
        }
        catch (error) {
            // Reset state so future calls can retry initialization.
            this.openPromise = undefined;
            this.databaseId = undefined;
            throw error;
        }
    }
    async initialize() {
        const { databaseId } = await this.sqlite.open({
            path: 'capawesome_sqlite_key_value_store.sqlite3',
            upgradeStatements: [
                {
                    version: 1,
                    statements: [
                        'CREATE TABLE IF NOT EXISTS _key_value_store (key TEXT PRIMARY KEY, value TEXT NOT NULL);',
                    ],
                },
            ],
            version: 1,
        });
        this.databaseId = databaseId;
    }
}
//# sourceMappingURL=sqlite-key-value-store.js.map