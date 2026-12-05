package com.example.kaloritakipuygulamasi.su;

import android.content.Context;
import android.content.SharedPreferences;

// Su hedefi ve hatırlatıcı ayarları (her kullanıcı için ayrı saklanır)
public class SuAyar {
    public static final int HEDEF_MIN = 4, HEDEF_MAX = 20;

    private final SharedPreferences tercih;
    private final String on;

    public SuAyar(Context c, int kullaniciId) {
        tercih = c.getApplicationContext().getSharedPreferences("su_ayar", Context.MODE_PRIVATE);
        on = "k" + kullaniciId + "_";
    }

    public int hedef() { return tercih.getInt(on + "hedef", 8); }
    public void hedefYaz(int v) { tercih.edit().putInt(on + "hedef", Math.max(HEDEF_MIN, Math.min(HEDEF_MAX, v))).apply(); }

    public boolean hatirlatici() { return tercih.getBoolean(on + "acik", false); }
    public void hatirlaticiYaz(boolean v) { tercih.edit().putBoolean(on + "acik", v).apply(); }

    // kaç saatte bir: 1, 2 veya 3
    public int aralik() { return tercih.getInt(on + "aralik", 2); }
    public void aralikYaz(int v) { tercih.edit().putInt(on + "aralik", v).apply(); }

    public int baslangic() { return tercih.getInt(on + "bas", 8); }
    public void baslangicYaz(int v) { tercih.edit().putInt(on + "bas", v).apply(); }

    public int bitis() { return tercih.getInt(on + "bit", 22); }
    public void bitisYaz(int v) { tercih.edit().putInt(on + "bit", v).apply(); }
}
