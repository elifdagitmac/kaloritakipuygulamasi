package com.example.kaloritakipuygulamasi.uyelik;

// Günlük kalori hedefi: Mifflin-St Jeor denklemi (bazal metabolizma) x hareket düzeyi katsayısı
public final class KaloriHedefi {
    private KaloriHedefi() {}

    private static final double[] KATSAYI = {1.2, 1.375, 1.55, 1.725};
    // Amaca göre ayar: 0 kilo ver (-%20), 1 kilo koru, 2 kilo al (+%15), 3 yağ yak (-%10, ılımlı)
    private static final double[] AMAC = {0.80, 1.0, 1.15, 0.90};

    public static int hesapla(Profil p) {
        double bmr = 10 * p.kilo + 6.25 * p.boy - 5 * p.yas;
        bmr += p.cinsiyet == 1 ? 5 : (p.cinsiyet == 0 ? -161 : -78);
        int sira = Math.max(0, Math.min(3, p.aktivite));
        int amac = Math.max(0, Math.min(3, p.amac));
        int hedef = (int) (Math.round(bmr * KATSAYI[sira] * AMAC[amac] / 10.0) * 10);
        return Math.max(1200, Math.min(4000, hedef));
    }
}
