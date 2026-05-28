package io.capawesome.capacitorjs.plugins.sqlite.classes;

public class CustomExceptions {

    public static final CustomException DATABASE_ID_MISSING = new CustomException(null, "databaseId must be provided.");
    public static final CustomException DATABASE_NOT_FOUND = new CustomException(null, "Database not found.");
    public static final CustomException ENCRYPTION_KEY_MISSING = new CustomException(null, "encryptionKey must be provided.");
    public static final CustomException INVALID_VALUE_TYPE = new CustomException(null, "Invalid value type provided.");
    public static final CustomException SQLCIPHER_UNAVAILABLE = new CustomException(
        null,
        "SQLCipher is not available. Please add the SQLCipher dependency to use encryption."
    );
    public static final CustomException STATEMENT_MISSING = new CustomException(null, "statement must be provided.");
    public static final CustomException UNAVAILABLE = new CustomException(
        "UNAVAILABLE",
        "This plugin method is not available on this platform."
    );
    public static final CustomException UNKNOWN_ERROR = new CustomException(null, "An unknown error occurred.");
}
