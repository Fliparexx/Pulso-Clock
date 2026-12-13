package com.pulso.despertador;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class RingActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AlarmClock.Ring ring;
    private AlarmClock clock;

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppLanguage.wrap(base));
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        clock = new AlarmClock(this);
        showCurrent();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showCurrent();
    }

    private final Runnable keepVisible = new Runnable() {
        @Override public void run() {
            showCurrent();
            if (!isFinishing()) handler.postDelayed(this, 350);
        }
    };

    private void showCurrent() {
        AlarmClock.Ring active = clock.current();
        if (active == null) {
            finish();
            return;
        }
        if (active.equals(ring)) return;
        ring = active;
        AlarmClock.Entry entry = clock.entry(ring.id());
        Ui ui = new Ui(this);
        LinearLayout root = ui.mount();
        LinearLayout page = ui.page(root);
        page.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout card = ui.card(true);
        ui.add(page, card, 0);
        String title = entry == null || entry.label().isEmpty() ? getString(R.string.wake_alarm) : entry.label();
        ui.add(card, ui.text(title, 16, Ui.PURPLE, true), 0);
        String hour = DateTimeFormatter.ofPattern("HH:mm", AppLanguage.locale(this)).format(
            Instant.ofEpochMilli(ring.at()).atZone(ZoneId.systemDefault()));
        ui.add(card, ui.clock(hour, 76), 3);
        ui.add(page, ui.button(getString(R.string.talk_to_pulso), true, this::startVoice), 18);
        int minutes = entry == null ? 5 : entry.plan().snoozeMinutes();
        ui.add(page, ui.button(getString(R.string.snooze_minutes, minutes), false, () -> end(true)), 10);
        var dismissal = ui.card(false);
        ui.add(page, dismissal, 17);
        ui.add(dismissal, ui.text(getString(R.string.slide_dismiss), 15, Ui.MUTED, true), 0);
        SeekBar slider = new SeekBar(this);
        slider.setMax(100);
        slider.setKeyProgressIncrement(20);
        slider.setMinHeight(ui.dp(48));
        slider.setContentDescription(getString(R.string.slide_dismiss_alarm));
        slider.setAccessibilityDelegate(new android.view.View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(android.view.View view,
                                                                     AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                    AccessibilityNodeInfo.ACTION_CLICK, getString(R.string.dismiss_alarm)));
            }

            @Override public boolean performAccessibilityAction(android.view.View view, int action,
                                                                 Bundle arguments) {
                if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                    end(false);
                    return true;
                }
                return super.performAccessibilityAction(view, action, arguments);
            }
        });
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            private boolean dragging;
            @Override public void onStartTrackingTouch(SeekBar bar) { dragging = true; }
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                if (fromUser && !dragging && value >= 95) end(false);
            }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                dragging = false;
                if (bar.getProgress() >= 90) end(false);
                else bar.setProgress(0, true);
            }
        });
        ui.add(dismissal, slider, 3);
    }

    private void end(boolean snooze) {
        clock.end(ring, snooze);
        showCurrent();
    }

    private void startVoice() {
        // Keep the lock screen activity visible until Android returns from authentication.
        KeyguardManager guard = getSystemService(KeyguardManager.class);
        if (guard.isKeyguardLocked()) {
            guard.requestDismissKeyguard(this, new KeyguardManager.KeyguardDismissCallback() {
                @Override public void onDismissSucceeded() { openVoice(); }
            });
        } else openVoice();
    }

    private void openVoice() {
        if (!clock.end(ring, false)) return;
        if (clock.current() != null) {
            showCurrent();
            return;
        }
        startActivity(new Intent(this, MainActivity.class).putExtra("screen", "voice")
            .putExtra("record", true)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        finish();
    }

    @Override protected void onResume() {
        super.onResume();
        handler.post(keepVisible);
    }

    @Override protected void onPause() {
        handler.removeCallbacks(keepVisible);
        super.onPause();
    }
}
