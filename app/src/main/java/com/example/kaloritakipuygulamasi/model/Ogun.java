package com.example.kaloritakipuygulamasi.model;

import java.util.ArrayList;
import java.util.List;

// Bir öğün: tarih, saat, isteğe bağlı fotoğraf ve besin satırları
public class Ogun extends Kayit {
    private String tarih;      // yyyy-MM-dd
    private String saat;       // HH:mm
    private String fotoYolu;   // yoksa null
    private List<OgunKalemi> kalemler = new ArrayList<>();

    public Ogun(int id, String tarih, String saat, String fotoYolu) {
        super(id);
        this.tarih = tarih;
        this.saat = saat;
        this.fotoYolu = fotoYolu;
    }

    public String getTarih() { return tarih; }
    public String getSaat() { return saat; }
    public String getFotoYolu() { return fotoYolu; }
    public List<OgunKalemi> getKalemler() { return kalemler; }

    public void kalemEkle(OgunKalemi k) { kalemler.add(k); }

    public int toplamKalori() {
        int toplam = 0;
        for (OgunKalemi k : kalemler) {
            toplam += k.getKalori();
        }
        return toplam;
    }

    // "2 elma, 1 ekmek" gibi kısa metin
    public String besinMetni() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kalemler.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(kalemler.get(i).getGirilen());
        }
        return sb.toString();
    }

    @Override
    public String ozet() {
        StringBuilder sb = new StringBuilder();
        sb.append(saat).append("  •  ").append(toplamKalori()).append(" kcal");
        for (OgunKalemi k : kalemler) {
            sb.append("\n").append(k.ozet());
        }
        return sb.toString();
    }
}
