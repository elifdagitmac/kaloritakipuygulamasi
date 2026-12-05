package com.example.kaloritakipuygulamasi.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.kaloritakipuygulamasi.R;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

// SQLite veritabanını ve 3 tabloyu oluşturur
public class VeriTabani extends SQLiteOpenHelper {
    public static final String TABLO_BESIN = "besin_tablo";
    public static final String TABLO_OGUN = "ogun";
    public static final String TABLO_KALEM = "ogun_kalemi";
    public static final String TABLO_KULLANICI = "kullanici";
    public static final String TABLO_PROFIL = "profil";
    public static final String TABLO_SAGLIK = "saglik";
    public static final String TABLO_ISIM = "besin_isim";
    public static final String TABLO_ONERI = "oneri_hak";
    public static final String TABLO_AKTIVITE = "aktivite_kaydi";
    public static final String TABLO_SU = "su_kaydi";
    public static final String TABLO_KILO = "kilo_kaydi";

    private final Context baglam;

    private static VeriTabani ornek;

    public static synchronized VeriTabani al(Context context) {
        if (ornek == null) {
            ornek = new VeriTabani(context.getApplicationContext());
        }
        return ornek;
    }

    private VeriTabani(Context context) {
        super(context, "kalori_takip.db", null, 13);
        baglam = context;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLO_BESIN + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ad TEXT NOT NULL UNIQUE, "
                + "tur TEXT NOT NULL, "
                + "porsiyon INTEGER NOT NULL, "
                + "kalori100 INTEGER NOT NULL, "
                + "bolge TEXT, "
                + "kategori TEXT)");

        db.execSQL("CREATE TABLE " + TABLO_OGUN + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tarih TEXT NOT NULL, "
                + "saat TEXT NOT NULL, "
                + "foto_yolu TEXT, "
                + "kullanici_id INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLO_KALEM + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ogun_id INTEGER NOT NULL, "
                + "besin_ad TEXT NOT NULL, "
                + "girilen TEXT NOT NULL, "
                + "miktar INTEGER NOT NULL, "
                + "birim TEXT NOT NULL, "
                + "kalori INTEGER NOT NULL, "
                + "FOREIGN KEY (ogun_id) REFERENCES " + TABLO_OGUN + "(id) ON DELETE CASCADE)");

