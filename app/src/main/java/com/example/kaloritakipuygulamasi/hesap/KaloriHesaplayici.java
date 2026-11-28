package com.example.kaloritakipuygulamasi.hesap;

import com.example.kaloritakipuygulamasi.model.Besin;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;

import java.text.Normalizer;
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
            "dilim", "bardak", "tane", "adet", "porsiyon", "kase", "tabak", "kasik", "avuc", "paket",
            "slice", "cup", "piece", "serving", "portion", "bowl", "plate", "glass",
            "stuck", "scheibe", "tasse", "glas", "teller", "schale",
            "tranche", "tasse", "part", "assiette", "verre", "bol",
            "rebanada", "taza", "pieza", "porcion", "plato", "vaso", "racion"
    };

    private final List<Besin> tablo;
    private final String[] adlar;   // besin adlarının sadeleştirilmiş hali (bir kez hesaplanır)

    public KaloriHesaplayici(List<Besin> tablo) {
        this.tablo = tablo;
        adlar = new String[tablo.size()];
        for (int i = 0; i < adlar.length; i++) {
            adlar[i] = normalize(tablo.get(i).getAd());
        }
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

    // Küçük harfe çevirir, aksan ve özel harfleri sadeleştirir:
    // "Ekmeği" -> "ekmek", "Brötchen" -> "brotchen", "crêpe" -> "crepe", "plátano" -> "platano"
    private static String normalize(String s) {
        String t = s.toLowerCase(TR).replace('ı', 'i');
        t = Normalizer.normalize(t, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        t = t.replace("ß", "ss").replace("œ", "oe").replace("æ", "ae");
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

    // Önce tam eşleşme; sonra sadece küçük ek alan yazım ("elmalar", "pilavı", "apples")
    private Besin bul(String ad) {
        for (int i = 0; i < adlar.length; i++) {
            if (adlar[i].equals(ad)) return tablo.get(i);
        }
        int enIyi = -1;
        for (int i = 0; i < adlar.length; i++) {
            String bn = adlar[i];
            if (bn.length() >= 3 && ad.startsWith(bn)) {
                String kalan = ad.substring(bn.length());
                if (kalan.length() <= 3 && !kalan.contains(" ")) {
                    if (enIyi < 0 || bn.length() > adlar[enIyi].length()) {
                        enIyi = i;
                    }
                }
            }
        }
        return enIyi < 0 ? null : tablo.get(enIyi);
    }
}
