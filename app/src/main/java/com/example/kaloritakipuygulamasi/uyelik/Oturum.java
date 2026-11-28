package com.example.kaloritakipuygulamasi.uyelik;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

// Giriş yapmış kullanıcıyı ve seçilen dili hatırlar
public final class Oturum {
    private static final String DOSYA = "oturum";
    private static final String ANAHTAR_KULLANICI = "kullanici_id";

    private Oturum() {}

    private static SharedPreferences tercihler(Context c) {
        return c.getApplicationContext().getSharedPreferences(DOSYA, Context.MODE_PRIVATE);
    }

    public static void girisYap(Context c, int kullaniciId) {
        tercihler(c).edit().putInt(ANAHTAR_KULLANICI, kullaniciId).apply();
    }

    public static void cikisYap(Context c) {
        tercihler(c).edit().remove(ANAHTAR_KULLANICI).apply();
    }

    // Giriş yapılmadıysa -1
    public static int kullaniciId(Context c) {
        return tercihler(c).getInt(ANAHTAR_KULLANICI, -1);
    }

    public static boolean girisVarMi(Context c) {
        return kullaniciId(c) != -1;
    }

    // ---- Dil ----
    public static final String[] DIL_KODLARI = {"tr", "en", "de", "fr", "es"};
    public static final String[] DIL_ADLARI = {"Türkçe", "English", "Deutsch", "Français", "Español"};

    // Uygulamanın dilini değiştirir; açık ekranlar kendiliğinden yeniden çizilir
    public static void dilDegistir(String dilKodu) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(dilKodu));
    }
}
