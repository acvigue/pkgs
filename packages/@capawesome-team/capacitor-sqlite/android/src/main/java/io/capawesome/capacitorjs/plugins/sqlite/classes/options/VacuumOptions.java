package io.capawesome.capacitorjs.plugins.sqlite.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.sqlite.classes.CustomExceptions;

public class VacuumOptions {

    @NonNull
    private final String databaseId;

    public VacuumOptions(@NonNull PluginCall call) throws Exception {
        this.databaseId = VacuumOptions.getDatabaseIdFromCall(call);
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
