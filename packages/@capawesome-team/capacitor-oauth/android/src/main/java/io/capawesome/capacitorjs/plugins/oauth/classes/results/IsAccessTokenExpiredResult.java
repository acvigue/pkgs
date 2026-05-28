package io.capawesome.capacitorjs.plugins.oauth.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.Result;

public class IsAccessTokenExpiredResult implements Result {

    private final boolean isExpired;

    public IsAccessTokenExpiredResult(boolean isExpired) {
        this.isExpired = isExpired;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("isExpired", isExpired);
        return result;
    }
}
