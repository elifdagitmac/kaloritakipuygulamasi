package com.example.kaloritakipuygulamasi;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;
import com.example.kaloritakipuygulamasi.tarif.Tarif;
import com.example.kaloritakipuygulamasi.tarif.TarifDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Tarifler ekranı: amaca göre yemek tarifleri, detayda malzeme ve yapılış
public class TarifActivity extends TemelActivity {
    private TarifDeposu depo;
    private LinearLayout liste;
    private MaterialButtonToggleGroup grup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarif);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);

        depo = new TarifDeposu(this);
        liste = findViewById(R.id.listeTarif);
        grup = findViewById(R.id.grupTarifAmac);
        findViewById(R.id.btnGeri).setOnClickListener(v -> finish());

        // Dil Türkçe değilse tariflerin şimdilik Türkçe olduğu söylenir
        if (!"tr".equals(Locale.getDefault().getLanguage())) {
            findViewById(R.id.tvTarifDilNotu).setVisibility(View.VISIBLE);
        }

        // Açılışta kullanıcının amacına uygun sekme seçilir (kilo koru -> kilo ver sekmesi)
        Profil p = new ProfilDeposu(this).bul(Oturum.kullaniciId(this));
        int amac = p == null ? 1 : p.amac;
        grup.check(amac == 2 ? R.id.btnTarifAl : amac == 3 ? R.id.btnTarifYak : R.id.btnTarifVer);
        grup.addOnButtonCheckedListener((g, id, secildi) -> {
            if (secildi) goster(secilenAmac());
        });
        goster(secilenAmac());
    }

    private char secilenAmac() {
        int id = grup.getCheckedButtonId();
        return id == R.id.btnTarifAl ? Tarif.AL : id == R.id.btnTarifYak ? Tarif.YAK : Tarif.VER;
    }

    private void goster(char amac) {
        liste.removeAllViews();
        LayoutInflater inf = LayoutInflater.from(this);
        for (Tarif t : depo.amaca(amac)) {
            View kart = inf.inflate(R.layout.item_tarif, liste, false);
            ((TextView) kart.findViewById(R.id.tvTarifAd)).setText(t.ad);
            ((TextView) kart.findViewById(R.id.tvTarifSure)).setText(getString(R.string.tarif_dk, t.sureDk));
            ((TextView) kart.findViewById(R.id.tvTarifKcal)).setText(getString(R.string.tarif_kcal, t.kalori));
            kart.setOnClickListener(v -> detayGoster(t));
            liste.addView(kart);
        }
    }

    private void detayGoster(Tarif t) {
        View v = getLayoutInflater().inflate(R.layout.dialog_tarif, null);
        ((TextView) v.findViewById(R.id.tvDetayAd)).setText(t.ad);
        ((TextView) v.findViewById(R.id.tvDetaySure)).setText(getString(R.string.tarif_dk, t.sureDk));
        ((TextView) v.findViewById(R.id.tvDetayKcal)).setText(getString(R.string.tarif_kcal, t.kalori));

        StringBuilder m = new StringBuilder();
        for (String s : t.malzemeler) m.append(m.length() > 0 ? "\n" : "").append("• ").append(s);
        ((TextView) v.findViewById(R.id.tvDetayMalzeme)).setText(m.toString());

        StringBuilder y = new StringBuilder();
        int no = 1;
        for (String s : t.adimlar) y.append(y.length() > 0 ? "\n" : "").append(no++).append(". ").append(s);
        ((TextView) v.findViewById(R.id.tvDetayYapilis)).setText(y.toString());

        new AlertDialog.Builder(this)
                .setView(v)
                .setPositiveButton(R.string.tarif_ogune_ekle, (d, w) -> ogunEkle(t))
                .setNegativeButton(R.string.tarif_kapat, null)
                .show();
    }

    // Tarifin 1 porsiyonunu bugünün öğünlerine ekler (kalori halkası güncellenir)
    private void ogunEkle(Tarif t) {
        String saat = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        Ogun ogun = new Ogun(0, bugunTarihi(), saat, null);
        ogun.kalemEkle(new OgunKalemi(0, t.ad, "1 porsiyon " + t.ad, 1, "porsiyon", t.kalori));
        new OgunDeposu(this).ekle(ogun);
        Toast.makeText(this, getString(R.string.tarif_eklendi, t.kalori), Toast.LENGTH_SHORT).show();
    }
}
