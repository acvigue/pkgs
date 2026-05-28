package io.capawesome.capacitorjs.plugins.sqlite.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.sqlite.classes.CustomExceptions;

public class ChangeEncryptionKeyOptions {

    @NonNull
    private final String databaseId;

    @NonNull
    private final String encryptionKey;

    public ChangeEncryptionKeyOptions(@NonNull PluginCall call) throws Exception {
        this.databaseId = ChangeEncryptionKeyOptions.getDatabaseIdFromCall(call);
        this.encryptionKey = ChangeEncryptionKeyOptions.getEncryptionKeyFromCall(call);
    }

    @NonNull
    public String getDatabaseId() {
        return databaseId;
    }

    @NonNull
    public String getEncryptionKey() {
        return encryptionKey;
    }

    @NonNull
    private static String getDatabaseIdFromCall(@NonNull PluginCall call) throws Exception {
        String databaseId = call.getString("databaseId");
        if (databaseId == null) {
            throw CustomExceptions.DATABASE_ID_MISSING;
        }
        return databaseId;
    }

    @NonNull
    private static String getEncryptionKeyFromCall(@NonNull PluginCall call) throws Exception {
        String encryptionKey = call.getString("encryptionKey");
        if (encryptionKey == null) {
            throw CustomExceptions.ENCRYPTION_KEY_MISSING;
        }
        return encryptionKey;
    }
}
