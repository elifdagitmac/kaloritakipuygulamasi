package com.example.kaloritakipuygulamasi;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.kaloritakipuygulamasi.uyelik.Dogrulama;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Ulke;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

// Şifremi unuttum: 1) e-posta + telefon eşleşmesi, 2) güvenlik sorusu, 3) yeni şifre
public class SifreUnuttumActivity extends TemelActivity {

    private TextInputLayout tilEposta, tilTelefon, tilCevap, tilYeni, tilYeni2;
    private TextInputEditText etEposta, etTelefon, etCevap, etYeni, etYeni2;
    private Spinner spUlke;
    private Button btnDevam;
    private View grup2;
    private TextView tvSoru;
    private KullaniciDeposu kullaniciDeposu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sifre_unuttum);
        kenarBosluklariniAyarla(R.id.kok);
        ustButonlariAyarla();

        kullaniciDeposu = new KullaniciDeposu(this);

        tilEposta = findViewById(R.id.tilEposta);
        tilTelefon = findViewById(R.id.tilTelefon);
        tilCevap = findViewById(R.id.tilCevap);
        tilYeni = findViewById(R.id.tilYeni);
        tilYeni2 = findViewById(R.id.tilYeni2);
        etEposta = findViewById(R.id.etEposta);
        etTelefon = findViewById(R.id.etTelefon);
        etCevap = findViewById(R.id.etCevap);
        etYeni = findViewById(R.id.etYeni);
        etYeni2 = findViewById(R.id.etYeni2);
        spUlke = findViewById(R.id.spUlke);
        btnDevam = findViewById(R.id.btnDevam);
        grup2 = findViewById(R.id.grup2);
        tvSoru = findViewById(R.id.tvSoru);

        ArrayAdapter<Ulke> adaptor = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Ulke.liste());
        adaptor.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUlke.setAdapter(adaptor);

        btnDevam.setOnClickListener(v -> birinciAdim());
        ((Button) findViewById(R.id.btnDegistir)).setOnClickListener(v -> ikinciAdim());
        ((Button) findViewById(R.id.btnGeri)).setOnClickListener(v -> finish());
    }

    // E-posta ve telefon kayıttakiyle aynıysa güvenlik sorusunu gösterir
    private void birinciAdim() {
        String eposta = etEposta.getText().toString().trim();
        String telefon = etTelefon.getText().toString();
        Ulke ulke = (Ulke) spUlke.getSelectedItem();

        boolean epostaTamam = Dogrulama.epostaGecerliMi(eposta);
        boolean telefonTamam = Dogrulama.telefonGecerliMi(ulke, telefon);
        tilEposta.setError(epostaTamam ? null : getString(R.string.hata_eposta));
        tilTelefon.setError(telefonTamam ? null : getString(R.string.hata_telefon));
        if (!epostaTamam || !telefonTamam) return;

        int soruNo = kullaniciDeposu.guvenlikSorusuNo(
                eposta, ulke.getKod(), Dogrulama.telefonuDuzenle(telefon));
        String[] sorular = getResources().getStringArray(R.array.guvenlik_sorulari);
        if (soruNo < 0 || soruNo >= sorular.length) {
            tilTelefon.setError(getString(R.string.hata_bilgiler_uyusmuyor));
            return;
        }

        tvSoru.setText(sorular[soruNo]);
        grup2.setVisibility(View.VISIBLE);
        // 1. adımdaki alanlar kilitlenir
        etEposta.setEnabled(false);
        etTelefon.setEnabled(false);
        spUlke.setEnabled(false);
        btnDevam.setEnabled(false);
    }

    // Güvenlik cevabı doğruysa yeni şifreyi kaydeder
    private void ikinciAdim() {
        String cevap = etCevap.getText().toString().trim();
        String yeni = etYeni.getText().toString();
        String yeni2 = etYeni2.getText().toString();

        boolean cevapTamam = !cevap.isEmpty();
        boolean sifreTamam = Dogrulama.sifreGecerliMi(yeni);
        boolean esTamam = yeni.equals(yeni2);
        tilCevap.setError(cevapTamam ? null : getString(R.string.hata_cevap));
        tilYeni.setError(sifreTamam ? null : getString(R.string.hata_sifre_kisa));
        tilYeni2.setError(esTamam ? null : getString(R.string.hata_sifre_eslesmiyor));
        if (!cevapTamam || !sifreTamam || !esTamam) return;

        String eposta = etEposta.getText().toString().trim();
        if (kullaniciDeposu.sifreyiYenile(eposta, cevap, yeni)) {
            Toast.makeText(this, R.string.mesaj_sifre_ok, Toast.LENGTH_LONG).show();
            finish();   // giriş ekranına döner
        } else {
            tilCevap.setError(getString(R.string.hata_cevap_yanlis));
        }
    }
}
