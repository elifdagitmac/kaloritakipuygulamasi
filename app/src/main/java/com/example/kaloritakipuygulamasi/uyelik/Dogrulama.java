package com.example.kaloritakipuygulamasi.uyelik;

import android.util.Patterns;

// E-posta, telefon ve şifre kurallarını kontrol eder
public final class Dogrulama {
    private Dogrulama() {}

    public static final int SIFRE_ENAZ = 6;

    public static boolean epostaGecerliMi(String eposta) {
        return eposta != null && Patterns.EMAIL_ADDRESS.matcher(eposta.trim()).matches();
    }

    // Boşluk, tire, parantez gibi işaretleri atar; sadece rakamları bırakır
    public static String sadeceRakam(String metin) {
        return metin == null ? "" : metin.replaceAll("[^0-9]", "");
    }

    // Numarayı temizler. Başta tek bir 0 varsa (örn. 0532...) atılır, çünkü ülke kodu ayrı seçilir.
    public static String telefonuDuzenle(String girilen) {
        String r = sadeceRakam(girilen);
        if (r.startsWith("0")) {
            r = r.substring(1);
        }
        return r;
    }

    // Seçilen ülkenin kuralına göre kontrol eder (hane sayısı ve ilk rakam)
    public static boolean telefonGecerliMi(Ulke ulke, String girilen) {
        String r = telefonuDuzenle(girilen);
        if (r.length() < ulke.getEnAz() || r.length() > ulke.getEnCok()) {
            return false;
        }
        String ilk = ulke.getBaslangic();
        return ilk.isEmpty() || ilk.indexOf(r.charAt(0)) >= 0;
    }

    public static boolean sifreGecerliMi(String sifre) {
        return sifre != null && sifre.length() >= SIFRE_ENAZ;
    }
}
