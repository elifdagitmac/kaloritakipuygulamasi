package com.example.kaloritakipuygulamasi.db;

import java.util.List;

// Arayüz (INTERFACE): veritabanı işlemlerinin sözleşmesi
public interface Depo<T> {
    long ekle(T nesne);
    int sil(int id);
    List<T> tumu();
}
