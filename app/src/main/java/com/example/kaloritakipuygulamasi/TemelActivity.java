package com.example.kaloritakipuygulamasi;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// İki ekranın ortak ana sınıfı (KALITIM): sekmeler, kenar boşlukları, bugünün tarihi
public abstract class TemelActivity extends AppCompatActivity {
    public static final int GUNLUK_HEDEF = 2000; // kcal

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

    protected String bugunTarihi() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
