package io.capawesome.capacitorjs.plugins.sharetarget.classes.events;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.sharetarget.classes.SharedFile;
import io.capawesome.capacitorjs.plugins.sharetarget.interfaces.Result;
import java.util.List;
import org.json.JSONObject;

public class ShareReceivedEvent implements Result {

    @Nullable
    private final String title;

    @Nullable
    private final String text;

    @Nullable
    private final List<SharedFile> files;

    public ShareReceivedEvent(@Nullable String title, @Nullable String text, @Nullable List<SharedFile> files) {
        this.title = title;
        this.text = text;
        this.files = files;
    }

    @Override
    @NonNull
    public JSObject toJSObject() {
        JSObject result = new JSObject();
        result.put("title", title);
        // Handle texts
        if (text != null) {
            JSArray textsResult = new JSArray();
            textsResult.put(text);
            result.put("texts", textsResult);
        }
        // Handle files
        if (files != null && !files.isEmpty()) {
            JSArray filesArray = new JSArray();
            for (SharedFile file : files) {
                filesArray.put(file.toJSObject());
            }
            result.put("files", filesArray);
        }

        return result;
    }
}
