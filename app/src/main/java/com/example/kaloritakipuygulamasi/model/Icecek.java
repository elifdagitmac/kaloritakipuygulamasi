package com.example.kaloritakipuygulamasi.model;

public class Icecek extends Besin {
    public Icecek(int id, String ad, int porsiyon, int kalori100) {
        super(id, ad, porsiyon, kalori100);
    }

    @Override public String getTur() { return "Icecek"; }
    @Override public String birim() { return "ml"; }
}
