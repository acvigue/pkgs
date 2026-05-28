package io.capawesome.capacitorjs.plugins.sqlite.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.Result;
import java.util.List;

public class QueryResult implements Result {

    @NonNull
    private final List<String> columns;

    @NonNull
    private final List<List<Object>> rows;

    public QueryResult(@NonNull List<String> columns, @NonNull List<List<Object>> rows) {
        this.columns = columns;
        this.rows = rows;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSArray columnsResult = new JSArray();
        for (String column : columns) {
            columnsResult.put(column);
        }

        JSArray rowsResult = new JSArray();
        for (List<Object> row : rows) {
            JSArray rowArray = new JSArray();
            for (Object value : row) {
                if (value instanceof byte[]) {
                    // BLOBs are represented as byte arrays in the result
                    // Convert byte array to JSArray for proper representation in JavaScript
                    JSArray byteArray = new JSArray();
                    for (byte b : (byte[]) value) {
                        byteArray.put((int) b); // Convert byte to int for JSArray
                    }
                    rowArray.put(byteArray);
                } else {
                    // Other types of values are added directly
                    // This includes strings, numbers, etc.
                    rowArray.put(value);
                }
            }
            rowsResult.put(rowArray);
        }

        JSObject result = new JSObject();
        result.put("columns", columnsResult);
        result.put("rows", rowsResult);
        return result;
    }
}
