package com.example.kaloritakipuygulamasi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.kaloritakipuygulamasi.uyelik.Dogrulama;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Ulke;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Kayıt ekranı: ad, e-posta, telefon (ülke kodu seçilebilir), şifre, güvenlik sorusu
public class KayitActivity extends TemelActivity {

    private TextInputLayout tilAd, tilEposta, tilTelefon, tilSifre, tilSifre2, tilCevap;
    private TextInputEditText etAd, etEposta, etTelefon, etSifre, etSifre2, etCevap;
    private Spinner spUlke, spSoru;
    private KullaniciDeposu kullaniciDeposu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kayit);
        kenarBosluklariniAyarla(R.id.kok);
        ustButonlariAyarla();

        kullaniciDeposu = new KullaniciDeposu(this);

        tilAd = findViewById(R.id.tilAd);
        tilEposta = findViewById(R.id.tilEposta);
        tilTelefon = findViewById(R.id.tilTelefon);
        tilSifre = findViewById(R.id.tilSifre);
        tilSifre2 = findViewById(R.id.tilSifre2);
        tilCevap = findViewById(R.id.tilCevap);
        etAd = findViewById(R.id.etAd);
        etEposta = findViewById(R.id.etEposta);
        etTelefon = findViewById(R.id.etTelefon);
        etSifre = findViewById(R.id.etSifre);
        etSifre2 = findViewById(R.id.etSifre2);
        etCevap = findViewById(R.id.etCevap);
        spUlke = findViewById(R.id.spUlke);
        spSoru = findViewById(R.id.spSoru);

        ArrayAdapter<Ulke> adaptor = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Ulke.liste());
        adaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUlke.setAdapter(adaptor);

        Button btnKayit = findViewById(R.id.btnKayit);
        Button btnGeri = findViewById(R.id.btnGeri);
        btnKayit.setOnClickListener(v -> kayitOl());
        btnGeri.setOnClickListener(v -> finish());
    }

    // Alan boşsa/hatalıysa hata yazısını gösterir, sonucu döndürür
    private boolean kontrol(TextInputLayout til, boolean gecerli, int mesaj) {
        til.setError(gecerli ? null : getString(mesaj));
        return gecerli;
    }

    private void kayitOl() {
        String ad = etAd.getText().toString().trim();
        String eposta = etEposta.getText().toString().trim();
        String telefon = etTelefon.getText().toString();
        String sifre = etSifre.getText().toString();
        String sifre2 = etSifre2.getText().toString();
        String cevap = etCevap.getText().toString().trim();
        Ulke ulke = (Ulke) spUlke.getSelectedItem();

        // Tüm alanlar kontrol edilir ki kullanıcı hepsini birden görsün
        boolean tamam = true;
        tamam &= kontrol(tilAd, !ad.isEmpty(), R.string.hata_ad);
        tamam &= kontrol(tilEposta, Dogrulama.epostaGecerliMi(eposta), R.string.hata_eposta);
        tamam &= kontrol(tilTelefon, Dogrulama.telefonGecerliMi(ulke, telefon), R.string.hata_telefon);
        tamam &= kontrol(tilSifre, Dogrulama.sifreGecerliMi(sifre), R.string.hata_sifre_kisa);
        tamam &= kontrol(tilSifre2, sifre.equals(sifre2), R.string.hata_sifre_eslesmiyor);
        tamam &= kontrol(tilCevap, !cevap.isEmpty(), R.string.hata_cevap);
        if (!tamam) return;

        long id = kullaniciDeposu.kayitOl(ad, eposta, ulke.getKod(),
                Dogrulama.telefonuDuzenle(telefon), sifre,
                spSoru.getSelectedItemPosition(), cevap);
        if (id == -1) {
            tilEposta.setError(getString(R.string.hata_eposta_kayitli));
            return;
        }

        Toast.makeText(this, R.string.mesaj_kayit_ok, Toast.LENGTH_SHORT).show();
        Oturum.girisYap(this, (int) id);
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
