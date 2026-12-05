package com.example.kaloritakipuygulamasi;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.su.SuAyar;
import com.example.kaloritakipuygulamasi.su.SuDeposu;
import com.example.kaloritakipuygulamasi.su.SuHatirlatici;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.Locale;

// Su takibi ekranı: bugünkü bardak sayısı, günlük hedef ve hatırlatıcı ayarları
public class SuActivity extends TemelActivity {
    private int kullaniciId;
    private SuDeposu depo;
    private SuAyar ayar;

    private TextView tvSayi, tvHedef, tvHatirlatmaNot;
    private ProgressBar pb;
    private SwitchCompat swHatirlatici;
    private MaterialButtonToggleGroup grupAralik;
    private Button btnBas, btnBit;
    private boolean ayarYukleniyor;

    private final ActivityResultLauncher<String> izinIstegi =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), verildi -> {
                if (!verildi) Toast.makeText(this, R.string.su_izin_yok, Toast.LENGTH_LONG).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_su);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);

        kullaniciId = Oturum.kullaniciId(this);
        depo = new SuDeposu(this);
        ayar = new SuAyar(this, kullaniciId);

        tvSayi = findViewById(R.id.tvSuSayi);
        tvHedef = findViewById(R.id.tvSuHedef);
        tvHatirlatmaNot = findViewById(R.id.tvSuHatirlatmaNot);
        pb = findViewById(R.id.pbSu);
        swHatirlatici = findViewById(R.id.swSuHatirlatici);
        grupAralik = findViewById(R.id.grupSuAralik);
        btnBas = findViewById(R.id.btnSuBas);
        btnBit = findViewById(R.id.btnSuBit);

        findViewById(R.id.btnGeri).setOnClickListener(v -> finish());
        findViewById(R.id.btnSuIctim).setOnClickListener(v -> {
            depo.degistir(kullaniciId, bugunTarihi(), 1);
            suyuGoster();
        });
        findViewById(R.id.btnSuGeriAl).setOnClickListener(v -> {
            depo.degistir(kullaniciId, bugunTarihi(), -1);
            suyuGoster();
        });
        findViewById(R.id.btnSuAzalt).setOnClickListener(v -> hedefDegistir(-1));
        findViewById(R.id.btnSuArttir).setOnClickListener(v -> hedefDegistir(1));

        swHatirlatici.setOnCheckedChangeListener((b, acik) -> {
            if (ayarYukleniyor) return;
            ayar.hatirlaticiYaz(acik);
            if (acik) {
                if (Build.VERSION.SDK_INT >= 33) izinIstegi.launch(Manifest.permission.POST_NOTIFICATIONS);
                SuHatirlatici.planla(this);
            } else {
                SuHatirlatici.iptal(this);
            }
            hatirlaticiyiGoster();
        });
        grupAralik.addOnButtonCheckedListener((g, id, secildi) -> {
            if (!secildi || ayarYukleniyor) return;
            int saat = id == R.id.btnAralik1 ? 1 : id == R.id.btnAralik3 ? 3 : 2;
            ayar.aralikYaz(saat);
            if (ayar.hatirlatici()) SuHatirlatici.planla(this);
        });
        btnBas.setOnClickListener(v -> saatSec(true));
        btnBit.setOnClickListener(v -> saatSec(false));

        suyuGoster();
        hatirlaticiyiGoster();
    }

    private void hedefDegistir(int fark) {
        ayar.hedefYaz(ayar.hedef() + fark);
        suyuGoster();
    }

    private void suyuGoster() {
        int bardak = depo.bardak(kullaniciId, bugunTarihi());
        int hedef = ayar.hedef();
        tvSayi.setText(getString(R.string.su_bardak, bardak, hedef));
        pb.setMax(hedef);
        pb.setProgress(Math.min(bardak, hedef));
        tvHedef.setText(getString(R.string.su_hedef_deger, hedef,
                String.format(Locale.getDefault(), "%.1f", hedef * 0.25)));
    }

    private void hatirlaticiyiGoster() {
        ayarYukleniyor = true;
        swHatirlatici.setChecked(ayar.hatirlatici());
        int id = ayar.aralik() == 1 ? R.id.btnAralik1 : ayar.aralik() == 3 ? R.id.btnAralik3 : R.id.btnAralik2;
        grupAralik.check(id);
        ayarYukleniyor = false;
        btnBas.setText(getString(R.string.su_baslangic, ayar.baslangic()));
        btnBit.setText(getString(R.string.su_bitis, ayar.bitis()));
        boolean acik = ayar.hatirlatici();
        findViewById(R.id.kutuSuAyarlar).setAlpha(acik ? 1f : 0.45f);
        tvHatirlatmaNot.setText(acik
                ? getString(R.string.su_hatirlatma_acik, ayar.aralik(), ayar.baslangic(), ayar.bitis())
                : getString(R.string.su_hatirlatma_kapali));
    }

    // 0-23 arası saat seçtirir
    private void saatSec(boolean baslangic) {
        String[] saatler = new String[24];
        for (int i = 0; i < 24; i++) saatler[i] = String.format(Locale.getDefault(), "%02d:00", i);
        int simdiki = baslangic ? ayar.baslangic() : ayar.bitis();
        new AlertDialog.Builder(this)
                .setTitle(baslangic ? R.string.su_baslangic_baslik : R.string.su_bitis_baslik)
                .setSingleChoiceItems(saatler, simdiki, (d, secim) -> {
                    if (baslangic) {
                        ayar.baslangicYaz(secim);
                        if (ayar.bitis() < secim) ayar.bitisYaz(secim);
                    } else {
                        ayar.bitisYaz(secim);
                        if (ayar.baslangic() > secim) ayar.baslangicYaz(secim);
                    }
                    hatirlaticiyiGoster();
                    d.dismiss();
                })
                .show();
    }
}
