package io.capawesome.capacitorjs.plugins.audioplayer.classes.options;

import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import java.util.Objects;

public class PlayOptions {

    public final boolean loop;

    @Nullable
    public final Integer position;

    public final float rate;

    @Nullable
    public final String src;

    @Nullable
    public final Uri uri;

    @Nullable
    public final Integer volume;

    public PlayOptions(@NonNull PluginCall call) {
        this.loop = getLoopFromCall(call);
        this.position = getPositionFromCall(call);
        this.rate = getRateFromCall(call);
        this.src = getSrcFromCall(call);
        this.uri = getUriFromCall(call);
        this.volume = getVolumeFromCall(call);
    }

    private static Integer getPositionFromCall(@NonNull PluginCall call) {
        return call.getInt("position");
    }

    private static float getRateFromCall(@NonNull PluginCall call) {
        Float rate = call.getFloat("rate");
        return rate != null ? rate : 1.0f;
    }

    private static boolean getLoopFromCall(@NonNull PluginCall call) {
        return Objects.requireNonNullElse(call.getBoolean("loop"), false);
    }

    @Nullable
    private static String getSrcFromCall(@NonNull PluginCall call) {
        String src = call.getString("src");
        if (src == null) {
            return null;
        }
        src = src.trim();
        if (src.isEmpty()) {
            return null;
        }
        // Don't modify remote URLs
        if (src.startsWith("http://") || src.startsWith("https://")) {
            return src;
        }
        // For web assets, prepend "public/"
        if (src.startsWith("/")) {
            src = "public" + src;
        } else {
            src = "public/" + src;
        }
        return src;
    }

    @Nullable
    private static Uri getUriFromCall(@NonNull PluginCall call) {
        try {
            String rawUri = call.getString("uri");
            if (rawUri == null) {
                return null;
            }
            Uri uri = Uri.parse(rawUri);
            if (uri.getScheme() == null) {
                return Uri.fromFile(new java.io.File(rawUri));
            }
            return uri;
        } catch (Exception exception) {
            return null;
        }
    }

    @Nullable
    private static Integer getVolumeFromCall(@NonNull PluginCall call) {
        return call.getInt("volume");
    }
}
