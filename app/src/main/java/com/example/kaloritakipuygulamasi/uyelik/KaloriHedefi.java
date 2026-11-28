package com.example.kaloritakipuygulamasi.uyelik;

// Günlük kalori hedefi: Mifflin-St Jeor denklemi (bazal metabolizma) x hareket düzeyi katsayısı
public final class KaloriHedefi {
    private KaloriHedefi() {}

    private static final double[] KATSAYI = {1.2, 1.375, 1.55, 1.725};

    public static int hesapla(Profil p) {
        double bmr = 10 * p.kilo + 6.25 * p.boy - 5 * p.yas;
        bmr += p.cinsiyet == 1 ? 5 : (p.cinsiyet == 0 ? -161 : -78);
        int sira = Math.max(0, Math.min(3, p.aktivite));
        int hedef = (int) (Math.round(bmr * KATSAYI[sira] / 10.0) * 10);
        return Math.max(1200, Math.min(4000, hedef));
    }
}
