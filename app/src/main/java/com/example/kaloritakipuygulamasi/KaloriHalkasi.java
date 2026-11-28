package com.example.kaloritakipuygulamasi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

// Günlük hedefe göre dolan yuvarlak ilerleme halkası; ortada kalan kalori yazılır
public class KaloriHalkasi extends View {
    private final Paint iz = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yay = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sayi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint etiket = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF alan = new RectF();
    private int yenen = 0;
    private int hedef = 2000;

    public KaloriHalkasi(Context c, AttributeSet a) {
        super(c, a);
        float d = getResources().getDisplayMetrics().density;
        float kalinlik = 14 * d;
        iz.setStyle(Paint.Style.STROKE);
        iz.setStrokeWidth(kalinlik);
        iz.setColor(ContextCompat.getColor(c, R.color.ka_yuzey_alt));
        yay.setStyle(Paint.Style.STROKE);
        yay.setStrokeWidth(kalinlik);
        yay.setStrokeCap(Paint.Cap.ROUND);
        sayi.setTextAlign(Paint.Align.CENTER);
        sayi.setFakeBoldText(true);
        sayi.setTextSize(34 * getResources().getDisplayMetrics().scaledDensity);
        sayi.setColor(ContextCompat.getColor(c, R.color.ka_yazi));
        etiket.setTextAlign(Paint.Align.CENTER);
        etiket.setTextSize(13 * getResources().getDisplayMetrics().scaledDensity);
        etiket.setColor(ContextCompat.getColor(c, R.color.ka_yazi_soluk));
    }

    public void setDeger(int yenen, int hedef) {
        this.yenen = Math.max(0, yenen);
        this.hedef = Math.max(1, hedef);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float pay = yay.getStrokeWidth() / 2f + 2;
        alan.set(pay, pay, getWidth() - pay, getHeight() - pay);
        canvas.drawArc(alan, 0, 360, false, iz);

        yay.setColor(ContextCompat.getColor(getContext(), KaloriRengi.renk(yenen, hedef)));
        float aci = 360f * Math.min(1f, yenen / (float) hedef);
        if (aci > 0) canvas.drawArc(alan, -90, aci, false, yay);

        int kalan = Math.max(0, hedef - yenen);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        canvas.drawText(String.valueOf(kalan), cx, cy + 6, sayi);
        canvas.drawText(getContext().getString(R.string.ka_kalan), cx, cy + 6 + etiket.getTextSize() * 1.4f, etiket);
    }
}
