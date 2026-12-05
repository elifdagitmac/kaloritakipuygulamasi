package com.example.kaloritakipuygulamasi;

import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.db.BesinDeposu;
import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.hesap.HesapSonucu;
import com.example.kaloritakipuygulamasi.hesap.KaloriHesaplayici;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.model.OgunKalemi;
import com.example.kaloritakipuygulamasi.model.Yiyecek;
import com.example.kaloritakipuygulamasi.oneri.OneriMotoru;
import com.example.kaloritakipuygulamasi.su.SuAyar;
import com.example.kaloritakipuygulamasi.widget.WidgetGuncelle;
import com.example.kaloritakipuygulamasi.su.SuDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Kullanici;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// "Bugün" ekranı: fotoğraf çek, besinleri yaz, hesapla ve kaydet
public class MainActivity extends TemelActivity {

    private OgunDeposu ogunDeposu;
    private BesinDeposu besinDeposu;
    private KaloriHesaplayici hesaplayici;

    private TextView tvToplam, tvBos, tvYenen, tvHedef;
    private KaloriHalkasi halka;
    private KaloriCubuklari cubuklar;
    private ImageView ivFoto;
    private EditText etListe;
    private ListView lvOgunler;

    private TextView tvOneriBaslik, tvOneriAd, tvOneriDetay, tvOneriHak, tvOneriKcal, tvOneriPorsiyon;
    private View oneriEtiketler;
    private Button btnOneriBaska, btnOneriEkle;
    private OneriMotoru oneriMotoru;
    private OneriMotoru.Oneri suankiOneri;   // ekranda gösterilen öneri
    private int bugunToplam;
    private int secilenSaatDk = -1;   // kullanıcının seçtiği yeme saati (-1: şimdiki saat)
    private Button btnSaat;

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
        // Üst bant koyu yeşil olduğu için durum çubuğu simgeleri açık renk olsun
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);
        sekmeleriAyarla(true);
        ustButonlariAyarla();
        menuyuKur();

        Kullanici kullanici = new KullaniciDeposu(this).bul(Oturum.kullaniciId(this));
        if (kullanici == null) {   // kullanıcı silinmişse oturumu kapat
            Oturum.cikisYap(this);
            girisEkraninaGit();
            return;
        }
        kullaniciBasliginiAyarla(kullanici);

        ogunDeposu = new OgunDeposu(this);
        besinDeposu = new BesinDeposu(this);
        hesaplayici = new KaloriHesaplayici(besinDeposu.tumuIsimlerle());
        oneriMotoru = new OneriMotoru(this);

        lvOgunler = findViewById(R.id.lvOgunler);
        // Halka, grafik ve öğün ekleme kartları listenin en üstünde durur (kaydırılınca birlikte kayar)
        View ust = getLayoutInflater().inflate(R.layout.ekran_bugun_ust, lvOgunler, false);
        lvOgunler.addHeaderView(ust, null, false);

        tvToplam = ust.findViewById(R.id.tvToplam);
        tvBos = ust.findViewById(R.id.tvBos);
        tvYenen = ust.findViewById(R.id.tvYenen);
        tvHedef = ust.findViewById(R.id.tvHedef);
        halka = ust.findViewById(R.id.halka);
        cubuklar = ust.findViewById(R.id.cubuklar);
        Button btnFoto = ust.findViewById(R.id.btnFoto);
        Button btnKaydet = ust.findViewById(R.id.btnKaydet);
        ivFoto = ust.findViewById(R.id.ivFoto);
        etListe = ust.findViewById(R.id.etListe);
        tvOneriBaslik = ust.findViewById(R.id.tvOneriBaslik);
        tvOneriAd = ust.findViewById(R.id.tvOneriAd);
        tvOneriDetay = ust.findViewById(R.id.tvOneriDetay);
        tvOneriHak = ust.findViewById(R.id.tvOneriHak);
        tvOneriKcal = ust.findViewById(R.id.tvOneriKcal);
        tvOneriPorsiyon = ust.findViewById(R.id.tvOneriPorsiyon);
        oneriEtiketler = ust.findViewById(R.id.oneriEtiketler);
        btnSaat = ust.findViewById(R.id.btnSaat);
        btnSaat.setOnClickListener(v -> saatSec());
        btnOneriBaska = ust.findViewById(R.id.btnOneriBaska);
        btnOneriEkle = ust.findViewById(R.id.btnOneriEkle);
        btnOneriBaska.setOnClickListener(v -> yeniOneri(true));
        btnOneriEkle.setOnClickListener(v -> oneriyiListeyeEkle());

        // Su kartı: bir dokunuşla bardak ekler, karta basınca su ekranı açılır
        suDeposu = new SuDeposu(this);
        tvSuKart = ust.findViewById(R.id.tvSuKart);
        pbSuKart = ust.findViewById(R.id.pbSuKart);
        ust.findViewById(R.id.btnSuIctim).setOnClickListener(v -> {
            suDeposu.degistir(Oturum.kullaniciId(this), bugunTarihi(), 1);
            suKartiniGuncelle();
        });
        ust.findViewById(R.id.kartSu).setOnClickListener(v ->
                startActivity(new android.content.Intent(this, SuActivity.class)));

        btnFoto.setOnClickListener(v -> fotoCek());
        btnKaydet.setOnClickListener(v -> kaydet());

        // Uzun bas: öğünü sil
        lvOgunler.setOnItemLongClickListener((parent, view, pos, id) -> {
            int sira = pos - lvOgunler.getHeaderViewsCount();
            if (sira < 0 || sira >= liste.size()) return false;
            Ogun ogun = liste.get(sira);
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
        suKartiniGuncelle();
        WidgetGuncelle.hepsi(this);
    }

    private SuDeposu suDeposu;
    private TextView tvSuKart;
    private ProgressBar pbSuKart;

    private void suKartiniGuncelle() {
        int kid = Oturum.kullaniciId(this);
        int hedef = new SuAyar(this, kid).hedef();
        int bardak = suDeposu.bardak(kid, bugunTarihi());
        tvSuKart.setText(getString(R.string.su_bardak, bardak, hedef));
        pbSuKart.setMax(hedef);
        pbSuKart.setProgress(Math.min(bardak, hedef));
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
                        hesaplayici = new KaloriHesaplayici(besinDeposu.tumuIsimlerle());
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
        String saat = secilenSaatDk >= 0
                ? OneriMotoru.saatYaz(secilenSaatDk)
                : new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        secilenSaatDk = -1;   // bir sonraki öğün için tekrar şimdiki saat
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
        suankiOneri = null;   // yenen yemekten sonra kalan kalori değişti: yeni öneri (hak harcamaz)
        cekilenFoto = null;
        ivFoto.setVisibility(View.GONE);
        listeyiYenile();
    }

    // Çekilen fotoğrafı uygulamanın kendi klasörüne yazar, yolunu döndürür (foto yoksa null)
    private String fotoyuKaydet() {
        if (cekilenFoto == null) return null;
        File klasor = new File(getFilesDir(), "fotograflar");
        if (!klasor.exists() && !klasor.mkdirs()) return null;   // klasör açılamadıysa fotoğrafsız kaydet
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
        tvToplam.setText(getString(R.string.toplam_format, toplam, gunlukHedef()));
        tvYenen.setText(String.valueOf(toplam));
        tvYenen.setTextColor(androidx.core.content.ContextCompat.getColor(this,
                toplam * 100 >= gunlukHedef() * 65 ? KaloriRengi.renk(toplam, gunlukHedef()) : R.color.ka_yazi));
        tvHedef.setText(String.valueOf(gunlukHedef()));
        halka.setDeger(toplam, gunlukHedef());
        bugunToplam = toplam;
        if (suankiOneri == null) yeniOneri(false); else oneriyiGoster();
        tvBos.setVisibility(liste.isEmpty() ? View.VISIBLE : View.GONE);
        haftaGrafiginiCiz();
    }

    // Son 7 günün toplam kalorisini çubuk grafiğe verir
    private void haftaGrafiginiCiz() {
        SimpleDateFormat anahtar = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat kisa = new SimpleDateFormat("EEE", getResources().getConfiguration().getLocales().get(0));
        Calendar bas = Calendar.getInstance();
        bas.add(Calendar.DAY_OF_YEAR, -6);
        List<Ogun> hafta = ogunDeposu.tarihAraligi(anahtar.format(bas.getTime()), bugunTarihi());

        int[] degerler = new int[7];
        String[] etiketler = new String[7];
        int[] haftaGunleri = new int[7];
        Calendar gun = (Calendar) bas.clone();
        for (int i = 0; i < 7; i++) {
            String tarih = anahtar.format(gun.getTime());
            for (Ogun o : hafta) {
                if (o.getTarih().equals(tarih)) degerler[i] += o.toplamKalori();
            }
            String ad = kisa.format(gun.getTime());
            etiketler[i] = ad.length() > 3 ? ad.substring(0, 3) : ad;
            haftaGunleri[i] = gun.get(Calendar.DAY_OF_WEEK);
            gun.add(Calendar.DAY_OF_YEAR, 1);
        }
        cubuklar.setVeri(degerler, etiketler, gunlukHedef(), haftaGunleri);
    }

    // Kalan kaloriye ve saate göre yeni öneri seçer. harca=true ise "başka bir şey öner" hakkından düşer.
    private void yeniOneri(boolean harca) {
        int kid = Oturum.kullaniciId(this);
        String bugun = bugunTarihi();
        if (harca && !oneriMotoru.hakHarca(kid, bugun)) {
            oneriyiGoster();
            return;
        }
        int hedef = gunlukHedef();
        int tur = OneriMotoru.ogunTuru(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        int ogunHedefi = OneriMotoru.ogunHedefi(hedef, hedef - bugunToplam, tur);
        String dil = OneriMotoru.desteklenenDil(
                getResources().getConfiguration().getLocales().get(0).getLanguage());
        int haric = suankiOneri != null ? suankiOneri.besinId : -1;
        Profil profil = new ProfilDeposu(this).bul(kid);
        suankiOneri = oneriMotoru.oner(ogunHedefi, tur, dil, haric, profil == null ? OneriMotoru.AMAC_KORU : profil.amac);
        oneriyiGoster();
    }

    private void oneriyiGoster() {
        int tur = OneriMotoru.ogunTuru(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        tvOneriBaslik.setText(tur == OneriMotoru.KAHVALTI ? R.string.ka_oneri_kahvalti
                : tur == OneriMotoru.OGLE ? R.string.ka_oneri_ogle
                : tur == OneriMotoru.AKSAM ? R.string.ka_oneri_aksam : R.string.ka_oneri_ara);
        btnSaatGuncelle();
        if (suankiOneri == null) {
            tvOneriAd.setText(R.string.ka_oneri_yok);
            tvOneriDetay.setText("");
            oneriEtiketler.setVisibility(View.GONE);
            btnOneriEkle.setEnabled(false);
        } else {
            tvOneriAd.setText(suankiOneri.ad);
            oneriEtiketler.setVisibility(View.VISIBLE);
            tvOneriKcal.setText(getString(R.string.ka_oneri_kcal, suankiOneri.kalori));
            tvOneriPorsiyon.setText(getString(R.string.ka_oneri_porsiyon, suankiOneri.porsiyon, suankiOneri.birim));
            String dil = OneriMotoru.desteklenenDil(getResources().getConfiguration().getLocales().get(0).getLanguage());
            int saatDk = OneriMotoru.onerilenSaatDk(tur, dil, sonOgunDakikasi(), simdiDakika());
            tvOneriDetay.setText(getString(R.string.ka_oneri_hedef, suankiOneri.hedefKalori) + "\n"
                    + getString(R.string.ka_oneri_saat, OneriMotoru.saatYaz(saatDk)));
            btnOneriEkle.setEnabled(true);
        }
        int kalan = oneriMotoru.kalanHak(Oturum.kullaniciId(this), bugunTarihi());
        btnOneriBaska.setEnabled(kalan > 0);
        tvOneriHak.setText(kalan > 0
                ? getString(R.string.ka_oneri_hak, kalan, OneriMotoru.GUNLUK_HAK)
                : getString(R.string.ka_oneri_bitti));
    }

    // Öneriyi "Öğün ekle" kutusuna "1 porsiyon ..." diye yazar
    private void oneriyiListeyeEkle() {
        if (suankiOneri == null) return;
        String mevcut = etListe.getText().toString().trim();
        String yeni = "1 porsiyon " + suankiOneri.ad;
        etListe.setText(mevcut.isEmpty() ? yeni : mevcut + ", " + yeni);
        Toast.makeText(this, R.string.ka_oneri_eklendi, Toast.LENGTH_SHORT).show();
    }

    private int simdiDakika() {
        Calendar c = Calendar.getInstance();
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    // Bugün girilen öğünlerin en geç saati (dakika); öğün yoksa -1
    private int sonOgunDakikasi() {
        int son = -1;
        if (liste == null) return son;
        for (Ogun o : liste) {
            try {
                String[] p = o.getSaat().split(":");
                son = Math.max(son, Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]));
            } catch (RuntimeException e) {
                // bozuk saat kaydı varsa atla
            }
        }
        return son;
    }

    private void btnSaatGuncelle() {
        int dk = secilenSaatDk >= 0 ? secilenSaatDk : simdiDakika();
        btnSaat.setText(getString(R.string.ka_yeme_saati, OneriMotoru.saatYaz(dk)));
    }

    // Kullanıcı öğünü hangi saatte yediğini seçer (seçmezse şimdiki saat kullanılır)
    private void saatSec() {
        int dk = secilenSaatDk >= 0 ? secilenSaatDk : simdiDakika();
        new android.app.TimePickerDialog(this, (v, saat, dakika) -> {
            secilenSaatDk = saat * 60 + dakika;
            btnSaatGuncelle();
        }, dk / 60, dk % 60, true).show();
    }
}
