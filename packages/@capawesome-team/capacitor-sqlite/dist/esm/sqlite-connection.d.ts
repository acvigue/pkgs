import type { Sqlite, UpgradeStatement } from './index';
export declare class SQLiteConnection {
    private sqlite;
    private _connectionDict;
    constructor(sqlite: typeof Sqlite);
    addSQLiteSuffix(_folderPath?: string, _dbNameList?: string[]): Promise<void>;
    addUpgradeStatement(database: string, upgrade: capSQLiteVersionUpgrade[]): Promise<void>;
    changeEncryptionSecret(_passphrase: string, _oldpassphrase: string): Promise<void>;
    checkConnectionsConsistency(): Promise<capSQLiteResult>;
    checkEncryptionSecret(_passphrase: string): Promise<capSQLiteResult>;
    clearEncryptionSecret(): Promise<void>;
    closeAllConnections(): Promise<void>;
    closeConnection(database: string, readonly: boolean): Promise<void>;
    closeNCConnection(databasePath: string): Promise<void>;
    copyFromAssets(_overwrite?: boolean): Promise<void>;
    createConnection(database: string, _encrypted: boolean, _mode: string, version: number, readonly: boolean): Promise<SQLiteDBConnection>;
    createNCConnection(databasePath: string, version: number): Promise<SQLiteDBConnection>;
    deleteOldDatabases(_folderPath?: string, _dbNameList?: string[]): Promise<void>;
    echo(value: string): Promise<capEchoResult>;
    getDatabaseList(): Promise<capSQLiteValues>;
    getFromHTTPRequest(_url: string, _overwrite?: boolean): Promise<void>;
    getFromLocalDiskToStore(_overwrite?: boolean): Promise<void>;
    getMigratableDbList(_folderPath?: string): Promise<capSQLiteValues>;
    getNCDatabasePath(_path: string, _database: string): Promise<capNCDatabasePathResult>;
    importFromJson(_jsonstring: string): Promise<capSQLiteChanges>;
    initWebStore(): Promise<void>;
    isConnection(database: string, readonly: boolean): Promise<capSQLiteResult>;
    isDatabase(_database: string): Promise<capSQLiteResult>;
    isDatabaseEncrypted(_database: string): Promise<capSQLiteResult>;
    isInConfigBiometricAuth(): Promise<capSQLiteResult>;
    isInConfigEncryption(): Promise<capSQLiteResult>;
    isJsonValid(_jsonstring: string): Promise<capSQLiteResult>;
    isNCConnection(databasePath: string): Promise<capSQLiteResult>;
    isNCDatabase(_databasePath: string): Promise<capSQLiteResult>;
    isSecretStored(): Promise<capSQLiteResult>;
    moveDatabasesAndAddSuffix(_folderPath?: string, _dbNameList?: string[]): Promise<void>;
    retrieveAllConnections(): Promise<Map<string, SQLiteDBConnection>>;
    retrieveConnection(database: string, readonly: boolean): Promise<SQLiteDBConnection>;
    retrieveNCConnection(databasePath: string): Promise<SQLiteDBConnection>;
    saveToLocalDisk(_database: string): Promise<void>;
    saveToStore(_database: string): Promise<void>;
    setEncryptionSecret(_passphrase: string): Promise<void>;
}
export declare class SQLiteDBConnection {
    private dbName;
    private readonly;
    private sqlite;
    private version;
    private _dbId?;
    private _upgradeStatements;
    constructor(dbName: string, readonly: boolean, sqlite: typeof Sqlite, version?: number);
    _addUpgradeStatement(upgradeStatements: UpgradeStatement[]): void;
    beginTransaction(): Promise<void>;
    close(): Promise<void>;
    commitTransaction(): Promise<void>;
    createSyncTable(): Promise<capSQLiteChanges>;
    delete(): Promise<void>;
    deleteExportedRows(): Promise<void>;
    enableLoadExtension(_toggle: boolean): Promise<void>;
    execute(statements: string, _transaction?: boolean, _isSQL92?: boolean): Promise<capSQLiteChanges>;
    executeSet(_set: capSQLiteSet[], _transaction?: boolean, _returnMode?: string, _isSQL92?: boolean): Promise<capSQLiteChanges>;
    executeTransaction(_txn: capTask[], _isSQL92?: boolean): Promise<capSQLiteChanges>;
    getConnectionDBName(): string;
    getConnectionReadOnly(): boolean;
    getSyncDate(): Promise<string>;
    getTableList(): Promise<DBSQLiteValues>;
    getUrl(): Promise<capSQLiteUrl>;
    getVersion(): Promise<string>;
    exportToJson(_mode: string, _encrypted?: boolean): Promise<capSQLiteJson>;
    isDBOpen(): Promise<capSQLiteResult>;
    isExists(): Promise<capSQLiteResult>;
    isTable(_table: string): Promise<capSQLiteResult>;
    isTransactionActive(): Promise<capSQLiteResult>;
    loadExtension(_path: string): Promise<void>;
    open(): Promise<void>;
    query(statement: string, values?: any[], _isSQL92?: boolean): Promise<DBSQLiteValues>;
    rollbackTransaction(): Promise<void>;
    run(statement: string, values?: any[], _transaction?: boolean, _returnMode?: string, _isSQL92?: boolean): Promise<capSQLiteChanges>;
    setSyncDate(_syncdate: string): Promise<void>;
}
export interface capEchoResult {
    /**
     * String returned
     */
    value?: string;
}
export interface capNCDatabasePathResult {
    /**
     * String returned
     */
    path?: string;
}
export interface capSQLiteChanges {
    /**
     * a returned Changes
     */
    changes?: Changes;
}
export interface capSQLiteJson {
    /**
     * an export JSON object
     */
    export?: JsonSQLite;
}
export interface capSQLiteResult {
    /**
     * result set to true when successful else false
     */
    result?: boolean;
}
export interface capSQLiteSet {
    /**
     * A statement
     */
    statement?: string;
    /**
     * the data values list as an Array
     */
    values?: any[];
}
export interface capSQLiteUrl {
    /**
     * a returned url
     */
    url?: string;
}
export interface capSQLiteValues {
    /**
     * the data values list as an Array
     * iOS the first row is the returned ios_columns name list
     */
    values?: any[];
}
export interface capSQLiteVersionUpgrade {
    toVersion: number;
    statements: string[];
}
export interface capTask {
    /**
     * define task for executeTransaction
     */
    /**
     * A SQLite statement
     */
    statement: string;
    /**
     * A set of values to bind to the statement (optional)
     */
    values?: any[];
}
export interface Changes {
    /**
     * the number of changes from an execute or run command
     */
    changes?: number;
    /**
     * the lastId created from a run command
     */
    lastId?: number;
    /**
     * values when RETURNING
     */
    values?: any[];
}
export interface DBSQLiteValues {
    /**
     * the data values list as an Array
     */
    values?: unknown[];
}
export interface JsonColumn {
    /**
     * The column name
     */
    column?: string;
    /**
     * The column data (type, unique, ...)
     */
    value: string;
    /**
     * The column foreign key constraints
     */
    foreignkey?: string;
    /**
     * the column constraint
     */
    constraint?: string;
}
export interface JsonIndex {
    /**
     * The index name
     */
    name: string;
    /**
     * The value of the index can have the following formats:
     * email
     * email ASC
     * email, MobileNumber
     * email ASC, MobileNumber DESC
     */
    value: string;
    /**
     * the mode (Optional)
     * UNIQUE
     */
    mode?: string;
}
export interface JsonSQLite {
    /**
     * The database name
     */
    database: string;
    /**
     *  The database version
     */
    version: number;
    /**
     * Delete the database prior to import (default false)
     */
    overwrite?: boolean;
    /**
     * Set to true (database encryption) / false
     */
    encrypted: boolean;
    /***
     * Set the mode
     * ["full", "partial"]
     */
    mode: string;
    /***
     * Array of Table (JsonTable)
     */
    tables: JsonTable[];
    /***
     * Array of View (JsonView)
     */
    views?: JsonView[];
}
export interface JsonTable {
    /**
     * The database name
     */
    name: string;
    /***
     * Array of Schema (JsonColumn)
     */
    schema?: JsonColumn[];
    /***
     * Array of Index (JsonIndex)
     */
    indexes?: JsonIndex[];
    /***
     * Array of Trigger (JsonTrigger)
     */
    triggers?: JsonTrigger[];
    /***
     * Array of Table data
     */
    values?: any[][];
}
export interface JsonTrigger {
    /**
     * The trigger name
     */
    name: string;
    /**
     * The trigger time event fired
     */
    timeevent: string;
    /**
     * The trigger condition
     */
    condition?: string;
    /**
     * The logic of the trigger
     */
    logic: string;
}
export interface JsonView {
    /**
     * The view name
     */
    name: string;
    /**
     * The view create statement
     */
    value: string;
}
