package io.capawesome.capacitorjs.plugins.sqlite.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.Result;

public class OpenResult implements Result {

    @NonNull
    private final String databaseId;

    public OpenResult(@NonNull String databaseId) {
        this.databaseId = databaseId;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("databaseId", databaseId);
        return result;
    }
}
