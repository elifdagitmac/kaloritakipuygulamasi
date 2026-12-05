package com.example.kaloritakipuygulamasi;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.core.view.WindowCompat;

import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.model.Ogun;
import com.example.kaloritakipuygulamasi.uyelik.KullaniciDeposu;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// "Haftalık" ekranı: son 7 günün öğünleri veritabanından okunur
public class HaftalikActivity extends TemelActivity {

    private TextView tvOzet;
    private ListView lvHafta;
    private KaloriCubuklari cubuklar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_haftalik);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(!geceMi());
        kenarBosluklariniAyarla(R.id.kok);
        sekmeleriAyarla(false);
        ustButonlariAyarla();
        menuyuKur();
        kullaniciBasliginiAyarla(new KullaniciDeposu(this).bul(Oturum.kullaniciId(this)));

        tvOzet = findViewById(R.id.tvHaftalikOzet);
        lvHafta = findViewById(R.id.lvHafta);
        cubuklar = findViewById(R.id.cubuklar);
    }

    @Override
    protected void onResume() {
        super.onResume();
        yukle();
    }

    private void yukle() {
        Locale dil = getResources().getConfiguration().getLocales().get(0);
        SimpleDateFormat anahtar = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat gunNo = new SimpleDateFormat("d", dil);
        SimpleDateFormat gunAdi = new SimpleDateFormat("EEE", dil);

        // 6 gün önce ile bugün arası (7 gün)
        Calendar baslangic = Calendar.getInstance();
        baslangic.add(Calendar.DAY_OF_YEAR, -6);
        List<Ogun> ogunler = new OgunDeposu(this)
                .tarihAraligi(anahtar.format(baslangic.getTime()), bugunTarihi());

        List<GunAdaptoru.Gun> gunler = new ArrayList<>();
        int haftaToplam = 0;
        int[] degerler = new int[7];
        String[] etiketler = new String[7];
        int[] haftaGunleri = new int[7];

        Calendar gun = Calendar.getInstance();   // bugünden geriye doğru
        for (int i = 0; i < 7; i++) {
            String tarih = anahtar.format(gun.getTime());
            int gunToplam = 0;
            List<Ogun> gununOgunleri = new ArrayList<>();
            for (Ogun o : ogunler) {
                if (o.getTarih().equals(tarih)) {
                    gunToplam += o.toplamKalori();
                    gununOgunleri.add(o);
                }
            }
            String ad = gunAdi.format(gun.getTime());
            if (ad.length() > 3) ad = ad.substring(0, 3);

            gunler.add(new GunAdaptoru.Gun(gunNo.format(gun.getTime()), ad, gunToplam, i == 0, gununOgunleri));
            haftaToplam += gunToplam;
            degerler[6 - i] = gunToplam;
            etiketler[6 - i] = ad;
            haftaGunleri[6 - i] = gun.get(Calendar.DAY_OF_WEEK);
            gun.add(Calendar.DAY_OF_YEAR, -1);
        }

        cubuklar.setVeri(degerler, etiketler, gunlukHedef(), haftaGunleri);
        tvOzet.setText(getString(R.string.haftalik_ozet_format, haftaToplam, haftaToplam / 7));
        lvHafta.setAdapter(new GunAdaptoru(this, gunler, gunlukHedef()));
    }
}
