package com.pulso.despertador;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.CancellationSignal;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import java.io.IOException;
import java.time.LocalDate;

final class AlarmSound {
    static final int EXCERPT_MS = 12_000;
    private static final int[] TONES = {
        R.raw.pulso_alarm, R.raw.pulso_alarm_2, R.raw.pulso_alarm_3, R.raw.pulso_alarm_4,
        R.raw.pulso_alarm_5, R.raw.pulso_alarm_6, R.raw.pulso_alarm_7
    };
    private static final AudioAttributes AUDIO = new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();

    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaPlayer tone;
    private MediaPlayer excerpt;
    private CancellationSignal opening;
    private int excerptStart;
    private boolean shortTrack;
    private boolean started;
    private final Runnable giveUp = this::discardExcerpt;
    private final Runnable rewind = this::rewindExcerpt;

    AlarmSound(Context context) { this.context = context.getApplicationContext(); }

    void start(LocalDate day) {
        if (started) return;
        started = true;
        tone = MediaPlayer.create(context, toneFor(day), AUDIO, 0);
        if (tone != null) {
            tone.setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK);
            tone.setLooping(true);
            tone.start();
        }

        Uri track = WakeAudioHistory.yesterday(context, day);
        if (track == null) return;
        CancellationSignal request = new CancellationSignal();
        opening = request;
        handler.postDelayed(giveUp, 5_000);
        new Thread(() -> open(track, day, request), "pulso-alarm-audio").start();
    }

    private void open(Uri track, LocalDate day, CancellationSignal request) {
        MediaPlayer player = null;
        try (var descriptor = context.getContentResolver().openAssetFileDescriptor(track, "r", request)) {
            if (descriptor == null || request.isCanceled()) return;
            player = new MediaPlayer();
            player.setAudioAttributes(AUDIO);
            player.setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK);
            player.setDataSource(descriptor);
            MediaPlayer ready = player;
            handler.post(() -> prepare(ready, day, request));
            player = null;
        } catch (IOException | RuntimeException unavailable) {
            // The bundled alarm is already playing.
        } finally {
            if (player != null) player.release();
        }
    }

    private void prepare(MediaPlayer player, LocalDate day, CancellationSignal request) {
        if (opening != request) {
            player.release();
            return;
        }
        excerpt = player;
        player.setOnErrorListener((failed, what, detail) -> {
            if (excerpt == failed) discardExcerpt();
            return true;
        });
        player.setOnPreparedListener(ready -> {
            if (excerpt != ready) return;
            int duration = ready.getDuration();
            if (duration <= 0) {
                discardExcerpt();
                return;
            }
            shortTrack = duration <= EXCERPT_MS;
            excerptStart = excerptOffset(day, duration);
            ready.setOnSeekCompleteListener(seeked -> {
                if (excerpt == seeked) playExcerpt();
            });
            ready.setOnCompletionListener(ended -> {
                if (excerpt == ended && !shortTrack) {
                    handler.removeCallbacks(rewind);
                    rewindExcerpt();
                }
            });
            ready.setLooping(shortTrack);
            if (excerptStart == 0) playExcerpt();
            else rewindExcerpt();
        });
        try {
            player.prepareAsync();
        } catch (IllegalStateException unavailable) {
            discardExcerpt();
        }
    }

    private void playExcerpt() {
        try {
            excerpt.start();
            if (tone != null && tone.isPlaying()) tone.pause();
            opening = null;
            handler.removeCallbacks(giveUp);
            if (!shortTrack) handler.postDelayed(rewind, EXCERPT_MS);
        } catch (IllegalStateException failed) {
            discardExcerpt();
        }
    }

    private void rewindExcerpt() {
        if (excerpt == null) return;
        try {
            if (excerpt.isPlaying()) excerpt.pause();
            handler.removeCallbacks(giveUp);
            handler.postDelayed(giveUp, 5_000);
            excerpt.seekTo(excerptStart, MediaPlayer.SEEK_CLOSEST);
        } catch (IllegalStateException failed) {
            discardExcerpt();
        }
    }

    private void discardExcerpt() {
        releaseExcerpt();
        if (tone != null && !tone.isPlaying()) tone.start();
    }

    private void releaseExcerpt() {
        handler.removeCallbacks(giveUp);
        handler.removeCallbacks(rewind);
        if (opening != null) {
            CancellationSignal request = opening;
            opening = null;
            new Thread(request::cancel, "pulso-alarm-cancel").start();
        }
        if (excerpt != null) {
            excerpt.release();
            excerpt = null;
        }
    }

    void stop() {
        releaseExcerpt();
        if (tone != null) {
            tone.release();
            tone = null;
        }
        started = false;
    }

    static int toneFor(LocalDate day) {
        return TONES[(int) Math.floorMod(day.toEpochDay(), (long) TONES.length)];
    }

    static int excerptOffset(LocalDate day, int durationMs) {
        int lastStart = Math.max(0, durationMs - EXCERPT_MS);
        int sections = Math.min(7, 1 + lastStart / 4_000);
        if (sections == 1) return 0;
        return lastStart / (sections - 1) * (int) Math.floorMod(day.toEpochDay(), (long) sections);
    }
}
