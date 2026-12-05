package com.example.kaloritakipuygulamasi;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kaloritakipuygulamasi.db.BesinDeposu;
import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.hesap.HesapSonucu;
import com.example.kaloritakipuygulamasi.hesap.KaloriHesaplayici;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Widgetten açılan küçük pencere: yazıyla ve isteğe bağlı fotoğrafla hızlıca öğün ekler
public class HizliEkleActivity extends AppCompatActivity {
    private EditText etYaz;
    private ImageView ivFoto;
    private Bitmap foto;

    private final ActivityResultLauncher<Void> fotoCekici = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    foto = bitmap;
                    ivFoto.setImageBitmap(bitmap);
                    ivFoto.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Oturum.girisVarMi(this)) {
            startActivity(new android.content.Intent(this, GirisActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_hizli_ekle);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        etYaz = findViewById(R.id.etHizliYaz);
        ivFoto = findViewById(R.id.ivHizliFoto);
        findViewById(R.id.btnHizliKamera).setOnClickListener(v -> kameraAc());
        findViewById(R.id.btnHizliIptal).setOnClickListener(v -> finish());
        findViewById(R.id.btnHizliKaydet).setOnClickListener(v -> kaydet());

        if (getIntent().getBooleanExtra("kamera", false) && savedInstanceState == null) kameraAc();
    }

    private void kameraAc() {
        try {
            fotoCekici.launch(null);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.kamera_yok, Toast.LENGTH_SHORT).show();
        }
    }

    private void kaydet() {
        String metin = etYaz.getText().toString().trim();
        if (metin.isEmpty()) {
            Toast.makeText(this, R.string.yediklerinizi_yazin, Toast.LENGTH_SHORT).show();
            return;
        }
        HesapSonucu sonuc = new KaloriHesaplayici(new BesinDeposu(this).tumuIsimlerle()).hesapla(metin);
        if (sonuc.getKalemler().isEmpty()) {
            Toast.makeText(this, getString(R.string.h_bulunamadi, String.join(", ", sonuc.getBulunamayanlar())),
                    Toast.LENGTH_LONG).show();
            return;
        }
        String saat = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        String bugun = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        Ogun ogun = new Ogun(0, bugun, saat, fotoyuKaydet());
        for (OgunKalemi k : sonuc.getKalemler()) ogun.kalemEkle(k);
        new OgunDeposu(this).ekle(ogun);   // widgetler de yenilenir

        String mesaj = getString(R.string.kaydedildi_format, sonuc.toplamKalori());
        if (!sonuc.getBulunamayanlar().isEmpty()) {
            mesaj += "\n" + getString(R.string.atlandi_format, String.join(", ", sonuc.getBulunamayanlar()));
        }
        Toast.makeText(this, mesaj, Toast.LENGTH_LONG).show();
        finish();
    }

    private String fotoyuKaydet() {
        if (foto == null) return null;
        File klasor = new File(getFilesDir(), "fotograflar");
        if (!klasor.exists() && !klasor.mkdirs()) return null;
        File dosya = new File(klasor, "ogun_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(dosya)) {
            foto.compress(Bitmap.CompressFormat.JPEG, 90, out);
        } catch (IOException e) {
            return null;
        }
        return dosya.getAbsolutePath();
    }
}
