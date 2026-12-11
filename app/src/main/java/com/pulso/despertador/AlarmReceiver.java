package com.pulso.despertador;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public final class AlarmReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        AlarmClock clock = new AlarmClock(context);
        String action = intent.getAction();
        if (action == null) return;
        long at = intent.getLongExtra(AlarmClock.AT, 0);
        if (AlarmClock.FIRE.equals(action)) {
            if (clock.accept(at)) {
                try {
                    context.startForegroundService(new Intent(context, AlarmRingService.class));
                } catch (IllegalStateException | SecurityException blocked) {}
            }
        } else if (AlarmClock.STOP.equals(action) || AlarmClock.SNOOZE.equals(action)) {
            clock.end(new AlarmClock.Ring(intent.getIntExtra(AlarmClock.ID, 0), at),
                AlarmClock.SNOOZE.equals(action));
        } else {
            clock.schedulePending(Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action));
        }
    }
}
