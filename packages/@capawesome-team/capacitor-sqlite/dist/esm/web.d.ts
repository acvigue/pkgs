import { WebPlugin } from '@capacitor/core';
import type { BeginTransactionOptions, ChangeEncryptionKeyOptions, CloseOptions, CommitTransactionOptions, ExecuteOptions, ExecuteResult, GetVersionResult, InitializeOptions, OpenOptions, OpenResult, QueryOptions, QueryResult, RollbackTransactionOptions, SqlitePlugin, VacuumOptions } from './definitions';
export declare class SqliteWeb extends WebPlugin implements SqlitePlugin {
    private static readonly ERROR_DATABASE_NOT_FOUND;
    private readonly databaseIds;
    private promiser;
    private worker;
    beginTransaction(options: BeginTransactionOptions): Promise<void>;
    changeEncryptionKey(_options: ChangeEncryptionKeyOptions): Promise<void>;
    close(options: CloseOptions): Promise<void>;
    commitTransaction(options: CommitTransactionOptions): Promise<void>;
    execute(options: ExecuteOptions): Promise<ExecuteResult>;
    getVersion(): Promise<GetVersionResult>;
    initialize(options?: InitializeOptions): Promise<void>;
    open(options?: OpenOptions): Promise<OpenResult>;
    query(options: QueryOptions): Promise<QueryResult>;
    rollbackTransaction(options: RollbackTransactionOptions): Promise<void>;
    vacuum(_options: VacuumOptions): Promise<void>;
    /**
     * This method is needed as workaround since using more than one promiser
     * will cause duplicate database IDs. This is a known issue in the
     * sqlite-wasm library, which is used by this plugin. This method ensures
     * that only one promiser is created and used for all database operations.
     *
     * @see https://github.com/sqlite/sqlite-wasm/issues/113#issuecomment-3139019235
     */
    private getOrCreatePromiser;
    private getUserVersionFromDatabase;
    private createUnimplementedError;
}
