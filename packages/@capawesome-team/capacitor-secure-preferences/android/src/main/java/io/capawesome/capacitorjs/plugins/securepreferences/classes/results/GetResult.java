package io.capawesome.capacitorjs.plugins.securepreferences.classes.results;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.securepreferences.interfaces.Result;
import org.json.JSONObject;

public class GetResult implements Result {

    @Nullable
    private final String value;

    public GetResult(@Nullable String value) {
        this.value = value;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("value", value == null ? JSONObject.NULL : value);
        return result;
    }
}
