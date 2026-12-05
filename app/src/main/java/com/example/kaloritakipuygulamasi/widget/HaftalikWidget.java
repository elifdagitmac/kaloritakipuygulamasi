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
import com.example.kaloritakipuygulamasi.HaftalikActivity;
import com.example.kaloritakipuygulamasi.KaloriRengi;
import com.example.kaloritakipuygulamasi.R;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

// Widget 3: son 7 günün kalori çubukları ve hedef çizgisi
public class HaftalikWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context c, AppWidgetManager am, int[] idler) {
        for (int id : idler) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_haftalik);
            boolean giris = Oturum.girisVarMi(c);
            if (giris) {
                String[] etiketler = new String[7];
                int[] degerler = WidgetVeri.hafta(c, etiketler);
                rv.setImageViewBitmap(R.id.ivHafta, ciz(c, degerler, etiketler, WidgetVeri.hedef(c, Oturum.kullaniciId(c))));
            } else {
                rv.setImageViewBitmap(R.id.ivHafta, ciz(c, new int[7], new String[]{"", "", "", "", "", "", ""}, 2000));
            }
            rv.setOnClickPendingIntent(R.id.kok, WidgetVeri.ekranAc(c, giris ? HaftalikActivity.class : GirisActivity.class, 13));
            am.updateAppWidget(id, rv);
        }
    }

    static Bitmap ciz(Context c, int[] degerler, String[] etiketler, int hedef) {
        int g = 720, y = 300;
        Bitmap b = Bitmap.createBitmap(g, y, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint yazi = new Paint(Paint.ANTI_ALIAS_FLAG);
        yazi.setTextAlign(Paint.Align.CENTER);
        yazi.setTextSize(28);
        yazi.setColor(ContextCompat.getColor(c, R.color.ka_yazi_soluk));
        Paint cubuk = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint cizgi = new Paint(Paint.ANTI_ALIAS_FLAG);
        cizgi.setColor(ContextCompat.getColor(c, R.color.ka_yazi_soluk));
        cizgi.setStrokeWidth(3f);
        cizgi.setAlpha(140);

        float etiketYuksek = 44f;
        float grafik = y - etiketYuksek - 8;
        int enBuyuk = Math.max(1, hedef);
        for (int v : degerler) enBuyuk = Math.max(enBuyuk, v);
        float olcek = grafik / (enBuyuk * 1.1f);
        float dilim = g / 7f;
        float genis = dilim * 0.52f;

        float hedefY = grafik - hedef * olcek + 8;
        cv.drawLine(0, hedefY, g, hedefY, cizgi);

        for (int i = 0; i < 7; i++) {
            float sol = i * dilim + (dilim - genis) / 2f;
            float boy = Math.max(degerler[i] * olcek, degerler[i] > 0 ? 8f : 0f);
            cubuk.setColor(ContextCompat.getColor(c, degerler[i] == 0 ? R.color.ka_yuzey_alt
                    : KaloriRengi.renk(degerler[i], hedef)));
            float ust = grafik + 8 - Math.max(boy, 10f);
            cv.drawRoundRect(new RectF(sol, ust, sol + genis, grafik + 8), 10, 10, cubuk);
            cv.drawText(etiketler[i], sol + genis / 2f, y - 10, yazi);
        }
        return b;
    }
}
