package com.example.kaloritakipuygulamasi.tarif;

import android.content.Context;

import com.example.kaloritakipuygulamasi.R;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Tarifleri res/raw/tarifler.txt dosyasından okur
// Satır: amac|ad|sure_dk|kcal|malzemeler (;)|yapılış (;)
public class TarifDeposu {
    private final List<Tarif> tumu = new ArrayList<>();

    public TarifDeposu(Context context) {
        try (InputStream in = context.getResources().openRawResource(R.raw.tarifler);
             BufferedReader okuyucu = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || satir.startsWith("#")) continue;
                String[] p = satir.split("\\|");
                if (p.length < 6) continue;
                try {
                    tumu.add(new Tarif(p[0].charAt(0), p[1].trim(), Integer.parseInt(p[2].trim()),
                            Integer.parseInt(p[3].trim()), parcala(p[4]), parcala(p[5])));
                } catch (NumberFormatException ignored) {
                    // bozuk satır atlanır
                }
            }
        } catch (Exception ignored) {
            // dosya okunamazsa liste boş kalır
        }
    }

    private static List<String> parcala(String metin) {
        List<String> sonuc = new ArrayList<>();
        for (String s : Arrays.asList(metin.split(";"))) {
            if (!s.trim().isEmpty()) sonuc.add(s.trim());
        }
        return sonuc;
    }

    public List<Tarif> amaca(char amac) {
        List<Tarif> sonuc = new ArrayList<>();
        for (Tarif t : tumu) {
            if (t.amac == amac) sonuc.add(t);
        }
        return sonuc;
    }
}
