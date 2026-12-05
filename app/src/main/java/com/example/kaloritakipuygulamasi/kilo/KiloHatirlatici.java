package com.example.kaloritakipuygulamasi.kilo;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.kaloritakipuygulamasi.KiloActivity;
import com.example.kaloritakipuygulamasi.R;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Tartı hatırlatma bildirimini planlar ve gösterir
public final class KiloHatirlatici {
    private static final String KANAL = "kilo_hatirlatici";
    private static final int BILDIRIM_NO = 4022;

    private KiloHatirlatici() {}

    private static PendingIntent alarmIstegi(Context c) {
        Intent i = new Intent(c, KiloAlici.class).setAction(KiloAlici.ALARM);
        return PendingIntent.getBroadcast(c, 3, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    // Bir sonraki hatırlatma zamanı: seçilen saat (günlükse bugün/yarın, haftalıksa seçilen gün)
    static long sonrakiZaman(KiloAyar ayar) {
        Calendar t = Calendar.getInstance();
        t.set(Calendar.HOUR_OF_DAY, ayar.saat());
        t.set(Calendar.MINUTE, ayar.dakika());
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);
        long simdi = System.currentTimeMillis();
        for (int i = 0; i < 8; i++) {
            boolean gunUygun = ayar.gunluk() || t.get(Calendar.DAY_OF_WEEK) == ayar.gun();
            if (gunUygun && t.getTimeInMillis() > simdi + 60_000L) break;
            t.add(Calendar.DAY_OF_YEAR, 1);
        }
        return t.getTimeInMillis();
    }

    public static void planla(Context c) {
        int kid = Oturum.kullaniciId(c);
        if (kid == -1) return;
        KiloAyar ayar = new KiloAyar(c, kid);
        if (!ayar.hatirlatici()) return;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, sonrakiZaman(ayar), alarmIstegi(c));
    }

    public static void iptal(Context c) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(alarmIstegi(c));
    }

    // Alarm çalınca: bugün tartı girilmediyse bildirim gösterir
    static void bildirimGoster(Context c) {
        int kid = Oturum.kullaniciId(c);
        if (kid == -1 || !new KiloAyar(c, kid).hatirlatici()) return;
        String bugun = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (new KiloDeposu(c).buTarihteVarMi(kid, bugun)) return;
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel kanal = new NotificationChannel(KANAL,
                    c.getString(R.string.kilo_kanal), NotificationManager.IMPORTANCE_DEFAULT);
            c.getSystemService(NotificationManager.class).createNotificationChannel(kanal);
        }
        Intent ac = new Intent(c, KiloActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent tikla = PendingIntent.getActivity(c, 4, ac, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, KANAL)
                .setSmallIcon(R.drawable.ic_kilo_bildirim)
                .setContentTitle(c.getString(R.string.kilo_bildirim_baslik))
                .setContentText(c.getString(R.string.kilo_bildirim_metin))
                .setAutoCancel(true)
                .setContentIntent(tikla);
        NotificationManagerCompat.from(c).notify(BILDIRIM_NO, b.build());
    }
}
