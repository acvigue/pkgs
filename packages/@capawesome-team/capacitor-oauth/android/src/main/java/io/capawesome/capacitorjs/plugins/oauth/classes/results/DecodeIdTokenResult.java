package io.capawesome.capacitorjs.plugins.oauth.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.Result;
import org.json.JSONObject;

public class DecodeIdTokenResult implements Result {

    @NonNull
    private final JSONObject header;

    @NonNull
    private final JSONObject payload;

    public DecodeIdTokenResult(@NonNull JSONObject header, @NonNull JSONObject payload) {
        this.header = header;
        this.payload = payload;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("header", header);
        result.put("payload", payload);
        return result;
    }
}
