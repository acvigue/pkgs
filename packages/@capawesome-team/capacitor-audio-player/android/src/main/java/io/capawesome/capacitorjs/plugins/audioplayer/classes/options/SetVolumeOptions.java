package io.capawesome.capacitorjs.plugins.audioplayer.classes.options;

import androidx.annotation.NonNull;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.audioplayer.AudioPlayerPlugin;

public class SetVolumeOptions {

    @NonNull
    private final Integer volume;

    public SetVolumeOptions(@NonNull PluginCall call) throws Exception {
        this.volume = getVolumeFromCall(call);
    }

    public float getVolume() {
        float vol;
        int v = Math.max(0, Math.min(100, volume));
        return v / 100f;
    }

    @NonNull
    private static Integer getVolumeFromCall(@NonNull PluginCall call) throws Exception {
        Integer volume = call.getInt("volume");
        if (volume == null) {
            throw new Exception(AudioPlayerPlugin.ERROR_VOLUME_MISSING);
        }
        return volume;
    }
}
