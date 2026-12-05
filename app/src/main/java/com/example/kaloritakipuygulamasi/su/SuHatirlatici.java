package com.example.kaloritakipuygulamasi.su;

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

import com.example.kaloritakipuygulamasi.MainActivity;
import com.example.kaloritakipuygulamasi.R;
import com.example.kaloritakipuygulamasi.uyelik.Oturum;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

// Su hatırlatma bildirimini planlar ve gösterir
public final class SuHatirlatici {
    private static final String KANAL = "su_hatirlatici";
    private static final int BILDIRIM_NO = 4021;

    private SuHatirlatici() {}

    private static PendingIntent alarmIstegi(Context c) {
        Intent i = new Intent(c, SuAlici.class).setAction(SuAlici.ALARM);
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    // Bir sonraki hatırlatmayı "aralık" saat sonrasına kurar
    public static void planla(Context c) {
        int kid = Oturum.kullaniciId(c);
        if (kid == -1) return;
        SuAyar ayar = new SuAyar(c, kid);
        if (!ayar.hatirlatici()) return;
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        long zaman = System.currentTimeMillis() + ayar.aralik() * 3600_000L;
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, zaman, alarmIstegi(c));
    }

    public static void iptal(Context c) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(alarmIstegi(c));
    }

    // Alarm çalınca: saat aralığındaysa ve hedef tamamlanmadıysa bildirim gösterir
    static void bildirimGoster(Context c) {
        int kid = Oturum.kullaniciId(c);
        if (kid == -1) return;
        SuAyar ayar = new SuAyar(c, kid);
        if (!ayar.hatirlatici()) return;

        int saat = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean aralikta = saat >= ayar.baslangic() && saat <= ayar.bitis();
        String bugun = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        boolean hedefTamam = new SuDeposu(c).bardak(kid, bugun) >= ayar.hedef();
        if (!aralikta || hedefTamam) return;

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel kanal = new NotificationChannel(KANAL,
                    c.getString(R.string.su_kanal), NotificationManager.IMPORTANCE_DEFAULT);
            c.getSystemService(NotificationManager.class).createNotificationChannel(kanal);
        }
        Intent ac = new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent tikla = PendingIntent.getActivity(c, 2, ac, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, KANAL)
                .setSmallIcon(R.drawable.ic_su_bildirim)
                .setContentTitle(c.getString(R.string.su_bildirim_baslik))
                .setContentText(c.getString(R.string.su_bildirim_metin))
                .setAutoCancel(true)
                .setContentIntent(tikla);
        NotificationManagerCompat.from(c).notify(BILDIRIM_NO, b.build());
    }
}
