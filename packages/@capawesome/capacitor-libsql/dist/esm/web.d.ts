import { WebPlugin } from '@capacitor/core';
import type { BeginTransactionOptions, BeginTransactionResult, CommitTransactionOptions, ConnectOptions, ConnectResult, ExecuteBatchOptions, ExecuteOptions, LibsqlPlugin, QueryOptions, QueryResult, RollbackTransactionOptions, SyncOptions } from './definitions';
export declare class LibsqlWeb extends WebPlugin implements LibsqlPlugin {
    beginTransaction(options: BeginTransactionOptions): Promise<BeginTransactionResult>;
    commitTransaction(options: CommitTransactionOptions): Promise<void>;
    connect(options: ConnectOptions): Promise<ConnectResult>;
    execute(options: ExecuteOptions): Promise<void>;
    executeBatch(options: ExecuteBatchOptions): Promise<void>;
    query(options: QueryOptions): Promise<QueryResult>;
    rollbackTransaction(options: RollbackTransactionOptions): Promise<void>;
    sync(options: SyncOptions): Promise<void>;
}
