package io.capawesome.capacitorjs.plugins.mediasession.classes.options;

import android.support.v4.media.session.PlaybackStateCompat;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;
import io.capawesome.capacitorjs.plugins.mediasession.MediaSessionPlugin;

public class SetPlaybackStateOptions {

    private final int playbackState;

    public SetPlaybackStateOptions(@NonNull PluginCall call) throws Exception {
        this.playbackState = getPlaybackStateFromCall(call);
    }

    public int getPlaybackState() {
        return playbackState;
    }

    private static int getPlaybackStateFromCall(@NonNull PluginCall call) throws Exception {
        String playbackState = call.getString("playbackState");
        if (playbackState == null) {
            throw new Exception(MediaSessionPlugin.ERROR_PLAYBACK_STATE_MISSING);
        }
        return toAndroidState(playbackState);
    }

    private static int toAndroidState(@Nullable String state) {
        if (state == null) {
            return PlaybackStateCompat.STATE_NONE;
        } else {
            return switch (state) {
                case "PLAYING" -> PlaybackStateCompat.STATE_PLAYING;
                case "PAUSED" -> PlaybackStateCompat.STATE_PAUSED;
                default -> PlaybackStateCompat.STATE_NONE;
            };
        }
    }
}
