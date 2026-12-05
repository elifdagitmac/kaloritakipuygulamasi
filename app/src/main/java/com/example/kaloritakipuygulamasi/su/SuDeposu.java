package com.example.kaloritakipuygulamasi.su;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.db.VeriTabani;

// Günlük içilen bardak sayısı (kullanıcı + tarih başına tek satır)
public class SuDeposu {
    private final VeriTabani vt;

    public SuDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    public int bardak(int kullaniciId, String tarih) {
        Cursor c = vt.getReadableDatabase().query(VeriTabani.TABLO_SU, new String[]{"bardak"},
                "kullanici_id=? AND tarih=?", new String[]{String.valueOf(kullaniciId), tarih},
                null, null, null);
        int sonuc = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return sonuc;
    }

    // fark: +1 bir bardak ekler, -1 geri alır (0'ın altına inmez)
    public int degistir(int kullaniciId, String tarih, int fark) {
        int yeni = Math.max(0, bardak(kullaniciId, tarih) + fark);
        SQLiteDatabase db = vt.getWritableDatabase();
        db.execSQL("INSERT OR REPLACE INTO " + VeriTabani.TABLO_SU
                        + " (kullanici_id, tarih, bardak) VALUES (?, ?, ?)",
                new Object[]{kullaniciId, tarih, yeni});
        return yeni;
    }
}
