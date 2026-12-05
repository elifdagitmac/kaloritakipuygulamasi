package com.example.kaloritakipuygulamasi.kilo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.example.kaloritakipuygulamasi.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Kilonun zamanla değişimini gösteren basit çizgi grafik
public class KiloGrafik extends View {
    private final List<Double> degerler = new ArrayList<>();
    private final Paint cizgi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nokta = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint kilavuz = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yazi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path yol = new Path();

    public KiloGrafik(Context c, AttributeSet a) {
        super(c, a);
        float d = getResources().getDisplayMetrics().density;
        cizgi.setColor(ContextCompat.getColor(c, R.color.ka_ana_koyu));
        cizgi.setStyle(Paint.Style.STROKE);
        cizgi.setStrokeWidth(3 * d);
        cizgi.setStrokeCap(Paint.Cap.ROUND);
        cizgi.setStrokeJoin(Paint.Join.ROUND);
        nokta.setColor(ContextCompat.getColor(c, R.color.ka_ana_koyu));
        kilavuz.setColor(ContextCompat.getColor(c, R.color.ka_cizgi));
        kilavuz.setStrokeWidth(1 * d);
        yazi.setColor(ContextCompat.getColor(c, R.color.ka_yazi_soluk));
        yazi.setTextSize(11 * d);
    }

    public void veriVer(List<Double> yeni) {
        degerler.clear();
        degerler.addAll(yeni);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        int n = degerler.size();
        if (n < 2) return;
        float d = getResources().getDisplayMetrics().density;
        double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (double v : degerler) {
            min = Math.min(min, v);
            max = Math.max(max, v);
        }
        if (max - min < 1.0) {   // çok küçük farkta çizgi düz kalmasın
            double orta = (max + min) / 2;
            min = orta - 0.5;
            max = orta + 0.5;
        }
        float sol = 40 * d, sag = getWidth() - 12 * d, ust = 14 * d, alt = getHeight() - 14 * d;
        cv.drawLine(sol, ust, sag, ust, kilavuz);
        cv.drawLine(sol, alt, sag, alt, kilavuz);
        cv.drawText(String.format(Locale.getDefault(), "%.1f", max), 2 * d, ust + 4 * d, yazi);
        cv.drawText(String.format(Locale.getDefault(), "%.1f", min), 2 * d, alt + 4 * d, yazi);

        yol.reset();
        for (int i = 0; i < n; i++) {
            float x = sol + (sag - sol) * i / (n - 1);
            float y = (float) (alt - (degerler.get(i) - min) / (max - min) * (alt - ust));
            if (i == 0) yol.moveTo(x, y); else yol.lineTo(x, y);
        }
        cv.drawPath(yol, cizgi);
        for (int i = 0; i < n; i++) {
            float x = sol + (sag - sol) * i / (n - 1);
            float y = (float) (alt - (degerler.get(i) - min) / (max - min) * (alt - ust));
            cv.drawCircle(x, y, 4.5f * d, nokta);
        }
    }
}
