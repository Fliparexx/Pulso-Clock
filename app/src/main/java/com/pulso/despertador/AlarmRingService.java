package com.pulso.despertador;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

public final class AlarmRingService extends Service {
    private static final String CHANNEL = "ring";
    private static final int FLAGS = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AlarmClock.Ring active;
    private MediaPlayer player;
    private AlarmClock clock;

    @Override public void onCreate() {
        super.onCreate();
        clock = new AlarmClock(this);
    }

    private final Runnable update = new Runnable() {
        @Override public void run() {
            AlarmClock.Ring next = clock.current();
            if (next == null) {
                stopSelf();
            } else {
                if (!next.equals(active)) {
                    active = next;
                    getSystemService(NotificationManager.class).notify(10, notification(next));
                }
                handler.postDelayed(this, 350);
            }
        }
    };

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        AlarmClock.Ring next = clock.current();
        if (next == null) {
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        startForeground(10, notification(next));
        active = next;
        if (player == null) {
            AudioAttributes audio = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
            player = MediaPlayer.create(this, R.raw.pulso_alarm, audio, 0);
            if (player != null) {
                player.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
                player.setLooping(true);
                player.start();
            }
        }
        handler.removeCallbacks(update);
        handler.postDelayed(update, 350);
        return START_STICKY;
    }

    private Notification notification(AlarmClock.Ring ring) {
        NotificationManager notifications = getSystemService(NotificationManager.class);
        NotificationChannel channel = new NotificationChannel(CHANNEL, "Despertador",
            NotificationManager.IMPORTANCE_HIGH);
        channel.setSound(null, null);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        notifications.createNotificationChannel(channel);
        Intent show = new Intent(this, RingActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent screen = PendingIntent.getActivity(this, 90, show, FLAGS);
        AlarmClock.Entry entry = clock.entry(ring.id());
        int snoozeMinutes = entry == null ? 5 : entry.plan().snoozeMinutes();
        String title = entry == null || entry.label().isEmpty() ? "Suena tu alarma" : entry.label();
        Notification.Builder builder = new Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.notification_icon)
            .setContentTitle(title)
            .setContentText("Desliza para apagarla o habla con Pulso")
            .setCategory(Notification.CATEGORY_ALARM)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(screen)
            .setFullScreenIntent(screen, true)
            .addAction(new Notification.Action.Builder(null, "Posponer " + snoozeMinutes + " min",
                action(91, AlarmClock.SNOOZE, ring)).build())
            .addAction(new Notification.Action.Builder(null, "Apagar",
                action(92, AlarmClock.STOP, ring)).build());
        if (Build.VERSION.SDK_INT >= 31) {
            builder.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        }
        return builder.build();
    }

    private PendingIntent action(int code, String action, AlarmClock.Ring ring) {
        Intent target = new Intent(this, AlarmReceiver.class).setAction(action)
            .setData(Uri.parse("pulso://alarma/" + ring.id() + "/" + ring.at()))
            .putExtra(AlarmClock.AT, ring.at()).putExtra(AlarmClock.ID, ring.id());
        return PendingIntent.getBroadcast(this, code, target, FLAGS);
    }

    @Override public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (player != null) player.release();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
