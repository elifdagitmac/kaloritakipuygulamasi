package com.example.kaloritakipuygulamasi;

// Günlük hedefe yaklaştıkça renk değişir: yeşil -> turuncu (%65) -> kırmızı (%90)
public final class KaloriRengi {
    public static final float TURUNCU_ESIK = 0.65f;
    public static final float KIRMIZI_ESIK = 0.90f;

    private KaloriRengi() { }

    // Renk kaynağı (R.color...) döndürür
    public static int renk(int yenen, int hedef) {
        float oran = yenen / (float) Math.max(1, hedef);
        if (oran >= KIRMIZI_ESIK) return R.color.ka_tehlike;
        if (oran >= TURUNCU_ESIK) return R.color.ka_uyari;
        return R.color.ka_ana;
    }

    // Çubuk grafiğindeki uyarı noktası için: yeşilse nokta çizilmez
    public static boolean uyariVar(int yenen, int hedef) {
        return yenen / (float) Math.max(1, hedef) >= TURUNCU_ESIK;
    }
}
