package io.capawesome.capacitorjs.plugins.sqlite.classes.results;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.Result;
import org.json.JSONObject;

public class ExecuteResult implements Result {

    @Nullable
    private final Integer changes;

    @Nullable
    private final Long rowId;

    public ExecuteResult(@Nullable Integer changes, @Nullable Long rowId) {
        this.changes = changes;
        this.rowId = rowId;
    }

    @Nullable
    public Integer getChanges() {
        return changes;
    }

    @Nullable
    public Long getRowId() {
        return rowId;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("changes", changes);
        result.put("rowId", rowId);
        return result;
    }
}
