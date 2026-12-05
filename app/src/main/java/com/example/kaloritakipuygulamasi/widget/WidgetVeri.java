package com.example.kaloritakipuygulamasi.widget;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;

import com.example.kaloritakipuygulamasi.TemelActivity;
import com.example.kaloritakipuygulamasi.db.BesinDeposu;
import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.db.VeriTabani;
import com.example.kaloritakipuygulamasi.hesap.KaloriHesaplayici;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.uyelik.KaloriHedefi;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Widgetlerin ortak veri işleri: günlük hedef, bugünkü toplam, haftalık toplamlar, sık yenenler
public final class WidgetVeri {
    private WidgetVeri() {}

    public static String bugun() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static int hedef(Context c, int kid) {
        Profil p = new ProfilDeposu(c).bul(kid);
        return p == null ? TemelActivity.GUNLUK_HEDEF : KaloriHedefi.hesapla(p);
    }

    public static int bugunToplam(Context c) {
        String bugun = bugun();
        int toplam = 0;
        for (Ogun o : new OgunDeposu(c).tarihAraligi(bugun, bugun)) toplam += o.toplamKalori();
        return toplam;
    }

    // Son 7 günün toplamı (eskiden yeniye); etiketler kısa gün adlarıdır
    public static int[] hafta(Context c, String[] etiketler) {
        SimpleDateFormat anahtar = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat kisa = new SimpleDateFormat("EEE", Locale.getDefault());
        Calendar bas = Calendar.getInstance();
        bas.add(Calendar.DAY_OF_YEAR, -6);
        List<Ogun> liste = new OgunDeposu(c).tarihAraligi(anahtar.format(bas.getTime()), bugun());
        int[] degerler = new int[7];
        Calendar gun = (Calendar) bas.clone();
        for (int i = 0; i < 7; i++) {
            String tarih = anahtar.format(gun.getTime());
            for (Ogun o : liste) {
                if (o.getTarih().equals(tarih)) degerler[i] += o.toplamKalori();
            }
            String ad = kisa.format(gun.getTime());
            etiketler[i] = ad.length() > 3 ? ad.substring(0, 3) : ad;
            gun.add(Calendar.DAY_OF_YEAR, 1);
        }
        return degerler;
    }

    // En sık yenen, besin tablosunda bulunan en fazla "n" besin adı
    public static List<String> sikYenenler(Context c, int kid, int n) {
        List<String> sonuc = new ArrayList<>();
        KaloriHesaplayici hesap = new KaloriHesaplayici(new BesinDeposu(c).tumuIsimlerle());
        Cursor cur = VeriTabani.al(c).getReadableDatabase().rawQuery(
                "SELECT k.besin_ad, COUNT(*) AS adet FROM " + VeriTabani.TABLO_KALEM + " k JOIN "
                        + VeriTabani.TABLO_OGUN + " o ON o.id = k.ogun_id WHERE o.kullanici_id = ? "
                        + "GROUP BY k.besin_ad ORDER BY adet DESC LIMIT 12",
                new String[]{String.valueOf(kid)});
        while (cur.moveToNext() && sonuc.size() < n) {
            String ad = cur.getString(0);
            if (hesap.hesapla("1 " + ad).getBulunamayanlar().isEmpty()) sonuc.add(ad);
        }
        cur.close();
        return sonuc;
    }

    public static PendingIntent ekranAc(Context c, Class<?> hedef, int kod) {
        Intent i = new Intent(c, hedef).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(c, kod, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    public static PendingIntent yayin(Context c, Class<?> alici, String eylem, int kod, String ad) {
        Intent i = new Intent(c, alici).setAction(eylem);
        if (ad != null) i.putExtra("ad", ad);
        return PendingIntent.getBroadcast(c, kod, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    public static boolean girisVar(Context c) {
        return Oturum.girisVarMi(c);
    }
}
