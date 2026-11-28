package com.example.kaloritakipuygulamasi.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

// SQLite veritabanını ve 3 tabloyu oluşturur
public class VeriTabani extends SQLiteOpenHelper {
    public static final String TABLO_BESIN = "besin_tablo";
    public static final String TABLO_OGUN = "ogun";
    public static final String TABLO_KALEM = "ogun_kalemi";
    public static final String TABLO_KULLANICI = "kullanici";

    private static VeriTabani ornek;

    public static synchronized VeriTabani al(Context context) {
        if (ornek == null) {
            ornek = new VeriTabani(context.getApplicationContext());
        }
        return ornek;
    }

    private VeriTabani(Context context) {
        super(context, "kalori_takip.db", null, 4);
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
                + "kalori100 INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLO_OGUN + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "tarih TEXT NOT NULL, "
                + "saat TEXT NOT NULL, "
                + "foto_yolu TEXT)");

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
        baslangicBesinleri(db);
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

    @Override
    public void onUpgrade(SQLiteDatabase db, int eski, int yeni) {
        if (eski < 3) {
            // Çok eski sürüm: tabloları baştan kur
            db.execSQL("DROP TABLE IF EXISTS " + TABLO_KALEM);
            db.execSQL("DROP TABLE IF EXISTS " + TABLO_OGUN);
            db.execSQL("DROP TABLE IF EXISTS " + TABLO_BESIN);
            onCreate(db);
        } else if (eski < 4) {
            // 3 -> 4: eski öğünler ve besinler SİLİNMEZ, sadece kullanıcı tablosu eklenir
            kullaniciTablosunuOlustur(db);
        }
    }

    // Hazır besin tablosu: ad, tür, 1 porsiyon (g/ml), 100 g/ml başına kalori (yaklaşık değerler)
    private void baslangicBesinleri(SQLiteDatabase db) {
        String[][] besinler = {
                {"elma", "Yiyecek", "150", "52"},
                {"muz", "Yiyecek", "120", "89"},
                {"portakal", "Yiyecek", "130", "47"},
                {"üzüm", "Yiyecek", "100", "69"},
                {"çilek", "Yiyecek", "100", "32"},
                {"karpuz", "Yiyecek", "200", "30"},
                {"ekmek", "Yiyecek", "25", "265"},
                {"kepek ekmeği", "Yiyecek", "25", "247"},
                {"simit", "Yiyecek", "120", "290"},
                {"yumurta", "Yiyecek", "50", "155"},
                {"beyaz peynir", "Yiyecek", "30", "264"},
                {"kaşar", "Yiyecek", "30", "330"},
                {"zeytin", "Yiyecek", "10", "145"},
                {"bal", "Yiyecek", "15", "304"},
                {"tereyağı", "Yiyecek", "10", "717"},
                {"pilav", "Yiyecek", "150", "130"},
                {"makarna", "Yiyecek", "150", "158"},
                {"bulgur pilavı", "Yiyecek", "150", "83"},
                {"tavuk", "Yiyecek", "100", "165"},
                {"köfte", "Yiyecek", "100", "230"},
                {"balık", "Yiyecek", "120", "140"},
                {"patates", "Yiyecek", "150", "77"},
                {"patates kızartması", "Yiyecek", "150", "312"},
                {"domates", "Yiyecek", "100", "18"},
                {"salatalık", "Yiyecek", "100", "15"},
                {"mercimek çorbası", "Yiyecek", "250", "55"},
                {"çikolata", "Yiyecek", "25", "535"},
                {"lahmacun", "Yiyecek", "130", "230"},
                {"pizza", "Yiyecek", "100", "270"},
                {"hamburger", "Yiyecek", "200", "250"},
                {"fındık", "Yiyecek", "30", "628"},
                {"badem", "Yiyecek", "30", "579"},
                {"ceviz", "Yiyecek", "30", "654"},
                {"leblebi", "Yiyecek", "30", "364"},
                {"kuru fasulye", "Yiyecek", "250", "120"},
                {"nohut", "Yiyecek", "250", "140"},
                {"iskender", "Yiyecek", "300", "190"},
                {"döner", "Yiyecek", "150", "230"},
                {"tavuk döner", "Yiyecek", "150", "190"},
                {"adana kebap", "Yiyecek", "150", "250"},
                {"pide", "Yiyecek", "200", "250"},
                {"börek", "Yiyecek", "100", "290"},
                {"mantı", "Yiyecek", "200", "200"},
                {"menemen", "Yiyecek", "200", "110"},
                {"omlet", "Yiyecek", "100", "154"},
                {"sucuk", "Yiyecek", "30", "450"},
                {"dolma", "Yiyecek", "150", "130"},
                {"karnıyarık", "Yiyecek", "250", "130"},
                {"tost", "Yiyecek", "120", "270"},
                {"salata", "Yiyecek", "150", "30"},
                {"yoğurt", "Yiyecek", "150", "61"},
                {"cacık", "Yiyecek", "150", "50"},
                {"tarhana çorbası", "Yiyecek", "250", "45"},
                {"domates çorbası", "Yiyecek", "250", "40"},
                {"ezogelin çorbası", "Yiyecek", "250", "60"},
                {"sütlaç", "Yiyecek", "150", "130"},
                {"baklava", "Yiyecek", "50", "430"},
                {"kek", "Yiyecek", "60", "420"},
                {"bisküvi", "Yiyecek", "30", "450"},
                {"cips", "Yiyecek", "30", "536"},
                {"dondurma", "Yiyecek", "100", "207"},
                {"şeftali", "Yiyecek", "150", "39"},
                {"armut", "Yiyecek", "150", "57"},
                {"kavun", "Yiyecek", "200", "34"},
                {"mandalina", "Yiyecek", "80", "53"},
                {"kivi", "Yiyecek", "70", "61"},
                {"kiraz", "Yiyecek", "100", "63"},
                {"havuç", "Yiyecek", "80", "41"},
                {"mısır", "Yiyecek", "150", "96"},
                {"avokado", "Yiyecek", "100", "160"},
                {"zeytinyağı", "Yiyecek", "10", "884"},
                {"reçel", "Yiyecek", "20", "250"},
                {"fıstık ezmesi", "Yiyecek", "15", "588"},
                {"limonata", "Icecek", "200", "40"},
                {"gazoz", "Icecek", "330", "40"},
                {"şalgam", "Icecek", "200", "10"},
                {"bira", "Icecek", "330", "43"},
                {"süt", "Icecek", "200", "42"},
                {"ayran", "Icecek", "200", "36"},
                {"çay", "Icecek", "100", "1"},
                {"kahve", "Icecek", "60", "2"},
                {"kola", "Icecek", "330", "42"},
                {"meyve suyu", "Icecek", "200", "45"},
                {"su", "Icecek", "200", "0"}
        };
        for (String[] b : besinler) {
            ContentValues cv = new ContentValues();
            cv.put("ad", b[0]);
            cv.put("tur", b[1]);
            cv.put("porsiyon", Integer.parseInt(b[2]));
            cv.put("kalori100", Integer.parseInt(b[3]));
            db.insert(TABLO_BESIN, null, cv);
        }
    }
}
