package com.example.kaloritakipuygulamasi.su;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Alarm ve telefon yeniden açılınca çalışır
public class SuAlici extends BroadcastReceiver {
    public static final String ALARM = "com.example.kaloritakipuygulamasi.SU_ALARM";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ALARM.equals(intent.getAction())) {
            SuHatirlatici.bildirimGoster(context);
        }
        // hem alarm sonrası hem telefon açılışında bir sonraki hatırlatma kurulur
        SuHatirlatici.planla(context);
    }
}
