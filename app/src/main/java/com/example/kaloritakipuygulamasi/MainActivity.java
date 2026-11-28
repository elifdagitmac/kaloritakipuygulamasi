package com.example.kaloritakipuygulamasi;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.example.kaloritakipuygulamasi.db.BesinDeposu;
import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.hesap.HesapSonucu;
import com.example.kaloritakipuygulamasi.hesap.KaloriHesaplayici;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;
import com.example.kaloritakipuygulamasi.model.Yiyecek;
import com.example.kaloritakipuygulamasi.uyelik.Kullanici;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// "Bugün" ekranı: fotoğraf çek, besinleri yaz, hesapla ve kaydet
public class MainActivity extends TemelActivity {

    private OgunDeposu ogunDeposu;
    private BesinDeposu besinDeposu;
    private KaloriHesaplayici hesaplayici;

    private TextView tvToplam, tvBos;
    private Button btnFoto, btnKaydet;
    private ImageView ivFoto;
    private EditText etListe;
    private ListView lvOgunler;

    private List<Ogun> liste;
    private Bitmap cekilenFoto;   // henüz kaydedilmemiş fotoğraf (yoksa null)

    // Kamera uygulamasını açar, dönen küçük fotoğrafı alır
    private final ActivityResultLauncher<Void> fotoCekici = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    cekilenFoto = bitmap;
                    ivFoto.setImageBitmap(bitmap);
                    ivFoto.setVisibility(View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Giriş yapılmadıysa giriş ekranına gönder
        if (!Oturum.girisVarMi(this)) {
            girisEkraninaGit();
            return;
        }

        setContentView(R.layout.activity_main);
        kenarBosluklariniAyarla(R.id.kok);
        sekmeleriAyarla(true);
        ustButonlariAyarla();

        Kullanici kullanici = new KullaniciDeposu(this).bul(Oturum.kullaniciId(this));
        if (kullanici == null) {   // kullanıcı silinmişse oturumu kapat
            Oturum.cikisYap(this);
            girisEkraninaGit();
            return;
        }
        ((TextView) findViewById(R.id.tvHosgeldin))
                .setText(getString(R.string.hos_geldin_format, kullanici.getAd()));

        ogunDeposu = new OgunDeposu(this);
        besinDeposu = new BesinDeposu(this);
        hesaplayici = new KaloriHesaplayici(besinDeposu.tumu());

        tvToplam = findViewById(R.id.tvToplam);
        tvBos = findViewById(R.id.tvBos);
        btnFoto = findViewById(R.id.btnFoto);
        btnKaydet = findViewById(R.id.btnKaydet);
        ivFoto = findViewById(R.id.ivFoto);
        etListe = findViewById(R.id.etListe);
        lvOgunler = findViewById(R.id.lvOgunler);
        lvOgunler.setEmptyView(tvBos);

        btnFoto.setOnClickListener(v -> fotoCek());
        btnKaydet.setOnClickListener(v -> kaydet());

        // Uzun bas: öğünü sil
        lvOgunler.setOnItemLongClickListener((parent, view, pos, id) -> {
            Ogun ogun = liste.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle(R.string.ogun_silinsin)
                    .setMessage(ogun.ozet())
                    .setPositiveButton(R.string.sil, (d, w) -> {
                        ogunDeposu.sil(ogun.getId());
                        listeyiYenile();
                    })
                    .setNegativeButton(R.string.vazgec, null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ogunDeposu == null) return;   // giriş ekranına yönlendirildiyse
        listeyiYenile();
    }

    private void fotoCek() {
        try {
            fotoCekici.launch(null);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.kamera_yok, Toast.LENGTH_SHORT).show();
        }
    }

    private void kaydet() {
        String metin = etListe.getText().toString().trim();
        if (metin.isEmpty()) {
            Toast.makeText(this, R.string.yediklerinizi_yazin, Toast.LENGTH_SHORT).show();
            return;
        }

        HesapSonucu sonuc = hesaplayici.hesapla(metin);

        // Tabloda olmayan besin varsa kullanıcıya sor
        if (!sonuc.getBulunamayanlar().isEmpty()) {
            bilinmeyenBesinSor(sonuc);
            return;
        }
        sonucuKaydet(sonuc);
    }

    // Tabloda olmayan besini kullanıcı kendisi ekleyebilir
    private void bilinmeyenBesinSor(HesapSonucu sonuc) {
        String parca = sonuc.getBulunamayanlar().get(0);
        String ad = hesaplayici.besinAdiniAyikla(parca);
        if (ad.isEmpty()) {
            Toast.makeText(this, getString(R.string.besin_adi_anlasilmadi, parca), Toast.LENGTH_LONG).show();
            return;
        }

        int bosluk = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout kutu = new LinearLayout(this);
        kutu.setOrientation(LinearLayout.VERTICAL);
        kutu.setPadding(bosluk, bosluk / 2, bosluk, 0);

        EditText etPorsiyon = new EditText(this);
        etPorsiyon.setHint(R.string.porsiyon_hint);
        etPorsiyon.setInputType(InputType.TYPE_CLASS_NUMBER);
        kutu.addView(etPorsiyon);

        EditText etKalori = new EditText(this);
        etKalori.setHint(R.string.kalori_hint);
        etKalori.setInputType(InputType.TYPE_CLASS_NUMBER);
        kutu.addView(etKalori);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.tabloda_yok_format, ad))
                .setMessage(R.string.tabloda_yok_mesaj)
                .setView(kutu)
                .setPositiveButton(R.string.ekle, (d, w) -> {
                    try {
                        int porsiyon = Integer.parseInt(etPorsiyon.getText().toString().trim());
                        int kalori = Integer.parseInt(etKalori.getText().toString().trim());
                        if (porsiyon <= 0) throw new NumberFormatException();
                        besinDeposu.ekle(new Yiyecek(0, ad, porsiyon, kalori));
                        hesaplayici = new KaloriHesaplayici(besinDeposu.tumu());
                        kaydet();   // yeniden dene (başka bilinmeyen besin varsa onu sorar)
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, R.string.gecerli_sayilar, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.atla, (d, w) -> {
                    if (sonuc.getKalemler().isEmpty()) {
                        Toast.makeText(this, R.string.kaydedilecek_yok, Toast.LENGTH_SHORT).show();
                    } else {
                        sonucuKaydet(sonuc);
                    }
                })
                .show();
    }

    private void sonucuKaydet(HesapSonucu sonuc) {
        String saat = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        Ogun ogun = new Ogun(0, bugunTarihi(), saat, fotoyuKaydet());
        for (OgunKalemi k : sonuc.getKalemler()) {
            ogun.kalemEkle(k);
        }
        ogunDeposu.ekle(ogun);

        String mesaj = getString(R.string.kaydedildi_format, sonuc.toplamKalori());
        if (!sonuc.getBulunamayanlar().isEmpty()) {
            mesaj += "\n" + getString(R.string.atlandi_format,
                    String.join(", ", sonuc.getBulunamayanlar()));
        }
        Toast.makeText(this, mesaj, Toast.LENGTH_LONG).show();

        etListe.setText("");
        cekilenFoto = null;
        ivFoto.setVisibility(View.GONE);
        listeyiYenile();
    }

    // Çekilen fotoğrafı uygulamanın kendi klasörüne yazar, yolunu döndürür (foto yoksa null)
    private String fotoyuKaydet() {
        if (cekilenFoto == null) return null;
        File klasor = new File(getFilesDir(), "fotograflar");
        klasor.mkdirs();
        File dosya = new File(klasor, "ogun_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(dosya)) {
            cekilenFoto.compress(Bitmap.CompressFormat.JPEG, 90, out);
        } catch (IOException e) {
            return null;
        }
        return dosya.getAbsolutePath();
    }

    private void listeyiYenile() {
        String bugun = bugunTarihi();
        liste = ogunDeposu.tarihAraligi(bugun, bugun);
        lvOgunler.setAdapter(new OgunAdaptoru(this, liste));

        int toplam = 0;
        for (Ogun o : liste) {
            toplam += o.toplamKalori();
        }
        tvToplam.setText(getString(R.string.toplam_format, toplam, GUNLUK_HEDEF));
    }
}
