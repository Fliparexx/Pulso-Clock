package com.pulso.despertador;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.UserManager;
import java.time.LocalDate;

final class WakeAudioHistory {
    private WakeAudioHistory() {}

    static void remember(Context context, LocalDate day, Uri track) {
        if (!"content".equals(track.getScheme())) return;
        long date = day.toEpochDay();
        int slot = (int) Math.floorMod(date, 2L);
        storage(context).edit().putLong("date" + slot, date)
            .putString("uri" + slot, track.toString()).apply();
    }

    static Uri yesterday(Context context, LocalDate today) {
        if (!context.getSystemService(UserManager.class).isUserUnlocked()) return null;
        long date = today.minusDays(1).toEpochDay();
        int slot = (int) Math.floorMod(date, 2L);
        SharedPreferences history = storage(context);
        if (history.getLong("date" + slot, Long.MIN_VALUE) != date) return null;
        Uri track = Uri.parse(history.getString("uri" + slot, ""));
        return "content".equals(track.getScheme()) ? track : null;
    }

    private static SharedPreferences storage(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("wakeAudio", Context.MODE_PRIVATE);
    }
}
