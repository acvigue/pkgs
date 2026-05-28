import { CapacitorException, ExceptionCode } from '@capacitor/core';
export class SQLiteConnection {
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
export class SQLiteDBConnection {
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
    return new CapacitorException('This plugin method is not implemented on this platform.', ExceptionCode.Unimplemented);
}
//# sourceMappingURL=sqlite-connection.js.map