package com.example.kaloritakipuygulamasi.uyelik;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.db.VeriTabani;

// Beden bilgileri "profil" tablosunda, sağlık bilgileri ayrı "saglik" tablosunda saklanır
public class ProfilDeposu {
    private final VeriTabani vt;

    public ProfilDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    // Kayıt yoksa null
    public Profil bul(int kullaniciId) {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_PROFIL, null, "kullanici_id=?",
                new String[]{String.valueOf(kullaniciId)}, null, null, null);
        if (!c.moveToFirst()) {
            c.close();
            return null;
        }
        Profil p = new Profil();
        p.yas = c.getInt(c.getColumnIndexOrThrow("yas"));
        p.cinsiyet = c.getInt(c.getColumnIndexOrThrow("cinsiyet"));
        p.boy = c.getInt(c.getColumnIndexOrThrow("boy_cm"));
        p.kilo = c.getDouble(c.getColumnIndexOrThrow("kilo_kg"));
        p.aktivite = c.getInt(c.getColumnIndexOrThrow("aktivite"));
        p.amac = c.getInt(c.getColumnIndexOrThrow("amac"));
        c.close();

        Cursor s = db.query(VeriTabani.TABLO_SAGLIK, null, "kullanici_id=?",
                new String[]{String.valueOf(kullaniciId)}, null, null, null);
        if (s.moveToFirst()) {
            p.rahatsizliklar = s.getString(s.getColumnIndexOrThrow("rahatsizliklar"));
            p.ilac = s.getString(s.getColumnIndexOrThrow("ilac"));
        }
        s.close();
        return p;
    }

    public void kaydet(int kullaniciId, Profil p) {
        SQLiteDatabase db = vt.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("kullanici_id", kullaniciId);
            cv.put("yas", p.yas);
            cv.put("cinsiyet", p.cinsiyet);
            cv.put("boy_cm", p.boy);
            cv.put("kilo_kg", p.kilo);
            cv.put("aktivite", p.aktivite);
            cv.put("amac", p.amac);
            db.insertWithOnConflict(VeriTabani.TABLO_PROFIL, null, cv, SQLiteDatabase.CONFLICT_REPLACE);

            ContentValues sv = new ContentValues();
            sv.put("kullanici_id", kullaniciId);
            sv.put("rahatsizliklar", p.rahatsizliklar);
            sv.put("ilac", p.ilac);
            db.insertWithOnConflict(VeriTabani.TABLO_SAGLIK, null, sv, SQLiteDatabase.CONFLICT_REPLACE);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
