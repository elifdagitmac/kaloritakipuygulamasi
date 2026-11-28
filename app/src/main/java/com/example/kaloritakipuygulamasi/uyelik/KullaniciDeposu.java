package com.example.kaloritakipuygulamasi.uyelik;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.db.VeriTabani;

// Kullanıcı kayıt, giriş ve şifre yenileme işlemleri (şifreler hash olarak saklanır)
public class KullaniciDeposu {
    private final VeriTabani vt;

    public KullaniciDeposu(Context context) {
        vt = VeriTabani.al(context);
    }

    private static String epostaDuzenle(String eposta) {
        return eposta.trim().toLowerCase(java.util.Locale.ROOT);
    }

    public boolean epostaVarMi(String eposta) {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_KULLANICI, new String[]{"id"}, "eposta=?",
                new String[]{epostaDuzenle(eposta)}, null, null, null);
        boolean var = c.moveToFirst();
        c.close();
        return var;
    }

    // Kayıt başarılıysa kullanıcı numarasını, e-posta zaten varsa -1 döndürür
    public long kayitOl(String ad, String eposta, String ulkeKodu, String telefon,
                        String sifre, int soruNo, String cevap) {
        if (epostaVarMi(eposta)) return -1;

        String sifreTuz = Guvenlik.yeniTuz();
        String cevapTuz = Guvenlik.yeniTuz();

        ContentValues cv = new ContentValues();
        cv.put("ad", ad.trim());
        cv.put("eposta", epostaDuzenle(eposta));
        cv.put("ulke_kodu", ulkeKodu);
        cv.put("telefon", telefon);
        cv.put("sifre_tuz", sifreTuz);
        cv.put("sifre_ozet", Guvenlik.ozet(sifre, sifreTuz));
        cv.put("soru_no", soruNo);
        cv.put("cevap_tuz", cevapTuz);
        cv.put("cevap_ozet", Guvenlik.ozet(Guvenlik.cevabiDuzenle(cevap), cevapTuz));
        return vt.getWritableDatabase().insert(VeriTabani.TABLO_KULLANICI, null, cv);
    }

    // E-posta ve şifre doğruysa kullanıcıyı döndürür, değilse null
    public Kullanici girisYap(String eposta, String sifre) {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_KULLANICI, null, "eposta=?",
                new String[]{epostaDuzenle(eposta)}, null, null, null);
        Kullanici sonuc = null;
        if (c.moveToFirst()) {
            String tuz = c.getString(c.getColumnIndexOrThrow("sifre_tuz"));
            String ozet = c.getString(c.getColumnIndexOrThrow("sifre_ozet"));
            if (Guvenlik.dogrula(sifre, tuz, ozet)) {
                sonuc = kullaniciOku(c);
            }
        }
        c.close();
        return sonuc;
    }

    // Şifremi unuttum 1. adım: e-posta ve telefon eşleşiyorsa güvenlik sorusunun numarasını verir, değilse -1
    public int guvenlikSorusuNo(String eposta, String ulkeKodu, String telefon) {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_KULLANICI, null,
                "eposta=? AND ulke_kodu=? AND telefon=?",
                new String[]{epostaDuzenle(eposta), ulkeKodu, telefon}, null, null, null);
        int no = -1;
        if (c.moveToFirst()) {
            no = c.getInt(c.getColumnIndexOrThrow("soru_no"));
        }
        c.close();
        return no;
    }

    // Şifremi unuttum 2. adım: güvenlik cevabı doğruysa yeni şifreyi kaydeder
    public boolean sifreyiYenile(String eposta, String cevap, String yeniSifre) {
        SQLiteDatabase db = vt.getWritableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_KULLANICI, null, "eposta=?",
                new String[]{epostaDuzenle(eposta)}, null, null, null);
        boolean basarili = false;
        if (c.moveToFirst()) {
            String cevapTuz = c.getString(c.getColumnIndexOrThrow("cevap_tuz"));
            String cevapOzet = c.getString(c.getColumnIndexOrThrow("cevap_ozet"));
            if (Guvenlik.dogrula(Guvenlik.cevabiDuzenle(cevap), cevapTuz, cevapOzet)) {
                String yeniTuz = Guvenlik.yeniTuz();
                ContentValues cv = new ContentValues();
                cv.put("sifre_tuz", yeniTuz);
                cv.put("sifre_ozet", Guvenlik.ozet(yeniSifre, yeniTuz));
                db.update(VeriTabani.TABLO_KULLANICI, cv, "eposta=?",
                        new String[]{epostaDuzenle(eposta)});
                basarili = true;
            }
        }
        c.close();
        return basarili;
    }

    public Kullanici bul(int id) {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.query(VeriTabani.TABLO_KULLANICI, null, "id=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Kullanici k = c.moveToFirst() ? kullaniciOku(c) : null;
        c.close();
        return k;
    }

    private Kullanici kullaniciOku(Cursor c) {
        return new Kullanici(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("ad")),
                c.getString(c.getColumnIndexOrThrow("eposta")),
                c.getString(c.getColumnIndexOrThrow("ulke_kodu")),
                c.getString(c.getColumnIndexOrThrow("telefon")));
    }
}