        kullaniciTablosunuOlustur(db);
        profilTablolariniOlustur(db);
        oneriTablolariniOlustur(db);
        aktiviteTablosunuOlustur(db);
        suTablosunuOlustur(db);
        kiloTablosunuOlustur(db);
        besinleriYukle(db);
    }

    // Üyelik tablosu: şifre ve güvenlik cevabı düz yazı DEĞİL, tuzlu özet (hash) olarak saklanır
    private void kullaniciTablosunuOlustur(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_KULLANICI + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ad TEXT NOT NULL, "
                + "eposta TEXT NOT NULL UNIQUE, "
                + "ulke_kodu TEXT NOT NULL, "
                + "telefon TEXT NOT NULL, "
                + "sifre_tuz TEXT NOT NULL, "
                + "sifre_ozet TEXT NOT NULL, "
                + "soru_no INTEGER NOT NULL, "
                + "cevap_tuz TEXT NOT NULL, "
                + "cevap_ozet TEXT NOT NULL)");
    }

    // Beden bilgileri ve sağlık bilgileri birbirinden ayrı iki tabloda tutulur
    private void profilTablolariniOlustur(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_PROFIL + " ("
                + "kullanici_id INTEGER PRIMARY KEY, "
                + "yas INTEGER NOT NULL, "
                + "cinsiyet INTEGER NOT NULL, "
                + "boy_cm INTEGER NOT NULL, "
                + "kilo_kg REAL NOT NULL, "
                + "aktivite INTEGER NOT NULL, "
                + "amac INTEGER NOT NULL DEFAULT 1, "
                + "FOREIGN KEY (kullanici_id) REFERENCES " + TABLO_KULLANICI + "(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_SAGLIK + " ("
                + "kullanici_id INTEGER PRIMARY KEY, "
                + "rahatsizliklar TEXT NOT NULL DEFAULT '', "
                + "ilac TEXT NOT NULL DEFAULT '', "
                + "FOREIGN KEY (kullanici_id) REFERENCES " + TABLO_KULLANICI + "(id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int eski, int yeni) {
        if (eski < 3) {
            // Çok eski sürüm: tabloları baştan kur
            db.execSQL("DROP TABLE IF EXISTS " + TABLO_KALEM);
            db.execSQL("DROP TABLE IF EXISTS " + TABLO_OGUN);
            db.execSQL("DROP TABLE IF EXISTS " + TABLO_BESIN);
            onCreate(db);
            return;
        }
        if (eski < 4) {
            // 3 -> 4: eski öğünler ve besinler SİLİNMEZ, sadece kullanıcı tablosu eklenir
            kullaniciTablosunuOlustur(db);
        }
        if (eski < 5) {
            // 4 -> 5: öğünler kullanıcıya bağlanır; eski öğünler ilk kullanıcıya verilir (veri silinmez)
            db.execSQL("ALTER TABLE " + TABLO_OGUN + " ADD COLUMN kullanici_id INTEGER NOT NULL DEFAULT 0");
            db.execSQL("UPDATE " + TABLO_OGUN + " SET kullanici_id = "
                    + "COALESCE((SELECT MIN(id) FROM " + TABLO_KULLANICI + "), 0)");
            profilTablolariniOlustur(db);
        }
        if (eski < 6) {
            // 5 -> 6: besinlere bölge/kategori eklenir, 700 besinlik liste yüklenir (eski veriler silinmez)
            db.execSQL("ALTER TABLE " + TABLO_BESIN + " ADD COLUMN bolge TEXT");
            db.execSQL("ALTER TABLE " + TABLO_BESIN + " ADD COLUMN kategori TEXT");
            oneriTablolariniOlustur(db);
        }
        // 6 -> 7: liste (yeniden) yüklenir; aynı adlı besinler güncellenir, çift kayıt olmaz
        if (eski < 10 && !kolonVarMi(db, TABLO_PROFIL, "amac")) {
            // 9 -> 10: kullanıcının amacı (kilo ver / koru / al / yağ yak); mevcut profiller "koru" olur, veri silinmez
            db.execSQL("ALTER TABLE " + TABLO_PROFIL + " ADD COLUMN amac INTEGER NOT NULL DEFAULT 1");
        }
        if (eski < 11) {
            // 10 -> 11: yapılan aktiviteler (yeni tablo, eski veriye dokunulmaz)
            aktiviteTablosunuOlustur(db);
        }
        if (eski < 12) {
            // 11 -> 12: günlük su takibi (yeni tablo, eski veriye dokunulmaz)
            suTablosunuOlustur(db);
        }
        if (eski < 13) {
            // 12 -> 13: tartı kayıtları (yeni tablo, eski veriye dokunulmaz)
            kiloTablosunuOlustur(db);
        }
        besinleriYukle(db);
    }

    // Tartı kayıtları (günde en fazla bir kilo)
    private void kiloTablosunuOlustur(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_KILO + " ("
                + "kullanici_id INTEGER NOT NULL, "
                + "tarih TEXT NOT NULL, "
                + "kilo REAL NOT NULL, "
                + "PRIMARY KEY (kullanici_id, tarih))");
    }

    // Günlük içilen bardak sayısı
    private void suTablosunuOlustur(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_SU + " ("
                + "kullanici_id INTEGER NOT NULL, "
                + "tarih TEXT NOT NULL, "
                + "bardak INTEGER NOT NULL DEFAULT 0, "
                + "PRIMARY KEY (kullanici_id, tarih))");
    }

    // Kullanıcının "yaptım" dediği aktiviteler
    private void aktiviteTablosunuOlustur(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_AKTIVITE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "kullanici_id INTEGER NOT NULL, "
                + "tarih TEXT NOT NULL, "
                + "aktivite_kodu INTEGER NOT NULL, "
                + "sure_dk INTEGER NOT NULL, "
                + "kalori INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_aktivite_gun ON " + TABLO_AKTIVITE + "(kullanici_id, tarih)");
    }

    private boolean kolonVarMi(SQLiteDatabase db, String tablo, String kolon) {
        Cursor c = db.rawQuery("PRAGMA table_info(" + tablo + ")", null);
        boolean var = false;
        while (c.moveToNext()) {
            if (kolon.equals(c.getString(1))) var = true;
        }
        c.close();
        return var;
    }

    // Çok dilli besin adları ve günlük "başka bir şey öner" hakkı
    private void oneriTablolariniOlustur(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_ISIM + " ("
                + "besin_id INTEGER NOT NULL, "
                + "dil TEXT NOT NULL, "
                + "ad TEXT NOT NULL, "
                + "FOREIGN KEY (besin_id) REFERENCES " + TABLO_BESIN + "(id) ON DELETE CASCADE)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_isim_besin ON " + TABLO_ISIM + "(besin_id)");
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLO_ONERI + " ("
                + "kullanici_id INTEGER NOT NULL, "
                + "tarih TEXT NOT NULL, "
                + "kullanilan INTEGER NOT NULL DEFAULT 0, "
                + "PRIMARY KEY (kullanici_id, tarih))");
    }

    // res/raw/besinler.txt dosyasını okuyup besin tablosuna yükler.
    // Satır: bolge|kategori|porsiyon|kcal100|tr|en|de|fr|es  (boş dil adı atlanır)
    // Aynı adlı besin varsa silinmez; bölge, kategori, porsiyon ve kalori güncellenir.
    private void besinleriYukle(SQLiteDatabase db) {
        String[] diller = {"tr", "en", "de", "fr", "es"};
        try (InputStream in = baglam.getResources().openRawResource(R.raw.besinler);
             BufferedReader okuyucu = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.isEmpty() || satir.charAt(0) == '#') continue;
                String[] p = satir.split("\\|", -1);
                if (p.length < 9) continue;
                String ad = null;
                for (int i = 4; i < 9 && ad == null; i++) {
                    if (!p[i].isEmpty()) ad = p[i];
                }
                if (ad == null) continue;

                String kategori = p[1];
                int besinId;
                Cursor c = db.rawQuery("SELECT id FROM " + TABLO_BESIN + " WHERE ad=?", new String[]{ad});
                if (c.moveToFirst()) {
                    besinId = c.getInt(0);
                    c.close();
                    ContentValues g = new ContentValues();
                    g.put("bolge", p[0]);
                    g.put("kategori", kategori);
                    g.put("porsiyon", Integer.parseInt(p[2]));
                    g.put("kalori100", Integer.parseInt(p[3]));
                    db.update(TABLO_BESIN, g, "id=?", new String[]{String.valueOf(besinId)});
                    db.delete(TABLO_ISIM, "besin_id=?", new String[]{String.valueOf(besinId)});
                } else {
                    c.close();
                    ContentValues cv = new ContentValues();
                    cv.put("ad", ad);
                    cv.put("tur", kategori.equals("I") ? "Icecek" : "Yiyecek");
                    cv.put("porsiyon", Integer.parseInt(p[2]));
                    cv.put("kalori100", Integer.parseInt(p[3]));
                    cv.put("bolge", p[0]);
                    cv.put("kategori", kategori);
                    besinId = (int) db.insert(TABLO_BESIN, null, cv);
                    if (besinId < 0) continue;
                }
                for (int i = 0; i < 5; i++) {
                    if (p[4 + i].isEmpty()) continue;
                    ContentValues iv = new ContentValues();
                    iv.put("besin_id", besinId);
                    iv.put("dil", diller[i]);
                    iv.put("ad", p[4 + i]);
                    db.insert(TABLO_ISIM, null, iv);
                }
            }
        } catch (Exception e) {
            // liste okunamazsa uygulama yine de açılır; mevcut besinler kalır
            Log.e("BESIN_YUKLE", "Besin listesi yuklenemedi", e);
        }
        Cursor say = db.rawQuery("SELECT COUNT(*) FROM " + TABLO_BESIN + " WHERE kategori IS NOT NULL", null);
        if (say.moveToFirst()) Log.i("BESIN_YUKLE", "kategorili besin sayisi: " + say.getInt(0));
        say.close();
    }
}
