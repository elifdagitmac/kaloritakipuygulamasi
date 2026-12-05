package com.example.kaloritakipuygulamasi.oneri;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.kaloritakipuygulamasi.db.VeriTabani;

import java.util.Random;

// Kalan kaloriye ve günün saatine göre yemek önerir.
// "Başka bir şey öner" için kullanıcı başına günde 5 hak vardır.
public class OneriMotoru {
    public static final int GUNLUK_HAK = 5;

    // Önerilen tek bir besin
    public static class Oneri {
        public final int besinId;
        public final String ad;        // uygulama dilindeki ad
        public final int porsiyon;     // 1 porsiyon kaç g / ml
        public final int kalori;       // 1 porsiyonun kalorisi
        public final String birim;     // "g" veya "ml"
        public final int hedefKalori;  // bu öğün için hedeflenen yaklaşık kalori

        Oneri(int besinId, String ad, int porsiyon, int kalori, String birim, int hedefKalori) {
            this.besinId = besinId;
            this.ad = ad;
            this.porsiyon = porsiyon;
            this.kalori = kalori;
            this.birim = birim;
            this.hedefKalori = hedefKalori;
        }
    }

    // Günün saatine göre öğün türü (cihazın yerel saati)
    public static final int KAHVALTI = 0, OGLE = 1, AKSAM = 2, ARA_OGUN = 3;

    public static int ogunTuru(int saat) {
        if (saat < 5) return ARA_OGUN;
        if (saat < 11) return KAHVALTI;
        if (saat < 16) return OGLE;
        if (saat < 22) return AKSAM;
        return ARA_OGUN;
    }

    // Öğün için uygun saat aralığı (dakika): ülkelerin yeme alışkanlıklarına göre {başlangıç, bitiş}
    private static int[] saatAraligi(int tur, String dil) {
        switch (dil) {
            case "es": return tur == KAHVALTI ? new int[]{480, 600} : tur == OGLE ? new int[]{840, 930} : new int[]{1260, 1320};
            case "fr": return tur == KAHVALTI ? new int[]{450, 540} : tur == OGLE ? new int[]{720, 810} : new int[]{1170, 1230};
            case "de": case "en": return tur == KAHVALTI ? new int[]{420, 540} : tur == OGLE ? new int[]{720, 810} : new int[]{1080, 1170};
            default:   return tur == KAHVALTI ? new int[]{420, 570} : tur == OGLE ? new int[]{720, 840} : new int[]{1110, 1230};   // tr
        }
    }

    // Önerilen yeme saati (günün dakikası). Son öğünden en az 3 saat sonra, ülkenin alışılmış saatinde;
    // saat geçmişse "şimdi". Sadece öneridir, zorunlu değil.
    public static int onerilenSaatDk(int tur, String dil, int sonOgunDk, int simdiDk) {
        int oneri = simdiDk;
        if (tur != ARA_OGUN) {
            oneri = saatAraligi(tur, dil)[0];
            if (sonOgunDk >= 0) oneri = Math.max(oneri, sonOgunDk + 180);
        } else if (sonOgunDk >= 0) {
            oneri = Math.max(oneri, sonOgunDk + 120);
        }
        oneri = Math.max(oneri, simdiDk);
        oneri = (oneri + 4) / 5 * 5;   // 5 dakikaya yuvarla
        return Math.min(oneri, 23 * 60 + 55);
    }

    public static String saatYaz(int dk) {
        return String.format(java.util.Locale.US, "%02d:%02d", dk / 60, dk % 60);
    }

    private final VeriTabani vt;
    private final Random rastgele = new Random();

    public OneriMotoru(Context context) {
        vt = VeriTabani.al(context);
    }

