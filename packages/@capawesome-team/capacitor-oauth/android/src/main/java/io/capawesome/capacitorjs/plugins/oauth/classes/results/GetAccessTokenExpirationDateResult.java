package io.capawesome.capacitorjs.plugins.oauth.classes.results;

import androidx.annotation.NonNull;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.oauth.interfaces.Result;

public class GetAccessTokenExpirationDateResult implements Result {

    @NonNull
    private final String date;

    public GetAccessTokenExpirationDateResult(@NonNull String date) {
        this.date = date;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("date", date);
        return result;
    }
}
