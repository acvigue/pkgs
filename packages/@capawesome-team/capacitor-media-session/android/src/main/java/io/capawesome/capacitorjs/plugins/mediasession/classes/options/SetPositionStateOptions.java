package io.capawesome.capacitorjs.plugins.mediasession.classes.options;

import android.support.v4.media.session.PlaybackStateCompat;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.getcapacitor.PluginCall;

public class SetPositionStateOptions {

    private final long duration;
    private final float playbackRate;
    private final long position;

    public SetPositionStateOptions(@NonNull PluginCall call) {
        this.duration = getDurationFromCall(call);
        this.playbackRate = getPlaybackRateFromCall(call);
        this.position = getPositionFromCall(call);
    }

    public long getDuration() {
        return duration;
    }

    public float getPlaybackRate() {
        return playbackRate;
    }

    public long getPosition() {
        return position;
    }

    private static long getDurationFromCall(@NonNull PluginCall call) {
        Double durationSec = call.getDouble("duration");
        return secToMs(durationSec);
    }

    private static float getPlaybackRateFromCall(@NonNull PluginCall call) {
        Double rate = call.getDouble("playbackRate");
        return toPlaybackRate(rate);
    }

    private static long getPositionFromCall(@NonNull PluginCall call) {
        Double positionSec = call.getDouble("position");
        return secToMs(positionSec);
    }

    private static long secToMs(@Nullable Double seconds) {
        if (seconds == null) {
            return PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN;
        } else {
            return Math.max(0L, Math.round(seconds * 1000.0));
        }
    }

    private static float toPlaybackRate(@Nullable Double rate) {
        return rate == null ? 1.0f : rate.floatValue();
    }
}
