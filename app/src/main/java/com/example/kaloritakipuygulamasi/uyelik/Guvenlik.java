package com.example.kaloritakipuygulamasi.uyelik;

import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

// Şifreleri ve güvenlik cevaplarını ASLA düz yazı saklamamak için:
// her kayda rastgele bir tuz eklenir ve PBKDF2 ile geri çevrilemez bir özet (hash) üretilir.
public final class Guvenlik {
    private static final int TEKRAR = 60000;
    private static final int BIT = 256;

    private Guvenlik() {}

    public static String yeniTuz() {
        byte[] tuz = new byte[16];
        new SecureRandom().nextBytes(tuz);
        return Base64.encodeToString(tuz, Base64.NO_WRAP);
    }

    public static String ozet(String metin, String tuz) {
        try {
            KeySpec spec = new PBEKeySpec(metin.toCharArray(),
                    Base64.decode(tuz, Base64.NO_WRAP), TEKRAR, BIT);
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return Base64.encodeToString(f.generateSecret(spec).getEncoded(), Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException("Özet üretilemedi", e);
        }
    }

    // İki özeti sabit sürede karşılaştırır
    public static boolean dogrula(String metin, String tuz, String beklenenOzet) {
        byte[] a = ozet(metin, tuz).getBytes();
        byte[] b = beklenenOzet.getBytes();
        return MessageDigest.isEqual(a, b);
    }

    // Güvenlik cevabı: büyük/küçük harf ve boşluk farkı önemsenmez
    public static String cevabiDuzenle(String cevap) {
        return cevap.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
