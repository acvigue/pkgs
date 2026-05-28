package io.capawesome.capacitorjs.plugins.mediasession.classes;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.JSObject;
import io.capawesome.capacitorjs.plugins.mediasession.classes.interfaces.Result;

public class ActionResult implements Result {

    @NonNull
    private final String action;

    @Nullable
    private final Boolean fastSeek;

    @Nullable
    private final Long seekOffset;

    @Nullable
    private final Double seekTime;

    public ActionResult(@NonNull String action, @Nullable Boolean fastSeek, @Nullable Long seekOffset, @Nullable Double seekTime) {
        this.action = action;
        this.fastSeek = fastSeek;
        this.seekOffset = seekOffset;
        this.seekTime = seekTime;
    }

    @NonNull
    public String getAction() {
        return action;
    }

    @Override
    public JSObject toJSObject() {
        JSObject value = new JSObject();
        value.put("action", action);
        if (fastSeek != null) {
            value.put("fastSeek", fastSeek);
        }
        if (seekOffset != null) {
            value.put("seekOffset", seekOffset);
        }
        if (seekTime != null) {
            value.put("seekTime", seekTime);
        }
        return value;
    }
}
