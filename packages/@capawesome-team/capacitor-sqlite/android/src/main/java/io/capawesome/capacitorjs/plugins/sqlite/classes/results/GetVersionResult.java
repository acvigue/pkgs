package io.capawesome.capacitorjs.plugins.sqlite.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.sqlite.interfaces.Result;

public class GetVersionResult implements Result {

    private final String version;

    public GetVersionResult(String version) {
        this.version = version;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("version", version);
        return result;
    }
}
