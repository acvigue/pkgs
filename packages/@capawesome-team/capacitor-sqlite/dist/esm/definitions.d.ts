export interface SqlitePlugin {
    /**
     * Begin a transaction on the specified database.
     *
     * @since 0.1.0
     */
    beginTransaction(options: BeginTransactionOptions): Promise<void>;
    /**
     * Change the encryption key of the database.
     *
     * **Attention**: This must be called after opening the database with the current encryption key.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    changeEncryptionKey(options: ChangeEncryptionKeyOptions): Promise<void>;
    /**
     * Close the specified database.
     *
     * @since 0.1.0
     */
    close(options: CloseOptions): Promise<void>;
    /**
     * Commit the current transaction on the specified database.
     *
     * @since 0.1.0
     */
    commitTransaction(options: CommitTransactionOptions): Promise<void>;
    /**
     * Execute a single SQL statement on the specified database.
     *
     * This method can be used to execute any SQL statement, including `INSERT`, `UPDATE`, `DELETE`, and `CREATE TABLE`.
     *
     * @since 0.1.0
     */
    execute(options: ExecuteOptions): Promise<ExecuteResult>;
    /**
     * Get the version of the SQLite library used by the plugin.
     *
     * To get the version of the database schema, simply run the `PRAGMA user_version;` command.
     *
     * @since 0.1.0
     */
    getVersion(): Promise<GetVersionResult>;
    /**
     * Initialize the plugin before any other method is called.
     *
     * Use this method to customize the plugin's behavior.
     * If this method is not called, the plugin will be automatically
     * initialized with default settings on the first call to any other method.
     *
     * On **Android** and **iOS**, this method is a no-op.
     *
     * On **Web**, this method allows you to pass a `Worker` instance
     * that will be used for the SQLite WebAssembly initialization.
     *
     * @since 0.1.3
     */
    initialize(options?: InitializeOptions): Promise<void>;
    /**
     * Open a database with the specified options.
     *
     * This method can be used to open an existing database or create a new one.
     *
     * @since 0.1.0
     */
    open(options?: OpenOptions): Promise<OpenResult>;
    /**
     * Query the database and return the result set.
     *
     * This method can be used to execute `SELECT` statements and retrieve the result set.
     *
     * @since 0.1.0
     */
    query(options: QueryOptions): Promise<QueryResult>;
    /**
     * Rollback the current transaction on the specified database.
     *
     * This method will undo all changes made in the current transaction.
     *
     * @since 0.1.0
     */
    rollbackTransaction(options: RollbackTransactionOptions): Promise<void>;
    /**
     * Runs the [VACUUM](https://www.sqlite.org/lang_vacuum.html) command to rebuild the database file.
     *
     * This command can be used to reclaim unused space and optimize the database file.
     *
     * @since 0.1.0
     */
    vacuum(options: VacuumOptions): Promise<void>;
}
/**
 * @since 0.1.0
 */
export interface BeginTransactionOptions {
    /**
     * The unique identifier for the database to begin a transaction on.
     *
     * @since 0.1.0
     * @example "a3c0fcd4-6362-4aac-8cc9-a5e562dd47c9"
     */
    databaseId: string;
}
/**
 * @since 0.1.0
 */
export interface ChangeEncryptionKeyOptions {
    /**
     * The unique identifier for the database to change the encryption key for.
     *
     * @since 0.1.0
     * @example "a3c0fcd4-6362-4aac-8cc9-a5e562dd47c9"
     */
    databaseId: string;
    /**
     * The new encryption key to set for the database.
     *
     * **Attention:** It's recommended to use a strong encryption key to protect
     * sensitive data. This key should be kept secret and not hard-coded in your application.
     * If you lose the encryption key, you will not be able to access the data in the database.
     *
     * **Tip:** Use the [Secure Preferences](https://capawesome.io/plugins/secure-preferences/)
     * plugin to securely store the encryption key.
     *
     * @since 0.1.0
     * @example "secret"
     */
    encryptionKey: string;
}
/**
 * @since 0.1.0
 */
export interface CloseOptions {
    /**
     * The unique identifier for the database to close.
     *
     * @since 0.1.0
     * @example "a3c0fcd4-6362-4aac-8cc9-a5e562dd47c9"
     */
    databaseId: string;
}
/**
 * @since 0.1.0
 */
