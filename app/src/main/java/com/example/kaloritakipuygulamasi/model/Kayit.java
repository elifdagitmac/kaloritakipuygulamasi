package com.example.kaloritakipuygulamasi.model;

// Soyut ana sınıf: veritabanında satır olarak saklanan her şeyin ortak atası (KALITIM)
public abstract class Kayit {
    // private alan (KAPSÜLLEME)
    private int id;

    public Kayit(int id) {
        this.id = id;
    }

    public int getId() { return id; }

    // Her alt sınıf kendine göre yazar (ÇOK BİÇİMLİLİK)
    public abstract String ozet();

    @Override
    public String toString() { return ozet(); }
}
