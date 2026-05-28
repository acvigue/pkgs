package io.capawesome.capacitorjs.plugins.mediasession;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import androidx.annotation.NonNull;
import io.capawesome.capacitorjs.plugins.mediasession.classes.ActionResult;
import io.capawesome.capacitorjs.plugins.mediasession.classes.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.RegisterActionHandlerOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetMetadataOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetPlaybackStateOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetPositionStateOptions;
import io.capawesome.capacitorjs.plugins.mediasession.classes.options.SetSeekOffsetOptions;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class MediaSession {

    private static final int DEFAULT_SEEK_OFFSET_SEC = 10;
    private static final Set<String> SUPPORTED_ACTIONS = Set.of(
        "PLAY",
        "PAUSE",
        "STOP",
        "SEEK_TO",
        "SEEK_FORWARD",
        "SEEK_BACKWARD",
        "NEXT_TRACK",
        "PREVIOUS_TRACK"
    );

    private MediaSessionCompat mediaSession;
    private final Set<String> registeredActions = Collections.synchronizedSet(new HashSet<>());

    private int currentState = PlaybackStateCompat.STATE_NONE;
    private long durationMs = PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN;
    private float playbackRate = 1.0f;
    private long positionMs = 0L;
    private int seekBackwardOffset = DEFAULT_SEEK_OFFSET_SEC;
    private int seekForwardOffset = DEFAULT_SEEK_OFFSET_SEC;

    @NonNull
    private final MediaSessionConfig config;

    @NonNull
    private final MediaSessionPlugin plugin;

    public MediaSession(@NonNull MediaSessionConfig config, @NonNull MediaSessionPlugin plugin) {
        this.config = config;
        this.plugin = plugin;
    }

    public void registerActionHandler(@NonNull RegisterActionHandlerOptions options, @NonNull EmptyCallback callback) {
        String action = options.getAction();
        if (!SUPPORTED_ACTIONS.contains(action)) {
            callback.error(new Exception(MediaSessionPlugin.ERROR_ACTION_NOT_SUPPORTED));
            return;
        }
        ensureSession();
        registeredActions.add(action);
        updatePlaybackState();
        callback.success();
    }

    public void setMetadataOptions(@NonNull SetMetadataOptions options, @NonNull EmptyCallback callback) {
        ensureSession();

        Bitmap artwork = options.getArtwork();
        MediaMetadataCompat.Builder metadataBuilder = new MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, options.getTitle())
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, options.getArtist())
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM, options.getAlbum());
        if (artwork != null) {
            metadataBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, artwork);
        }
        metadataBuilder.build();

        if (durationMs != PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN) {
            metadataBuilder.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, durationMs);
        }

        mediaSession.setMetadata(metadataBuilder.build());
        callback.success();
    }

    public void setPlaybackState(@NonNull SetPlaybackStateOptions options, @NonNull EmptyCallback callback) {
        ensureSession();
        currentState = options.getPlaybackState();
        updatePlaybackState();
        callback.success();
    }

    public void setPositionState(@NonNull SetPositionStateOptions options, @NonNull EmptyCallback callback) {
        ensureSession();
        long duration = options.getDuration();
        float playbackRate = options.getPlaybackRate();
        long position = options.getPosition();

        durationMs = duration;
        positionMs = position;
        this.playbackRate = playbackRate;

        MediaMetadataCompat currentMeta = mediaSession.getController().getMetadata();
        if (currentMeta != null) {
            MediaMetadataCompat.Builder metadataBuilder = new MediaMetadataCompat.Builder(currentMeta);
            if (duration != PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN) {
                metadataBuilder.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, duration);
            }
            mediaSession.setMetadata(metadataBuilder.build());
        }

        updatePlaybackState();
        callback.success();
    }

    public void setSeekOffset(@NonNull SetSeekOffsetOptions options, @NonNull EmptyCallback callback) {
        Integer backward = options.getSeekBackwardOffset();
        if (backward != null) {
            seekBackwardOffset = backward;
        }
        Integer forward = options.getSeekForwardOffset();
        if (forward != null) {
            seekForwardOffset = forward;
        }
        callback.success();
    }

    public void unregisterActionHandler(@NonNull RegisterActionHandlerOptions options, @NonNull EmptyCallback callback) {
        String action = options.getAction();
        if (!SUPPORTED_ACTIONS.contains(action)) {
            callback.error(new Exception(MediaSessionPlugin.ERROR_ACTION_NOT_SUPPORTED));
            return;
        }
        if (mediaSession != null) {
            registeredActions.remove(action);
            updatePlaybackState();
        }
        callback.success();
    }

    public android.support.v4.media.session.MediaSessionCompat.Token getSessionToken() {
        ensureSession();
        return mediaSession.getSessionToken();
    }

    @NonNull
    public MediaSessionConfig getConfig() {
        return config;
    }

    public void destroy() {
        if (mediaSession != null) {
            mediaSession.setActive(false);
            mediaSession.release();
            mediaSession = null;
        }
        registeredActions.clear();
    }

    private void ensureSession() {
        if (mediaSession != null) return;

        mediaSession = new MediaSessionCompat(this.plugin.getContext(), "CapacitorMediaSession");
        mediaSession.setCallback(
            new MediaSessionCompat.Callback() {
                @Override
                public void onPlay() {
                    emitIfHandled(new ActionResult("PLAY", null, null, null));
                }

                @Override
                public void onPause() {
                    emitIfHandled(new ActionResult("PAUSE", null, null, null));
                }

                @Override
                public void onRewind() {
                    emitIfHandled(new ActionResult("SEEK_BACKWARD", null, (long) -seekBackwardOffset, null));
                }

                @Override
                public void onFastForward() {
                    emitIfHandled(new ActionResult("SEEK_FORWARD", null, (long) seekForwardOffset, null));
                }

                @Override
                public void onSkipToPrevious() {
                    emitIfHandled(new ActionResult("PREVIOUS_TRACK", null, null, null));
                }

                @Override
                public void onSkipToNext() {
                    emitIfHandled(new ActionResult("NEXT_TRACK", null, null, null));
                }

                @Override
                public void onStop() {
                    emitIfHandled(new ActionResult("STOP", null, null, null));
                }

                @Override
                public void onSeekTo(long posMs) {
                    emitIfHandled(new ActionResult("SEEK_TO", null, null, posMs / 1000.0));
                }
            }
        );

        mediaSession.setActive(true);
        updatePlaybackState();
        startOrUpdateMediaService();
    }

    private void emitIfHandled(@NonNull ActionResult event) {
        if (!registeredActions.contains(event.getAction())) return;
        plugin.notifyMeasurementEventListeners(event);
    }

    private void startOrUpdateMediaService() {
        android.support.v4.media.session.MediaSessionCompat.Token token = getSessionToken();
        Context context = plugin.getContext();
        Intent intent = MediaPlaybackService.buildStartIntent(context, token, config);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    private void updatePlaybackState() {
        if (mediaSession == null) return;

        long actions = 0;
        if (registeredActions.contains("PLAY")) {
            actions |= PlaybackStateCompat.ACTION_PLAY;
        }
        if (registeredActions.contains("PAUSE")) {
            actions |= PlaybackStateCompat.ACTION_PAUSE;
        }
        if (registeredActions.contains("STOP")) {
            actions |= PlaybackStateCompat.ACTION_STOP;
        }
        if (registeredActions.contains("NEXT_TRACK")) {
            actions |= PlaybackStateCompat.ACTION_SKIP_TO_NEXT;
        }
        if (registeredActions.contains("PREVIOUS_TRACK")) {
            actions |= PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS;
        }
        if (registeredActions.contains("SEEK_TO")) {
            actions |= PlaybackStateCompat.ACTION_SEEK_TO;
        }
        if (registeredActions.contains("SEEK_FORWARD")) {
            actions |= PlaybackStateCompat.ACTION_FAST_FORWARD;
        }
        if (registeredActions.contains("SEEK_BACKWARD")) {
            actions |= PlaybackStateCompat.ACTION_REWIND;
        }

        PlaybackStateCompat.Builder builder = new PlaybackStateCompat.Builder()
            .setActions(actions)
            .setState(currentState, positionMs, playbackRate);

        mediaSession.setPlaybackState(builder.build());
    }
}
