package com.example.kaloritakipuygulamasi;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.example.kaloritakipuygulamasi.uyelik.Dogrulama;
import com.example.kaloritakipuygulamasi.uyelik.Kullanici;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Giriş ekranı: e-posta + şifre. Kayıt ve "şifremi unuttum" ekranlarına yönlendirir.
public class GirisActivity extends TemelActivity {

    private TextInputLayout tilEposta, tilSifre;
    private TextInputEditText etEposta, etSifre;
    private KullaniciDeposu kullaniciDeposu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Zaten giriş yapılmışsa doğrudan ana ekrana geç
        if (Oturum.girisVarMi(this)) {
            ustEkranaGec();
            return;
        }

        setContentView(R.layout.activity_giris);
        kenarBosluklariniAyarla(R.id.kok);
        ustButonlariAyarla();

        kullaniciDeposu = new KullaniciDeposu(this);
        tilEposta = findViewById(R.id.tilEposta);
        tilSifre = findViewById(R.id.tilSifre);
        etEposta = findViewById(R.id.etEposta);
        etSifre = findViewById(R.id.etSifre);

        Button btnGiris = findViewById(R.id.btnGiris);
        Button btnKayit = findViewById(R.id.btnKayit);
        Button btnUnuttum = findViewById(R.id.btnUnuttum);

        btnGiris.setOnClickListener(v -> girisYap());
        btnKayit.setOnClickListener(v -> startActivity(new Intent(this, KayitActivity.class)));
        btnUnuttum.setOnClickListener(v -> startActivity(new Intent(this, SifreUnuttumActivity.class)));
    }

    private void girisYap() {
        tilEposta.setError(null);
        tilSifre.setError(null);

        String eposta = etEposta.getText().toString().trim();
        String sifre = etSifre.getText().toString();

        if (!Dogrulama.epostaGecerliMi(eposta)) {
            tilEposta.setError(getString(R.string.hata_eposta));
            return;
        }
        if (sifre.isEmpty()) {
            tilSifre.setError(getString(R.string.hata_sifre_bos));
            return;
        }

        Kullanici k = kullaniciDeposu.girisYap(eposta, sifre);
        if (k == null) {
            // Hangisinin yanlış olduğunu söylemeyiz (güvenlik)
            tilSifre.setError(getString(R.string.hata_giris));
            return;
        }
        Oturum.girisYap(this, k.getId());
        Toast.makeText(this, getString(R.string.hos_geldin_format, k.getAd()), Toast.LENGTH_SHORT).show();
        ustEkranaGec();
    }

    private void ustEkranaGec() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
