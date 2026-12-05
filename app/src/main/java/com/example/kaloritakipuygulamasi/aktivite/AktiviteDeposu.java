package com.example.kaloritakipuygulamasi.aktivite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.db.VeriTabani;

import java.util.ArrayList;
import java.util.List;

// "Yaptım" denilen aktiviteler veritabanında saklanır (yemek kalorisinden ayrı tutulur)
public class AktiviteDeposu {
    public static class Kayit {
        public final int kod;
        public final int sureDk;
        public final int kalori;

        Kayit(int kod, int sureDk, int kalori) {
            this.kod = kod;
            this.sureDk = sureDk;
            this.kalori = kalori;
        }
    }

    private final VeriTabani vt;

    public AktiviteDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    public void ekle(int kullaniciId, String tarih, int kod, int sureDk, int kalori) {
        ContentValues cv = new ContentValues();
        cv.put("kullanici_id", kullaniciId);
        cv.put("tarih", tarih);
        cv.put("aktivite_kodu", kod);
        cv.put("sure_dk", sureDk);
        cv.put("kalori", kalori);
        vt.getWritableDatabase().insert(VeriTabani.TABLO_AKTIVITE, null, cv);
    }

    public List<Kayit> gununKayitlari(int kullaniciId, String tarih) {
        List<Kayit> liste = new ArrayList<>();
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_AKTIVITE, null, "kullanici_id=? AND tarih=?",
                new String[]{String.valueOf(kullaniciId), tarih}, null, null, "id ASC");
        while (c.moveToNext()) {
            liste.add(new Kayit(c.getInt(c.getColumnIndexOrThrow("aktivite_kodu")),
                    c.getInt(c.getColumnIndexOrThrow("sure_dk")),
                    c.getInt(c.getColumnIndexOrThrow("kalori"))));
        }
        c.close();
        return liste;
    }
}