    // Bugün kalan "başka bir şey öner" hakkı
    public int kalanHak(int kullaniciId, String tarih) {
        SQLiteDatabase db = vt.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT kullanilan FROM " + VeriTabani.TABLO_ONERI
                + " WHERE kullanici_id=? AND tarih=?", new String[]{String.valueOf(kullaniciId), tarih});
        int kullanilan = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return Math.max(0, GUNLUK_HAK - kullanilan);
    }

    // Bir hak harcar; hak yoksa false döner
    public boolean hakHarca(int kullaniciId, String tarih) {
        int kalan = kalanHak(kullaniciId, tarih);
        if (kalan <= 0) return false;
        SQLiteDatabase db = vt.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("kullanici_id", kullaniciId);
        cv.put("tarih", tarih);
        cv.put("kullanilan", GUNLUK_HAK - kalan + 1);
        db.insertWithOnConflict(VeriTabani.TABLO_ONERI, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        return true;
    }

    // Bu öğün için hedef kalori: günlük hedefin payı, ama kalan kaloriyi aşmaz
    public static int ogunHedefi(int gunlukHedef, int kalan, int tur) {
        double pay = tur == KAHVALTI ? 0.25 : tur == OGLE ? 0.35 : tur == AKSAM ? 0.30 : 0.08;
        int hedef = (int) Math.round(gunlukHedef * pay);
        if (kalan > 0 && kalan < hedef) hedef = kalan;
        if (kalan <= 0) hedef = Math.round(gunlukHedef * 0.06f);   // hedef dolduysa hafif bir şey
        return Math.max(hedef, 60);
    }

    // dil: "tr", "en", "de", "fr" veya "es". Bölgesel yemekler (%60) ile evrensel besinler (%40) karışır.
    public Oneri oner(int hedefKalori, int tur, String dil, int hariTutId) {
        return oner(hedefKalori, tur, dil, hariTutId, AMAC_KORU);
    }

    // Kullanıcının amacı: 0 kilo ver, 1 kilo koru, 2 kilo al, 3 yağ yak
    public static final int AMAC_VER = 0, AMAC_KORU = 1, AMAC_AL = 2, AMAC_YAK = 3;

    // Amaca göre besin yoğunluğu (100 g başına kcal) süzgeci; uygun besin bulunamazsa süzgeç kalkar
    private static String yogunlukSuzgeci(int amac) {
        switch (amac) {
            case AMAC_VER: return " AND kalori100 <= 150";
            case AMAC_YAK: return " AND kalori100 <= 200";
            case AMAC_AL:  return " AND kalori100 >= 180";
            default:       return "";
        }
    }

    public Oneri oner(int hedefKalori, int tur, String dil, int hariTutId, int amac) {
        // Kilo verme ve yağ yakmada ara öğünde tatlı önerilmez
        boolean hafif = amac == AMAC_VER || amac == AMAC_YAK;
        String kategoriler = tur == KAHVALTI ? "'K'" : tur == ARA_OGUN ? (hafif ? "'S'" : "'S','T'") : "'A'";
        if (hedefKalori <= 0) hedefKalori = 200;
        boolean bolgesel = rastgele.nextInt(100) < 60;
        String[] bolgeSirasi = bolgesel ? new String[]{dil, "ev", null} : new String[]{"ev", dil, null};
        double[][] araliklar = {{0.55, 1.15}, {0.35, 1.5}, {0.15, 2.5}};

        // Önce amaca uygun yoğunlukta ara, bulunamazsa süzgeçsiz ara
        String[] suzgecler = {yogunlukSuzgeci(amac), ""};
        for (String suzgec : suzgecler) {
            for (double[] aralik : araliklar) {
                for (String bolge : bolgeSirasi) {
                    Oneri o = ara(kategoriler, bolge, (int) (hedefKalori * aralik[0]),
                            (int) (hedefKalori * aralik[1]), hedefKalori, dil, hariTutId, suzgec);
                    if (o != null) return o;
                }
            }
            if (suzgec.isEmpty()) break;
        }
        return null;
    }

    private Oneri ara(String kategoriler, String bolge, int en, int fazla, int hedef, String dil, int hariTutId, String suzgec) {
        SQLiteDatabase db = vt.getReadableDatabase();
        // Sayılar doğrudan yazılır (bağlanan parametreler metin sayıldığı için kıyaslama bozulur)
        String sql = "SELECT id, ad, tur, porsiyon, kalori100 FROM " + VeriTabani.TABLO_BESIN
                + " WHERE kategori IN (" + kategoriler + ")"
                + " AND (porsiyon * kalori100 / 100) BETWEEN " + en + " AND " + fazla
                + " AND id <> " + hariTutId
                + suzgec
                + (bolge != null ? " AND bolge = ?" : "")
                + " ORDER BY RANDOM() LIMIT 1";
        Cursor c = db.rawQuery(sql, bolge != null ? new String[]{bolge} : null);
        Oneri sonuc = null;
        if (c.moveToFirst()) {
            int id = c.getInt(0);
            String ad = c.getString(1);
            int porsiyon = c.getInt(3);
            int kal = c.getInt(4);
            sonuc = new Oneri(id, yerelAd(db, id, ad, dil), porsiyon,
                    (int) Math.round(porsiyon * kal / 100.0),
                    c.getString(2).equals("Icecek") ? "ml" : "g", hedef);
        }
        c.close();
        return sonuc;
    }

    // Besinin uygulama dilindeki adı (yoksa İngilizce, o da yoksa asıl ad)
    private String yerelAd(SQLiteDatabase db, int id, String asil, String dil) {
        Cursor c = db.rawQuery("SELECT dil, ad FROM " + VeriTabani.TABLO_ISIM + " WHERE besin_id=?",
                new String[]{String.valueOf(id)});
        String istenen = null, ingilizce = null;
        while (c.moveToNext()) {
            String d = c.getString(0);
            if (d.equals(dil)) istenen = c.getString(1);
            else if (d.equals("en")) ingilizce = c.getString(1);
        }
        c.close();
        if (istenen != null) return istenen;
        if (ingilizce != null) return ingilizce;
        return asil;
    }

    // Uygulama dili destekleniyorsa onu, değilse "en" döndürür
    public static String desteklenenDil(String d) {
        switch (d) {
            case "tr": case "en": case "de": case "fr": case "es": return d;
            default: return "en";
        }
    }

    // Kategorisi olan besin sayısı (hata ayıklama için)
    public int kategoriliSayi() {
        Cursor c = vt.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + VeriTabani.TABLO_BESIN
                + " WHERE kategori IS NOT NULL", null);
        int n = c.moveToFirst() ? c.getInt(0) : -1;
        c.close();
        return n;
    }
}
