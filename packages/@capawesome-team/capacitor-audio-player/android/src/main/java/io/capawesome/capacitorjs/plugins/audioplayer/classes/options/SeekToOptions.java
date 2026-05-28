package io.capawesome.capacitorjs.plugins.audioplayer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.audioplayer.AudioPlayerPlugin;

public class SeekToOptions {

    @NonNull
    private final Integer position;

    public SeekToOptions(@NonNull PluginCall call) throws Exception {
        this.position = getPositionFromCall(call);
    }

    public Integer getPosition() {
        return Math.max(0, position);
    }

    private static Integer getPositionFromCall(@NonNull PluginCall call) throws Exception {
        Integer position = call.getInt("position");
        if (position == null) {
            throw new Exception(AudioPlayerPlugin.ERROR_POSITION_MISSING);
        }
        return position;
    }
}
