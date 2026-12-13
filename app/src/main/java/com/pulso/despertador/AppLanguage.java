package com.pulso.despertador;

import android.app.LocaleManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.os.UserManager;
import java.util.Arrays;
import java.util.Locale;

final class AppLanguage {
    static final String SYSTEM = "";
    static final String[] TAGS = {"", "es-MX", "es", "en", "fr", "it", "de", "pt-BR",
        "pl", "ru", "ja", "ko", "zh-Hans", "zh-Hant"};
    private static final String[] NAMES = {"", "Español (México)", "Español (neutro)", "English",
        "Français", "Italiano", "Deutsch", "Português (Brasil)", "Polski", "Русский",
        "日本語", "한국어", "简体中文", "繁體中文"};

    private AppLanguage() {}

    static Context wrap(Context base) {
        Locale locale = locale(base);
        LocaleList current = base.getResources().getConfiguration().getLocales();
        if (!current.isEmpty() && locale.equals(current.get(0))) return base;
        Configuration config = new Configuration();
        config.setLocales(new LocaleList(locale));
        return base.createConfigurationContext(config);
    }

    static Locale locale(Context context) {
        String choice = selected(context);
        if (!choice.isEmpty()) return Locale.forLanguageTag(choice);
        LocaleList system = Build.VERSION.SDK_INT >= 33 && unlocked(context)
            ? context.getSystemService(LocaleManager.class).getSystemLocales()
            : Resources.getSystem().getConfiguration().getLocales();
        for (int index = 0; index < system.size(); index++) {
            String tag = supportedTag(system.get(index));
            if (!tag.isEmpty()) return Locale.forLanguageTag(tag);
        }
        return Locale.forLanguageTag("es");
    }

    static String selected(Context context) {
        if (Build.VERSION.SDK_INT >= 33 && unlocked(context)) {
            LocaleList locales = context.getSystemService(LocaleManager.class).getApplicationLocales();
            return locales.isEmpty() ? SYSTEM : supportedTag(locales.get(0));
        }
        return settings(context).getString("language", SYSTEM);
    }

    static void select(Context context, String tag) {
        if (!Arrays.asList(TAGS).contains(tag)) throw new IllegalArgumentException("Unsupported language");
        settings(context).edit().putString("language", tag).commit();
        if (Build.VERSION.SDK_INT >= 33) {
            context.getSystemService(LocaleManager.class).setApplicationLocales(LocaleList.forLanguageTags(tag));
        }
    }

    static void rememberSystemSelection(Context context) {
        if (Build.VERSION.SDK_INT >= 33 && unlocked(context)) {
            String choice = selected(context);
            SharedPreferences prefs = settings(context);
            if (!choice.equals(prefs.getString("language", SYSTEM))) {
                prefs.edit().putString("language", choice).apply();
            }
        }
    }

    static String[] names(Context context) {
        String[] labels = NAMES.clone();
        labels[0] = context.getString(R.string.system_language);
        return labels;
    }

    private static SharedPreferences settings(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("appLanguage", Context.MODE_PRIVATE);
    }

    private static boolean unlocked(Context context) {
        return context.getSystemService(UserManager.class).isUserUnlocked();
    }

    static String supportedTag(Locale locale) {
        String language = locale.getLanguage();
        return switch (language) {
            case "es" -> "MX".equals(locale.getCountry()) ? "es-MX" : "es";
            case "pt" -> "pt-BR";
            case "zh" -> {
                String script = locale.getScript();
                String country = locale.getCountry();
                boolean traditional = "Hant".equals(script) || (script.isEmpty()
                    && ("TW".equals(country) || "HK".equals(country) || "MO".equals(country)));
                yield traditional ? "zh-Hant" : "zh-Hans";
            }
            case "en", "fr", "it", "de", "pl", "ru", "ja", "ko" -> language;
            default -> SYSTEM;
        };
    }

    static String voiceLanguage(Locale locale) {
        return locale.equals(Locale.forLanguageTag("es")) ? "neutral Latin American Spanish"
            : locale.getDisplayName(Locale.ENGLISH) + " (" + locale.toLanguageTag() + ")";
    }

    static Locale speechLocale(Locale locale) {
        return switch (locale.toLanguageTag()) {
            case "zh-Hans" -> Locale.SIMPLIFIED_CHINESE;
            case "zh-Hant" -> Locale.TRADITIONAL_CHINESE;
            default -> locale;
        };
    }
}
