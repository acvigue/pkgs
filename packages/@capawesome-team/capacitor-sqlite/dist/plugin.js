var capacitorSqlite = (function (exports, core, sqliteWasm) {
    'use strict';

    class SQLiteConnection {
        constructor(sqlite) {
            this.sqlite = sqlite;
            this._connectionDict = new Map();
        }
        async addSQLiteSuffix(_folderPath, _dbNameList) {
            throw createUnimplementedError();
        }
        async addUpgradeStatement(database, upgrade) {
            const databaseWithoutSuffix = database.endsWith('.db')
                ? database.slice(0, -3)
                : database;
            const db = this._connectionDict.get(databaseWithoutSuffix);
            if (!db) {
                throw new Error('Database does not exist.');
            }
            db === null || db === void 0 ? void 0 : db._addUpgradeStatement(upgrade.map(({ toVersion, statements }) => ({ version: toVersion, statements })));
        }
        async changeEncryptionSecret(_passphrase, _oldpassphrase) {
            throw createUnimplementedError();
        }
        async checkConnectionsConsistency() {
            throw createUnimplementedError();
        }
        async checkEncryptionSecret(_passphrase) {
            throw createUnimplementedError();
        }
        async clearEncryptionSecret() {
            throw createUnimplementedError();
        }
        async closeAllConnections() {
            var _a;
            const delDict = new Map();
            for (const key of this._connectionDict.keys()) {
                await ((_a = this._connectionDict.get(key)) === null || _a === void 0 ? void 0 : _a.close());
                delDict.set(key, null);
            }
            for (const key of delDict.keys()) {
                this._connectionDict.delete(key);
            }
        }
        async closeConnection(database, readonly) {
            var _a;
            const databaseWithoutSuffix = database.endsWith('.db')
                ? database.slice(0, -3)
                : database;
            const connName = readonly
                ? `RO_${databaseWithoutSuffix}`
                : `RW_${databaseWithoutSuffix}`;
            await ((_a = this._connectionDict.get(connName)) === null || _a === void 0 ? void 0 : _a.close());
            this._connectionDict.delete(connName);
        }
        async closeNCConnection(databasePath) {
            var _a;
            const connName = `RO_${databasePath}`;
            await ((_a = this._connectionDict.get(connName)) === null || _a === void 0 ? void 0 : _a.close());
            this._connectionDict.delete(connName);
        }
        async copyFromAssets(_overwrite) {
            throw createUnimplementedError();
        }
        async createConnection(database, _encrypted, _mode, version, readonly) {
            const databaseWithSuffix = database.endsWith('.db')
                ? database
                : `${database}.db`;
            const conn = new SQLiteDBConnection(databaseWithSuffix, readonly, this.sqlite, version);
            const connName = readonly ? `RO_${database}` : `RW_${database}`;
            this._connectionDict.set(connName, conn);
            return conn;
        }
        async createNCConnection(databasePath, version) {
            const conn = new SQLiteDBConnection(databasePath, true, this.sqlite, version);
            const connName = `RO_${databasePath}`;
            this._connectionDict.set(connName, conn);
            return conn;
        }
        async deleteOldDatabases(_folderPath, _dbNameList) {
            throw createUnimplementedError();
        }
        async echo(value) {
            return { value };
        }
        async getDatabaseList() {
            throw createUnimplementedError();
        }
        async getFromHTTPRequest(_url, _overwrite) {
            throw createUnimplementedError();
        }
        async getFromLocalDiskToStore(_overwrite) {
            throw createUnimplementedError();
        }
        async getMigratableDbList(_folderPath) {
            throw createUnimplementedError();
        }
        async getNCDatabasePath(_path, _database) {
            throw createUnimplementedError();
        }
        async importFromJson(_jsonstring) {
            throw createUnimplementedError();
        }
        async initWebStore() {
            // No-op
        }
        async isConnection(database, readonly) {
            const res = {};
            const databaseWithoutSuffix = database.endsWith('.db')
                ? database.slice(0, -3)
                : database;
            const connName = readonly
                ? `RO_${databaseWithoutSuffix}`
                : `RW_${databaseWithoutSuffix}`;
            res.result = this._connectionDict.has(connName);
            return res;
        }
        async isDatabase(_database) {
            throw createUnimplementedError();
        }
        async isDatabaseEncrypted(_database) {
            throw createUnimplementedError();
        }
        async isInConfigBiometricAuth() {
            throw createUnimplementedError();
        }
        async isInConfigEncryption() {
            throw createUnimplementedError();
        }
        async isJsonValid(_jsonstring) {
            throw createUnimplementedError();
        }
        async isNCConnection(databasePath) {
            const res = {};
            const connName = `RO_${databasePath}`;
            res.result = this._connectionDict.has(connName);
            return res;
        }
        async isNCDatabase(_databasePath) {
            throw createUnimplementedError();
        }
        async isSecretStored() {
            throw createUnimplementedError();
        }
        async moveDatabasesAndAddSuffix(_folderPath, _dbNameList) {
            throw createUnimplementedError();
        }
        async retrieveAllConnections() {
            return this._connectionDict;
        }
        async retrieveConnection(database, readonly) {
            const databaseWithoutSuffix = database.endsWith('.db')
                ? database.slice(0, -3)
                : database;
            const connName = readonly
                ? `RO_${databaseWithoutSuffix}`
                : `RW_${databaseWithoutSuffix}`;
            if (!this._connectionDict.has(connName)) {
                throw new Error(`Connection ${databaseWithoutSuffix} does not exist.`);
            }
            const conn = this._connectionDict.get(connName);
            if (!conn) {
                throw new Error(`Connection ${databaseWithoutSuffix} is undefined.`);
            }
            return conn;
        }
        async retrieveNCConnection(databasePath) {
            const connName = `RO_${databasePath}`;
            if (!this._connectionDict.has(connName)) {
                throw new Error(`Connection ${databasePath} does not exist.`);
            }
            const conn = this._connectionDict.get(connName);
            if (!conn) {
                throw new Error(`Connection ${databasePath} is undefined.`);
            }
            return conn;
        }
        async saveToLocalDisk(_database) {
            throw createUnimplementedError();
        }
        async saveToStore(_database) {
            throw createUnimplementedError();
        }
        async setEncryptionSecret(_passphrase) {
            throw createUnimplementedError();
        }
    }
    class SQLiteDBConnection {
        constructor(dbName, readonly, sqlite, version = 1) {
            this.dbName = dbName;
            this.readonly = readonly;
            this.sqlite = sqlite;
            this.version = version;
            this._upgradeStatements = [];
        }
        _addUpgradeStatement(upgradeStatements) {
            this._upgradeStatements = [
                ...this._upgradeStatements,
                ...upgradeStatements,
            ].sort((a, b) => a.version - b.version);
        }
        async beginTransaction() {
            if (!this._dbId) {
                return;
            }
            await this.sqlite.beginTransaction({ databaseId: this._dbId });
        }
        async close() {
            if (!this._dbId) {
                return;
            }
            await this.sqlite.close({ databaseId: this._dbId });
        }
        async commitTransaction() {
            if (!this._dbId) {
                return;
            }
            await this.sqlite.commitTransaction({ databaseId: this._dbId });
        }
        async createSyncTable() {
            throw createUnimplementedError();
        }
        async delete() {
            throw createUnimplementedError();
        }
        async deleteExportedRows() {
            throw createUnimplementedError();
        }
        async enableLoadExtension(_toggle) {
            throw createUnimplementedError();
        }
        async execute(statements, _transaction = true, _isSQL92 = true) {
            if (this.readonly) {
                throw new Error('Not allowed in readonly mode.');
            }
            else {
                if (!this._dbId) {
                    throw new Error('Database is not open.');
                }
                const result = await this.sqlite.execute({
                    databaseId: this._dbId,
                    statement: statements,
                });
                return {
                    changes: {
                        changes: result.changes,
                        lastId: result.rowId,
                        values: [],
                    },
                };
            }
        }
        async executeSet(_set, _transaction = true, _returnMode = 'no', _isSQL92 = true) {
            throw createUnimplementedError();
        }
        async executeTransaction(_txn, _isSQL92 = true) {
            throw createUnimplementedError();
        }
        getConnectionDBName() {
            return this.dbName;
        }
        getConnectionReadOnly() {
            return this.readonly;
        }
        async getSyncDate() {
            throw createUnimplementedError();
        }
        async getTableList() {
            throw createUnimplementedError();
        }
        async getUrl() {
            throw createUnimplementedError();
        }
        async getVersion() {
            if (!this._dbId) {
                throw new Error('Database is not open.');
            }
            return (await this.sqlite.getVersion()).version;
        }
        async exportToJson(_mode, _encrypted = false) {
            throw createUnimplementedError();
        }
        async isDBOpen() {
            let isOpen = false;
            if (this._dbId) {
                isOpen = true;
            }
            return { result: isOpen };
        }
        async isExists() {
            throw createUnimplementedError();
        }
        async isTable(_table) {
            throw createUnimplementedError();
        }
        async isTransactionActive() {
            throw createUnimplementedError();
        }
        async loadExtension(_path) {
            throw createUnimplementedError();
        }
        async open() {
            const { databaseId } = await this.sqlite.open({
                path: this.dbName,
                readOnly: this.readonly,
                version: this.version,
                upgradeStatements: this._upgradeStatements,
            });
            this._dbId = databaseId;
            this._upgradeStatements = [];
        }
        async query(statement, values, _isSQL92 = true) {
            if (!this._dbId) {
                throw new Error('Database is not open.');
            }
            const results = await this.sqlite.query({
                databaseId: this._dbId,
                statement,
                values: values ? values : [],
            });
            // Convert rows to objects with column names as properties
            const rowObjects = results.rows.map(row => {
                const rowObject = {};
                results.columns.forEach((column, index) => {
                    rowObject[column] = row[index];
                });
                return rowObject;
            });
            return {
                values: rowObjects,
            };
        }
        async rollbackTransaction() {
            if (!this._dbId) {
                return;
            }
            await this.sqlite.rollbackTransaction({ databaseId: this._dbId });
        }
        async run(statement, values, _transaction = true, _returnMode = 'no', _isSQL92 = true) {
            if (!this._dbId) {
                throw new Error('Database is not open.');
            }
            const result = await this.sqlite.execute({
                databaseId: this._dbId,
                statement,
                values,
            });
            return {
                changes: {
                    changes: result.changes,
                    lastId: result.rowId,
                    values: [],
                },
            };
        }
        async setSyncDate(_syncdate) {
            throw createUnimplementedError();
        }
    }
    function createUnimplementedError() {
        return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
    }

    /**
     * A simple key-value store backed by SQLite.
     *
     * @since 0.3.1
     */
    class SqliteKeyValueStore {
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

    const Sqlite = core.registerPlugin('Sqlite', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.SqliteWeb()),
        electron: () => window.CapacitorCustomPlatform.plugins.Sqlite,
    });

    class SqliteWeb extends core.WebPlugin {
        constructor() {
            super(...arguments);
            this.databaseIds = new Set();
        }
        async beginTransaction(options) {
            if (!this.promiser || !this.databaseIds.has(options.databaseId)) {
                throw new Error(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
            }
            await this.promiser('exec', {
                dbId: options.databaseId,
                sql: 'BEGIN TRANSACTION;',
                bind: [],
            });
        }
        async changeEncryptionKey(_options) {
            throw this.createUnimplementedError();
        }
        async close(options) {
            if (!this.promiser || !this.databaseIds.has(options.databaseId)) {
                throw new Error(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
            }
            await this.promiser('close', {
                dbId: options.databaseId,
            });
            this.databaseIds.delete(options.databaseId);
        }
        async commitTransaction(options) {
            if (!this.promiser || !this.databaseIds.has(options.databaseId)) {
                throw new Error(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
            }
            await this.promiser('exec', {
                dbId: options.databaseId,
                sql: 'COMMIT TRANSACTION;',
                bind: [],
            });
        }
        async execute(options) {
            var _a, _b;
            const promiser = this.promiser;
            if (!promiser || !this.databaseIds.has(options.databaseId)) {
                throw new Error(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
            }
            const returnChanges = (_a = options.returnChanges) !== null && _a !== void 0 ? _a : true;
            const returnRowId = (_b = options.returnRowId) !== null && _b !== void 0 ? _b : true;
            const trimmedStatement = options.statement.trim().toUpperCase();
            const isInsert = trimmedStatement.startsWith('INSERT');
            const isModifying = isInsert ||
                trimmedStatement.startsWith('UPDATE') ||
                trimmedStatement.startsWith('DELETE');
            await promiser('exec', {
                dbId: options.databaseId,
                sql: options.statement,
                bind: options.values ? options.values : [],
            });
            let rowId = undefined;
            let changes = undefined;
            if (isInsert && returnRowId) {
                // Get the last insert row ID using callback approach
                rowId = await new Promise((resolve, reject) => {
                    promiser('exec', {
                        dbId: options.databaseId,
                        sql: 'SELECT last_insert_rowid() as lastRowId;',
                        bind: [],
                        callback: result => {
                            if (result.rowNumber === null) {
                                resolve(undefined);
                                return;
                            }
                            if (result.row && result.row.length > 0) {
                                resolve(result.row[0]);
                            }
                            else {
                                resolve(undefined);
                            }
                        },
                    }).catch(reject);
                });
            }
            if (isModifying && returnChanges) {
                // Get the number of changes using callback approach
                changes = await new Promise((resolve, reject) => {
                    promiser('exec', {
                        dbId: options.databaseId,
                        sql: 'SELECT changes() as changesCount;',
                        bind: [],
                        callback: result => {
                            if (result.rowNumber === null) {
                                resolve(undefined);
                                return;
                            }
                            if (result.row && result.row.length > 0) {
                                resolve(result.row[0]);
                            }
                            else {
                                resolve(undefined);
                            }
                        },
                    }).catch(reject);
                });
            }
            return { changes, rowId };
        }
        async getVersion() {
            const promiser = await this.getOrCreatePromiser();
            const configResponse = await promiser('config-get', {});
            return {
                version: configResponse.result.version.libVersion,
            };
        }
        async initialize(options) {
            this.worker = options === null || options === void 0 ? void 0 : options.worker;
        }
        async open(options) {
            var _a;
            const promiser = await this.getOrCreatePromiser();
            const result = await promiser('open', {
                filename: (options === null || options === void 0 ? void 0 : options.path) ? `file:${options.path}?vfs=opfs` : ':memory:',
            });
            const dbId = result.dbId;
            if (!dbId) {
                throw new Error(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
            }
            this.databaseIds.add(dbId);
            const upgradeStatements = (_a = options === null || options === void 0 ? void 0 : options.upgradeStatements) === null || _a === void 0 ? void 0 : _a.sort((u1, u2) => u1.version - u2.version);
            const explicitVersion = options === null || options === void 0 ? void 0 : options.version;
            if (upgradeStatements || explicitVersion !== undefined) {
                let newVersion;
                if (upgradeStatements && upgradeStatements.length > 0) {
                    const highestSchemaVersion = Math.max(...upgradeStatements.map(statement => statement.version));
                    newVersion = explicitVersion !== null && explicitVersion !== void 0 ? explicitVersion : highestSchemaVersion;
                    const oldVersion = await this.getUserVersionFromDatabase(dbId);
                    for (const upgradeStatement of upgradeStatements) {
                        if (upgradeStatement.version > oldVersion &&
                            upgradeStatement.version <= newVersion) {
                            for (const sql of upgradeStatement.statements) {
                                await promiser('exec', {
                                    dbId: dbId,
                                    sql: sql,
                                    bind: [],
                                });
                            }
                        }
                    }
                }
                else if (explicitVersion !== undefined) {
                    newVersion = explicitVersion;
                }
                else {
                    return {
                        databaseId: dbId,
                    };
                }
                // Set user version AFTER applying all upgrade statements
                await promiser('exec', {
                    dbId: dbId,
                    sql: `PRAGMA user_version = ${newVersion};`,
                    bind: [],
                });
            }
            return {
                databaseId: dbId,
            };
        }
        async query(options) {
            const columns = [];
            const rows = [];
            await new Promise((resolve, reject) => {
                if (!this.promiser || !this.databaseIds.has(options.databaseId)) {
                    reject(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
                    return;
                }
                this.promiser('exec', {
                    dbId: options.databaseId,
                    sql: options.statement,
                    bind: options.values ? options.values : [],
                    callback: result => {
                        if (result.rowNumber === null) {
                            resolve();
                            return;
                        }
                        if (columns.length === 0) {
                            // First row contains column names
                            columns.push(...result.columnNames);
                        }
                        rows.push([...result.row]);
                    },
                });
            });
            return {
                columns,
                rows,
            };
        }
        async rollbackTransaction(options) {
            if (!this.promiser || !this.databaseIds.has(options.databaseId)) {
                throw new Error(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
            }
            await this.promiser('exec', {
                dbId: options.databaseId,
                sql: 'ROLLBACK TRANSACTION;',
                bind: [],
            });
        }
        async vacuum(_options) {
            throw this.createUnimplementedError();
        }
        /**
         * This method is needed as workaround since using more than one promiser
         * will cause duplicate database IDs. This is a known issue in the
         * sqlite-wasm library, which is used by this plugin. This method ensures
         * that only one promiser is created and used for all database operations.
         *
         * @see https://github.com/sqlite/sqlite-wasm/issues/113#issuecomment-3139019235
         */
        async getOrCreatePromiser() {
            if (this.promiser) {
                return this.promiser;
            }
            this.promiser = await new Promise(resolve => {
                const _promiser = sqliteWasm.sqlite3Worker1Promiser({
                    onready: () => resolve(_promiser),
                    worker: this.worker,
                });
            });
            return this.promiser;
        }
        getUserVersionFromDatabase(databaseId) {
            return new Promise((resolve, reject) => {
                if (!this.promiser || !this.databaseIds.has(databaseId)) {
                    reject(SqliteWeb.ERROR_DATABASE_NOT_FOUND);
                    return;
                }
                this.promiser('exec', {
                    dbId: databaseId,
                    sql: 'PRAGMA user_version;',
                    callback: result => {
                        if ((result === null || result === void 0 ? void 0 : result.rowNumber) === null && (result === null || result === void 0 ? void 0 : result.row) === undefined) {
                            // End of the result
                            return;
                        }
                        const userVersion = result === null || result === void 0 ? void 0 : result.row[0];
                        if (userVersion === null || userVersion === undefined) {
                            reject(); // TODO: No userVersion received
                            return;
                        }
                        resolve(userVersion);
                        return;
                    },
                });
            });
        }
        createUnimplementedError() {
            return new core.CapacitorException('This plugin method is not implemented on this platform.', core.ExceptionCode.Unimplemented);
        }
    }
    SqliteWeb.ERROR_DATABASE_NOT_FOUND = 'Database not found.';

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        SqliteWeb: SqliteWeb
    });

    exports.SQLiteConnection = SQLiteConnection;
    exports.SQLiteDBConnection = SQLiteDBConnection;
    exports.Sqlite = Sqlite;
    exports.SqliteKeyValueStore = SqliteKeyValueStore;

    return exports;

})({}, capacitorExports, sqliteWasm);
//# sourceMappingURL=plugin.js.map
