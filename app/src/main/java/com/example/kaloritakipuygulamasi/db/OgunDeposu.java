package com.example.kaloritakipuygulamasi.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

// Öğünleri ve satırlarını kaydeder, okur, siler (Depo arayüzünü uygular)
public class OgunDeposu implements Depo<Ogun> {
    private final VeriTabani vt;

    public OgunDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    // Öğünü ve tüm satırlarını tek işlemde (transaction) kaydeder
    @Override
    public long ekle(Ogun o) {
        SQLiteDatabase db = vt.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cv = new ContentValues();
            cv.put("tarih", o.getTarih());
            cv.put("saat", o.getSaat());
            cv.put("foto_yolu", o.getFotoYolu());
            long ogunId = db.insert(VeriTabani.TABLO_OGUN, null, cv);

            for (OgunKalemi k : o.getKalemler()) {
                ContentValues kv = new ContentValues();
                kv.put("ogun_id", ogunId);
                kv.put("besin_ad", k.getBesinAd());
                kv.put("girilen", k.getGirilen());
                kv.put("miktar", k.getMiktar());
                kv.put("birim", k.getBirim());
                kv.put("kalori", k.getKalori());
                db.insert(VeriTabani.TABLO_KALEM, null, kv);
            }
            db.setTransactionSuccessful();
            return ogunId;
        } finally {
            db.endTransaction();
        }
    }

    // Öğünü siler. Satırlar otomatik silinir (ON DELETE CASCADE). Fotoğraf dosyası da silinir.
    @Override
    public int sil(int id) {
        SQLiteDatabase db = vt.getWritableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_OGUN, new String[]{"foto_yolu"}, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        if (c.moveToFirst() && !c.isNull(0)) {
            new File(c.getString(0)).delete();
        }
        c.close();
        return db.delete(VeriTabani.TABLO_OGUN, "id=?", new String[]{String.valueOf(id)});
    }

    @Override
    public List<Ogun> tumu() {
        return liste(null, null);
    }

    // İki tarih arasındaki öğünler (tarihler dahil, yyyy-MM-dd)
    public List<Ogun> tarihAraligi(String baslangic, String bitis) {
        return liste("tarih >= ? AND tarih <= ?", new String[]{baslangic, bitis});
    }

    private List<Ogun> liste(String where, String[] args) {
        List<Ogun> sonuc = new ArrayList<>();
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_OGUN, null, where, args, null, null,
                "tarih DESC, saat DESC");
        while (c.moveToNext()) {
            int id = c.getInt(c.getColumnIndexOrThrow("id"));
            String tarih = c.getString(c.getColumnIndexOrThrow("tarih"));
            String saat = c.getString(c.getColumnIndexOrThrow("saat"));
            int fotoIndex = c.getColumnIndexOrThrow("foto_yolu");
            String foto = c.isNull(fotoIndex) ? null : c.getString(fotoIndex);
            Ogun ogun = new Ogun(id, tarih, saat, foto);

            Cursor k = db.query(VeriTabani.TABLO_KALEM, null, "ogun_id=?",
                    new String[]{String.valueOf(id)}, null, null, "id");
            while (k.moveToNext()) {
                ogun.kalemEkle(new OgunKalemi(
                        k.getInt(k.getColumnIndexOrThrow("id")),
                        k.getString(k.getColumnIndexOrThrow("besin_ad")),
                        k.getString(k.getColumnIndexOrThrow("girilen")),
                        k.getInt(k.getColumnIndexOrThrow("miktar")),
                        k.getString(k.getColumnIndexOrThrow("birim")),
                        k.getInt(k.getColumnIndexOrThrow("kalori"))));
            }
            k.close();
            sonuc.add(ogun);
        }
        c.close();
        return sonuc;
    }
}
