package com.example.kaloritakipuygulamasi.model;

public class Yiyecek extends Besin {
    public Yiyecek(int id, String ad, int porsiyon, int kalori100) {
        super(id, ad, porsiyon, kalori100);
    }

    @Override public String getTur() { return "Yiyecek"; }
    @Override public String birim() { return "g"; }
}
