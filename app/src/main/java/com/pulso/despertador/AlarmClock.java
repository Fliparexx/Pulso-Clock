package com.pulso.despertador;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

final class AlarmClock {
    static final String FIRE = "com.pulso.despertador.FIRE";
    static final String STOP = "com.pulso.despertador.STOP";
    static final String SNOOZE = "com.pulso.despertador.SNOOZE";
    static final String AT = "at";
    static final String ID = "alarmId";
    static final long RING_LIMIT = 10 * 60_000L;
    private static final int FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
    private final Context context;
    private final AlarmManager manager;
    private final SharedPreferences state;

    record Plan(int hour, int minute, int days, int snoozeMinutes, boolean enabled) {
        boolean repeats(DayOfWeek day) {
            return (days & (1 << (day.getValue() - 1))) != 0;
        }

        Plan enable(boolean value) { return new Plan(hour, minute, days, snoozeMinutes, value); }

        long next(ZonedDateTime now) {
            for (int offset = 0; offset <= 7; offset++) {
                var day = now.toLocalDate().plusDays(offset);
                var candidate = day.atTime(LocalTime.of(hour, minute)).atZone(now.getZone());
                if ((days == 0 || repeats(day.getDayOfWeek())) && candidate.isAfter(now)) {
                    return candidate.toInstant().toEpochMilli();
                }
            }
            throw new IllegalStateException("No se encontró un día para la alarma.");
        }
    }

    record Entry(int id, String label, Plan plan, long next, long snoozed) {
        long upcoming() { return first(next, snoozed); }
    }

    record Ring(int id, long at) {}

    AlarmClock(Context context) {
        this.context = context;
        manager = context.getSystemService(AlarmManager.class);
        state = context.createDeviceProtectedStorageContext()
            .getSharedPreferences("clock", Context.MODE_PRIVATE);
        if (!state.contains("alarms")) migrate();
    }

    private void migrate() {
        List<Entry> entries = new ArrayList<>();
        if (state.contains("hour")) {
            var plan = new Plan(state.getInt("hour", 7), state.getInt("minute", 0),
                state.getInt("days", 0), state.getInt("snoozeMinutes", 5), state.getBoolean("enabled", false));
            long now = System.currentTimeMillis();
            long previous = state.getLong("regular", 0);
            long next = plan.enabled() ? (previous > now ? previous : plan.next(ZonedDateTime.now())) : 0;
            long snooze = state.getLong("snoozed", 0);
            entries.add(new Entry(1, "", plan, next, snooze > now ? snooze : 0));
        }
        state.edit().putString("alarms", encode(entries)).putInt("serial", entries.size()).commit();
        cancelLegacy("regular", 70);
        cancelLegacy("snoozed", 71);
        applySchedule(entries);
    }

    private void cancelLegacy(String slot, int code) {
        var old = PendingIntent.getBroadcast(context, code,
            new Intent(context, AlarmReceiver.class).setAction(FIRE + "." + slot),
            PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (old != null) {
            manager.cancel(old);
            old.cancel();
        }
    }

    List<Entry> entries() {
        List<Entry> entries = new ArrayList<>();
        JSONArray stored = array("alarms");
        for (int index = 0; index < stored.length(); index++) {
            JSONObject data = stored.optJSONObject(index);
            if (data == null || data.optInt("id", 0) <= 0) continue;
            var plan = new Plan(data.optInt("hour", 7), data.optInt("minute"), data.optInt("days"),
                data.optInt("snoozeMinutes", 5), data.optBoolean("enabled"));
            entries.add(new Entry(data.optInt("id"), data.optString("label"), plan,
                data.optLong("next"), data.optLong("snoozed")));
        }
        return entries;
    }

    Entry entry(int id) {
        for (Entry item : entries()) if (item.id() == id) return item;
        return null;
    }

    boolean canSchedule() {
        return Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms();
    }

    void save(int id, String label, Plan plan) {
        List<Entry> entries = entries();
        int serial = state.getInt("serial", 0);
        int assigned = id == 0 ? serial + 1 : id;
        int index = indexOf(entries, assigned);
        if (id != 0 && index < 0) return;
        long next = plan.enabled() ? plan.next(ZonedDateTime.now()) : 0;
        Entry replacement = new Entry(assigned, label, plan, next, 0);
        if (index < 0) entries.add(replacement);
        else entries.set(index, replacement);
        List<Ring> ringing = rings();
        if (!plan.enabled()) ringing.removeIf(ring -> ring.id() == assigned);
        state.edit().putString("alarms", encode(entries)).putString("rings", encodeRings(ringing))
            .putInt("serial", Math.max(serial, assigned)).commit();
        applySchedule(entries);
        stopIfIdle(ringing);
    }

    void remove(int id) {
        List<Entry> entries = entries();
        entries.removeIf(item -> item.id() == id);
        List<Ring> ringing = rings();
        ringing.removeIf(ring -> ring.id() == id);
        saveState(entries, ringing);
        applySchedule(entries);
        stopIfIdle(ringing);
    }

    void schedulePending(boolean afterBoot) {
        List<Entry> entries = entries();
        ZonedDateTime now = ZonedDateTime.now();
        long wall = now.toInstant().toEpochMilli();
        entries.replaceAll(item -> new Entry(item.id(), item.label(), item.plan(),
            item.plan().enabled() ? item.plan().next(now) : 0, item.snoozed() > wall ? item.snoozed() : 0));
        saveState(entries, afterBoot ? new ArrayList<>() : rings());
        applySchedule(entries);
    }

    long nextScheduled() { return canSchedule() ? state.getLong("dispatcher", 0) : 0; }

    private void applySchedule(List<Entry> entries) {
        long at = 0;
        for (Entry item : entries) at = first(at, item.upcoming());
        long previous = state.getLong("dispatcher", 0);
        boolean enabled = at > 0 && canSchedule();
        if (previous > 0 && (previous != at || !enabled)) {
            PendingIntent old = trigger(previous, PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (old != null) {
                manager.cancel(old);
                old.cancel();
            }
        }
        if (!enabled) {
            state.edit().putLong("dispatcher", 0).commit();
            return;
        }
        PendingIntent show = PendingIntent.getActivity(context, 72,
            new Intent(context, MainActivity.class).putExtra("screen", "clock"), FLAGS);
        try {
            manager.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), trigger(at, FLAGS));
            state.edit().putLong("dispatcher", at).commit();
        } catch (SecurityException revoked) {
            state.edit().putLong("dispatcher", 0).commit();
        }
    }

