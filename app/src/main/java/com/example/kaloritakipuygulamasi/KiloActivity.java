package com.example.kaloritakipuygulamasi;

import android.Manifest;
import android.app.TimePickerDialog;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.kilo.KiloAyar;
import com.example.kaloritakipuygulamasi.kilo.KiloDeposu;
import com.example.kaloritakipuygulamasi.kilo.KiloGrafik;
import com.example.kaloritakipuygulamasi.kilo.KiloHatirlatici;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Kilo takibi: tartı girişi, değişim grafiği, geçmiş ve tartı hatırlatıcısı
public class KiloActivity extends TemelActivity {
    private int kullaniciId;
    private KiloDeposu depo;
    private KiloAyar ayar;
    private ProfilDeposu profilDeposu;

    private TextView tvSuanki, tvDegisim, tvGrafikBos, tvGecmis, tvHatNot;
    private EditText etKilo;
    private KiloGrafik grafik;
    private SwitchCompat swHat;
    private MaterialButtonToggleGroup grupSik;
    private Button btnGun, btnSaat;
    private boolean ayarYukleniyor;

    private final ActivityResultLauncher<String> izinIstegi =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), verildi -> {
                if (!verildi) Toast.makeText(this, R.string.su_izin_yok, Toast.LENGTH_LONG).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kilo);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);

        kullaniciId = Oturum.kullaniciId(this);
        depo = new KiloDeposu(this);
        ayar = new KiloAyar(this, kullaniciId);
        profilDeposu = new ProfilDeposu(this);

        tvSuanki = findViewById(R.id.tvKiloSuanki);
        tvDegisim = findViewById(R.id.tvKiloDegisim);
        tvGrafikBos = findViewById(R.id.tvKiloGrafikBos);
        tvGecmis = findViewById(R.id.tvKiloGecmis);
        tvHatNot = findViewById(R.id.tvKiloHatNot);
        etKilo = findViewById(R.id.etKilo);
        grafik = findViewById(R.id.kiloGrafik);
        swHat = findViewById(R.id.swKiloHat);
        grupSik = findViewById(R.id.grupKiloSik);
        btnGun = findViewById(R.id.btnKiloGun);
        btnSaat = findViewById(R.id.btnKiloSaat);

        findViewById(R.id.btnGeri).setOnClickListener(v -> finish());
        findViewById(R.id.btnKiloKaydet).setOnClickListener(v -> kaydet());

        swHat.setOnCheckedChangeListener((b, acik) -> {
            if (ayarYukleniyor) return;
            ayar.hatirlaticiYaz(acik);
            if (acik) {
                if (Build.VERSION.SDK_INT >= 33) izinIstegi.launch(Manifest.permission.POST_NOTIFICATIONS);
                KiloHatirlatici.planla(this);
            } else {
                KiloHatirlatici.iptal(this);
            }
            hatirlaticiyiGoster();
        });
        grupSik.addOnButtonCheckedListener((g, id, secildi) -> {
            if (!secildi || ayarYukleniyor) return;
            ayar.gunlukYaz(id == R.id.btnKiloGunluk);
            if (ayar.hatirlatici()) KiloHatirlatici.planla(this);
            hatirlaticiyiGoster();
        });
        btnGun.setOnClickListener(v -> gunSec());
        btnSaat.setOnClickListener(v -> saatSec());

        gosterKilo();
        hatirlaticiyiGoster();
    }

    private String kg(double v) {
        return String.format(Locale.getDefault(), "%.1f", v);
    }

    private void kaydet() {
        String metin = etKilo.getText().toString().trim().replace(',', '.');
        double kilo;
        try {
            kilo = Double.parseDouble(metin);
        } catch (NumberFormatException e) {
            etKilo.setError(getString(R.string.pr_hata_kilo));
            return;
        }
        if (kilo < 25 || kilo > 300) {
            etKilo.setError(getString(R.string.pr_hata_kilo));
            return;
        }
        kilo = Math.round(kilo * 10) / 10.0;
        depo.ekle(kullaniciId, bugunTarihi(), kilo);

        // Profildeki kilo da güncellenir, böylece günlük kalori hedefi yeni kiloya göre hesaplanır
        Profil p = profilDeposu.bul(kullaniciId);
        if (p != null) {
            p.kilo = kilo;
            profilDeposu.kaydet(kullaniciId, p);
        }
        etKilo.setText("");
        etKilo.clearFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(etKilo.getWindowToken(), 0);
        Toast.makeText(this, R.string.kilo_kaydedildi, Toast.LENGTH_SHORT).show();
        gosterKilo();
    }

    private void gosterKilo() {
        List<KiloDeposu.Kayit> kayitlar = depo.son(kullaniciId, 30);
        Profil p = profilDeposu.bul(kullaniciId);

        if (!kayitlar.isEmpty()) {
            tvSuanki.setText(getString(R.string.kilo_deger, kg(kayitlar.get(kayitlar.size() - 1).kilo)));
        } else if (p != null) {
            tvSuanki.setText(getString(R.string.kilo_deger, kg(p.kilo)));
        } else {
            tvSuanki.setText("-");
        }

        // İlk ve son tartı arasındaki fark
        if (kayitlar.size() >= 2) {
            double fark = kayitlar.get(kayitlar.size() - 1).kilo - kayitlar.get(0).kilo;
            if (Math.abs(fark) < 0.05) {
                tvDegisim.setText(R.string.kilo_ayni);
            } else {
                tvDegisim.setText(getString(fark > 0 ? R.string.kilo_artti : R.string.kilo_azaldi, kg(Math.abs(fark))));
            }
            tvDegisim.setVisibility(View.VISIBLE);
        } else {
            tvDegisim.setVisibility(View.GONE);
        }

        // Grafik: son 12 tartı
        List<Double> degerler = new ArrayList<>();
        for (int i = Math.max(0, kayitlar.size() - 12); i < kayitlar.size(); i++) degerler.add(kayitlar.get(i).kilo);
        boolean yeterli = degerler.size() >= 2;
        grafik.setVisibility(yeterli ? View.VISIBLE : View.GONE);
        tvGrafikBos.setVisibility(yeterli ? View.GONE : View.VISIBLE);
        grafik.veriVer(degerler);

        // Geçmiş: son 7 kayıt, yeniden eskiye
        if (kayitlar.isEmpty()) {
            tvGecmis.setText(R.string.kilo_gecmis_yok);
        } else {
            StringBuilder sb = new StringBuilder();
            java.text.DateFormat bicim = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM, Locale.getDefault());
            SimpleDateFormat okuma = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            for (int i = kayitlar.size() - 1; i >= Math.max(0, kayitlar.size() - 7); i--) {
                KiloDeposu.Kayit k = kayitlar.get(i);
                String tarih = k.tarih;
                try {
                    tarih = bicim.format(okuma.parse(k.tarih));
                } catch (ParseException ignored) { }
                if (sb.length() > 0) sb.append("\n");
                sb.append(getString(R.string.kilo_satir, tarih, kg(k.kilo)));
            }
            tvGecmis.setText(sb.toString());
        }
    }

    private String gunAdi(int takvimGunu) {
        return new DateFormatSymbols(Locale.getDefault()).getWeekdays()[takvimGunu];
    }

    private String saatMetni() {
        return String.format(Locale.getDefault(), "%02d:%02d", ayar.saat(), ayar.dakika());
    }

    private void hatirlaticiyiGoster() {
        ayarYukleniyor = true;
        swHat.setChecked(ayar.hatirlatici());
        grupSik.check(ayar.gunluk() ? R.id.btnKiloGunluk : R.id.btnKiloHaftalik);
        ayarYukleniyor = false;

        btnGun.setText(gunAdi(ayar.gun()));
        btnGun.setVisibility(ayar.gunluk() ? View.GONE : View.VISIBLE);
        btnSaat.setText(saatMetni());
        findViewById(R.id.kutuKiloAyar).setAlpha(ayar.hatirlatici() ? 1f : 0.45f);

        if (!ayar.hatirlatici()) {
            tvHatNot.setText(R.string.kilo_hat_kapali);
        } else if (ayar.gunluk()) {
            tvHatNot.setText(getString(R.string.kilo_hat_gunluk, saatMetni()));
        } else {
            tvHatNot.setText(getString(R.string.kilo_hat_haftalik, gunAdi(ayar.gun()), saatMetni()));
        }
    }

    private void gunSec() {
        int[] gunler = {Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
                Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY};
        String[] adlar = new String[7];
        int secili = 0;
        for (int i = 0; i < 7; i++) {
            adlar[i] = gunAdi(gunler[i]);
            if (gunler[i] == ayar.gun()) secili = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.kilo_gun_sec)
                .setSingleChoiceItems(adlar, secili, (d, sira) -> {
                    ayar.gunYaz(gunler[sira]);
                    if (ayar.hatirlatici()) KiloHatirlatici.planla(this);
                    hatirlaticiyiGoster();
                    d.dismiss();
                })
                .show();
    }

    private void saatSec() {
        new TimePickerDialog(this, (v, s, d) -> {
            ayar.saatYaz(s, d);
            if (ayar.hatirlatici()) KiloHatirlatici.planla(this);
            hatirlaticiyiGoster();
        }, ayar.saat(), ayar.dakika(), DateFormat.is24HourFormat(this)).show();
    }
}
