package io.capawesome.capacitorjs.plugins.oauth.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.Result;

public class IsRefreshTokenAvailableResult implements Result {

    private final boolean isAvailable;

    public IsRefreshTokenAvailableResult(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isAvailable", isAvailable);
        return result;
    }
}
