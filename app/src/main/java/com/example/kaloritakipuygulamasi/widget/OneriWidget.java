package com.example.kaloritakipuygulamasi.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import android.widget.Toast;

import com.example.kaloritakipuygulamasi.GirisActivity;
import com.example.kaloritakipuygulamasi.MainActivity;
import com.example.kaloritakipuygulamasi.R;
import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;
import com.example.kaloritakipuygulamasi.oneri.OneriMotoru;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Widget 2: şu anki öğün önerisi. "Listeme ekle" bugünün öğünlerine ekler, "Başka öner" yeni öneri getirir.
public class OneriWidget extends AppWidgetProvider {
    static final String EKLE = "com.example.kaloritakipuygulamasi.WIDGET_ONERI_EKLE";
    static final String BASKA = "com.example.kaloritakipuygulamasi.WIDGET_ONERI_BASKA";

    private static SharedPreferences tercih(Context c) {
        return c.getApplicationContext().getSharedPreferences("widget_oneri", Context.MODE_PRIVATE);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager am, int[] idler) {
        for (int id : idler) am.updateAppWidget(id, goruntu(c));
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        if (!Oturum.girisVarMi(c)) return;
        if (EKLE.equals(intent.getAction())) {
            SharedPreferences t = tercih(c);
            if (t.getInt("besinId", -1) == -1) return;
            String ad = t.getString("ad", "");
            int kcal = t.getInt("kalori", 0);
            String saat = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
            Ogun ogun = new Ogun(0, WidgetVeri.bugun(), saat, null);
            ogun.kalemEkle(new OgunKalemi(0, ad, "1 porsiyon " + ad, 1, "porsiyon", kcal));
            t.edit().clear().apply();   // yenen yemekten sonra yeni öneri hesaplanır
            new OgunDeposu(c).ekle(ogun);   // widgetleri de yeniler
            Toast.makeText(c, c.getString(R.string.w_eklendi, kcal), Toast.LENGTH_SHORT).show();
        } else if (BASKA.equals(intent.getAction())) {
            int kid = Oturum.kullaniciId(c);
            OneriMotoru motor = new OneriMotoru(c);
            if (motor.hakHarca(kid, WidgetVeri.bugun())) {
                yeniOneri(c, kid, tercih(c).getInt("besinId", -1));
            } else {
                Toast.makeText(c, R.string.ka_oneri_bitti, Toast.LENGTH_SHORT).show();
            }
            WidgetGuncelle.hepsi(c);
        }
    }

    // Aynı gün ve aynı öğün türünde kayıtlı öneri varsa onu, yoksa yenisini seçer
    private static void yeniOneri(Context c, int kid, int haric) {
        int hedef = WidgetVeri.hedef(c, kid);
        int tur = OneriMotoru.ogunTuru(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        int ogunHedefi = OneriMotoru.ogunHedefi(hedef, hedef - WidgetVeri.bugunToplam(c), tur);
        String dil = OneriMotoru.desteklenenDil(Locale.getDefault().getLanguage());
        Profil p = new ProfilDeposu(c).bul(kid);
        OneriMotoru.Oneri o = new OneriMotoru(c).oner(ogunHedefi, tur, dil, haric,
                p == null ? OneriMotoru.AMAC_KORU : p.amac);
        SharedPreferences.Editor e = tercih(c).edit();
        e.putString("tarih", WidgetVeri.bugun()).putInt("tur", tur);
        if (o == null) {
            e.putInt("besinId", -1);
        } else {
            e.putInt("besinId", o.besinId).putString("ad", o.ad).putInt("kalori", o.kalori)
                    .putInt("porsiyon", o.porsiyon).putString("birim", o.birim);
        }
        e.apply();
    }

    private static RemoteViews goruntu(Context c) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_oneri);
        if (!Oturum.girisVarMi(c)) {
            rv.setTextViewText(R.id.tvOBaslik, c.getString(R.string.app_name));
            rv.setTextViewText(R.id.tvOAd, c.getString(R.string.w_giris));
            rv.setTextViewText(R.id.tvODetay, "");
            rv.setViewVisibility(R.id.btnOEkle, android.view.View.GONE);
            rv.setViewVisibility(R.id.btnOBaska, android.view.View.GONE);
            rv.setOnClickPendingIntent(R.id.kok, WidgetVeri.ekranAc(c, GirisActivity.class, 12));
            return rv;
        }
        int kid = Oturum.kullaniciId(c);
        int tur = OneriMotoru.ogunTuru(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        SharedPreferences t = tercih(c);
        if (!WidgetVeri.bugun().equals(t.getString("tarih", "")) || t.getInt("tur", -1) != tur) {
            yeniOneri(c, kid, -1);
        }
        rv.setTextViewText(R.id.tvOBaslik, c.getString(tur == OneriMotoru.KAHVALTI ? R.string.ka_oneri_kahvalti
                : tur == OneriMotoru.OGLE ? R.string.ka_oneri_ogle
                : tur == OneriMotoru.AKSAM ? R.string.ka_oneri_aksam : R.string.ka_oneri_ara));
        boolean var = t.getInt("besinId", -1) != -1;
        rv.setTextViewText(R.id.tvOAd, var ? t.getString("ad", "") : c.getString(R.string.ka_oneri_yok));
        rv.setTextViewText(R.id.tvODetay, var ? c.getString(R.string.w_oneri_detay, t.getInt("kalori", 0),
                t.getInt("porsiyon", 0), t.getString("birim", "g")) : "");
        rv.setViewVisibility(R.id.btnOEkle, android.view.View.VISIBLE);
        rv.setViewVisibility(R.id.btnOBaska, android.view.View.VISIBLE);
        rv.setOnClickPendingIntent(R.id.btnOEkle, WidgetVeri.yayin(c, OneriWidget.class, EKLE, 21, null));
        rv.setOnClickPendingIntent(R.id.btnOBaska, WidgetVeri.yayin(c, OneriWidget.class, BASKA, 22, null));
        rv.setOnClickPendingIntent(R.id.kokUst, WidgetVeri.ekranAc(c, MainActivity.class, 12));
        return rv;
    }
}
