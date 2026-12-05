package com.example.kaloritakipuygulamasi.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.RemoteViews;

import androidx.core.content.ContextCompat;

import com.example.kaloritakipuygulamasi.GirisActivity;
import com.example.kaloritakipuygulamasi.KaloriRengi;
import com.example.kaloritakipuygulamasi.MainActivity;
import com.example.kaloritakipuygulamasi.R;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

// Widget 1: günlük kalori halkası (kalan kalori ortada)
public class KaloriWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager am, int[] idler) {
        for (int id : idler) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_kalori);
            boolean giris = Oturum.girisVarMi(c);
            int hedef = giris ? WidgetVeri.hedef(c, Oturum.kullaniciId(c)) : 2000;
            int yenen = giris ? WidgetVeri.bugunToplam(c) : 0;
            rv.setImageViewBitmap(R.id.ivHalka, halkaCiz(c, yenen, hedef, giris));
            rv.setOnClickPendingIntent(R.id.kok, WidgetVeri.ekranAc(c, giris ? MainActivity.class : GirisActivity.class, 11));
            am.updateAppWidget(id, rv);
        }
    }

    static Bitmap halkaCiz(Context c, int yenen, int hedef, boolean giris) {
        int boy = 360;
        Bitmap b = Bitmap.createBitmap(boy, boy, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        float kalin = 30f;
        Paint iz = new Paint(Paint.ANTI_ALIAS_FLAG);
        iz.setStyle(Paint.Style.STROKE);
        iz.setStrokeWidth(kalin);
        iz.setColor(ContextCompat.getColor(c, R.color.ka_yuzey_alt));
        Paint yay = new Paint(Paint.ANTI_ALIAS_FLAG);
        yay.setStyle(Paint.Style.STROKE);
        yay.setStrokeWidth(kalin);
        yay.setStrokeCap(Paint.Cap.ROUND);
        yay.setColor(ContextCompat.getColor(c, KaloriRengi.renk(yenen, hedef)));
        RectF alan = new RectF(kalin / 2 + 4, kalin / 2 + 4, boy - kalin / 2 - 4, boy - kalin / 2 - 4);
        cv.drawArc(alan, 0, 360, false, iz);
        float aci = 360f * Math.min(1f, yenen / (float) Math.max(1, hedef));
        if (aci > 0) cv.drawArc(alan, -90, aci, false, yay);

        Paint sayi = new Paint(Paint.ANTI_ALIAS_FLAG);
        sayi.setTextAlign(Paint.Align.CENTER);
        sayi.setFakeBoldText(true);
        sayi.setTextSize(78);
        sayi.setColor(ContextCompat.getColor(c, R.color.ka_yazi));
        Paint etiket = new Paint(Paint.ANTI_ALIAS_FLAG);
        etiket.setTextAlign(Paint.Align.CENTER);
        etiket.setTextSize(32);
        etiket.setColor(ContextCompat.getColor(c, R.color.ka_yazi_soluk));
        float cx = boy / 2f, cy = boy / 2f;
        if (giris) {
            cv.drawText(String.valueOf(Math.max(0, hedef - yenen)), cx, cy + 14, sayi);
            cv.drawText(c.getString(R.string.ka_kalan), cx, cy + 56, etiket);
        } else {
            etiket.setTextSize(30);
            cv.drawText(c.getString(R.string.w_giris), cx, cy + 10, etiket);
        }
        return b;
    }
}
