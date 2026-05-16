package lala.margaryan.alians;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

public class LocaleHelper {

    private static final String PREF_NAME = "settings";
    private static final String KEY_LANG = "lang";

    public static void setLocale(Context context, String lang) {
        saveLanguage(context, lang);

        Locale locale;

        if (lang.equals("hy")) {
            locale = new Locale("hy", "AM");
        } else if (lang.equals("ru")) {
            locale = new Locale("ru");
        } else {
            locale = new Locale("en");
        }

        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        context.getResources().updateConfiguration(
                config,
                context.getResources().getDisplayMetrics()
        );
    }

    public static void saveLanguage(Context context, String lang) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANG, lang).apply();
    }

    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANG, "en");
    }
}