export interface CommitTransactionOptions {
    /**
     * The unique identifier for the database to commit a transaction on.
     *
     * @since 0.1.0
     */
    databaseId: string;
}
export interface ExecuteOptions {
    /**
     * The unique identifier for the database to execute the statement on.
     *
     * @since 0.1.0
     */
    databaseId: string;
    /**
     * Whether to return the number of rows modified by the statement.
     *
     * Disabling this option can improve performance for statements
     * that do not require the number of modified rows.
     *
     * @since 0.1.2
     * @default true
     * @example false
     */
    returnChanges?: boolean;
    /**
     * Whether to return the row ID of the last inserted row.
     *
     * Disabling this option can improve performance for statements
     * that do not require the row ID of the last inserted row.
     *
     * @since 0.1.2
     * @default true
     * @example false
     */
    returnRowId?: boolean;
    /**
     * The SQL statement to execute.
     *
     * This can be any valid SQL statement, such as `INSERT`, `UPDATE`, `DELETE`, or `CREATE TABLE`.
     *
     * @since 0.1.0
     */
    statement: string;
    /**
     * Only available on Android.
     */
    values?: Value[];
}
/**
 * @since 0.1.0
 */
export interface ExecuteResult {
    /**
     * The number of rows modified by the statement.
     *
     * This property is set for `INSERT`, `UPDATE`, and `DELETE` statements.
     *
     * @since 0.1.1
     * @example 3
     */
    changes?: number;
    /**
     * The row ID of the last inserted row.
     *
     * This property is only set when executing an `INSERT` statement.
     *
     * @since 0.1.1
     * @example 42
     */
    rowId?: number;
}
/**
 * @since 0.1.0
 */
export interface GetVersionResult {
    /**
     * The version of the SQLite library used by the plugin.
     *
     * @since 0.1.0
     * @example "3.50.0"
     */
    version: string;
}
/**
 * @since 0.1.3
 */
export interface InitializeOptions {
    /**
     * The Worker to use for the SQLite WebAssembly initialization.
     *
     * If provided, this worker will be passed to the sqlite3Worker1Promiser method
     * for initializing the SQLite WebAssembly module in the web implementation.
     *
     * Only available on Web.
     *
     * @since 0.1.3
     */
    worker?: Worker;
}
/**
 * @since 0.1.0
 */
export interface ExecuteBatchOptions {
    /**
     * The unique identifier for the database to execute the batch on.
     *
     * @since 0.1.0
     * @example "a3c0fcd4-6362-4aac-8cc9-a5e562dd47c9"
     */
    databaseId: string;
    /**
     * An array of SQL statements to execute in a batch.
     *
     * @since 0.1.0
     * @example ['INSERT INTO users (name, age) VALUES (?, ?)', 'UPDATE users SET age = ? WHERE name = ?']
     */
    statement: string[];
    /**
     * An array of values to bind to the SQL statements.
     *
     * Each sub-array corresponds to a statement in the `statement` array.
     *
     * @since 0.1.0
     * @example [['Alice', 30], [35, 'Bob']]
     */
    values?: Value[][];
}
/**
 * @since 0.1.0
 */
