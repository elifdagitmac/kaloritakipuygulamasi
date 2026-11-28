package com.example.kaloritakipuygulamasi.uyelik;

// Giriş yapan kullanıcının bilgileri (şifre bilgisi burada tutulmaz)
public class Kullanici {
    private final int id;
    private final String ad;
    private final String eposta;
    private final String ulkeKodu;   // örn. "+90"
    private final String telefon;    // sadece rakamlar, ülke kodu olmadan

    public Kullanici(int id, String ad, String eposta, String ulkeKodu, String telefon) {
        this.id = id;
        this.ad = ad;
        this.eposta = eposta;
        this.ulkeKodu = ulkeKodu;
        this.telefon = telefon;
    }

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getEposta() { return eposta; }
    public String getUlkeKodu() { return ulkeKodu; }
    public String getTelefon() { return telefon; }
}
