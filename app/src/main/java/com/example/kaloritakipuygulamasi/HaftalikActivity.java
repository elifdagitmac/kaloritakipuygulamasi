package com.example.kaloritakipuygulamasi;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.example.kaloritakipuygulamasi.db.OgunDeposu;
import com.example.kaloritakipuygulamasi.model.Ogun;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// "Haftalık" ekranı: son 7 günün öğünleri veritabanından okunur
public class HaftalikActivity extends TemelActivity {

    private TextView tvOzet;
    private ListView lvHafta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_haftalik);
        kenarBosluklariniAyarla(R.id.kok);
        sekmeleriAyarla(false);
        ustButonlariAyarla();

        tvOzet = findViewById(R.id.tvHaftalikOzet);
        lvHafta = findViewById(R.id.lvHafta);
    }

    @Override
    protected void onResume() {
        super.onResume();
        yukle();
    }

    private void yukle() {
        SimpleDateFormat anahtar = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat gorunen = new SimpleDateFormat("EEEE, d MMMM",
                getResources().getConfiguration().getLocales().get(0));

        // 6 gün önce ile bugün arası (7 gün)
        Calendar baslangic = Calendar.getInstance();
        baslangic.add(Calendar.DAY_OF_YEAR, -6);
        List<Ogun> ogunler = new OgunDeposu(this)
                .tarihAraligi(anahtar.format(baslangic.getTime()), bugunTarihi());

        List<String> satirlar = new ArrayList<>();
        int haftaToplam = 0;

        Calendar gun = Calendar.getInstance();   // bugünden geriye doğru
        for (int i = 0; i < 7; i++) {
            String tarih = anahtar.format(gun.getTime());
            int gunToplam = 0;
            StringBuilder detay = new StringBuilder();

            for (Ogun o : ogunler) {
                if (o.getTarih().equals(tarih)) {
                    gunToplam += o.toplamKalori();
                    detay.append("\n").append(o.getSaat()).append("  ")
                            .append(o.besinMetni()).append(" (")
                            .append(o.toplamKalori()).append(" kcal)");
                }
            }
            if (detay.length() == 0) {
                detay.append("\n").append(getString(R.string.kayit_yok));
            }

            satirlar.add(gorunen.format(gun.getTime()) + "  —  " + gunToplam
                    + " / " + GUNLUK_HEDEF + " kcal" + detay);
            haftaToplam += gunToplam;
            gun.add(Calendar.DAY_OF_YEAR, -1);
        }

        tvOzet.setText(getString(R.string.haftalik_ozet_format, haftaToplam, haftaToplam / 7));
        lvHafta.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, satirlar));
    }
}
