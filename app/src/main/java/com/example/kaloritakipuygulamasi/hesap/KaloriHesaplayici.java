package com.example.kaloritakipuygulamasi.hesap;

import com.example.kaloritakipuygulamasi.model.Besin;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// "2 elma, 1 dilim ekmek, 200 g pilav" gibi bir metni okuyup kaloriyi hesaplar
public class KaloriHesaplayici {
    private static final Locale TR = new Locale("tr", "TR");
    // sayı + (isteğe bağlı g / gr / gram / ml) + besin adı
    private static final Pattern DESEN =
            Pattern.compile("^(\\d+(?:[.,]\\d+)?)\\s*(?:(g|gr|gram|ml)\\s+)?(.+)$");
    private static final String[] BIRIM_KELIMELERI = {
            "dilim", "bardak", "tane", "adet", "porsiyon", "kase", "tabak", "kasik", "avuc", "paket"
    };

    private final List<Besin> tablo;

    public KaloriHesaplayici(List<Besin> tablo) {
        this.tablo = tablo;
    }

    public HesapSonucu hesapla(String metin) {
        HesapSonucu sonuc = new HesapSonucu();

        // 1) Virgül, noktalı virgül ve satır sonundan ayır (1,5 gibi ondalıkları bozma)
        String[] bloklar = metin.split("(?<!\\d),|,(?!\\d)|[;\\n]+");

        for (String blok : bloklar) {
            // 2) Virgül unutulmuşsa: harften sonra gelen sayıdan ayır ("2 elma 3 ekmek")
            for (String parca : blok.split("(?<=\\p{L})\\s+(?=\\d)")) {
                String temiz = parca.trim();
                if (temiz.isEmpty()) continue;

                double sayi = 1;
                boolean dogrudanMiktar = false;   // "200 g pilav" gibi
                String ad = normalize(temiz);

                Matcher m = DESEN.matcher(ad);
                if (m.matches()) {
                    sayi = Double.parseDouble(m.group(1).replace(',', '.'));
                    dogrudanMiktar = (m.group(2) != null);
                    ad = m.group(3).trim();
                }
                ad = birimKelimesiniAt(ad);

                Besin besin = bul(ad);
                if (besin == null) {
                    sonuc.bulunamadiEkle(temiz);
                    continue;
                }

                double miktar = dogrudanMiktar ? sayi : sayi * besin.getPorsiyon();
                int kalori = besin.kaloriHesapla(miktar);
                sonuc.kalemEkle(new OgunKalemi(0, besin.getAd(), temiz,
                        (int) Math.round(miktar), besin.birim(), kalori));
            }
        }
        return sonuc;
    }

    // "1 tabak kuru fasulye" -> "kuru fasulye" (yeni besin eklerken ad için)
    public String besinAdiniAyikla(String parca) {
        String ad = parca.trim().toLowerCase(TR);
        Matcher m = DESEN.matcher(normalize(ad));
        if (m.matches()) {
            ad = ad.substring(m.start(3)).trim();
        }
        for (String k : BIRIM_KELIMELERI) {
            if (normalize(ad).startsWith(k + " ")) {
                return ad.substring(k.length() + 1).trim();
            }
        }
        return ad;
    }

    // Küçük harfe çevirir, Türkçe harfleri sadeleştirir: "Ekmeği" -> "ekmek"
    private static String normalize(String s) {
        String t = s.toLowerCase(TR);
        t = t.replace('ı', 'i').replace('ğ', 'g').replace('ü', 'u')
                .replace('ş', 's').replace('ö', 'o').replace('ç', 'c');
        return t.replace("ekmegi", "ekmek");
    }

    // "dilim ekmek" -> "ekmek"
    private String birimKelimesiniAt(String ad) {
        for (String k : BIRIM_KELIMELERI) {
            if (ad.startsWith(k + " ")) {
                return ad.substring(k.length() + 1).trim();
            }
        }
        return ad;
    }

    // Önce tam eşleşme; sonra sadece küçük ek alan yazım ("elmalar", "pilavı")
    private Besin bul(String ad) {
        for (Besin b : tablo) {
            if (normalize(b.getAd()).equals(ad)) return b;
        }
        Besin enIyi = null;
        for (Besin b : tablo) {
            String bn = normalize(b.getAd());
            if (bn.length() >= 3 && ad.startsWith(bn)) {
                String kalan = ad.substring(bn.length());
                if (kalan.length() <= 3 && !kalan.contains(" ")) {
                    if (enIyi == null || bn.length() > normalize(enIyi.getAd()).length()) {
                        enIyi = b;
                    }
                }
            }
        }
        return enIyi;
    }
}
