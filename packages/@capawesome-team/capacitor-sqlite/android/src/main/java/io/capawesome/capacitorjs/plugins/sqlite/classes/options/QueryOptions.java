package io.capawesome.capacitorjs.plugins.sqlite.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.sqlite.classes.CustomExceptions;
import java.util.ArrayList;
import java.util.List;

public class QueryOptions {

    @NonNull
    private final String databaseId;

    @NonNull
    private final String statement;

    @Nullable
    private final Object[] values;

    public QueryOptions(@NonNull PluginCall call) throws Exception {
        this.databaseId = QueryOptions.getDatabaseIdFromCall(call);
        this.statement = QueryOptions.getStatementFromCall(call);
        this.values = QueryOptions.getValuesFromCall(call);
    }

    @NonNull
    public String getDatabaseId() {
        return databaseId;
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
                valuesList.add(null);
            } else {
                valuesList.add(valuesArray.get(i));
            }
        }
        return valuesList.toArray();
    }
}
