package io.capawesome.capacitorjs.plugins.securepreferences.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.securepreferences.interfaces.Result;
import java.util.Arrays;
import java.util.Set;

public class KeysResult implements Result {

    private final String[] keys;

    public KeysResult(@NonNull Set<String> keys) {
        this.keys = keys.toArray(new String[0]);
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSArray keysResult = new JSArray();
        for (String key : this.keys) {
            keysResult.put(key);
        }

        JSObject result = new JSObject();
        result.put("keys", keysResult);
        return result;
    }
}
