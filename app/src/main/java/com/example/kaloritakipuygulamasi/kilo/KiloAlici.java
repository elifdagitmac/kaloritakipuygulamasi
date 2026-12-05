package com.example.kaloritakipuygulamasi.kilo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

// Tartı alarmı ve telefon yeniden açılınca çalışır
public class KiloAlici extends BroadcastReceiver {
    public static final String ALARM = "com.example.kaloritakipuygulamasi.KILO_ALARM";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (ALARM.equals(intent.getAction())) {
            KiloHatirlatici.bildirimGoster(context);
        }
        KiloHatirlatici.planla(context);
    }
}
