package io.capawesome.capacitorjs.plugins.sharetarget.classes;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.sharetarget.interfaces.Result;
import org.json.JSONObject;

public class SharedFile implements Result {

    @Nullable
    private final String mimeType;

    @Nullable
    private final String name;

    @NonNull
    private final String uri;

    public SharedFile(@Nullable String mimeType, @Nullable String name, @NonNull String uri) {
        this.mimeType = mimeType;
        this.name = name;
        this.uri = uri;
    }

    @Nullable
    public String getMimeType() {
        return mimeType;
    }

    @Nullable
    public String getName() {
        return name;
    }

    @NonNull
    public String getUri() {
        return uri;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("mimeType", mimeType);
        result.put("name", name);
        result.put("uri", uri);
        return result;
    }
}
