package com.example.kaloritakipuygulamasi;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.kaloritakipuygulamasi.model.Ogun;

import java.io.File;
import java.util.List;

// Listedeki her öğünü fotoğrafı ve yazısıyla gösterir
public class OgunAdaptoru extends ArrayAdapter<Ogun> {

    public OgunAdaptoru(Context context, List<Ogun> ogunler) {
        super(context, 0, ogunler);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View satir = convertView;
        if (satir == null) {
            satir = LayoutInflater.from(getContext()).inflate(R.layout.item_ogun, parent, false);
        }
        Ogun ogun = getItem(position);
        ImageView iv = satir.findViewById(R.id.ivOgunFoto);
        TextView tv = satir.findViewById(R.id.tvOgunMetin);

        tv.setText(ogun.ozet());
        if (ogun.getFotoYolu() != null && new File(ogun.getFotoYolu()).exists()) {
            iv.setImageBitmap(BitmapFactory.decodeFile(ogun.getFotoYolu()));
        } else {
            iv.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        return satir;
    }
}
