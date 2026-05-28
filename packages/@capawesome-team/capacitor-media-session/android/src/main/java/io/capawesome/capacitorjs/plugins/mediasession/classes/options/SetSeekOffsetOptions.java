package io.capawesome.capacitorjs.plugins.mediasession.classes.options;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;

public class SetSeekOffsetOptions {

    @Nullable
    private final Integer seekBackwardOffset;

    @Nullable
    private final Integer seekForwardOffset;

    public SetSeekOffsetOptions(@NonNull PluginCall call) throws Exception {
        this.seekBackwardOffset = getOffsetFromCall(call, "seekBackwardOffset");
        this.seekForwardOffset = getOffsetFromCall(call, "seekForwardOffset");
    }

    @Nullable
    public Integer getSeekBackwardOffset() {
        return seekBackwardOffset;
    }

    @Nullable
    public Integer getSeekForwardOffset() {
        return seekForwardOffset;
    }

    @Nullable
    private static Integer getOffsetFromCall(@NonNull PluginCall call, @NonNull String key) throws Exception {
        Integer seconds = call.getInt(key);
        if (seconds == null) {
            return null;
        }
        if (seconds <= 0) {
            throw new Exception(key + " must be greater than 0.");
        }
        return seconds;
    }
}
