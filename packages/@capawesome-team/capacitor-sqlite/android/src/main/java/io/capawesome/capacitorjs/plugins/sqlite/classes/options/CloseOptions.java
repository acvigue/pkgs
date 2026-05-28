package io.capawesome.capacitorjs.plugins.sqlite.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.sqlite.classes.CustomExceptions;

public class CloseOptions {

    @NonNull
    private final String databaseId;

    public CloseOptions(@NonNull PluginCall call) throws Exception {
        this.databaseId = CloseOptions.getDatabaseIdFromCall(call);
    }

    @NonNull
    public String getDatabaseId() {
        return databaseId;
    }

    @NonNull
    private static String getDatabaseIdFromCall(@NonNull PluginCall call) throws Exception {
        String databaseId = call.getString("databaseId");
        if (databaseId == null) {
            throw CustomExceptions.DATABASE_ID_MISSING;
        }
        return databaseId;
    }
}
