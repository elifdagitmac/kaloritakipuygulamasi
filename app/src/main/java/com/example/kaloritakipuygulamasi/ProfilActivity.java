package com.example.kaloritakipuygulamasi;

import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.uyelik.KaloriHedefi;
import com.example.kaloritakipuygulamasi.uyelik.Kullanici;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// Hesabım ekranı: kullanıcı bilgileri, sağlık durumu, hedef kalori, haftalık özet ve fotoğraflar
public class ProfilActivity extends TemelActivity {

    private static final int[] CINSIYET = {R.string.pr_kadin, R.string.pr_erkek, R.string.pr_belirtmem};
    private static final int[] AKTIVITE = {R.string.pr_akt0, R.string.pr_akt1, R.string.pr_akt2, R.string.pr_akt3};
    private static final int[] AMAC = {R.string.pr_amac0, R.string.pr_amac1, R.string.pr_amac2, R.string.pr_amac3};
    private static final int[] RAHATSIZLIK = {R.string.pr_r0, R.string.pr_r1, R.string.pr_r2, R.string.pr_r3,
            R.string.pr_r4, R.string.pr_r5, R.string.pr_r6, R.string.pr_r7};

    private int kullaniciId;
    private ProfilDeposu profilDeposu;
    private EditText etYas, etBoy, etKilo, etIlac;
    private ChipGroup grupCinsiyet, grupAktivite, grupAmac, grupRahatsizlik;
    private TextView tvHedefBuyuk, tvHedefNot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);

        kullaniciId = Oturum.kullaniciId(this);
        Kullanici kullanici = new KullaniciDeposu(this).bul(kullaniciId);
        if (kullanici == null) {
            Oturum.cikisYap(this);
            girisEkraninaGit();
            return;
        }
        profilDeposu = new ProfilDeposu(this);

        findViewById(R.id.btnGeri).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvAd)).setText(kullanici.getAd());
        ((TextView) findViewById(R.id.tvEposta)).setText(kullanici.getEposta());
        ((TextView) findViewById(R.id.tvAvatarBuyuk)).setText(kullanici.getAd().isEmpty() ? "?"
                : kullanici.getAd().substring(0, 1).toUpperCase(
                getResources().getConfiguration().getLocales().get(0)));

        etYas = findViewById(R.id.etYas);
        etBoy = findViewById(R.id.etBoy);
        etKilo = findViewById(R.id.etKilo);
        etIlac = findViewById(R.id.etIlac);
        tvHedefBuyuk = findViewById(R.id.tvHedefBuyuk);
        tvHedefNot = findViewById(R.id.tvHedefNot);
        grupCinsiyet = findViewById(R.id.grupCinsiyet);
        grupAktivite = findViewById(R.id.grupAktivite);
        grupAmac = findViewById(R.id.grupAmac);
        grupRahatsizlik = findViewById(R.id.grupRahatsizlik);

        secenekleriDoldur(grupCinsiyet, CINSIYET);
        secenekleriDoldur(grupAktivite, AKTIVITE);
        secenekleriDoldur(grupAmac, AMAC);
        secenekleriDoldur(grupRahatsizlik, RAHATSIZLIK);

        profilGoster(profilDeposu.bul(kullaniciId));
        findViewById(R.id.btnProfilKaydet).setOnClickListener(v -> kaydet());

        haftalikGoster();
        fotograflariGoster();
    }

    // Her seçenek için bir seçilebilir chip ekler; chip'in sırası tag olarak saklanır
    private void secenekleriDoldur(ChipGroup grup, int[] metinler) {
        for (int i = 0; i < metinler.length; i++) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_secim, grup, false);
            chip.setText(metinler[i]);
            chip.setTag(i);
            grup.addView(chip);
        }
    }

    // Tek seçimli grupta seçili olanın sırası (seçim yoksa -1)
    private int secili(ChipGroup grup) {
        for (int i = 0; i < grup.getChildCount(); i++) {
            if (((Chip) grup.getChildAt(i)).isChecked()) return i;
        }
        return -1;
    }

    private void profilGoster(Profil p) {
        if (p == null) {
            tvHedefBuyuk.setText("-");
            tvHedefNot.setText(R.string.pr_hedef_bos);
            return;
        }
        etYas.setText(String.valueOf(p.yas));
        etBoy.setText(String.valueOf(p.boy));
        etKilo.setText(p.kilo == Math.floor(p.kilo) ? String.valueOf((int) p.kilo) : String.valueOf(p.kilo));
        etIlac.setText(p.ilac);
        if (p.cinsiyet >= 0 && p.cinsiyet < grupCinsiyet.getChildCount())
            ((Chip) grupCinsiyet.getChildAt(p.cinsiyet)).setChecked(true);
        if (p.aktivite >= 0 && p.aktivite < grupAktivite.getChildCount())
            ((Chip) grupAktivite.getChildAt(p.aktivite)).setChecked(true);
        if (p.amac >= 0 && p.amac < grupAmac.getChildCount())
            ((Chip) grupAmac.getChildAt(p.amac)).setChecked(true);
        for (String s : p.rahatsizliklar.split(",")) {
            if (s.isEmpty()) continue;
            int i = Integer.parseInt(s);
            if (i >= 0 && i < grupRahatsizlik.getChildCount())
                ((Chip) grupRahatsizlik.getChildAt(i)).setChecked(true);
        }
        tvHedefBuyuk.setText(KaloriHedefi.hesapla(p) + " kcal");
        tvHedefNot.setText(R.string.pr_hedef_aciklama);
    }

    private void kaydet() {
        int yas, boy;
        double kilo;
        try {
            yas = Integer.parseInt(etYas.getText().toString().trim());
        } catch (NumberFormatException e) { yas = -1; }
        try {
            boy = Integer.parseInt(etBoy.getText().toString().trim());
        } catch (NumberFormatException e) { boy = -1; }
        try {
            kilo = Double.parseDouble(etKilo.getText().toString().trim().replace(',', '.'));
        } catch (NumberFormatException e) { kilo = -1; }

        if (yas < 10 || yas > 100) { etYas.setError(getString(R.string.pr_hata_yas)); return; }
        if (boy < 100 || boy > 250) { etBoy.setError(getString(R.string.pr_hata_boy)); return; }
        if (kilo < 25 || kilo > 300) { etKilo.setError(getString(R.string.pr_hata_kilo)); return; }
        int cinsiyet = secili(grupCinsiyet);
        int aktivite = secili(grupAktivite);
        int amac = secili(grupAmac);
        if (cinsiyet < 0 || aktivite < 0 || amac < 0) {
            Toast.makeText(this, R.string.pr_hata_secim, Toast.LENGTH_SHORT).show();
            return;
        }

        Profil p = new Profil();
        p.yas = yas;
        p.boy = boy;
        p.kilo = kilo;
        p.cinsiyet = cinsiyet;
        p.aktivite = aktivite;
        p.amac = amac;
        StringBuilder r = new StringBuilder();
        for (int i = 0; i < grupRahatsizlik.getChildCount(); i++) {
            if (((Chip) grupRahatsizlik.getChildAt(i)).isChecked()) {
                if (r.length() > 0) r.append(",");
                r.append(i);
            }
        }
        p.rahatsizliklar = r.toString();
        p.ilac = etIlac.getText().toString().trim();

        profilDeposu.kaydet(kullaniciId, p);
        int hedef = KaloriHedefi.hesapla(p);
        tvHedefBuyuk.setText(hedef + " kcal");
        tvHedefNot.setText(R.string.pr_hedef_aciklama);
        Toast.makeText(this, getString(R.string.pr_kaydedildi, hedef), Toast.LENGTH_LONG).show();
        haftalikGoster();
    }

    // Son 7 günün toplamı, ortalaması ve çubuk grafiği
    private void haftalikGoster() {
        Locale dil = getResources().getConfiguration().getLocales().get(0);
        SimpleDateFormat anahtar = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat kisa = new SimpleDateFormat("EEE", dil);
        Calendar bas = Calendar.getInstance();
        bas.add(Calendar.DAY_OF_YEAR, -6);
        List<Ogun> hafta = new OgunDeposu(this)
                .tarihAraligi(anahtar.format(bas.getTime()), bugunTarihi());

        int[] degerler = new int[7];
        String[] etiketler = new String[7];
        int toplam = 0;
        Calendar gun = (Calendar) bas.clone();
        for (int i = 0; i < 7; i++) {
            String tarih = anahtar.format(gun.getTime());
            for (Ogun o : hafta) {
                if (o.getTarih().equals(tarih)) degerler[i] += o.toplamKalori();
            }
            toplam += degerler[i];
            String ad = kisa.format(gun.getTime());
            etiketler[i] = ad.length() > 3 ? ad.substring(0, 3) : ad;
            gun.add(Calendar.DAY_OF_YEAR, 1);
        }
        ((TextView) findViewById(R.id.tvProfilHafta))
                .setText(getString(R.string.pr_haftalik_ozet, toplam, toplam / 7));
        ((KaloriCubuklari) findViewById(R.id.cubuklarProfil)).setVeri(degerler, etiketler, gunlukHedef());
    }

    // Kullanıcının kaydettiği fotoğraflar yatay şeritte gösterilir
    private void fotograflariGoster() {
        LinearLayout serit = findViewById(R.id.fotoSerit);
        serit.removeAllViews();
        int adet = 0;
        for (Ogun o : new OgunDeposu(this).tumu()) {
            String yol = o.getFotoYolu();
            if (yol == null || !new File(yol).exists()) continue;
            ImageView iv = (ImageView) getLayoutInflater().inflate(R.layout.item_foto_kucuk, serit, false);
            iv.setImageBitmap(BitmapFactory.decodeFile(yol));
            serit.addView(iv);
            adet++;
        }
        findViewById(R.id.tvFotoYok).setVisibility(adet == 0 ? View.VISIBLE : View.GONE);
    }
}
