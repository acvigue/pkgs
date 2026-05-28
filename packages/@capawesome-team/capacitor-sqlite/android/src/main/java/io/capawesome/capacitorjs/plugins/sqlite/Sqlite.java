package io.capawesome.capacitorjs.plugins.sqlite;

import android.content.ContentResolver;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import androidx.sqlite.db.SupportSQLiteStatement;
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory;
import io.capawesome.capacitorjs.plugins.sqlite.classes.CustomExceptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.BeginTransactionOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.ChangeEncryptionKeyOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.CloseOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.CommitTransactionOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.ExecuteOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.InitializeOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.OpenOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.QueryOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.RollbackTransactionOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.options.VacuumOptions;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.ExecuteResult;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.GetVersionResult;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.OpenResult;
import io.capawesome.capacitorjs.plugins.sqlite.classes.results.QueryResult;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.NonEmptyResultCallback;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Sqlite {

    @NonNull
    private final SqlitePlugin plugin;

    @NonNull
    private final Map<String, SupportSQLiteDatabase> databases = new HashMap<>();

    private boolean sqlCipherLoaded = false;

    public Sqlite(@NonNull SqlitePlugin plugin) {
        this.plugin = plugin;
    }

    public void beginTransaction(@NonNull BeginTransactionOptions options, @NonNull EmptyCallback callback) throws Exception {
        String databaseId = options.getDatabaseId();
        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }
        database.beginTransaction();
        callback.success();
    }

    public void changeEncryptionKey(@NonNull ChangeEncryptionKeyOptions options, @NonNull EmptyCallback callback) throws Exception {
        String databaseId = options.getDatabaseId();
        String encryptionKey = options.getEncryptionKey();

        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }

        database.query("PRAGMA rekey = " + escapeSQLString(encryptionKey) + ";");

        callback.success();
    }

    public void close(@NonNull CloseOptions options, @NonNull EmptyCallback callback) throws Exception {
        String databaseId = options.getDatabaseId();
        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }
        if (database.isOpen()) {
            database.close();
        }
        databases.remove(databaseId);

        callback.success();
    }

    public void commitTransaction(@NonNull CommitTransactionOptions options, @NonNull EmptyCallback callback) throws Exception {
        String databaseId = options.getDatabaseId();
        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }
        database.setTransactionSuccessful();
        database.endTransaction();
        callback.success();
    }

    public void execute(@NonNull ExecuteOptions options, @NonNull NonEmptyResultCallback<ExecuteResult> callback) throws Exception {
        String databaseId = options.getDatabaseId();
        boolean returnChanges = options.getReturnChanges();
        boolean returnRowId = options.getReturnRowId();
        String statement = options.getStatement();
        Object[] values = options.getValues();

        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }

        Long rowId = null;
        Integer changes = null;
        String trimmedStatement = statement.trim().toUpperCase();
        boolean isInsert = trimmedStatement.startsWith("INSERT");
        boolean isModifying = isInsert || trimmedStatement.startsWith("UPDATE") || trimmedStatement.startsWith("DELETE");

        if (values != null && values.length > 0) {
            SupportSQLiteStatement compiledStatement = database.compileStatement(statement);
            for (int i = 0; i < values.length; i++) {
                Object value = values[i];
                if (value == null) {
                    compiledStatement.bindNull(i + 1);
                } else if (value instanceof String) {
                    compiledStatement.bindString(i + 1, (String) value);
                } else if (value instanceof Integer) {
                    compiledStatement.bindLong(i + 1, (Integer) value);
                } else if (value instanceof Long) {
                    compiledStatement.bindLong(i + 1, (Long) value);
                } else if (value instanceof Double) {
                    compiledStatement.bindDouble(i + 1, (Double) value);
                } else if (value instanceof Float) {
                    compiledStatement.bindDouble(i + 1, (Float) value);
                } else if (value instanceof byte[]) {
                    compiledStatement.bindBlob(i + 1, (byte[]) value);
                }
            }

            if (isInsert) {
                long insertedRowId = compiledStatement.executeInsert();
                if (returnRowId) {
                    rowId = insertedRowId;
                }
                if (returnChanges) {
                    changes = (int) database.compileStatement("SELECT changes()").simpleQueryForLong();
                }
            } else if (isModifying) {
                if (returnChanges) {
                    changes = compiledStatement.executeUpdateDelete();
                } else {
                    compiledStatement.executeUpdateDelete();
                }
            } else {
                compiledStatement.execute();
            }
        } else {
            if (isInsert) {
                SupportSQLiteStatement compiledStatement = database.compileStatement(statement);
                long insertedRowId = compiledStatement.executeInsert();
                if (returnRowId) {
                    rowId = insertedRowId;
                }
                if (returnChanges) {
                    changes = (int) database.compileStatement("SELECT changes()").simpleQueryForLong();
                }
            } else if (isModifying) {
                SupportSQLiteStatement compiledStatement = database.compileStatement(statement);
                if (returnChanges) {
                    changes = compiledStatement.executeUpdateDelete();
                } else {
                    compiledStatement.executeUpdateDelete();
                }
            } else {
                database.execSQL(statement);
            }
        }

        ExecuteResult result = new ExecuteResult(changes, rowId);
        callback.success(result);
    }

    public void getVersion(@NonNull NonEmptyResultCallback<GetVersionResult> callback) throws Exception {
        try {
            String version;
            if (isSqlCipherAvailable()) {
                loadSqlCipherLibrary();
                SupportSQLiteDatabase db = net.zetetic.database.sqlcipher.SQLiteDatabase.create(null);
                Cursor cursor = db.query("SELECT sqlite_version()");
                cursor.moveToFirst();
                version = cursor.getString(0);
                cursor.close();
                db.close();
            } else if (isRequeryAvailable()) {
                SupportSQLiteDatabase db = io.requery.android.database.sqlite.SQLiteDatabase.create(null);
                Cursor cursor = db.query("SELECT sqlite_version()");
                cursor.moveToFirst();
                version = cursor.getString(0);
                cursor.close();
                db.close();
            } else {
                SQLiteDatabase db = SQLiteDatabase.create(null);
                version = DatabaseUtils.stringForQuery(db, "SELECT sqlite_version()", null);
                db.close();
            }
            GetVersionResult result = new GetVersionResult(version);
            callback.success(result);
        } catch (Exception e) {
            callback.error(e);
        }
    }

    public void initialize(@NonNull InitializeOptions options, @NonNull EmptyCallback callback) throws Exception {
        // This method is a no-op on Android as the Worker parameter is only used on Web platform
        callback.success();
    }

    public void open(@Nullable OpenOptions options, @NonNull NonEmptyResultCallback<OpenResult> callback) throws Exception {
        String encryptionKey = options.getEncryptionKey();
        String path = options == null ? null : options.getPath();
        boolean readOnly = options.getReadOnly();
        List<OpenOptions.UpgradeStatement> upgradeStatements = options != null ? options.getUpgradeStatements() : null;
        Integer version = options.getVersion();

        String databaseId = UUID.randomUUID().toString();

        SupportSQLiteDatabase database;

        if (path == null || path.isEmpty()) {
            path = ":memory:";
        } else if (!path.contains("/")) {
            File databaseFile = plugin.getContext().getDatabasePath(path);
            path = databaseFile.getAbsolutePath();
        }

        if (isSqlCipherAvailable()) {
            loadSqlCipherLibrary();

            // Create the parent directory if it does not exist
            // This is NOT handled by SQLCipher, so we need to do this manually
            if (!":memory:".equals(path)) {
                File databaseFile = new File(path);
                File parentDir = databaseFile.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
            }

            String key = (encryptionKey != null && !encryptionKey.isEmpty()) ? encryptionKey : "";
            int flags = readOnly
                ? net.zetetic.database.sqlcipher.SQLiteDatabase.OPEN_READONLY
                : net.zetetic.database.sqlcipher.SQLiteDatabase.OPEN_READWRITE |
                net.zetetic.database.sqlcipher.SQLiteDatabase.CREATE_IF_NECESSARY;
            database = net.zetetic.database.sqlcipher.SQLiteDatabase.openDatabase(path, key, null, flags, null, null);

            // Run upgrade statements if needed
            if (upgradeStatements != null && version != null) {
                int currentVersion = database.getVersion();
                executeUpgradeStatements(database, upgradeStatements, currentVersion, version);
            }

            // Set user version AFTER applying upgrade statements (only if version is provided)
            if (version != null) {
                database.setVersion(version);
            }
        } else if (isRequeryAvailable()) {
            if (encryptionKey != null && !encryptionKey.isEmpty()) {
                throw CustomExceptions.SQLCIPHER_UNAVAILABLE;
            }

            if (version == null) {
                // When version is null, open database directly without version management
                // to avoid changing the database version
                io.requery.android.database.sqlite.SQLiteDatabase requeryDatabase;
                if (":memory:".equals(path)) {
                    requeryDatabase = io.requery.android.database.sqlite.SQLiteDatabase.create(null);
                } else {
                    int flags = readOnly
                        ? io.requery.android.database.sqlite.SQLiteDatabase.OPEN_READONLY
                        : io.requery.android.database.sqlite.SQLiteDatabase.OPEN_READWRITE |
                        io.requery.android.database.sqlite.SQLiteDatabase.CREATE_IF_NECESSARY;
                    requeryDatabase = io.requery.android.database.sqlite.SQLiteDatabase.openDatabase(path, null, flags);
                }
                database = requeryDatabase;
            } else {
                SupportSQLiteOpenHelper.Configuration.Builder configBuilder = SupportSQLiteOpenHelper.Configuration.builder(
                    plugin.getContext()
                );

                configBuilder.name(":memory:".equals(path) ? null : path);
                final Integer finalVersion = version;
                configBuilder.callback(
                    new SupportSQLiteOpenHelper.Callback(version) {
                        @Override
                        public void onCreate(SupportSQLiteDatabase db) {
                            if (upgradeStatements != null && finalVersion != null) {
                                executeUpgradeStatements(db, upgradeStatements, 0, finalVersion);
                            }
                        }

                        @Override
                        public void onUpgrade(SupportSQLiteDatabase db, int oldVersion, int newVersion) {
                            if (upgradeStatements != null && finalVersion != null) {
                                executeUpgradeStatements(db, upgradeStatements, oldVersion, newVersion);
                            }
                        }

                        @Override
                        public void onDowngrade(SupportSQLiteDatabase db, int oldVersion, int newVersion) {
                            if (upgradeStatements != null && finalVersion != null) {
                                executeUpgradeStatements(db, upgradeStatements, oldVersion, newVersion);
                            }
                        }
                    }
                );

                SupportSQLiteOpenHelper helper = new io.requery.android.database.sqlite.RequerySQLiteOpenHelperFactory()
                    .create(configBuilder.build());

                if (readOnly) {
                    database = helper.getReadableDatabase();
                } else {
                    database = helper.getWritableDatabase();
                }
            }
        } else {
            if (encryptionKey != null && !encryptionKey.isEmpty()) {
                throw CustomExceptions.SQLCIPHER_UNAVAILABLE;
            }

            if (version == null) {
                // When version is null, open database directly without version management
                // to avoid changing the database version
                int flags = readOnly
                    ? android.database.sqlite.SQLiteDatabase.OPEN_READONLY
                    : android.database.sqlite.SQLiteDatabase.OPEN_READWRITE | android.database.sqlite.SQLiteDatabase.CREATE_IF_NECESSARY;
                android.database.sqlite.SQLiteDatabase nativeDatabase;
                if (":memory:".equals(path)) {
                    nativeDatabase = android.database.sqlite.SQLiteDatabase.create(null);
                } else {
                    nativeDatabase = android.database.sqlite.SQLiteDatabase.openDatabase(path, null, flags);
                }
                database = new androidx.sqlite.db.framework.FrameworkSQLiteDatabase(nativeDatabase);
            } else {
                SupportSQLiteOpenHelper.Configuration.Builder configBuilder = SupportSQLiteOpenHelper.Configuration.builder(
                    plugin.getContext()
                );

                configBuilder.name(":memory:".equals(path) ? null : path);
                final Integer finalVersion = version;
                configBuilder.callback(
                    new SupportSQLiteOpenHelper.Callback(version) {
                        @Override
                        public void onCreate(SupportSQLiteDatabase db) {
                            if (upgradeStatements != null && finalVersion != null) {
                                executeUpgradeStatements(db, upgradeStatements, 0, finalVersion);
                            }
                        }

                        @Override
                        public void onUpgrade(SupportSQLiteDatabase db, int oldVersion, int newVersion) {
                            if (upgradeStatements != null && finalVersion != null) {
                                executeUpgradeStatements(db, upgradeStatements, oldVersion, newVersion);
                            }
                        }

                        @Override
                        public void onDowngrade(SupportSQLiteDatabase db, int oldVersion, int newVersion) {
                            if (upgradeStatements != null && finalVersion != null) {
                                executeUpgradeStatements(db, upgradeStatements, oldVersion, newVersion);
                            }
                        }
                    }
                );

                SupportSQLiteOpenHelper helper = new FrameworkSQLiteOpenHelperFactory().create(configBuilder.build());

                if (readOnly) {
                    database = helper.getReadableDatabase();
                } else {
                    database = helper.getWritableDatabase();
                }
            }
        }

        databases.put(databaseId, database);

        OpenResult result = new OpenResult(databaseId);
        callback.success(result);
    }

    public void query(@NonNull QueryOptions options, @NonNull NonEmptyResultCallback<QueryResult> callback) throws Exception {
        String databaseId = options.getDatabaseId();
        String statement = options.getStatement();
        Object[] values = options.getValues();

        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }

        Cursor cursor;
        if (values != null && values.length > 0) {
            String[] stringValues = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                stringValues[i] = values[i] != null ? values[i].toString() : null;
            }
            cursor = database.query(statement, stringValues);
        } else {
            cursor = database.query(statement);
        }

        List<String> columns = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();

        if (cursor != null) {
            String[] columnNames = cursor.getColumnNames();
            for (String columnName : columnNames) {
                columns.add(columnName);
            }

            while (cursor.moveToNext()) {
                List<Object> row = new ArrayList<>();
                for (int i = 0; i < cursor.getColumnCount(); i++) {
                    Object value;
                    if (cursor.isNull(i)) {
                        value = null;
                    } else {
                        int type = cursor.getType(i);
                        switch (type) {
                            case Cursor.FIELD_TYPE_INTEGER:
                                value = cursor.getLong(i);
                                break;
                            case Cursor.FIELD_TYPE_FLOAT:
                                value = cursor.getDouble(i);
                                break;
                            case Cursor.FIELD_TYPE_STRING:
                                value = cursor.getString(i);
                                break;
                            case Cursor.FIELD_TYPE_BLOB:
                                value = cursor.getBlob(i);
                                break;
                            default:
                                value = cursor.getString(i);
                                break;
                        }
                    }
                    row.add(value);
                }
                rows.add(row);
            }
            cursor.close();
        }

        QueryResult result = new QueryResult(columns, rows);
        callback.success(result);
    }

    public void rollbackTransaction(@NonNull RollbackTransactionOptions options, @NonNull EmptyCallback callback) throws Exception {
        String databaseId = options.getDatabaseId();
        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }
        database.endTransaction();
        callback.success();
    }

    public void vacuum(@NonNull VacuumOptions options, @NonNull EmptyCallback callback) throws Exception {
        String databaseId = options.getDatabaseId();
        SupportSQLiteDatabase database = databases.get(databaseId);
        if (database == null) {
            throw CustomExceptions.DATABASE_NOT_FOUND;
        }
        database.execSQL("VACUUM");
        callback.success();
    }

    /**
     * Helper function to escape SQL strings for PRAGMA statements
     */
    private String escapeSQLString(String value) {
        // Replace single quotes with double single quotes and wrap in quotes
        String escaped = value.replace("'", "''");
        return "'" + escaped + "'";
    }

    private void loadSqlCipherLibrary() {
        if (!sqlCipherLoaded) {
            System.loadLibrary("sqlcipher");
            sqlCipherLoaded = true;
        }
    }

    private boolean isSqlCipherAvailable() {
        try {
            Class.forName("net.zetetic.database.sqlcipher.SQLiteDatabase");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private boolean isRequeryAvailable() {
        try {
            Class.forName("io.requery.android.database.sqlite.SQLiteDatabase");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private void executeUpgradeStatements(
        @NonNull SupportSQLiteDatabase database,
        @NonNull List<OpenOptions.UpgradeStatement> upgradeStatements,
        int oldVersion,
        int newVersion
    ) {
        for (OpenOptions.UpgradeStatement upgradeStatement : upgradeStatements) {
            if (upgradeStatement.getVersion() > oldVersion && upgradeStatement.getVersion() <= newVersion) {
                for (String statement : upgradeStatement.getStatements()) {
                    database.execSQL(statement);
                }
            }
        }
    }
}
