package com.example.kaloritakipuygulamasi.model;

// Hazır besin tablosundaki bir besin. Yiyecek ve Icecek bundan türer.
public abstract class Besin extends Kayit {
    private String ad;
    private int porsiyon;    // 1 porsiyon kaç gram / ml
    private int kalori100;   // 100 gram / 100 ml başına kalori

    public Besin(int id, String ad, int porsiyon, int kalori100) {
        super(id);
        this.ad = ad;
        this.porsiyon = porsiyon;
        this.kalori100 = kalori100;
    }

    public String getAd() { return ad; }
    public int getPorsiyon() { return porsiyon; }
    public int getKalori100() { return kalori100; }

    // Verilen miktarın (gram veya ml) kalorisi
    public int kaloriHesapla(double miktar) {
        return (int) Math.round(miktar * kalori100 / 100.0);
    }

    public abstract String getTur();
    public abstract String birim();

    @Override
    public String ozet() {
        return ad + " (1 porsiyon = " + porsiyon + " " + birim()
                + ", 100 " + birim() + " = " + kalori100 + " kcal)";
    }
}