export interface OpenOptions {
    /**
     * The encryption key to use for the database.
     *
     * If provided, the database will be opened as an encrypted database using the specified key.
     * If not provided, the database will be opened as an unencrypted database.
     *
     * **Attention:** It's recommended to use a strong encryption key to protect
     * sensitive data. This key should be kept secret and not hard-coded in your application.
     * If you lose the encryption key, you will not be able to access the data in the database.
     *
     * **Tip:** Use the [Secure Preferences](https://capawesome.io/plugins/secure-preferences/)
     * plugin to securely store the encryption key.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     */
    encryptionKey?: string;
    /**
     * Whether the database should be opened in read-only mode.
     *
     * Only available on Android and iOS.
     *
     * @since 0.1.0
     * @default false
     * @example true
     */
    readOnly?: boolean;
    /**
     * The path to the database file.
     *
     * If no file exists at the specified path, a new file will be created.
     * If no path or URL is provided, the plugin will create a new in-memory database.
     *
     * On **Android**, the path can either be a simple filename or a file URI. If a simple
     * filename is provided, the plugin will create the database in the default database directory
     * (see [getDatabasePath](https://developer.android.com/reference/android/content/Context#getDatabasePath(java.lang.String))).
     * On **iOS**, the path can either be a simple filename or a file URL. If a simple
     * filename is provided, the plugin will create the database in the default documents directory
     * (see [documentsDirectory](https://developer.apple.com/documentation/foundation/url/documentsdirectory)).
     * On **Web**, the path should be a simple filename without a directory (e.g., `mydb.sqlite3`).
     *
     * @since 0.1.0
     * @example '/data/user/0/com.example.plugin/cache/data.sqlite3'
     * @example 'mydb.sqlite3'
     */
    path?: string;
    /**
     * An array of upgrade statements to apply when opening the database.
     *
     * Each statement should specify the version of the database schema it
     * applies to and the SQL statements to execute for the upgrade.
     *
     * The current version of the database schema can be checked using
     * the `PRAGMA user_version;` command.
     *
     * @since 0.1.0
     * @example [{ version: 1, statements: ['ALTER TABLE users ADD COLUMN age INTEGER'] }]
     */
    upgradeStatements?: UpgradeStatement[];
    /**
     * The version of the database schema.
     *
     * If provided, the plugin will check the schema version and apply migrations if necessary.
     * If not provided, the latest version of the upgrade statements will be used, if any.
     * If neither `version` nor `upgradeStatements` are provided, the database version will not be managed by the plugin.
     *
     * **Attention:** The version must be 1 or higher.
     *
     * @since 0.1.0
     * @example 1
     */
    version?: number;
}
/**
 * @since 0.1.0
 */
export interface OpenResult {
    /**
     * A unique identifier for the opened database.
     *
     * @since 0.1.0
     */
    databaseId: string;
}
/**
 * @since 0.1.0
 */
export interface QueryOptions {
    /**
     * The unique identifier for the database to query.
     *
     * @since 0.1.0
     */
    databaseId: string;
    /**
     * The SQL statement to execute for the query.
     *
     * This should be a `SELECT` statement.
     *
     * @since 0.1.0
     * @example 'SELECT * FROM users WHERE age > ?'
     */
    statement: string;
    /**
     * An array of values to bind to the SQL statement.
     *
     * Each value corresponds to a placeholder in the SQL statement.
     *
     * @since 0.1.0
     * @example [30]
     * @example ['Alice']
     * @example [[...new Uint8Array(await new Blob(['This is a test!']).arrayBuffer())]]
     * @default []
     */
    values?: Value[];
}
/**
 * @since 0.1.0
 */
export interface QueryResult {
    /**
     * The column names in the result set.
     *
     * @since 0.1.0
     * @example ['id', 'name', 'age']
     * @default []
     */
    columns: string[];
    /**
     * The rows returned by the query.
     *
     * Each row is represented as an object where the keys are column names and the values are the corresponding values in that row.
     *
     * @since 0.1.0
     * @example [[1, 'Alice', 30], [2, 'Bob', 25]]
     * @default []
     */
    rows: Value[][];
}
/**
 * @since 0.1.0
 */
export interface RollbackTransactionOptions {
    /**
     * The unique identifier for the database to rollback a transaction on.
     *
     * @since 0.1.0
     * @example "a3c0fcd4-6362-4aac-8cc9-a5e562dd47c9"
     */
    databaseId: string;
}
/**
 * @since 0.1.0
 */
export interface VacuumOptions {
    /**
     * The unique identifier for the database to run the VACUUM command on.
     *
     * @since 0.1.0
     * @example "a3c0fcd4-6362-4aac-8cc9-a5e562dd47c9"
     */
    databaseId: string;
}
/**
 * @since 0.1.0
 */
export interface UpgradeStatement {
    /**
     * The version of the database schema that this statement applies to.
     *
     * @since 0.1.0
     * @example 1
     */
    version: number;
    /**
     * The SQL statement to execute for the upgrade.
     *
     * This can be any valid SQL statement, such as `ALTER TABLE`, `CREATE TABLE`, or `INSERT`.
     *
     * @since 0.1.0
     * @example ['ALTER TABLE users ADD COLUMN age INTEGER']
     */
    statements: string[];
}
/**
 * Represents a value that can be used in SQL statements.
 *
 * This can include strings, numbers, arrays of numbers (for BLOBs), or `null`.
 *
 * **Attention:** On Web, arrays of numbers (BLOBs) are not supported.
 *
 * @since 0.1.0
 */
export type Value = string | number | number[] | null;
