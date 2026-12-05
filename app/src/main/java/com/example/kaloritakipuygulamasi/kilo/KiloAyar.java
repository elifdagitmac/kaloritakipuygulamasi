package com.example.kaloritakipuygulamasi.kilo;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

// Tartı hatırlatıcı ayarları (her kullanıcı için ayrı)
public class KiloAyar {
    private final SharedPreferences tercih;
    private final String on;

    public KiloAyar(Context c, int kullaniciId) {
        tercih = c.getApplicationContext().getSharedPreferences("kilo_ayar", Context.MODE_PRIVATE);
        on = "k" + kullaniciId + "_";
    }

    public boolean hatirlatici() { return tercih.getBoolean(on + "acik", false); }
    public void hatirlaticiYaz(boolean v) { tercih.edit().putBoolean(on + "acik", v).apply(); }

    // false: haftada bir (varsayılan), true: her gün
    public boolean gunluk() { return tercih.getBoolean(on + "gunluk", false); }
    public void gunlukYaz(boolean v) { tercih.edit().putBoolean(on + "gunluk", v).apply(); }

    // Calendar.MONDAY gibi (varsayılan pazartesi)
    public int gun() { return tercih.getInt(on + "gun", Calendar.MONDAY); }
    public void gunYaz(int v) { tercih.edit().putInt(on + "gun", v).apply(); }

    public int saat() { return tercih.getInt(on + "saat", 9); }
    public int dakika() { return tercih.getInt(on + "dakika", 0); }
    public void saatYaz(int s, int d) { tercih.edit().putInt(on + "saat", s).putInt(on + "dakika", d).apply(); }
}
