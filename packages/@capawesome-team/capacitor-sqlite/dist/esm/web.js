import { CapacitorException, ExceptionCode, WebPlugin } from '@capacitor/core';
import { sqlite3Worker1Promiser } from '@sqlite.org/sqlite-wasm';
export class SqliteWeb extends WebPlugin {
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
            const _promiser = sqlite3Worker1Promiser({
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
        return new CapacitorException('This plugin method is not implemented on this platform.', ExceptionCode.Unimplemented);
    }
}
SqliteWeb.ERROR_DATABASE_NOT_FOUND = 'Database not found.';
//# sourceMappingURL=web.js.map