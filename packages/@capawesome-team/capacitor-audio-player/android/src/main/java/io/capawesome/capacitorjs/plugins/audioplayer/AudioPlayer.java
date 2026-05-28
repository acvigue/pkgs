package io.capawesome.capacitorjs.plugins.audioplayer;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.PlayOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.SeekToOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.SetRateOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.SetVolumeOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.options.StopOptions;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.results.GetCurrentPositionResult;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.results.GetDurationResult;
import io.capawesome.capacitorjs.plugins.audioplayer.classes.results.IsPlayingResult;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.EmptyCallback;
import io.capawesome.capacitorjs.plugins.audioplayer.interfaces.NonEmptyResultCallback;
import java.util.ArrayList;

public class AudioPlayer {

    @Nullable
    private AudioFocusRequest audioFocusRequest;

    @Nullable
    private AudioManager audioManager;

    @Nullable
    private MediaPlayer player;

    @NonNull
    private final AudioPlayerPlugin plugin;

    private boolean prepared = false;
    private int playToken = 0;
    private int activeToken = 0;

    public AudioPlayer(@NonNull AudioPlayerPlugin plugin) {
        this.audioManager = (AudioManager) plugin.getContext().getSystemService(Context.AUDIO_SERVICE);
        this.plugin = plugin;
    }

    public void getCurrentPosition(@NonNull NonEmptyResultCallback<GetCurrentPositionResult> callback) {
        if (ensureReady()) {
            callback.success(new GetCurrentPositionResult(player.getCurrentPosition()));
            return;
        }
        callback.success(new GetCurrentPositionResult(0));
    }

    public void getDuration(@NonNull NonEmptyResultCallback<GetDurationResult> callback) {
        if (ensureReady()) {
            callback.success(new GetDurationResult(player.getDuration()));
            return;
        }
        callback.success(new GetDurationResult(0));
    }

    public void isPlaying(@NonNull NonEmptyResultCallback<IsPlayingResult> callback) {
        boolean isPlaying = prepared && player != null && player.isPlaying();
        callback.success(new IsPlayingResult(isPlaying));
    }

    @MainThread
    public void pause(@NonNull EmptyCallback callback) {
        if (ensureReady() && player.isPlaying()) {
            if (player.isPlaying()) {
                player.pause();
            }
        }
        abandonAudioFocus();
        callback.success();
    }

    @MainThread
    public void play(@NonNull PlayOptions options, @NonNull EmptyCallback callback) {
        boolean loop = options.loop;
        Integer position = options.position;
        float rate = options.rate;
        String src = options.src;
        Uri uri = options.uri;
        Integer volume = options.volume;

        int token = ++playToken;
        releaseInternal();

        // Request audio focus before starting playback
        if (!requestAudioFocus()) {
            callback.error(new Exception(AudioPlayerPlugin.ERROR_AUDIO_FOCUS_FAILED));
            return;
        }

        MediaPlayer mp = new MediaPlayer();
        mp.setAudioAttributes(
            new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        );
        mp.setLooping(loop);

        if (volume != null) {
            float vol;
            int v = Math.max(0, Math.min(100, volume));
            vol = v / 100f;
            mp.setVolume(vol, vol);
        }

        try {
            if (src != null) {
                // Check if it's a remote URL
                if (src.startsWith("http://") || src.startsWith("https://")) {
                    // For remote URLs, use setDataSource with URL string
                    mp.setDataSource(src);
                } else {
                    // For assets, use file descriptor
                    AssetFileDescriptor assetFileDescriptor = this.plugin.getContext().getAssets().openFd(src);
                    mp.setDataSource(
                        assetFileDescriptor.getFileDescriptor(),
                        assetFileDescriptor.getStartOffset(),
                        assetFileDescriptor.getLength()
                    );
                    assetFileDescriptor.close();
                }
            } else if (uri != null) {
                mp.setDataSource(plugin.getContext(), uri);
            } else {
                abandonAudioFocus();
                callback.error(new Exception(AudioPlayerPlugin.ERROR_SRC_OR_URI_MISSING));
                return;
            }
        } catch (Exception exception) {
            mp.release();
            abandonAudioFocus();
            callback.error(exception);
            return;
        }

        this.player = mp;
        this.prepared = false;
        this.activeToken = token;

        mp.setOnCompletionListener(mediaPlayer -> {
            plugin.notifyStopListeners();
        });

        mp.setOnPreparedListener(mediaPlayer -> {
            if (token != activeToken) {
                mediaPlayer.release();
                return;
            }
            prepared = true;
            if (position != null) {
                mediaPlayer.seekTo(Math.max(0, position));
            }
            mediaPlayer.start();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mediaPlayer.setPlaybackParams(mediaPlayer.getPlaybackParams().setSpeed(rate).setPitch(1.0f));
            }
            callback.success();
        });

        try {
            mp.prepareAsync();
        } catch (Exception exception) {
            mp.release();
            abandonAudioFocus();
            callback.error(exception);
        }
    }

    @MainThread
    public void seekTo(@NonNull SeekToOptions options, @NonNull EmptyCallback callback) {
        if (ensureReady()) {
            player.seekTo(options.getPosition());
        }
        callback.success();
    }

    @MainThread
    public void setRate(@NonNull SetRateOptions options, @NonNull EmptyCallback callback) {
        if (ensureReady() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            player.setPlaybackParams(player.getPlaybackParams().setSpeed(options.getRate()).setPitch(1.0f));
        }
        callback.success();
    }

    @MainThread
    public void setVolume(@NonNull SetVolumeOptions options, @NonNull EmptyCallback callback) {
        if (ensureReady()) {
            float vol = options.getVolume();
            player.setVolume(vol, vol);
        }
        callback.success();
    }

    @MainThread
    public void stop(@NonNull StopOptions options, @NonNull EmptyCallback callback) {
        if (options.getDeactivateAudioSession()) {
            releaseInternal();
        } else {
            releasePlayerOnly();
        }
        callback.success();
    }

    public void handleOnDestroy() {
        releaseInternal();
    }

    @MainThread
    public void resume(@NonNull EmptyCallback callback) {
        if (ensureReady()) {
            if (!requestAudioFocus()) {
                callback.error(new Exception(AudioPlayerPlugin.ERROR_AUDIO_FOCUS_FAILED));
                return;
            }
            player.start();
        }
        callback.success();
    }

    private void abandonAudioFocus() {
        if (audioManager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (audioFocusRequest != null) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
                audioFocusRequest = null;
            }
        } else {
            audioManager.abandonAudioFocus(null);
        }
    }

    private boolean ensureReady() {
        return prepared && player != null;
    }

    private void releaseInternal() {
        releasePlayerOnly();
        abandonAudioFocus();
    }

    private void releasePlayerOnly() {
        if (player != null) {
            if (player.isPlaying()) {
                player.stop();
            }
            player.reset();
            player.release();
            player = null;
        }
        prepared = false;
    }

    private boolean requestAudioFocus() {
        if (audioManager == null) {
            return false;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();

            audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(audioAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setWillPauseWhenDucked(false)
                .build();

            int result = audioManager.requestAudioFocus(audioFocusRequest);
            return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        } else {
            int result = audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
            return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }
}
