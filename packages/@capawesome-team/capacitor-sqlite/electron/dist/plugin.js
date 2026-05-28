'use strict';

Object.defineProperty(exports, "__esModule", { value: true });
exports.Sqlite = void 0;
/* eslint-disable @typescript-eslint/no-var-requires */
const core_1 = require("@capacitor/core");
const crypto = require('crypto');
const { app } = require('electron');
const fs = require('fs');
const sqlite = require('node:sqlite');
const path = require('path');
class Sqlite {
    constructor() {
        this.databases = new Map();
        this.userDataPath = null;
    }
    async beginTransaction(options) {
        const database = this.getDatabase(options.databaseId);
        database.exec('BEGIN TRANSACTION');
    }
    async changeEncryptionKey(_options) {
        throw this.createUnimplementedError();
    }
    async close(options) {
        const database = this.getDatabase(options.databaseId);
        database.close();
        this.databases.delete(options.databaseId);
    }
    async commitTransaction(options) {
        const database = this.getDatabase(options.databaseId);
        database.exec('COMMIT');
    }
    async execute(options) {
        var _a, _b;
        const database = this.getDatabase(options.databaseId);
        const returnChanges = (_a = options.returnChanges) !== null && _a !== void 0 ? _a : true;
        const returnRowId = (_b = options.returnRowId) !== null && _b !== void 0 ? _b : true;
        const values = options.values || [];
        const boundValues = this.convertValuesToBindings(values);
        const statement = database.prepare(options.statement);
        const result = statement.run(...boundValues);
        const executeResult = {};
        if (returnChanges) {
            executeResult.changes =
                typeof result.changes === 'bigint'
                    ? Number(result.changes)
                    : result.changes;
        }
        if (returnRowId) {
            executeResult.rowId =
                typeof result.lastInsertRowid === 'bigint'
                    ? Number(result.lastInsertRowid)
                    : result.lastInsertRowid;
        }
        return executeResult;
    }
    async getVersion() {
        // Create a temporary in-memory database to query the version
        const tempDb = new sqlite.DatabaseSync(':memory:');
        try {
            const statement = tempDb.prepare('SELECT sqlite_version() as version');
            const result = statement.get();
            return { version: result.version };
        }
        finally {
            tempDb.close();
        }
    }
    async initialize(_options) {
        // No-op on Electron
    }
    async open(options) {
        var _a;
        // Check if node:sqlite is available
        this.checkNodeSqliteAvailability();
        // Get or initialize userData path
        if (!this.userDataPath) {
            this.userDataPath = this.getUserDataPath();
        }
        // Resolve the database path
        const dbPath = this.resolveDatabasePath(options === null || options === void 0 ? void 0 : options.path, this.userDataPath);
        // Ensure directory exists
        this.ensureDirectoryExists(dbPath);
        // Check for encryption key (not supported)
        if (options === null || options === void 0 ? void 0 : options.encryptionKey) {
            throw this.createUnimplementedError('Database encryption is not supported on Electron. Please open the database without an encryption key.');
        }
        // Open the database
        const readOnly = (_a = options === null || options === void 0 ? void 0 : options.readOnly) !== null && _a !== void 0 ? _a : false;
        const database = new sqlite.DatabaseSync(dbPath, {
            open: true,
            readOnly: readOnly,
            enableForeignKeyConstraints: true,
        });
        // Handle version upgrades if specified
        if ((options === null || options === void 0 ? void 0 : options.upgradeStatements) || (options === null || options === void 0 ? void 0 : options.version)) {
            await this.handleVersionUpgrade(database, options.version, options.upgradeStatements);
        }
        // Generate a unique database ID
        const databaseId = this.generateDatabaseId();
        // Store the database connection
        this.databases.set(databaseId, database);
        return { databaseId };
    }
    async query(options) {
        const database = this.getDatabase(options.databaseId);
        const values = options.values || [];
        const boundValues = this.convertValuesToBindings(values);
        const statement = database.prepare(options.statement);
        const rows = statement.all(...boundValues);
        // Extract column names and convert rows to arrays
        if (rows.length === 0) {
            return { columns: [], rows: [] };
        }
        const columns = Object.keys(rows[0]);
        const rowArrays = rows.map(row => columns.map(col => this.convertDatabaseValueToValue(row[col])));
        return { columns, rows: rowArrays };
    }
    async rollbackTransaction(options) {
        const database = this.getDatabase(options.databaseId);
        database.exec('ROLLBACK');
    }
    async vacuum(options) {
        const database = this.getDatabase(options.databaseId);
        database.exec('VACUUM');
    }
    checkNodeSqliteAvailability() {
        try {
            require('node:sqlite');
        }
        catch (_error) {
            throw this.createUnavailableError('node:sqlite is not available. Electron support requires Node.js 22.5.0 or later. Please upgrade your Electron version to one that includes Node.js 22.5.0+.');
        }
    }
    convertDatabaseValueToValue(value) {
        if (value === null || value === undefined) {
            return null;
        }
        if (typeof value === 'string' || typeof value === 'number') {
            return value;
        }
        if (value instanceof Uint8Array) {
            return Array.from(value);
        }
        if (Buffer.isBuffer(value)) {
            return Array.from(value);
        }
        if (ArrayBuffer.isView(value)) {
            return Array.from(new Uint8Array(value.buffer));
        }
        return String(value);
    }
    convertValuesToBindings(values) {
        return values.map(value => {
            if (Array.isArray(value)) {
                return new Uint8Array(value);
            }
            return value;
        });
    }
    createUnavailableError(message) {
        return new core_1.CapacitorException(message || 'This plugin method is not available on this platform.', core_1.ExceptionCode.Unavailable);
    }
    createUnimplementedError(message) {
        return new core_1.CapacitorException(message || 'This plugin method is not implemented on this platform.', core_1.ExceptionCode.Unimplemented);
    }
    ensureDbExtension(filePath) {
        if (filePath === ':memory:') {
            return filePath;
        }
        const ext = path.extname(filePath);
        if (ext) {
            return filePath;
        }
        return `${filePath}.db`;
    }
    ensureDirectoryExists(filePath) {
        if (filePath === ':memory:') {
            return;
        }
        const dir = path.dirname(filePath);
        if (!fs.existsSync(dir)) {
            fs.mkdirSync(dir, { recursive: true });
        }
    }
    generateDatabaseId() {
        return crypto.randomUUID();
    }
    getDatabase(databaseId) {
        const database = this.databases.get(databaseId);
        if (!database) {
            throw new Error(`Database with ID "${databaseId}" not found. Make sure the database is open.`);
        }
        return database;
    }
    getUserDataPath() {
        try {
            if (!app) {
                throw new Error('Electron app is not available');
            }
            return app.getPath('userData');
        }
        catch (error) {
            throw new Error(`Failed to get userData path: ${error instanceof Error ? error.message : 'Unknown error'}`);
        }
    }
    async handleVersionUpgrade(database, targetVersion, upgradeStatements) {
        const currentVersionStmt = database.prepare('PRAGMA user_version');
        const currentVersionResult = currentVersionStmt.get();
        const currentVersion = currentVersionResult.user_version;
        let finalVersion = targetVersion;
        if (!finalVersion && upgradeStatements && upgradeStatements.length > 0) {
            finalVersion = Math.max(...upgradeStatements.map(stmt => stmt.version));
        }
        if (!finalVersion || currentVersion >= finalVersion) {
            return;
        }
        const statementsToExecute = [];
        if (upgradeStatements) {
            for (const upgrade of upgradeStatements) {
                if (upgrade.version > currentVersion &&
                    upgrade.version <= finalVersion) {
                    statementsToExecute.push(...upgrade.statements);
                }
            }
        }
        if (statementsToExecute.length > 0) {
            try {
                database.exec('BEGIN TRANSACTION');
                for (const statement of statementsToExecute) {
                    database.exec(statement);
                }
                database.exec(`PRAGMA user_version = ${finalVersion}`);
                database.exec('COMMIT');
            }
            catch (error) {
                try {
                    database.exec('ROLLBACK');
                }
                catch (_rollbackError) {
                    // Ignore rollback errors
                }
                throw new Error(`Failed to upgrade database: ${error instanceof Error ? error.message : 'Unknown error'}`);
            }
        }
        else {
            database.exec(`PRAGMA user_version = ${finalVersion}`);
        }
    }
    isAbsolutePath(filePath) {
        if (filePath.startsWith('/')) {
            return true;
        }
        if (filePath.match(/^[a-zA-Z]:[\\/]/) || filePath.startsWith('\\\\')) {
            return true;
        }
        return false;
    }
    resolveDatabasePath(inputPath, userDataPath) {
        if (!inputPath) {
            return ':memory:';
        }
        if (this.isAbsolutePath(inputPath)) {
            return this.ensureDbExtension(inputPath);
        }
        const resolvedPath = path.join(userDataPath, inputPath);
        return this.ensureDbExtension(resolvedPath);
    }
}
exports.Sqlite = Sqlite;
//# sourceMappingURL=plugin.js.map
