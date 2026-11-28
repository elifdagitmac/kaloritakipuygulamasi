package com.example.kaloritakipuygulamasi;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.kaloritakipuygulamasi.model.Ogun;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;

// Haftalık ekrandaki her gün için bir kart: gün rozeti, kalori çubuğu ve o günün öğünleri
public class GunAdaptoru extends BaseAdapter {

    // Bir günün özeti
    public static class Gun {
        public final String no, ad;
        public final int toplam;
        public final boolean bugun;
        public final List<Ogun> ogunler;

        public Gun(String no, String ad, int toplam, boolean bugun, List<Ogun> ogunler) {
            this.no = no;
            this.ad = ad;
            this.toplam = toplam;
            this.bugun = bugun;
            this.ogunler = ogunler;
        }
    }

    private final Context context;
    private final List<Gun> gunler;
    private final int hedef;

    public GunAdaptoru(Context context, List<Gun> gunler, int hedef) {
        this.context = context;
        this.gunler = gunler;
        this.hedef = hedef;
    }

    @Override public int getCount() { return gunler.size(); }
    @Override public Object getItem(int i) { return gunler.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int i, View v, ViewGroup parent) {
        LayoutInflater inf = LayoutInflater.from(context);
        if (v == null) v = inf.inflate(R.layout.item_gun, parent, false);
        Gun g = gunler.get(i);

        v.setBackgroundResource(g.bugun ? R.drawable.bg_kart_bugun : R.drawable.bg_kart);
        ((TextView) v.findViewById(R.id.tvGunNo)).setText(g.no);
        ((TextView) v.findViewById(R.id.tvGunAdi)).setText(g.ad);
        ((TextView) v.findViewById(R.id.tvKalori)).setText(g.toplam + " kcal");
        ((TextView) v.findViewById(R.id.tvHedefKucuk)).setText("/ " + hedef);

        LinearProgressIndicator bar = v.findViewById(R.id.ilerleme);
        bar.setProgress(Math.min(100, g.toplam * 100 / Math.max(1, hedef)));
        bar.setIndicatorColor(ContextCompat.getColor(context, KaloriRengi.renk(g.toplam, hedef)));

        LinearLayout kutu = v.findViewById(R.id.ogunKutusu);
        kutu.removeAllViews();
        for (Ogun o : g.ogunler) {
            View satir = inf.inflate(R.layout.item_gun_ogun, kutu, false);
            ((TextView) satir.findViewById(R.id.tvSaat)).setText(o.getSaat());
            ((TextView) satir.findViewById(R.id.tvMetin)).setText(o.besinMetni());
            ((TextView) satir.findViewById(R.id.tvOgunKalori)).setText(o.toplamKalori() + " kcal");
            kutu.addView(satir);
        }
        boolean bos = g.ogunler.isEmpty();
        kutu.setVisibility(bos ? View.GONE : View.VISIBLE);
        v.findViewById(R.id.tvKayitYok).setVisibility(bos ? View.VISIBLE : View.GONE);
        return v;
    }
}
