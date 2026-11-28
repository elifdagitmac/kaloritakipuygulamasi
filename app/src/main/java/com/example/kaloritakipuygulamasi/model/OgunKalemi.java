package com.example.kaloritakipuygulamasi.model;

// Bir öğündeki tek satır: örn. "2 elma = 156 kcal"
public class OgunKalemi extends Kayit {
    private String besinAd;   // tablodaki eşleşen besin
    private String girilen;   // kullanıcının yazdığı metin
    private int miktar;       // gram veya ml
    private String birim;
    private int kalori;

    public OgunKalemi(int id, String besinAd, String girilen, int miktar, String birim, int kalori) {
        super(id);
        this.besinAd = besinAd;
        this.girilen = girilen;
        this.miktar = miktar;
        this.birim = birim;
        this.kalori = kalori;
    }

    public String getBesinAd() { return besinAd; }
    public String getGirilen() { return girilen; }
    public int getMiktar() { return miktar; }
    public String getBirim() { return birim; }
    public int getKalori() { return kalori; }

    @Override
    public String ozet() {
        return girilen + " = " + kalori + " kcal";
    }
}
