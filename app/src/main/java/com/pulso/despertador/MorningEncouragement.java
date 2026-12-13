package com.pulso.despertador;

import java.time.LocalDate;

final class MorningEncouragement {
    private static final String[] STEPS = {
        "Toma agua y elige una tarea pequeña para empezar.",
        "Escribe el siguiente paso y date unos minutos para intentarlo.",
        "Abre la cortina, respira un momento y empieza por lo más sencillo.",
        "Elige una sola prioridad para esta mañana.",
        "Date un minuto de calma antes de pensar en todo lo demás.",
        "Busca algo que te haga bien, aunque sea un descanso corto.",
        "Piensa en una cosa que puedas hacer hoy a tu propio ritmo."
    };

    private MorningEncouragement() {}

    static String forDay(String mood, String style, LocalDate day) {
        String start = switch (style) {
            case "Con una oración" -> "Que hoy tengas calma para lo difícil y fuerza para dar el primer paso.";
            case "Con un chiste" -> "Tu almohada ya hizo su parte. A ti te basta con un primer paso.";
            default -> switch (mood) {
                case "Cansado" -> "Hoy puedes empezar despacio. Un paso pequeño también cuenta.";
                case "Preocupado" -> "No tienes que resolver toda la mañana de una sola vez.";
                case "Desanimado" -> "Está bien que hoy cueste. Sé paciente contigo.";
                default -> "Date permiso de empezar a tu ritmo.";
            };
        };
        return start + " " + STEPS[day.getDayOfWeek().getValue() - 1];
    }
}
