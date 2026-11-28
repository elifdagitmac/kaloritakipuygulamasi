package com.example.kaloritakipuygulamasi.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.model.Besin;
import com.example.kaloritakipuygulamasi.model.Icecek;
import com.example.kaloritakipuygulamasi.model.Yiyecek;

import java.util.ArrayList;
import java.util.List;

// Hazır besin tablosunu okur / yazar (Depo arayüzünü uygular)
public class BesinDeposu implements Depo<Besin> {
    private final VeriTabani vt;

    public BesinDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    @Override
    public long ekle(Besin b) {
        ContentValues cv = new ContentValues();
        cv.put("ad", b.getAd());
        cv.put("tur", b.getTur());
        cv.put("porsiyon", b.getPorsiyon());
        cv.put("kalori100", b.getKalori100());
        return vt.getWritableDatabase().insert(VeriTabani.TABLO_BESIN, null, cv);
    }

    @Override
    public int sil(int id) {
        return vt.getWritableDatabase().delete(VeriTabani.TABLO_BESIN, "id=?",
                new String[]{String.valueOf(id)});
    }

    @Override
    public List<Besin> tumu() {
        List<Besin> liste = new ArrayList<>();
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_BESIN, null, null, null, null, null, "ad");
        while (c.moveToNext()) {
            int id = c.getInt(c.getColumnIndexOrThrow("id"));
            String ad = c.getString(c.getColumnIndexOrThrow("ad"));
            String tur = c.getString(c.getColumnIndexOrThrow("tur"));
            int porsiyon = c.getInt(c.getColumnIndexOrThrow("porsiyon"));
            int kal = c.getInt(c.getColumnIndexOrThrow("kalori100"));
            if (tur.equals("Icecek")) {
                liste.add(new Icecek(id, ad, porsiyon, kal));
            } else {
                liste.add(new Yiyecek(id, ad, porsiyon, kal));
            }
        }
        c.close();
        return liste;
    }
}
