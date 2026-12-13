package com.pulso.despertador;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.IBinder;
import android.os.PowerManager;
import android.widget.Toast;
import java.time.LocalDate;

public final class LocalMusicService extends Service {
    static final String PLAY = "com.pulso.despertador.PLAY_LOCAL";
    static final String MORNING_SONG = "morningSong";
    private static final String STOP = "com.pulso.despertador.STOP_LOCAL";
    private MediaPlayer player;
    private AudioFocusRequest focus;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null || STOP.equals(intent.getAction()) || intent.getData() == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        dispose();
        startForeground(11, notification(intent.getStringExtra("title")));
        AudioAttributes audio = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
        AudioManager manager = getSystemService(AudioManager.class);
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audio).setOnAudioFocusChangeListener(change -> {
                if (change < 0) stopSelf();
            }).build();
        if (manager.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            unavailable();
            return START_NOT_STICKY;
        }
        try {
            player = new MediaPlayer();
            player.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK);
            player.setAudioAttributes(audio);
            player.setDataSource(this, intent.getData());
            player.setOnPreparedListener(ready -> {
                if (player != ready) return;
                try {
                    ready.start();
                    if (intent.getBooleanExtra(MORNING_SONG, false)) {
                        WakeAudioHistory.remember(this, LocalDate.now(), intent.getData());
                    }
                } catch (IllegalStateException failed) {
                    unavailable();
                }
            });
            player.setOnCompletionListener(ended -> stopSelf());
            player.setOnErrorListener((media, what, detail) -> { unavailable(); return true; });
            player.prepareAsync();
        } catch (Exception missing) {
            unavailable();
        }
        return START_NOT_STICKY;
    }

    private Notification notification(String title) {
        Context language = AppLanguage.wrap(this);
        final int flags = PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT;
        getSystemService(NotificationManager.class).createNotificationChannel(
            new NotificationChannel("music", language.getString(R.string.pulso_music), NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 120,
            new Intent(this, MainActivity.class), flags);
        PendingIntent stop = PendingIntent.getService(this, 121,
            new Intent(this, LocalMusicService.class).setAction(STOP), flags);
        return new Notification.Builder(this, "music").setContentTitle(title)
            .setContentText(language.getString(R.string.pulso_music)).setSmallIcon(R.drawable.notification_icon)
            .setCategory(Notification.CATEGORY_TRANSPORT).setOngoing(true).setContentIntent(open)
            .addAction(new Notification.Action.Builder(null, language.getString(R.string.stop_music), stop).build()).build();
    }

    private void unavailable() {
        Toast.makeText(this, AppLanguage.wrap(this).getString(R.string.audio_failed), Toast.LENGTH_LONG).show();
        stopSelf();
    }

    private void dispose() {
        if (player != null) {
            player.release();
            player = null;
        }
        if (focus != null) {
            getSystemService(AudioManager.class).abandonAudioFocusRequest(focus);
            focus = null;
        }
    }

    @Override public void onDestroy() {
        dispose();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
