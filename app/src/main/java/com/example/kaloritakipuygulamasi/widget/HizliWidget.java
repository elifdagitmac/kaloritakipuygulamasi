package com.example.kaloritakipuygulamasi.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.Toast;

import com.example.kaloritakipuygulamasi.GirisActivity;
import com.example.kaloritakipuygulamasi.HizliEkleActivity;
import com.example.kaloritakipuygulamasi.R;
import com.example.kaloritakipuygulamasi.db.BesinDeposu;
import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.hesap.HesapSonucu;
import com.example.kaloritakipuygulamasi.hesap.KaloriHesaplayici;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Widget 4: hızlı ekle. Yazı kutusu ve kamera düğmesi küçük bir pencere açar, sık yenenler tek dokunuşla eklenir.
public class HizliWidget extends AppWidgetProvider {
    static final String SIK = "com.example.kaloritakipuygulamasi.WIDGET_HIZLI_SIK";

    @Override
    public void onUpdate(Context c, AppWidgetManager am, int[] idler) {
        for (int id : idler) am.updateAppWidget(id, goruntu(c));
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        if (SIK.equals(intent.getAction()) && Oturum.girisVarMi(c)) {
            String ad = intent.getStringExtra("ad");
            if (ad == null) return;
            HesapSonucu sonuc = new KaloriHesaplayici(new BesinDeposu(c).tumuIsimlerle()).hesapla("1 " + ad);
            if (sonuc.getKalemler().isEmpty()) return;
            String saat = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
            Ogun ogun = new Ogun(0, WidgetVeri.bugun(), saat, null);
            for (OgunKalemi k : sonuc.getKalemler()) ogun.kalemEkle(k);
            new OgunDeposu(c).ekle(ogun);   // widgetleri de yeniler
            Toast.makeText(c, c.getString(R.string.w_eklendi, sonuc.toplamKalori()), Toast.LENGTH_SHORT).show();
        }
    }

    private static RemoteViews goruntu(Context c) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_hizli);
        boolean giris = Oturum.girisVarMi(c);
        Class<?> hedef = giris ? HizliEkleActivity.class : GirisActivity.class;
        rv.setOnClickPendingIntent(R.id.btnHYaz, WidgetVeri.ekranAc(c, hedef, 41));
        if (giris) {
            Intent kamera = new Intent(c, HizliEkleActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .putExtra("kamera", true);
            rv.setOnClickPendingIntent(R.id.btnHKamera, android.app.PendingIntent.getActivity(c, 42, kamera,
                    android.app.PendingIntent.FLAG_IMMUTABLE | android.app.PendingIntent.FLAG_UPDATE_CURRENT));
        } else {
            rv.setOnClickPendingIntent(R.id.btnHKamera, WidgetVeri.ekranAc(c, GirisActivity.class, 42));
        }

        int[] cipler = {R.id.chipH1, R.id.chipH2, R.id.chipH3};
        List<String> sik = giris ? WidgetVeri.sikYenenler(c, Oturum.kullaniciId(c), 3) : new java.util.ArrayList<>();
        for (int i = 0; i < cipler.length; i++) {
            if (i < sik.size()) {
                rv.setViewVisibility(cipler[i], View.VISIBLE);
                rv.setTextViewText(cipler[i], "+ " + sik.get(i));
                rv.setOnClickPendingIntent(cipler[i], WidgetVeri.yayin(c, HizliWidget.class, SIK, 50 + i, sik.get(i)));
            } else {
                rv.setViewVisibility(cipler[i], View.GONE);
            }
        }
        return rv;
    }
}
