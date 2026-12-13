package com.pulso.despertador;

import android.content.Context;
import java.time.LocalDate;

final class MorningEncouragement {
    private static final int[] STEPS = {
        R.string.step_water, R.string.step_write, R.string.step_curtain, R.string.step_priority,
        R.string.step_pause, R.string.step_rest, R.string.step_pace
    };

    private MorningEncouragement() {}

    static String forDay(Context context, String mood, String style, LocalDate day) {
        int start = switch (style) {
            case "Con una oración" -> R.string.encourage_prayer;
            case "Con un chiste" -> R.string.encourage_joke;
            default -> switch (mood) {
                case "Cansado" -> R.string.encourage_tired;
                case "Preocupado" -> R.string.encourage_worried;
                case "Desanimado" -> R.string.encourage_low;
                default -> R.string.encourage_default;
            };
        };
        return context.getString(start) + " " + context.getString(STEPS[day.getDayOfWeek().getValue() - 1]);
    }
}
