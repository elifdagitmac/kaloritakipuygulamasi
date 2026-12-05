package com.example.kaloritakipuygulamasi.kilo;

import android.content.Context;
import android.database.Cursor;

import com.example.kaloritakipuygulamasi.db.VeriTabani;

import java.util.ArrayList;
import java.util.List;

// Tartı kayıtları: kullanıcı + tarih başına tek satır (aynı gün tekrar girilirse güncellenir)
public class KiloDeposu {
    public static class Kayit {
        public final String tarih;   // yyyy-MM-dd
        public final double kilo;

        Kayit(String tarih, double kilo) {
            this.tarih = tarih;
            this.kilo = kilo;
        }
    }

    private final VeriTabani vt;

    public KiloDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    public void ekle(int kullaniciId, String tarih, double kilo) {
        vt.getWritableDatabase().execSQL("INSERT OR REPLACE INTO " + VeriTabani.TABLO_KILO
                + " (kullanici_id, tarih, kilo) VALUES (?, ?, ?)", new Object[]{kullaniciId, tarih, kilo});
    }

    // Eskiden yeniye sıralı, en fazla "sinir" kayıt (son kayıtlar)
    public List<Kayit> son(int kullaniciId, int sinir) {
        List<Kayit> liste = new ArrayList<>();
        Cursor c = vt.getReadableDatabase().query(VeriTabani.TABLO_KILO, null, "kullanici_id=?",
                new String[]{String.valueOf(kullaniciId)}, null, null, "tarih DESC", String.valueOf(sinir));
        while (c.moveToNext()) {
            liste.add(0, new Kayit(c.getString(c.getColumnIndexOrThrow("tarih")),
                    c.getDouble(c.getColumnIndexOrThrow("kilo"))));
        }
        c.close();
        return liste;
    }

    public boolean buTarihteVarMi(int kullaniciId, String tarih) {
        Cursor c = vt.getReadableDatabase().query(VeriTabani.TABLO_KILO, new String[]{"kilo"},
                "kullanici_id=? AND tarih=?", new String[]{String.valueOf(kullaniciId), tarih}, null, null, null);
        boolean var = c.moveToFirst();
        c.close();
        return var;
    }
}
