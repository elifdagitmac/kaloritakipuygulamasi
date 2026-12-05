package com.example.kaloritakipuygulamasi.aktivite;

// Önerilen bir hareket: MET değeri (hareketin şiddeti), önerilen süre ve hangi amaçlara uygun olduğu
public final class Aktivite {
    // Amaç bitleri: kilo ver, kilo koru, kilo al, yağ yak
    public static final int VER = 1, KORU = 2, AL = 4, YAK = 8;

    public final int kod;        // listedeki sırası (metinler bu sıraya göre bulunur)
    public final double met;
    public final int sureDk;
    public final int amaclar;

    private Aktivite(int kod, double met, int sureDk, int amaclar) {
        this.kod = kod;
        this.met = met;
        this.sureDk = sureDk;
        this.amaclar = amaclar;
    }

    // Yaklaşık yakılan kalori = MET x kilo x saat (5'e yuvarlanır)
    public int kalori(double kiloKg) {
        double kcal = met * kiloKg * sureDk / 60.0;
        return (int) (Math.round(kcal / 5.0) * 5);
    }

    // amac: 0 kilo ver, 1 kilo koru, 2 kilo al, 3 yağ yak
    public boolean uygunMu(int amac) {
        return (amaclar & (1 << amac)) != 0;
    }

    public static final Aktivite[] LISTE = {
            new Aktivite(0, 4.3, 40, VER | KORU | YAK),    // tempolu yürüyüş
            new Aktivite(1, 3.0, 30, VER | KORU),          // rahat yürüyüş
            new Aktivite(2, 7.0, 25, VER | YAK),           // hafif koşu
            new Aktivite(3, 9.8, 25, YAK),                 // koşu
            new Aktivite(4, 6.8, 30, VER | KORU | YAK),    // bisiklet
            new Aktivite(5, 6.0, 30, VER | KORU | YAK),    // yüzme
            new Aktivite(6, 11.0, 10, VER | YAK),          // ip atlama
            new Aktivite(7, 8.0, 20, VER | YAK),           // interval antrenmanı
            new Aktivite(8, 5.0, 30, VER | KORU | YAK),    // dans
            new Aktivite(9, 8.0, 15, VER | YAK),           // merdiven çıkma
            new Aktivite(10, 2.5, 30, VER | KORU),         // yoga
            new Aktivite(11, 3.0, 30, KORU),               // pilates
            new Aktivite(12, 2.3, 15, KORU | AL),          // esneme
            new Aktivite(13, 5.0, 40, VER | KORU | AL | YAK), // full body antrenman
            new Aktivite(14, 5.0, 45, KORU | AL),          // ağırlık antrenmanı
            new Aktivite(15, 5.0, 20, KORU | AL),          // squat ve şınav
            new Aktivite(16, 3.8, 15, KORU | AL | YAK),    // plank ve karın
            new Aktivite(17, 3.5, 25, KORU | AL),          // direnç bandı
            new Aktivite(18, 3.3, 15, KORU | AL),          // kısa yürüyüş
    };

    public static Aktivite bul(int kod) {
        for (Aktivite a : LISTE) {
            if (a.kod == kod) return a;
        }
        return LISTE[0];
    }
}