    private PendingIntent trigger(long at, int flags) {
        var event = new Intent(context, AlarmReceiver.class).setAction(FIRE)
            .setData(Uri.parse("pulso://despertador/" + at)).putExtra(AT, at);
        return PendingIntent.getBroadcast(context, 73, event, flags);
    }

    boolean accept(long at) {
        if (at <= 0 || at > System.currentTimeMillis() + 2000 || state.getLong("dispatcher", 0) != at) return false;
        long now = Math.max(System.currentTimeMillis(), at);
        ZonedDateTime after = Instant.ofEpochMilli(now).atZone(ZonedDateTime.now().getZone());
        List<Entry> entries = entries();
        List<Ring> ringing = rings();
        boolean started = false;
        for (int index = 0; index < entries.size(); index++) {
            Entry item = entries.get(index);
            boolean regular = due(item.next(), now);
            boolean snooze = due(item.snoozed(), now);
            if (!regular && !snooze) continue;
            Plan plan = item.plan();
            if (regular && plan.days() == 0) plan = plan.enable(false);
            long next = regular ? (plan.enabled() ? plan.next(after) : 0) : item.next();
            entries.set(index, new Entry(item.id(), item.label(), plan, next, 0));
            if (ringing.stream().noneMatch(ring -> ring.id() == item.id())) {
                ringing.add(new Ring(item.id(), now));
                started = true;
            }
        }
        saveState(entries, ringing);
        applySchedule(entries);
        return started;
    }

    Ring current() {
        List<Ring> active = rings();
        return active.isEmpty() ? null : active.get(0);
    }

    boolean end(Ring target, boolean snooze) {
        List<Ring> active = rings();
        if (!active.remove(target)) return false;
        List<Entry> entries = entries();
        int index = indexOf(entries, target.id());
        if (snooze && index >= 0) {
            Entry item = entries.get(index);
            long until = System.currentTimeMillis() + item.plan().snoozeMinutes() * 60_000L;
            entries.set(index, new Entry(item.id(), item.label(), item.plan(), item.next(), until));
        }
        saveState(entries, active);
        if (snooze) applySchedule(entries);
        stopIfIdle(active);
        return true;
    }

    private void stopIfIdle(List<Ring> ringing) {
        if (ringing.isEmpty()) context.stopService(new Intent(context, AlarmRingService.class));
    }

    private List<Ring> rings() {
        JSONArray data = array("rings");
        List<Ring> result = new ArrayList<>();
        long now = System.currentTimeMillis();
        for (int index = 0; index < data.length(); index++) {
            JSONObject item = data.optJSONObject(index);
            if (item == null) continue;
            long at = item.optLong("at");
            if (at > 0 && now >= at - 60_000 && now - at < RING_LIMIT) {
                result.add(new Ring(item.optInt("id"), at));
            }
        }
        return result;
    }

    private JSONArray array(String name) {
        try { return new JSONArray(state.getString(name, "[]")); }
        catch (JSONException invalid) { return new JSONArray(); }
    }

    private void saveState(List<Entry> entries, List<Ring> active) {
        state.edit().putString("alarms", encode(entries)).putString("rings", encodeRings(active)).commit();
    }

    private static String encode(List<Entry> entries) {
        JSONArray serialized = new JSONArray();
        try {
            for (Entry item : entries) {
                Plan plan = item.plan();
                serialized.put(new JSONObject().put("id", item.id()).put("label", item.label())
                    .put("hour", plan.hour()).put("minute", plan.minute()).put("days", plan.days())
                    .put("snoozeMinutes", plan.snoozeMinutes()).put("enabled", plan.enabled())
                    .put("next", item.next()).put("snoozed", item.snoozed()));
            }
        } catch (JSONException invalid) { throw new IllegalArgumentException(invalid); }
        return serialized.toString();
    }

    private static String encodeRings(List<Ring> rings) {
        JSONArray serialized = new JSONArray();
        try {
            for (Ring ring : rings) serialized.put(new JSONObject().put("id", ring.id()).put("at", ring.at()));
        } catch (JSONException invalid) { throw new IllegalArgumentException(invalid); }
        return serialized.toString();
    }

    private static int indexOf(List<Entry> entries, int id) {
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).id() == id) return index;
        }
        return -1;
    }

    private static boolean due(long at, long now) { return at > 0 && at <= now; }
    private static long first(long a, long b) { return a == 0 ? b : b == 0 ? a : Math.min(a, b); }
}
