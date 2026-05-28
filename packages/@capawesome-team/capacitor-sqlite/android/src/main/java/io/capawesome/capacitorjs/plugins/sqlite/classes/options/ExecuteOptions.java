package io.capawesome.capacitorjs.plugins.sqlite.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.sqlite.classes.CustomExceptions;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ExecuteOptions {

    @NonNull
    private final String databaseId;

    private final boolean returnChanges;

    private final boolean returnRowId;

    @NonNull
    private final String statement;

    @Nullable
    private final Object[] values;

    public ExecuteOptions(@NonNull PluginCall call) throws Exception {
        this.databaseId = ExecuteOptions.getDatabaseIdFromCall(call);
        this.returnChanges = ExecuteOptions.getReturnChangesFromCall(call);
        this.returnRowId = ExecuteOptions.getReturnRowIdFromCall(call);
        this.statement = ExecuteOptions.getStatementFromCall(call);
        this.values = ExecuteOptions.getValuesFromCall(call);
    }

    @NonNull
    public String getDatabaseId() {
        return databaseId;
    }

    public boolean getReturnChanges() {
        return returnChanges;
    }

    public boolean getReturnRowId() {
        return returnRowId;
    }

    @NonNull
    public String getStatement() {
        return statement;
    }

    @Nullable
    public Object[] getValues() {
        return values;
    }

    @NonNull
    private static String getDatabaseIdFromCall(@NonNull PluginCall call) throws Exception {
        String databaseId = call.getString("databaseId");
        if (databaseId == null) {
            throw CustomExceptions.DATABASE_ID_MISSING;
        }
        return databaseId;
    }

    private static boolean getReturnChangesFromCall(@NonNull PluginCall call) {
        return call.getBoolean("returnChanges", true);
    }

    private static boolean getReturnRowIdFromCall(@NonNull PluginCall call) {
        return call.getBoolean("returnRowId", true);
    }

    @NonNull
    private static String getStatementFromCall(@NonNull PluginCall call) throws Exception {
        String statement = call.getString("statement");
        if (statement == null) {
            throw CustomExceptions.STATEMENT_MISSING;
        }
        return statement;
    }

    @Nullable
    private static Object[] getValuesFromCall(@NonNull PluginCall call) throws Exception {
        JSArray valuesArray = call.getArray("values");
        if (valuesArray == null) {
            return null;
        }
        List<Object> valuesList = new ArrayList<>();
        for (int i = 0; i < valuesArray.length(); i++) {
            if (valuesArray.isNull(i)) {
                // If the value is null, we add a null to the list
                valuesList.add(null);
            } else {
                Object obj = valuesArray.get(i);
                if (obj.getClass() == JSONArray.class) {
                    // This is for handling BLOBs that are passed to the plugin as a byte array
                    JSONArray jsonArray = (JSONArray) obj;
                    byte[] bytesArray = new byte[jsonArray.length()];
                    for (int j = 0; j < jsonArray.length(); j++) {
                        try {
                            bytesArray[j] = (byte) jsonArray.getInt(j);
                        } catch (JSONException e) {
                            throw CustomExceptions.INVALID_VALUE_TYPE;
                        }
                    }
                    valuesList.add(bytesArray);
                } else {
                    // Handle other types of values
                    valuesList.add(obj);
                }
            }
        }
        return valuesList.toArray();
    }
}
