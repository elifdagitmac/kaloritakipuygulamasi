package com.example.kaloritakipuygulamasi;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.kaloritakipuygulamasi.uyelik.KaloriHedefi;
import com.example.kaloritakipuygulamasi.uyelik.Kullanici;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;
import com.example.kaloritakipuygulamasi.uyelik.Profil;
import com.example.kaloritakipuygulamasi.uyelik.ProfilDeposu;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// İki ekranın ortak ana sınıfı (KALITIM): sekmeler, kenar boşlukları, bugünün tarihi
public abstract class TemelActivity extends AppCompatActivity {
    public static final int GUNLUK_HEDEF = 2000; // kcal

    // Günlük hedef: profil bilgilerinden hesaplanır; profil henüz yoksa varsayılan 2000
    protected int gunlukHedef() {
        Profil p = new ProfilDeposu(this).bul(Oturum.kullaniciId(this));
        return p == null ? GUNLUK_HEDEF : KaloriHedefi.hesapla(p);
    }

    // Ekranın üst/alt çubuklarının altında kalmasını engeller
    protected void kenarBosluklariniAyarla(int kokId) {
        View kok = findViewById(kokId);
        final int bosluk = (int) (16 * getResources().getDisplayMetrics().density);
        ViewCompat.setOnApplyWindowInsetsListener(kok, (v, insets) -> {
            Insets s = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(s.left + bosluk, s.top + bosluk, s.right + bosluk, s.bottom + bosluk);
            return insets;
        });
    }

    // Üstteki "Bugün" ve "Haftalık" sekme düğmeleri
    protected void sekmeleriAyarla(boolean bugunAktif) {
        Button btnBugun = findViewById(R.id.btnSekmeBugun);
        Button btnHaftalik = findViewById(R.id.btnSekmeHaftalik);
        btnBugun.setEnabled(!bugunAktif);
        btnHaftalik.setEnabled(bugunAktif);

        btnBugun.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
        });
        btnHaftalik.setOnClickListener(v ->
                startActivity(new Intent(this, HaftalikActivity.class)));
    }

    // Üstteki "Dil" ve "Çıkış" düğmeleri (ekranda varsa)
    protected void ustButonlariAyarla() {
        View dil = findViewById(R.id.btnDil);
        if (dil != null) {
            dil.setOnClickListener(v -> dilSecDialogunuAc());
        }
        View cikis = findViewById(R.id.btnCikis);
        if (cikis != null) {
            cikis.setOnClickListener(v -> {
                Oturum.cikisYap(this);
                girisEkraninaGit();
            });
        }
    }

    // Üç çizgiden açılan yan menü: Bugün, Aktivite, Tarifler, Su, Kilo, Hesabım, Dil, Çıkış
    protected void menuyuKur() {
        DrawerLayout cekmece = findViewById(R.id.cekmece);
        if (cekmece == null) return;
        findViewById(R.id.btnMenu).setOnClickListener(v -> cekmece.openDrawer(GravityCompat.START));

        // Menü paneli durum çubuğunun ve gezinme çubuğunun altında kalmasın
        View panel = findViewById(R.id.menuPanel);
        final int sol = panel.getPaddingLeft(), ust = panel.getPaddingTop(),
                sag = panel.getPaddingRight(), alt = panel.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(panel, (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(sol, ust + s.top, sag, alt + s.bottom);
            return insets;
        });

        // Şu an bulunulan bölüm (Bugün) vurgulanır
        findViewById(R.id.menuBugun).setBackgroundResource(R.drawable.bg_menu_secili);
        findViewById(R.id.menuBugun).setOnClickListener(v -> {
            cekmece.closeDrawer(GravityCompat.START);
            if (!(this instanceof MainActivity)) {
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
            }
        });
        findViewById(R.id.menuTarif).setOnClickListener(v -> {
            cekmece.closeDrawer(GravityCompat.START);
            if (!(this instanceof TarifActivity)) startActivity(new Intent(this, TarifActivity.class));
        });
        findViewById(R.id.menuAktivite).setOnClickListener(v -> {
            cekmece.closeDrawer(GravityCompat.START);
            if (!(this instanceof AktiviteActivity)) startActivity(new Intent(this, AktiviteActivity.class));
        });
        findViewById(R.id.menuSu).setOnClickListener(v -> {
            cekmece.closeDrawer(GravityCompat.START);
            if (!(this instanceof SuActivity)) startActivity(new Intent(this, SuActivity.class));
        });
        findViewById(R.id.menuKilo).setOnClickListener(v -> {
            cekmece.closeDrawer(GravityCompat.START);
            if (!(this instanceof KiloActivity)) startActivity(new Intent(this, KiloActivity.class));
        });
        findViewById(R.id.menuHesap).setOnClickListener(v -> {
            cekmece.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, ProfilActivity.class));
        });

        // Geri tuşu önce menüyü kapatır
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (cekmece.isDrawerOpen(GravityCompat.START)) {
                    cekmece.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // Dil listesini gösterir; seçilince uygulamanın dili değişir
    protected void dilSecDialogunuAc() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dil_sec_baslik)
                .setItems(Oturum.DIL_ADLARI, (d, i) -> Oturum.dilDegistir(Oturum.DIL_KODLARI[i]))
                .show();
    }

    // Üst banttaki yuvarlak baş harf ve isim (ekranda varsa)
    protected void kullaniciBasliginiAyarla(Kullanici k) {
        if (k == null || k.getAd().isEmpty()) return;
        TextView isim = findViewById(R.id.tvHosgeldin);
        TextView avatar = findViewById(R.id.tvAvatar);
        if (isim != null) isim.setText(k.getAd());
        if (avatar != null) {
            avatar.setOnClickListener(v -> startActivity(new Intent(this, ProfilActivity.class)));
            avatar.setText(k.getAd().substring(0, 1).toUpperCase(
                    getResources().getConfiguration().getLocales().get(0)));
        }
    }

    // Önceki ekranları kapatıp giriş ekranını açar
    protected void girisEkraninaGit() {
        Intent i = new Intent(this, GirisActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    protected String bugunTarihi() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    // Koyu temada üst bant koyu olur (açık simgeler), açık temada bant açık yeşildir (koyu simgeler)
    protected boolean geceMi() {
        return (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }
}
