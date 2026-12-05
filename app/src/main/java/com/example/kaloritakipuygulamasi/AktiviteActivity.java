package com.example.kaloritakipuygulamasi;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.aktivite.Aktivite;
import com.example.kaloritakipuygulamasi.aktivite.AktiviteDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Aktivite ekranı: amaca uygun günlük hareket önerisi, "Yaptım" ile kayıt, bugün yakılan kalori
public class AktiviteActivity extends TemelActivity {

    private static final int[] AD = {R.string.akt_0, R.string.akt_1, R.string.akt_2, R.string.akt_3,
            R.string.akt_4, R.string.akt_5, R.string.akt_6, R.string.akt_7, R.string.akt_8,
            R.string.akt_9, R.string.akt_10, R.string.akt_11, R.string.akt_12, R.string.akt_13,
            R.string.akt_14, R.string.akt_15, R.string.akt_16, R.string.akt_17, R.string.akt_18};
    private static final int[] NOT = {R.string.akt_not0, R.string.akt_not1, R.string.akt_not2, R.string.akt_not3};

    private final Random rastgele = new Random();
    private AktiviteDeposu depo;
    private int kullaniciId;
    private int amac = 1;
    private double kilo = 70;
    private Aktivite suanki;

    private TextView tvAd, tvSure, tvKcal, tvNot, tvBugunKcal, tvListe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aktivite);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);

        kullaniciId = Oturum.kullaniciId(this);
        depo = new AktiviteDeposu(this);
        Profil p = new ProfilDeposu(this).bul(kullaniciId);
        if (p != null) {
            amac = p.amac;
            if (p.kilo > 0) kilo = p.kilo;
        }

        tvAd = findViewById(R.id.tvAktAd);
        tvSure = findViewById(R.id.tvAktSure);
        tvKcal = findViewById(R.id.tvAktKcal);
        tvNot = findViewById(R.id.tvAktNot);
        tvBugunKcal = findViewById(R.id.tvAktBugunKcal);
        tvListe = findViewById(R.id.tvAktListe);

        findViewById(R.id.btnGeri).setOnClickListener(v -> finish());
        findViewById(R.id.btnAktBaska).setOnClickListener(v -> yeniOneri());
        findViewById(R.id.btnAktYaptim).setOnClickListener(v -> yaptim());

        yeniOneri();
        gunuGoster();
    }

    // Amaca uygun aktivitelerden, şu anki dışında rastgele birini seçer
    private void yeniOneri() {
        List<Aktivite> uygun = new ArrayList<>();
        for (Aktivite a : Aktivite.LISTE) {
            if (a.uygunMu(amac) && (suanki == null || a.kod != suanki.kod)) uygun.add(a);
        }
        if (uygun.isEmpty()) uygun.add(Aktivite.LISTE[0]);
        suanki = uygun.get(rastgele.nextInt(uygun.size()));

        tvAd.setText(AD[suanki.kod]);
        tvSure.setText(getString(R.string.akt_sure, suanki.sureDk));
        tvKcal.setText(getString(R.string.akt_kcal, suanki.kalori(kilo)));
        tvNot.setText(NOT[Math.max(0, Math.min(3, amac))]);
    }

    private void yaptim() {
        int kcal = suanki.kalori(kilo);
        depo.ekle(kullaniciId, bugunTarihi(), suanki.kod, suanki.sureDk, kcal);
        Toast.makeText(this, getString(R.string.akt_kaydedildi, kcal), Toast.LENGTH_SHORT).show();
        gunuGoster();
        yeniOneri();
    }

    // Bugün yapılan aktivitelerin toplamı ve listesi
    private void gunuGoster() {
        List<AktiviteDeposu.Kayit> kayitlar = depo.gununKayitlari(kullaniciId, bugunTarihi());
        int toplam = 0;
        StringBuilder sb = new StringBuilder();
        for (AktiviteDeposu.Kayit k : kayitlar) {
            toplam += k.kalori;
            if (sb.length() > 0) sb.append("\n");
            sb.append(getString(R.string.akt_satir, getString(AD[k.kod]), k.sureDk, k.kalori));
        }
        tvBugunKcal.setText(getString(R.string.akt_kcal, toplam));
        tvListe.setText(kayitlar.isEmpty() ? getString(R.string.akt_bugun_yok) : sb.toString());
    }
}
