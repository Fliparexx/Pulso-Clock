package com.pulso.despertador;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.text.InputType;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.time.Instant;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public final class MainActivity extends Activity {
    private static final int MICROPHONE = 10, NOTIFICATIONS = 11, EXACT = 12, FULL_SCREEN = 13, AUDIO_FILE = 14;
    private static final int[] SNOOZE_MIN = {3, 5, 10, 15, 20, 30};
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newFixedThreadPool(2);
    private Ui ui;
    private AlarmClock alarm;
    private Preferences preferences;
    private String screen = "home";
    private AlarmClock.Plan draft;
    private int draftId;
    private String draftLabel = "";
    private String voiceStatus = "";
    private VoiceCapture recorder;
    private boolean analyzing;
    private int analysisVersion;
    private Gemini.Result result;
    private final List<Gemini.Turn> conversation = new ArrayList<>();
    private Preferences.Favorite song;
    private boolean shouldAutoplay;
    private boolean pendingDelivery;
    private boolean waitingForReply;
    private boolean beginOnResume;
    private boolean visible;
    private TextToSpeech speech;
    private boolean speechInitialized;
    private boolean speechReady;
    private boolean encouragementRead;
    private final Runnable voiceInitTimeout = () -> deliverMorning(false);
    private int connectionVersion;
    private boolean checkingConnection;
    private String connectionStatus = "";
    private Button connectionButton;
    private TextView connectionNote;

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppLanguage.wrap(base));
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        ui = new Ui(this);
        alarm = new AlarmClock(this);
        preferences = new Preferences(this);
        setVolumeControlStream(AudioManager.STREAM_ALARM);
        if (alarm.nextScheduled() == 0 && alarm.canSchedule()) alarm.schedulePending(false);
        AppLanguage.rememberSystemSelection(this);
        if (saved != null && "preferences".equals(saved.getString("screen"))) navigate("preferences");
        else showIntent(getIntent());
        speech = new TextToSpeech(this, status -> handler.post(() -> {
            if (speech == null || isDestroyed()) return;
            if (status == TextToSpeech.SUCCESS) {
                Locale language = AppLanguage.locale(this);
                speechReady = speech.setLanguage(AppLanguage.speechLocale(language)) >= TextToSpeech.LANG_AVAILABLE
                    || ("es-MX".equals(language.toLanguageTag())
                        && speech.setLanguage(Locale.forLanguageTag(language.getLanguage())) >= TextToSpeech.LANG_AVAILABLE);
            }
            speechInitialized = true;
            if (pendingDelivery && "voice".equals(screen)) deliverMorning();
        }));
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showIntent(intent);
    }

    private void showIntent(Intent intent) {
        String target = intent.getStringExtra("screen");
        if ("voice".equals(target) || "clock".equals(target)) {
            navigate(target);
            beginOnResume = "voice".equals(target) && intent.getBooleanExtra("record", false);
            if (visible) takeVoiceShortcut();
            intent.removeExtra("record");
        }
        else render();
    }

    private void navigate(String target) {
        analysisVersion++;
        analyzing = false;
        beginOnResume = false;
        if (recorder != null) discardRecording();
        handler.removeCallbacks(automaticPlayback);
        handler.removeCallbacks(voiceInitTimeout);
        shouldAutoplay = false;
        pendingDelivery = false;
        waitingForReply = false;
        if (speech != null) speech.stop();
        if ("voice".equals(target)) {
            result = null;
            song = null;
            encouragementRead = false;
            voiceStatus = "";
            conversation.clear();
        }
        screen = target;
        render();
    }

    private void render() {
        connectionButton = null;
        connectionNote = null;
        LinearLayout root = ui.mount();
        LinearLayout page = ui.page(root);
        switch (screen) {
            case "clock" -> clockPage(page);
            case "editAlarm" -> editAlarmPage(page);
            case "voice" -> voicePage(page);
            case "preferences" -> preferencesPage(page);
            default -> homePage(page);
        }
        LinearLayout bar = ui.row();
        bar.setBackgroundColor(Ui.BG);
        bar.setPadding(ui.dp(15), ui.dp(5), ui.dp(15), ui.dp(8));
        ui.equal(bar, ui.choice(getString(R.string.today), screen.equals("home") || screen.equals("voice"), () -> navigate("home")), 0);
        ui.equal(bar, ui.choice(getString(R.string.alarms), screen.equals("clock") || screen.equals("editAlarm"),
            () -> navigate("clock")), 7);
        ui.equal(bar, ui.choice(getString(R.string.preferences), screen.equals("preferences"), () -> navigate("preferences")), 7);
        ui.add(root, bar, 0);
    }

    private void homePage(LinearLayout page) {
        ui.add(page, ui.title("Pulso"), 3);
        var summary = ui.card(true);
        ui.add(page, summary, 18);
        ui.add(summary, ui.text(getString(R.string.next_alarm), 15, Ui.PURPLE, true), 0);
        long next = alarm.nextScheduled();
        if (next > System.currentTimeMillis()) {
            ZonedDateTime time = Instant.ofEpochMilli(next).atZone(ZoneId.systemDefault());
            ui.add(summary, ui.clock(formatHour(time.getHour(), time.getMinute()), 65), 4);
            ui.add(summary, ui.text(time.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
                    .withLocale(AppLanguage.locale(this))),
                16, Ui.MUTED, false), 3);
        } else {
            String status = alarm.entries().stream().anyMatch(item -> item.plan().enabled() || item.snoozed() > 0)
                ? getString(R.string.permission_needed) : getString(R.string.alarm_off);
            ui.add(summary, ui.text(status, 31, Ui.TEXT, true), 11);
        }
        ui.add(summary, ui.button(getString(R.string.manage_alarms), false, () -> navigate("clock")), 16);
        var morning = ui.card(false);
        ui.add(page, morning, 15);
        ui.add(morning, ui.text(getString(R.string.how_morning), 24, Ui.TEXT, true), 0);
        ui.add(morning, ui.text(getString(R.string.morning_summary), 15, Ui.MUTED, false), 7);
        ui.add(morning, ui.button(getString(R.string.try_now), true, () -> navigate("voice")), 16);
        String settings = optionLabel(preferences.provider()) + " · " + optionLabel(preferences.style());
        ui.add(page, ui.text(settings, 14, Ui.MUTED, false), 16);
    }

    private void clockPage(LinearLayout page) {
        ui.add(page, ui.title(getString(R.string.alarms)), 3);
        ui.add(page, ui.button(getString(R.string.add_alarm), true, () -> editAlarm(null)), 15);
        List<AlarmClock.Entry> alarms = alarm.entries();
        if (alarms.isEmpty()) ui.add(page, ui.text(getString(R.string.no_alarms), 16, Ui.MUTED, false), 15);
        for (AlarmClock.Entry item : alarms) {
            AlarmClock.Plan plan = item.plan();
            var card = ui.card(false);
            ui.add(page, card, 12);
            String time = formatHour(plan.hour(), plan.minute());
            String label = item.label().isEmpty() ? getString(R.string.alarm) : item.label();
            var row = ui.row();
            var edit = ui.button(time + " · " + label, false, () -> editAlarm(item));
            edit.setContentDescription(getString(R.string.edit_alarm_named, time, label));
            ui.equal(row, edit, 0);
            Switch on = new Switch(this);
            on.setContentDescription(getString(R.string.enable_alarm_named, label, time));
            boolean snoozed = item.snoozed() > System.currentTimeMillis();
            on.setChecked(plan.enabled() || snoozed);
            on.setMinHeight(ui.dp(48));
            var switchParams = new LinearLayout.LayoutParams(-2, -2);
            switchParams.setMarginStart(ui.dp(11));
            row.addView(on, switchParams);
            on.setOnCheckedChangeListener((button, checked) -> {
                alarm.save(item.id(), item.label(), plan.enable(checked));
                if (checked) prepareAlarmPermissions();
                render();
            });
            ui.add(card, row, 0);
            StringBuilder days = new StringBuilder();
            for (int day = 0; day < 7; day++) {
                if ((plan.days() & (1 << day)) != 0) {
                    if (days.length() > 0) days.append(", ");
                    days.append(weekday(day, TextStyle.SHORT));
                }
            }
            String detail = snoozed ? getString(R.string.snoozed) : days.length() == 0 ? getString(R.string.once) : days.toString();
            ui.add(card, ui.text(detail + " · " + getString(R.string.snooze_minutes, plan.snoozeMinutes()),
                14, Ui.MUTED, false), 7);
        }
        var volume = ui.card(false);
        ui.add(page, volume, 14);
        ui.add(volume, ui.text(getString(R.string.alarm_volume), 16, Ui.TEXT, true), 0);
        volumeSlider(volume);
        alarmPermissions(page);
    }

    private void editAlarm(AlarmClock.Entry entry) {
        draftId = entry == null ? 0 : entry.id();
        draft = entry == null ? new AlarmClock.Plan(7, 0, 0, 5, true) : entry.plan();
        draftLabel = entry == null ? "" : entry.label();
        navigate("editAlarm");
    }

    private void editAlarmPage(LinearLayout page) {
        ui.add(page, ui.title(draftId == 0 ? getString(R.string.new_alarm) : getString(R.string.edit_alarm)), 3);
        var clock = ui.card(true);
        ui.add(page, clock, 17);
        EditText label = ui.input(getString(R.string.alarm_name), draftLabel, 42);
        label.setSingleLine(true);
        label.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                draftLabel = text.toString();
            }
            @Override public void afterTextChanged(Editable text) {}
        });
        ui.add(clock, label, 0);
        Switch on = new Switch(this);
        on.setText(getString(R.string.alarm_enabled));
        on.setTextColor(Ui.TEXT);
        on.setTextSize(16);
        on.setMinHeight(ui.dp(48));
        on.setChecked(draft.enabled());
        on.setOnCheckedChangeListener((button, checked) -> draft = new AlarmClock.Plan(
            draft.hour(), draft.minute(), draft.days(), draft.snoozeMinutes(), checked));
        ui.add(clock, on, 9);
        String time = formatHour(draft.hour(), draft.minute());
        var timeButton = ui.button(time, false, () -> new TimePickerDialog(this, (picker, hour, minute) -> {
            draft = new AlarmClock.Plan(hour, minute, draft.days(), draft.snoozeMinutes(), draft.enabled());
            render();
        }, draft.hour(), draft.minute(), android.text.format.DateFormat.is24HourFormat(this)).show());
        timeButton.setTextSize(37);
        timeButton.setContentDescription(getString(R.string.change_alarm_time, time));
        ui.add(clock, timeButton, 8);
        ui.add(clock, ui.text(getString(R.string.repeat_days), 15, Ui.PURPLE, true), 17);
        var days = ui.row();
        for (int day = 0; day < 7; day++) {
            int flag = 1 << day;
            var choice = ui.choice(weekday(day, TextStyle.SHORT), (draft.days() & flag) != 0, () -> {
                draft = new AlarmClock.Plan(draft.hour(), draft.minute(), draft.days() ^ flag,
                    draft.snoozeMinutes(), draft.enabled());
                render();
            });
            choice.setContentDescription(weekday(day, TextStyle.FULL));
            ui.equal(days, choice, day == 0 ? 0 : 4);
        }
        ui.add(clock, days, 7);
        if (draft.days() == 0) ui.add(clock, ui.text(getString(R.string.once), 13, Ui.MUTED, false), 6);

        var controls = ui.card(false);
        ui.add(page, controls, 14);
        ui.add(controls, ui.text(getString(R.string.snooze_for), 16, Ui.TEXT, true), 0);
        int selected = 1;
        for (int i = 0; i < SNOOZE_MIN.length; i++) if (draft.snoozeMinutes() == SNOOZE_MIN[i]) selected = i;
        String[] snoozeLabels = new String[SNOOZE_MIN.length];
        for (int i = 0; i < SNOOZE_MIN.length; i++) {
            snoozeLabels[i] = getString(R.string.minutes, SNOOZE_MIN[i]);
        }
        Spinner snooze = spinner(snoozeLabels, snoozeLabels[selected], getString(R.string.snooze_duration));
        snooze.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> view, View item, int position, long id) {
                if (!"editAlarm".equals(screen) || !view.isAttachedToWindow()) return;
                draft = new AlarmClock.Plan(draft.hour(), draft.minute(), draft.days(),
                    SNOOZE_MIN[position], draft.enabled());
            }
            @Override public void onNothingSelected(AdapterView<?> view) {}
        });
        ui.add(controls, snooze, 1);
        ui.add(page, ui.button(getString(R.string.save_alarm), true, () -> {
            draft = new AlarmClock.Plan(draft.hour(), draft.minute(), draft.days(),
                SNOOZE_MIN[snooze.getSelectedItemPosition()], draft.enabled());
            alarm.save(draftId, draftLabel.trim(), draft);
            navigate("clock");
            toast(getString(R.string.alarm_saved));
            if (draft.enabled()) prepareAlarmPermissions();
        }), 14);
        if (draftId != 0) {
            ui.add(page, ui.button(getString(R.string.delete_alarm), false, () ->
                new AlertDialog.Builder(this).setMessage(getString(R.string.confirm_delete_alarm))
                    .setPositiveButton(getString(R.string.delete), (dialog, button) -> {
                        alarm.remove(draftId);
                        navigate("clock");
                    }).setNegativeButton(getString(R.string.cancel), null).show()), 8);
        }
        ui.add(page, ui.button(getString(R.string.back_alarms), false, () -> navigate("clock")), 8);
    }

    private void prepareAlarmPermissions() {
        if (!alarm.canSchedule()) askExact();
        else askNotifications();
    }

    private void alarmPermissions(LinearLayout page) {
        if (!alarm.canSchedule()) {
            ui.add(page, ui.button(getString(R.string.allow_exact), false, this::askExact), 10);
        }
        if (!getSystemService(NotificationManager.class).areNotificationsEnabled()) {
            ui.add(page, ui.button(getString(R.string.alarm_alerts), false, this::openNotifications), 10);
        }
        if (Build.VERSION.SDK_INT >= 34 && !getSystemService(NotificationManager.class).canUseFullScreenIntent()) {
            ui.add(page, ui.button(getString(R.string.show_on_lock), false, () -> {
                var settings = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    Uri.parse("package:" + getPackageName()));
                startActivityForResult(settings, FULL_SCREEN);
            }), 10);
        }
    }

    private void volumeSlider(LinearLayout parent) {
        AudioManager audio = getSystemService(AudioManager.class);
        var slider = new SeekBar(this);
        slider.setMax(audio.getStreamMaxVolume(AudioManager.STREAM_ALARM));
        slider.setMin(audio.getStreamMinVolume(AudioManager.STREAM_ALARM));
        slider.setProgress(audio.getStreamVolume(AudioManager.STREAM_ALARM));
        slider.setContentDescription(getString(R.string.alarm_volume));
        slider.setMinHeight(ui.dp(48));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int value, boolean fromUser) {
                if (fromUser) {
                    try { audio.setStreamVolume(AudioManager.STREAM_ALARM, value, 0); }
                    catch (SecurityException blocked) { toast(getString(R.string.change_volume_settings)); }
                }
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });
        ui.add(parent, slider, 0);
    }

    private void askExact() {
        if (Build.VERSION.SDK_INT >= 31 && !alarm.canSchedule()) {
            var settings = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:" + getPackageName()));
            startActivityForResult(settings, EXACT);
        }
    }

    private void askNotifications() {
        if (Build.VERSION.SDK_INT >= 33
            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATIONS);
        }
    }

    private void openNotifications() {
        startActivityForResult(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()), FULL_SCREEN);
    }

    private void voicePage(LinearLayout page) {
        ui.add(page, ui.title(getString(R.string.wake_chat)), 3);
        if (result != null) resultPage(page);
        var call = ui.card(true);
        ui.add(page, call, result == null ? 17 : 12);
        if (analyzing || recorder != null || result == null) {
            String heading = analyzing ? getString(R.string.answering) : recorder != null ? getString(R.string.recording)
                : getString(R.string.morning_greeting);
            ui.add(call, ui.text(heading, 23, Ui.TEXT, true), 0);
        }
        if (result == null && !analyzing && recorder == null) {
            ui.add(call, ui.text(getString(R.string.chat_help),
                15, Ui.MUTED, false), 7);
        }
        if (recorder != null) ui.add(call, ui.text(getString(R.string.record_limit), 15, Ui.MUTED, false), 7);
        if (!voiceStatus.isEmpty()) ui.add(call, ui.text(voiceStatus, 15, Ui.PURPLE, true), 11);
        if (!analyzing) {
            if (recorder != null) {
                ui.add(call, ui.button(getString(R.string.finish_analyze), true, () -> recorder.stop(false)), 15);
                ui.add(call, ui.button(getString(R.string.discard_recording), false, () -> { discardRecording(); render(); }), 8);
            } else {
                ui.add(call, ui.button(result == null ? getString(R.string.speak) : getString(R.string.keep_talking), true, this::beginVoice),
                    result == null ? 15 : 0);
                ui.add(call, ui.button(getString(R.string.type_message), false, this::textTurnDialog), 8);
                if (!voiceStatus.isEmpty()) {
                    ui.add(call, ui.button(getString(R.string.check_connection_link), false,
                        () -> navigate("preferences")), 8);
                }
            }
        }
        if (recorder == null && !analyzing && result == null) {
            ui.add(page, ui.button(getString(R.string.start_with_music), false, this::completeOffline), 12);
        }
        if (result != null && recorder == null && !analyzing) recommendationPage(page);
    }

    private void textTurnDialog() {
        if (!checkGemini()) return;
        pauseConversationAudio();
        EditText text = ui.input(getString(R.string.message_hint), "", 340);
        var content = dialogContent();
        ui.add(content, text, 0);
        var dialog = new AlertDialog.Builder(this).setTitle(getString(R.string.talk_to_pulso)).setView(content)
            .setPositiveButton(getString(R.string.send), null).setNegativeButton(getString(R.string.cancel), null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String message = text.getText().toString().trim();
            if (message.isEmpty()) {
                text.setError(getString(R.string.message_required));
                return;
            }
            dialog.dismiss();
            analyze(null, message);
        }));
        dialog.show();
    }

    private boolean checkGemini() {
        if (preferences.hasKey()) return true;
        new AlertDialog.Builder(this).setTitle(getString(R.string.set_up_gemini))
            .setMessage(getString(R.string.gemini_key_for_chat))
            .setPositiveButton(getString(R.string.preferences), (dialog, button) -> navigate("preferences"))
            .setNegativeButton(getString(R.string.back), null).show();
        return false;
    }

    private void beginVoice() {
        if (!checkGemini()) return;
        pauseConversationAudio();
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, MICROPHONE);
            return;
        }
        stopService(new Intent(this, LocalMusicService.class));
        VoiceCapture attempt = new VoiceCapture();
        try {
            attempt.start(audio -> runOnUiThread(() -> {
                if (recorder != attempt || isDestroyed()) return;
                recorder = null;
                if (audio == null) {
                    voiceStatus = getString(R.string.record_too_short);
                    render();
                } else analyze(audio, "");
            }));
            recorder = attempt;
            voiceStatus = "";
        } catch (RuntimeException unavailable) {
            voiceStatus = getString(R.string.mic_unavailable);
        }
        render();
    }

    private void discardRecording() {
        if (recorder == null) return;
        recorder.stop(true);
        recorder = null;
    }

    private void pauseConversationAudio() {
        analysisVersion++;
        shouldAutoplay = false;
        pendingDelivery = false;
        handler.removeCallbacks(automaticPlayback);
        handler.removeCallbacks(voiceInitTimeout);
        if (speech != null) speech.stop();
    }

    private void completeOffline() {
        voiceStatus = "";
        selectMusic(Gemini.UNKNOWN, null);
        String message = offlineMessage(Gemini.UNKNOWN);
        result = new Gemini.Result(Gemini.UNKNOWN, message, morningEncouragement(Gemini.UNKNOWN, "", message),
            "", "", "", "", false, new ArrayList<>());
        waitingForReply = false;
        pendingDelivery = true;
        shouldAutoplay = song != null;
        render();
        deliverMorning();
    }

    private void analyze(byte[] audio, String text) {
        final int requested = ++analysisVersion;
        List<Gemini.Turn> history = new ArrayList<>(conversation);
        analyzing = true;
        voiceStatus = "";
        render();
        worker.execute(() -> {
            Gemini.Result answer = null;
            String error = "";
            try {
                answer = Gemini.analyze(this, preferences.readKey(), audio, text, preferences, history);
            } catch (Exception failure) {
                error = Gemini.describe(this, failure);
            } finally {
                if (audio != null) Arrays.fill(audio, (byte) 0);
            }
            final Gemini.Result reply = answer;
            final String status = error;
            runOnUiThread(() -> {
                if (requested != analysisVersion || isDestroyed()) return;
                complete(reply, text, status);
            });
        });
    }

    private void complete(Gemini.Result reply, String typed, String error) {
        analyzing = false;
        if (reply == null) {
            voiceStatus = error;
            render();
            return;
        }
        String heard = typed.isEmpty() ? reply.heard() : typed;
        if (!heard.isEmpty()) preferences.learn(reply.tastes());
        String mood = reply.mood();
        String message = reply.message().isEmpty() ? offlineMessage(mood) : reply.message();
        conversation.add(new Gemini.Turn(heard, message));
        while (conversation.size() > 6) conversation.remove(0);
        result = new Gemini.Result(mood, message, morningEncouragement(mood, reply.encouragement(), message),
            reply.title(), reply.artist(), reply.favoriteId(), heard, reply.followUp(), reply.tastes());
        voiceStatus = "";
        selectMusic(mood, reply);
        waitingForReply = reply.followUp();
        pendingDelivery = true;
        shouldAutoplay = song != null;
        render();
        deliverMorning();
    }

    private void selectMusic(String mood, Gemini.Result reply) {
        List<Preferences.Favorite> favorites = preferences.favorites();
        favorites.removeIf(preferences::dislikes);
        song = Music.pick(favorites, preferences.provider(), mood, preferences.recent(),
            reply == null ? "" : reply.favoriteId());
        if (song == null && Gemini.UNKNOWN.equals(mood) && Music.LOCAL.equals(preferences.provider())) {
            song = favorites.stream().filter(item -> Music.LOCAL.equals(item.provider()))
                .filter(item -> !item.titleLine().equals(preferences.recent())).findFirst()
                .orElseGet(() -> favorites.stream().filter(item -> Music.LOCAL.equals(item.provider()))
                    .findFirst().orElse(null));
        }
        if (!Music.LOCAL.equals(preferences.provider())) {
            boolean suggestsNewSong = reply != null && reply.favoriteId().isEmpty();
            if (reply != null && (song == null || suggestsNewSong)
                && !reply.title().isEmpty() && !reply.artist().isEmpty()) {
                var suggestion = Preferences.Favorite.create(reply.title(), reply.artist(),
                    Gemini.UNKNOWN.equals(mood) ? "" : mood, preferences.provider(), "");
                boolean avoidsRepeat = !suggestion.titleLine().equalsIgnoreCase(preferences.recent());
                if (!preferences.dislikes(suggestion) && (song == null || avoidsRepeat)) {
                    song = favorites.stream().filter(item -> item.provider().equals(suggestion.provider())
                        && item.titleLine().equalsIgnoreCase(suggestion.titleLine())).findFirst().orElse(suggestion);
                }
            }
            if (song == null) {
                var fallback = defaultSong(mood);
                if (!preferences.dislikes(fallback)) song = fallback;
            }
        }
    }

    private Preferences.Favorite defaultSong(String mood) {
        if (preferences.goal().equals("Cambiar mi ánimo")) {
            return switch (mood) {
                case "Preocupado" -> fallback(mood, "Hasta la Raíz", "Natalia Lafourcade", "IKmPci5VXz0");
                case "Desanimado" -> fallback(mood, "Color Esperanza", "Diego Torres", "Nb1VOQRs-Vs");
                default -> fallback(mood, "Vivir Mi Vida", "Marc Anthony", "YXnjy5YlDwk");
            };
        }
        return switch (mood) {
            case "Con energía" -> fallback(mood, "Vivir Mi Vida", "Marc Anthony", "YXnjy5YlDwk");
            case "Tranquilo", "Cansado" -> fallback(mood, "Hasta la Raíz", "Natalia Lafourcade", "IKmPci5VXz0");
            default -> fallback(mood, "Color Esperanza", "Diego Torres", "Nb1VOQRs-Vs");
        };
    }

    private Preferences.Favorite fallback(String mood, String title, String artist, String videoId) {
        String provider = preferences.provider();
        String url = switch (provider) {
            case "YouTube Music" -> "https://music.youtube.com/watch?v=" + videoId;
            case "YouTube" -> "https://www.youtube.com/watch?v=" + videoId;
            default -> "";
        };
        return Preferences.Favorite.create(title, artist, mood, provider, url);
    }

    private String offlineMessage(String mood) {
        return switch (messageStyle(mood)) {
            case "Con un chiste" -> getString(R.string.offline_joke);
            case "Con una oración" -> getString(R.string.offline_prayer);
            case "Personalizado" -> preferences.instructions().trim().isEmpty()
                ? getString(R.string.offline_custom) : preferences.instructions();
            default -> switch (mood) {
                case "Cansado" -> getString(R.string.offline_tired);
                case "Preocupado" -> getString(R.string.offline_worried);
                case "Desanimado" -> getString(R.string.offline_low);
                default -> getString(R.string.offline_default);
            };
        };
    }

    private String messageStyle(String mood) {
        String selected = preferences.moodStyle(mood);
        return selected.isEmpty() ? preferences.style() : selected;
    }

    private String morningEncouragement(String mood, String suggestion, String message) {
        if (!preferences.encourage()) return "";
        if (result != null && !result.encouragement().isEmpty()) return result.encouragement();
        if (!suggestion.isEmpty() && !suggestion.equalsIgnoreCase(message)) return suggestion;
        return MorningEncouragement.forDay(this, mood, messageStyle(mood), LocalDate.now());
    }

    private void resultPage(LinearLayout page) {
        if (!result.heard().isEmpty()) {
            var heard = ui.card(false);
            ui.add(page, heard, 12);
            ui.add(heard, ui.text(getString(R.string.you), 14, Ui.PURPLE, true), 0);
            String excerpt = result.heard().length() > 180 ? result.heard().substring(0, 177) + "…" : result.heard();
            ui.add(heard, ui.text(excerpt, 16, Ui.TEXT, false), 5);
        }
        var message = ui.card(true);
        ui.add(page, message, 12);
        ui.add(message, ui.text("Pulso", 15, Ui.PURPLE, true), 0);
        ui.add(message, ui.text(result.message(), 20, Ui.TEXT, true), 8);
        if (!result.encouragement().isEmpty()) {
            ui.add(message, ui.text(getString(R.string.encouragement_today), 15, Ui.PURPLE, true), 14);
            ui.add(message, ui.text(result.encouragement(), 17, Ui.TEXT, false), 4);
        }
        if (!Gemini.UNKNOWN.equals(result.mood())) {
            ui.add(message, ui.text(getString(R.string.estimated_mood, optionLabel(result.mood())), 14, Ui.MUTED, false), 8);
        }
    }

    private void recommendationPage(LinearLayout page) {
        if (song != null) {
            var music = ui.card(false);
            ui.add(page, music, 14);
            ui.add(music, ui.text(optionLabel(song.provider()), 14, Ui.PURPLE, true), 0);
            ui.add(music, ui.text(song.titleLine(), 20, Ui.TEXT, true), 6);
            ui.add(music, ui.button(getString(R.string.play_now), false, () -> {
                pauseConversationAudio();
                playSong(true);
            }), 13);
            var feedback = ui.row();
            ui.equal(feedback, ui.button(getString(R.string.like), false, () -> {
                preferences.learn(java.util.Collections.singletonList(new Preferences.Taste(song.titleLine(), true)));
                preferences.add(song);
                toast(getString(R.string.like_recorded));
            }), 0);
            ui.equal(feedback, ui.button(getString(R.string.dislike), false, () -> {
                preferences.learn(java.util.Collections.singletonList(new Preferences.Taste(song.titleLine(), false)));
                toast(getString(R.string.dislike_recorded));
            }), 7);
            ui.add(music, feedback, 8);
        } else {
            String status = Music.LOCAL.equals(preferences.provider())
                ? getString(R.string.add_audio_help)
                : getString(R.string.add_tastes_help);
            ui.add(page, ui.text(status, 15, Ui.MUTED, false), 16);
        }
    }

    private void deliverMorning() {
        deliverMorning(true);
    }

    private void deliverMorning(boolean waitForVoice) {
        if (!visible) return;
        handler.removeCallbacks(automaticPlayback);
        handler.removeCallbacks(voiceInitTimeout);
        if (!pendingDelivery) {
            armPlayback();
            return;
        }
        if (preferences.speak() && !speechInitialized && waitForVoice) {
            handler.postDelayed(voiceInitTimeout, 3_500);
            return;
        }
        pendingDelivery = false;
        if (preferences.speak() && speechReady) {
            final int version = analysisVersion;
            String utterance = "morning-" + version;
            boolean includesEncouragement = !encouragementRead && !result.encouragement().isEmpty();
            String spoken = includesEncouragement
                ? result.message() + "\n" + result.encouragement() : result.message();
            speech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) {}
                @Override public void onDone(String id) { ready(id, true); }
                @Override public void onError(String id) { ready(id, false); }
                private void ready(String id, boolean finished) {
                    if (utterance.equals(id)) handler.post(() -> {
                        if (analysisVersion != version) return;
                        if (finished && includesEncouragement) encouragementRead = true;
                        armPlayback();
                    });
                }
            });
            if (speech.speak(spoken, TextToSpeech.QUEUE_FLUSH, null, utterance) == TextToSpeech.SUCCESS) {
                long watchdog = Math.max(25_000, spoken.length() * 100L + 8_000);
                if (shouldAutoplay) handler.postDelayed(automaticPlayback, watchdog);
                return;
            }
        }
        armPlayback();
    }

    private void armPlayback() {
        handler.removeCallbacks(automaticPlayback);
        if (shouldAutoplay && visible) {
            boolean giveReadingTime = result != null && !result.encouragement().isEmpty() && !encouragementRead;
            handler.postDelayed(automaticPlayback, waitingForReply ? 24_000 : giveReadingTime ? 12_000 : 6_500);
        }
    }

    private final Runnable automaticPlayback = () -> {
        if (shouldAutoplay && visible && "voice".equals(screen)) {
            shouldAutoplay = false;
            if (speech != null) speech.stop();
            playSong(true);
        }
    };

    private void playSong(boolean automatic) {
        if (song == null) return;
        try {
            if (Music.play(this, song, automatic, true)) preferences.recordPlayed(song);
            else toast(getString(R.string.no_music_app));
        } catch (IllegalStateException | SecurityException unavailable) {
            toast(getString(R.string.music_start_failed));
        }
    }

    private void preferencesPage(LinearLayout page) {
        ui.add(page, ui.title(getString(R.string.preferences)), 3);
        String choice = AppLanguage.selected(this);
        String languageName = AppLanguage.names(this)[Math.max(0, Arrays.asList(AppLanguage.TAGS).indexOf(choice))];
        ui.add(page, ui.button(getString(R.string.language_selected, languageName), false, this::languageDialog), 15);
        var google = ui.card(false);
        ui.add(page, google, 17);
        ui.add(google, ui.text("Gemini", 20, Ui.TEXT, true), 0);
        ui.add(google, ui.text(preferences.hasKey() ? getString(R.string.key_saved)
            : getString(R.string.key_for_voice), 15, Ui.MUTED, false), 5);
        ui.add(google, ui.button(preferences.hasKey() ? getString(R.string.change_key) : getString(R.string.add_key), false, this::keyDialog), 9);
        if (preferences.hasKey()) {
            connectionButton = ui.button(getString(R.string.test_connection), false, this::checkConnection);
            connectionNote = ui.text("", 15, Ui.PURPLE, false);
            connectionNote.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            ui.add(google, connectionButton, 7);
            ui.add(google, connectionNote, 7);
            showConnectionStatus();
            ui.add(google, ui.button(getString(R.string.delete_key), false, () ->
                new AlertDialog.Builder(this).setMessage(getString(R.string.confirm_delete_key))
                    .setPositiveButton(getString(R.string.delete), (dialog, which) -> {
                        preferences.removeKey();
                        clearConnectionCheck();
                        render();
                    }).setNegativeButton(getString(R.string.cancel), null).show()), 7);
        }

        var form = ui.card(false);
        ui.add(page, form, 14);
        ui.add(form, ui.text(getString(R.string.music_messages), 20, Ui.TEXT, true), 0);
        Spinner provider = field(form, getString(R.string.music_service), Preferences.PROVIDERS, preferences.provider());
        Spinner goal = field(form, getString(R.string.music_goal), Preferences.GOALS, preferences.goal());
        EditText tastes = ui.input(getString(R.string.taste_hint), preferences.taste(), 400);
        ui.add(form, tastes, 10);
        Spinner style = field(form, getString(R.string.message_style), Preferences.STYLES, preferences.style());
        EditText instruction = ui.input(getString(R.string.style_instructions), preferences.instructions(), 300);
        ui.add(form, instruction, 9);
        CheckBox read = new CheckBox(this);
        read.setText(getString(R.string.speak_aloud));
        read.setChecked(preferences.speak());
        ui.add(form, read, 8);
        CheckBox encourage = new CheckBox(this);
        encourage.setText(getString(R.string.encourage_daily));
        encourage.setChecked(preferences.encourage());
        ui.add(form, encourage, 4);
        Runnable save = () -> preferences.save(value(provider), value(style), value(goal),
            tastes.getText().toString().trim(), instruction.getText().toString().trim(),
            read.isChecked(), encourage.isChecked());
        ui.add(form, ui.button(getString(R.string.save_preferences), true, () -> { save.run(); toast(getString(R.string.preferences_saved)); }), 8);
        ui.add(form, ui.button(getString(R.string.change_style_by_mood), false, () -> { save.run(); moodStyleDialog(); }), 7);
        learnedPreferences(page, save);

        var favorites = ui.card(false);
        ui.add(page, favorites, 14);
        ui.add(favorites, ui.text(getString(R.string.favorites), 20, Ui.TEXT, true), 0);
        ui.add(favorites, ui.text(getString(R.string.favorites_help), 15, Ui.MUTED, false), 5);
        ui.add(favorites, ui.button(getString(R.string.add_link), false, () -> { save.run(); favoriteDialog(null, ""); }), 11);
        ui.add(favorites, ui.button(getString(R.string.choose_audio), false, () -> {
            save.run();
            var pick = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*")
                .addCategory(Intent.CATEGORY_OPENABLE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(pick, AUDIO_FILE);
        }), 7);
        for (var favorite : preferences.favorites()) {
            String mood = favorite.mood().isEmpty() ? getString(R.string.any_mood) : optionLabel(favorite.mood());
            ui.add(favorites, ui.button(favorite.titleLine() + "\n" + optionLabel(favorite.provider()) + " · " + mood, false,
                () -> new AlertDialog.Builder(this).setTitle(favorite.titleLine())
                    .setItems(new String[]{getString(R.string.open), getString(R.string.remove_favorite)}, (dialog, which) -> {
                        if (which == 0) {
                            if (!Music.play(this, favorite, false, false)) toast(getString(R.string.open_failed));
                        } else {
                            save.run();
                            preferences.remove(favorite.id());
                            render();
                        }
                    }).show()), 7);
        }
    }

    private void languageDialog() {
        int selected = Math.max(0, Arrays.asList(AppLanguage.TAGS).indexOf(AppLanguage.selected(this)));
        new AlertDialog.Builder(this).setTitle(R.string.language)
            .setSingleChoiceItems(AppLanguage.names(this), selected, (dialog, index) -> {
                dialog.dismiss();
                if (index == selected) return;
                AppLanguage.select(this, AppLanguage.TAGS[index]);
                if (Build.VERSION.SDK_INT < 33) recreate();
                else render();
            }).setNegativeButton(R.string.cancel, null).show();
    }

    private String weekday(int day, TextStyle style) {
        return DayOfWeek.of(day + 1).getDisplayName(style, AppLanguage.locale(this));
    }

    private void learnedPreferences(LinearLayout page, Runnable saveForm) {
        var card = ui.card(false);
        ui.add(page, card, 14);
        ui.add(card, ui.text(getString(R.string.learned_tastes), 20, Ui.TEXT, true), 0);
        List<Preferences.Taste> learned = preferences.learned();
        if (learned.isEmpty()) {
            ui.add(card, ui.text(getString(R.string.learned_help),
                15, Ui.MUTED, false), 6);
            return;
        }
        for (Preferences.Taste taste : learned) {
            String prefix = (taste.likes() ? getString(R.string.like) : getString(R.string.avoid)) + " · ";
            ui.add(card, ui.button(prefix + taste.name(), false, () ->
                new AlertDialog.Builder(this).setTitle(taste.name())
                    .setMessage(getString(R.string.confirm_remove_taste))
                    .setPositiveButton(getString(R.string.remove), (dialog, which) -> {
                        saveForm.run();
                        preferences.forget(taste);
                        render();
                    }).setNegativeButton(getString(R.string.cancel), null).show()), 7);
        }
        ui.add(card, ui.button(getString(R.string.clear_tastes), false, () ->
            new AlertDialog.Builder(this).setMessage(getString(R.string.confirm_clear_tastes))
                .setPositiveButton(getString(R.string.clear), (dialog, which) -> {
                    saveForm.run();
                    preferences.forgetLearned();
                    render();
                }).setNegativeButton(getString(R.string.cancel), null).show()), 10);
    }

    private void checkConnection() {
        if (checkingConnection || !preferences.hasKey()) return;
        final int attempt = ++connectionVersion;
        checkingConnection = true;
        connectionStatus = getString(R.string.testing_key);
        showConnectionStatus();
        worker.execute(() -> {
            String detail;
            try {
                String model = Gemini.checkConnection(this, preferences.readKey());
                detail = getString(R.string.gemini_ok, model);
            } catch (Exception failure) {
                detail = Gemini.describe(this, failure);
            }
            final String response = detail;
            runOnUiThread(() -> {
                if (isDestroyed() || attempt != connectionVersion) return;
                checkingConnection = false;
                connectionStatus = response;
                showConnectionStatus();
            });
        });
    }

    private void showConnectionStatus() {
        if (connectionButton == null || connectionNote == null) return;
        connectionButton.setEnabled(!checkingConnection);
        connectionNote.setText(connectionStatus);
        connectionNote.setVisibility(connectionStatus.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void clearConnectionCheck() {
        connectionVersion++;
        checkingConnection = false;
        connectionStatus = "";
    }

    private void keyDialog() {
        EditText key = ui.input(getString(R.string.gemini_key), "", 300);
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        key.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        var content = dialogContent();
        ui.add(content, key, 0);
        var dialog = new AlertDialog.Builder(this).setTitle(getString(R.string.gemini_key)).setView(content)
            .setPositiveButton(getString(R.string.save), null).setNegativeButton(getString(R.string.cancel), null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String entered = key.getText().toString().trim();
            if (entered.length() < 15 || entered.matches(".*\\s.*")) {
                key.setError(getString(R.string.paste_key));
                return;
            }
            try {
                preferences.saveKey(entered);
                clearConnectionCheck();
                key.setText("");
                dialog.dismiss();
                render();
            } catch (Exception failure) {
                key.setError(getString(R.string.key_save_failed));
            }
        }));
        dialog.show();
    }

    private void moodStyleDialog() {
        new AlertDialog.Builder(this).setTitle(getString(R.string.style_by_mood))
            .setItems(Arrays.stream(Preferences.MOODS).map(this::optionLabel).toArray(String[]::new), (dialog, moodIndex) -> {
                String mood = Preferences.MOODS[moodIndex];
                String[] choices = new String[Preferences.STYLES.length + 1];
                choices[0] = getString(R.string.use_default_style);
                System.arraycopy(Preferences.STYLES, 0, choices, 1, Preferences.STYLES.length);
                int checked = Arrays.asList(choices).indexOf(preferences.moodStyle(mood));
                new AlertDialog.Builder(this).setTitle(optionLabel(mood))
                    .setSingleChoiceItems(Arrays.stream(choices).map(this::optionLabel).toArray(String[]::new),
                        Math.max(0, checked), (picker, style) -> {
                        preferences.setMoodStyle(mood, style == 0 ? "" : choices[style]);
                        picker.dismiss();
                        toast(getString(R.string.style_saved));
                    }).setNegativeButton(getString(R.string.cancel), null).show();
            }).show();
    }

    private void favoriteDialog(Uri localUri, String suggested) {
        var content = dialogContent();
        EditText title = ui.input(getString(R.string.track_or_playlist), suggested, 120);
        EditText artist = ui.input(getString(R.string.artist_optional), "", 90);
        EditText link = ui.input(getString(R.string.music_link), "", 600);
        link.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        ui.add(content, title, 0);
        ui.add(content, artist, 7);
        if (localUri == null) ui.add(content, link, 7);
        String[] moods = new String[Preferences.MOODS.length + 1];
        moods[0] = getString(R.string.any_mood);
        System.arraycopy(Preferences.MOODS, 0, moods, 1, Preferences.MOODS.length);
        Spinner mood = field(content, getString(R.string.when_to_play), moods, moods[0]);
        var dialog = new AlertDialog.Builder(this).setTitle(getString(R.string.save_favorite)).setView(content)
            .setPositiveButton(getString(R.string.save), null).setNegativeButton(getString(R.string.cancel), null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            String name = title.getText().toString().trim();
            if (name.isEmpty()) {
                title.setError(getString(R.string.name_required));
                return;
            }
            Uri uri = localUri == null ? Uri.parse(link.getText().toString().trim()) : localUri;
            String service = Music.detectProvider(uri);
            if (localUri == null && (service.isEmpty() || Music.LOCAL.equals(service))) {
                link.setError(getString(R.string.valid_link_required));
                return;
            }
            if (localUri != null) {
                try {
                    getContentResolver().takePersistableUriPermission(localUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException blocked) {
                    title.setError(getString(R.string.file_cannot_save));
                    return;
                }
            }
            String when = mood.getSelectedItemPosition() == 0 ? "" : value(mood);
            preferences.add(Preferences.Favorite.create(name, artist.getText().toString().trim(), when, service, uri.toString()));
            toast(getString(R.string.favorite_saved, optionLabel(service)));
            dialog.dismiss();
            render();
        }));
        dialog.show();
    }

    private LinearLayout dialogContent() {
        var view = ui.column();
        view.setPadding(ui.dp(18), ui.dp(10), ui.dp(18), 0);
        return view;
    }

    private Spinner field(LinearLayout parent, String label, String[] options, String chosen) {
        ui.add(parent, ui.text(label, 14, Ui.MUTED, true), 11);
        Spinner control = spinner(options, chosen, label);
        ui.add(parent, control, 2);
        return control;
    }

    private Spinner spinner(String[] values, String chosen, String description) {
        var view = new Spinner(this);
        Option[] options = Arrays.stream(values).map(value -> new Option(value, optionLabel(value))).toArray(Option[]::new);
        var items = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options);
        items.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        view.setAdapter(items);
        view.setSelection(Math.max(0, Arrays.asList(values).indexOf(chosen)));
        view.setMinimumHeight(ui.dp(48));
        view.setContentDescription(description);
        return view;
    }

    private static String formatHour(int hour, int minute) {
        return String.format(Locale.ROOT, "%02d:%02d", hour, minute);
    }

    private record Option(String value, String label) {
        @Override public String toString() { return label; }
    }

    private static String value(Spinner view) { return ((Option) view.getSelectedItem()).value(); }

    private String optionLabel(String value) {
        return switch (value) {
            case "Con energía" -> getString(R.string.mood_energy);
            case "Tranquilo" -> getString(R.string.mood_calm);
            case "Cansado" -> getString(R.string.mood_tired);
            case "Preocupado" -> getString(R.string.mood_worried);
            case "Desanimado" -> getString(R.string.mood_low);
            case "Directo y frío" -> getString(R.string.style_direct);
            case "Con un chiste" -> getString(R.string.style_joke);
            case "Con una oración" -> getString(R.string.style_prayer);
            case "Personalizado" -> getString(R.string.style_custom);
            case Music.LOCAL -> getString(R.string.provider_local);
            case "Acompañar mi ánimo" -> getString(R.string.goal_match);
            case "Cambiar mi ánimo" -> getString(R.string.goal_change);
            default -> value;
        };
    }

    private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }

    @Override public void onRequestPermissionsResult(int request, String[] permissions, int[] outcomes) {
        super.onRequestPermissionsResult(request, permissions, outcomes);
        if (request == MICROPHONE) {
            if (outcomes.length > 0 && outcomes[0] == PackageManager.PERMISSION_GRANTED) {
                handler.post(() -> { if (screen.equals("voice")) beginVoice(); });
            } else {
                voiceStatus = getString(R.string.mic_denied);
                render();
            }
        }
        if (request == NOTIFICATIONS && "clock".equals(screen)) render();
    }

    @Override protected void onActivityResult(int request, int outcome, Intent data) {
        super.onActivityResult(request, outcome, data);
        if (request == EXACT && alarm.canSchedule()) {
            alarm.schedulePending(false);
            if (alarm.nextScheduled() > 0) askNotifications();
        }
        if ((request == EXACT || request == FULL_SCREEN) && screen.equals("clock")) render();
        if (request == AUDIO_FILE && outcome == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String name = getString(R.string.my_song);
            try (var cursor = getContentResolver().query(uri,
                new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst() && !cursor.isNull(0)) name = cursor.getString(0);
            } catch (RuntimeException unavailable) {
                // The user can name the favorite in the dialog.
            }
            favoriteDialog(uri, name);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        visible = true;
        if (alarm.current() != null) {
            startActivity(new Intent(this, RingActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
            return;
        }
        takeVoiceShortcut();
        if ((shouldAutoplay || pendingDelivery) && result != null && "voice".equals(screen)) deliverMorning();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("screen", screen);
    }

    private void takeVoiceShortcut() {
        if (!beginOnResume) return;
        beginOnResume = false;
        handler.post(() -> {
            if (visible && "voice".equals(screen) && preferences.hasKey() && recorder == null) beginVoice();
        });
    }

    @Override protected void onPause() {
        visible = false;
        handler.removeCallbacks(automaticPlayback);
        handler.removeCallbacks(voiceInitTimeout);
        if (speech != null) speech.stop();
        if (recorder != null) {
            discardRecording();
            voiceStatus = getString(R.string.recording_paused);
            render();
        }
        super.onPause();
    }

    @Override protected void onDestroy() {
        discardRecording();
        analysisVersion++;
        handler.removeCallbacksAndMessages(null);
        worker.shutdownNow();
        if (speech != null) speech.shutdown();
        super.onDestroy();
    }
}
