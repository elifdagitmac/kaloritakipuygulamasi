package com.example.kaloritakipuygulamasi.hesap;

import com.example.kaloritakipuygulamasi.model.OgunKalemi;

import java.util.ArrayList;
import java.util.List;

// Hesaplamanın sonucu: bulunan satırlar ve bulunamayan besinler
public class HesapSonucu {
    private final List<OgunKalemi> kalemler = new ArrayList<>();
    private final List<String> bulunamayanlar = new ArrayList<>();

    public List<OgunKalemi> getKalemler() { return kalemler; }
    public List<String> getBulunamayanlar() { return bulunamayanlar; }

    public void kalemEkle(OgunKalemi k) { kalemler.add(k); }
    public void bulunamadiEkle(String metin) { bulunamayanlar.add(metin); }

    public int toplamKalori() {
        int toplam = 0;
        for (OgunKalemi k : kalemler) {
            toplam += k.getKalori();
        }
        return toplam;
    }
}
