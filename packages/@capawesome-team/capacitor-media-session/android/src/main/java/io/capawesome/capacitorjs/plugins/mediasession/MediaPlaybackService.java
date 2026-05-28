package io.capawesome.capacitorjs.plugins.mediasession;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaControllerCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media.app.NotificationCompat.MediaStyle;
import com.getcapacitor.Logger;
import com.getcapacitor.plugin.util.AssetUtil;
import java.util.ArrayList;
import java.util.List;

public class MediaPlaybackService extends Service {

    private static final String CHANNEL_ID = "media_playback";
    private static final int NOTIF_ID = 1001;
    private static final boolean ALWAYS_ON = true;

    private String ACTION_START, EXTRA_TOKEN, EXTRA_SMALL_ICON;
    private String ACTION_PLAY, ACTION_PAUSE, ACTION_NEXT, ACTION_PREV, ACTION_FF, ACTION_RW, ACTION_STOP;

    private MediaSessionCompat.Token token;
    private MediaControllerCompat controller;
    private NotificationManager notificationManager;
    private int smallIconResId = android.R.drawable.ic_media_play;

    @Override
    public void onCreate() {
        super.onCreate();

        String packageName = getPackageName();
        ACTION_START = packageName + ".action.START";
        EXTRA_TOKEN = packageName + ".extra.TOKEN";
        EXTRA_SMALL_ICON = packageName + ".extra.SMALL_ICON";
        ACTION_PLAY = packageName + ".action.PLAY";
        ACTION_PAUSE = packageName + ".action.PAUSE";
        ACTION_NEXT = packageName + ".action.NEXT";
        ACTION_PREV = packageName + ".action.PREV";
        ACTION_FF = packageName + ".action.FF";
        ACTION_RW = packageName + ".action.RW";
        ACTION_STOP = packageName + ".action.STOP";

        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Media playback", NotificationManager.IMPORTANCE_LOW);
            notificationManager.createNotificationChannel(ch);
        }
    }

    public static Intent buildStartIntent(android.content.Context ctx, MediaSessionCompat.Token token, MediaSessionConfig config) {
        String packageName = ctx.getPackageName();
        return new Intent(ctx, MediaPlaybackService.class)
            .setAction(packageName + ".action.START")
            .putExtra(packageName + ".extra.TOKEN", token)
            .putExtra(packageName + ".extra.SMALL_ICON", config.getSmallIcon());
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        if (intent != null) {
            String act = intent.getAction();

            if (ACTION_START.equals(act)) {
                MediaSessionCompat.Token extraToken = intent.getParcelableExtra(EXTRA_TOKEN);
                if (extraToken != null && (!extraToken.equals(token))) {
                    token = extraToken;
                    try {
                        if (controller != null) controller.unregisterCallback(callback);
                        controller = new MediaControllerCompat(this, token);
                        controller.registerCallback(callback);
                    } catch (Exception ignore) {}
                }

                // Extract and resolve small icon
                String smallIconName = intent.getStringExtra(EXTRA_SMALL_ICON);
                if (smallIconName != null) {
                    try {
                        int iconResourceId = AssetUtil.getResourceID(
                            getApplicationContext(),
                            AssetUtil.getResourceBaseName(smallIconName),
                            "drawable"
                        );
                        if (iconResourceId != 0) {
                            smallIconResId = iconResourceId;
                        } else {
                            Logger.warn("MediaPlaybackService", "Drawable resource '" + smallIconName + "' not found. Using default icon.");
                        }
                    } catch (Exception e) {
                        Logger.error(
                            "MediaPlaybackService",
                            "Error resolving drawable resource '" + smallIconName + "': " + e.getMessage(),
                            e
                        );
                    }
                }

                Notification n = buildNotification();
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
                } else {
                    startForeground(NOTIF_ID, n);
                }
                return START_STICKY;
            }

            if (controller != null) {
                MediaControllerCompat.TransportControls tc = controller.getTransportControls();
                if (ACTION_PLAY.equals(act)) tc.play();
                else if (ACTION_PAUSE.equals(act)) tc.pause();
                else if (ACTION_NEXT.equals(act)) tc.skipToNext();
                else if (ACTION_PREV.equals(act)) tc.skipToPrevious();
                else if (ACTION_FF.equals(act)) tc.fastForward();
                else if (ACTION_RW.equals(act)) tc.rewind();
                else if (ACTION_STOP.equals(act)) tc.stop();
            }
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (controller != null) {
            controller.unregisterCallback(callback);
        }
        super.onDestroy();
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        stopForeground(true);
        notificationManager.cancel(NOTIF_ID);
        stopSelf();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private final MediaControllerCompat.Callback callback = new MediaControllerCompat.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackStateCompat state) {
            refresh();
        }

        @Override
        public void onMetadataChanged(MediaMetadataCompat metadata) {
            refresh();
        }
    };

    private void refresh() {
        Notification notification = buildNotification();
        notificationManager.notify(NOTIF_ID, notification);

        if (!ALWAYS_ON) {
            PlaybackStateCompat s = controller != null ? controller.getPlaybackState() : null;
            int st = s != null ? s.getState() : PlaybackStateCompat.STATE_NONE;
            if (st != PlaybackStateCompat.STATE_PLAYING) {
                stopForeground(false);
                stopSelf();
            }
        }
    }

    private Notification buildNotification() {
        CharSequence title = "", artist = "", album = "";
        android.graphics.Bitmap artwork = null;
        long actionsMask = 0;
        int state = PlaybackStateCompat.STATE_NONE;

        if (controller != null) {
            MediaMetadataCompat metadata = controller.getMetadata();
            if (metadata != null) {
                title = safe(metadata.getString(MediaMetadataCompat.METADATA_KEY_TITLE));
                artist = safe(metadata.getString(MediaMetadataCompat.METADATA_KEY_ARTIST));
                album = safe(metadata.getString(MediaMetadataCompat.METADATA_KEY_ALBUM));
                artwork = metadata.getBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART);
            }
            PlaybackStateCompat s = controller.getPlaybackState();
            if (s != null) {
                actionsMask = s.getActions();
                state = s.getState();
            }
        }

        NotificationCompat.Builder notifBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(smallIconResId)
            .setContentTitle(title)
            .setContentText(artist)
            .setSubText(album)
            .setOngoing(ALWAYS_ON || state == PlaybackStateCompat.STATE_PLAYING)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(launchAppPendingIntent());

        if (artwork != null) {
            notifBuilder.setLargeIcon(artwork);
        }

        // Add native actions your session advertises
        List<Integer> compact = new ArrayList<>();
        int added = 0;

        if ((actionsMask & PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_media_previous, "Previous", pending(ACTION_PREV));
            if (compact.size() < 3) compact.add(added);
            added++;
        }

        if (state == PlaybackStateCompat.STATE_PLAYING && (actionsMask & PlaybackStateCompat.ACTION_PAUSE) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_media_pause, "Pause", pending(ACTION_PAUSE));
            if (compact.size() < 3) compact.add(added);
            added++;
        } else if ((actionsMask & PlaybackStateCompat.ACTION_PLAY) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_media_play, "Play", pending(ACTION_PLAY));
            if (compact.size() < 3) compact.add(added);
            added++;
        }

        if ((actionsMask & PlaybackStateCompat.ACTION_SKIP_TO_NEXT) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_media_next, "Next", pending(ACTION_NEXT));
            if (compact.size() < 3) compact.add(added);
            added++;
        }

        if ((actionsMask & PlaybackStateCompat.ACTION_REWIND) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_media_rew, "Rewind", pending(ACTION_RW));
            added++;
        }
        if ((actionsMask & PlaybackStateCompat.ACTION_FAST_FORWARD) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_media_ff, "Forward", pending(ACTION_FF));
            added++;
        }

        if ((actionsMask & PlaybackStateCompat.ACTION_STOP) != 0) {
            notifBuilder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", pending(ACTION_STOP));
            added++;
        }

        MediaStyle style = new MediaStyle().setMediaSession(token);
        if (!compact.isEmpty()) {
            int[] idx = new int[compact.size()];
            for (int i = 0; i < compact.size(); i++) idx[i] = compact.get(i);
            style.setShowActionsInCompactView(idx);
        }
        notifBuilder.setStyle(style);

        return notifBuilder.build();
    }

    private PendingIntent pending(String action) {
        return PendingIntent.getService(
            this,
            action.hashCode(),
            new Intent(this, MediaPlaybackService.class).setAction(action),
            PendingIntent.FLAG_IMMUTABLE
        );
    }

    private PendingIntent launchAppPendingIntent() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch == null) launch = new Intent(); // fallback
        return PendingIntent.getActivity(this, 0, launch, PendingIntent.FLAG_IMMUTABLE);
    }

    private static String safe(String string) {
        return string == null ? "" : string;
    }
}
