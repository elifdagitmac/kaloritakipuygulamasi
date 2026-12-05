package com.example.kaloritakipuygulamasi.tarif;

import java.util.List;

// Bir yemek tarifi (1 porsiyon için)
public final class Tarif {
    public static final char VER = 'V', AL = 'A', YAK = 'Y';

    public final char amac;
    public final String ad;
    public final int sureDk;
    public final int kalori;
    public final List<String> malzemeler;
    public final List<String> adimlar;

    public Tarif(char amac, String ad, int sureDk, int kalori, List<String> malzemeler, List<String> adimlar) {
        this.amac = amac;
        this.ad = ad;
        this.sureDk = sureDk;
        this.kalori = kalori;
        this.malzemeler = malzemeler;
        this.adimlar = adimlar;
    }
}
