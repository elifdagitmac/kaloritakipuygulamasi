package com.example.kaloritakipuygulamasi;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

// Son 7 günün kalorisini gösteren basit çubuk grafik
public class KaloriCubuklari extends View {
    private final Paint cubuk = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yazi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cizgi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nokta = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private int[] degerler = new int[7];
    private String[] etiketler = new String[7];
    private int[] gunler = new int[0];   // her çubuğun haftanın günü (Calendar.DAY_OF_WEEK)
    private int hedef = 2000;

    public KaloriCubuklari(Context c, AttributeSet a) {
        super(c, a);
        float d = getResources().getDisplayMetrics().density;
        yazi.setTextAlign(Paint.Align.CENTER);
        yazi.setTextSize(11 * getResources().getDisplayMetrics().scaledDensity);
        yazi.setColor(ContextCompat.getColor(c, R.color.ka_yazi_soluk));
        cizgi.setColor(ContextCompat.getColor(c, R.color.ka_cizgi));
        cizgi.setStrokeWidth(1.5f * d);
        for (int i = 0; i < 7; i++) etiketler[i] = "";
    }

    public void setVeri(int[] degerler, String[] etiketler, int hedef) {
        setVeri(degerler, etiketler, hedef, new int[0]);
    }

    // gunler: her çubuk için Calendar.DAY_OF_WEEK (günün rengini belirler)
    public void setVeri(int[] degerler, String[] etiketler, int hedef, int[] gunler) {
        this.gunler = gunler;
        this.degerler = degerler;
        this.etiketler = etiketler;
        this.hedef = Math.max(1, hedef);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float d = getResources().getDisplayMetrics().density;
        int n = degerler.length;
        float etiketYuksek = yazi.getTextSize() + 6 * d;
        float grafikYuksek = getHeight() - etiketYuksek;
        int enBuyuk = hedef;
        for (int v : degerler) enBuyuk = Math.max(enBuyuk, v);
        float olcek = grafikYuksek / (enBuyuk * 1.1f);
        float dilim = getWidth() / (float) n;
        float genis = Math.min(dilim * 0.5f, 26 * d);

        // Hedef çizgisi
        float hy = grafikYuksek - hedef * olcek;
        canvas.drawLine(0, hy, getWidth(), hy, cizgi);

        for (int i = 0; i < n; i++) {
            float cx = dilim * i + dilim / 2f;
            float h = Math.max(6 * d, degerler[i] * olcek);
            boolean bos = degerler[i] == 0;
            int renk = bos ? R.color.ka_yuzey_alt : gunRengi(i);
            cubuk.setColor(ContextCompat.getColor(getContext(), renk));
            r.set(cx - genis / 2f, grafikYuksek - h, cx + genis / 2f, grafikYuksek);
            canvas.drawRoundRect(r, 6 * d, 6 * d, cubuk);
            // Hedefe yaklaşan günlerin üstüne uyarı noktası: turuncu (%65), kırmızı (%90)
            if (!bos && KaloriRengi.uyariVar(degerler[i], hedef)) {
                nokta.setColor(ContextCompat.getColor(getContext(), KaloriRengi.renk(degerler[i], hedef)));
                canvas.drawCircle(cx, r.top - 6 * d, 4 * d, nokta);
            }
            canvas.drawText(etiketler[i], cx, getHeight() - 4 * d, yazi);
        }
    }

    // Haftanın gününe göre sabit renk (Pzt ... Paz hepsi farklı)
    private int gunRengi(int i) {
        int[] renkler = {R.color.ka_gun_pzt, R.color.ka_gun_sal, R.color.ka_gun_car, R.color.ka_gun_per,
                R.color.ka_gun_cum, R.color.ka_gun_cmt, R.color.ka_gun_paz};
        if (i >= gunler.length) return renkler[i % 7];
        return renkler[(gunler[i] + 5) % 7];   // Calendar.MONDAY(2) -> 0 ... SUNDAY(1) -> 6
    }
}
