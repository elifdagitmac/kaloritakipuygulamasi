package com.example.kaloritakipuygulamasi.widget;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

// Öğün eklenince / silinince / uygulama açılınca tüm widgetleri yeniler
public final class WidgetGuncelle {
    private WidgetGuncelle() {}

    public static void hepsi(Context c) {
        Context uyg = c.getApplicationContext();
        Class<?>[] siniflar = {KaloriWidget.class, OneriWidget.class, HaftalikWidget.class, HizliWidget.class};
        AppWidgetManager am = AppWidgetManager.getInstance(uyg);
        for (Class<?> s : siniflar) {
            int[] idler = am.getAppWidgetIds(new ComponentName(uyg, s));
            if (idler.length == 0) continue;
            Intent i = new Intent(uyg, s).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, idler);
            uyg.sendBroadcast(i);
        }
    }
}
