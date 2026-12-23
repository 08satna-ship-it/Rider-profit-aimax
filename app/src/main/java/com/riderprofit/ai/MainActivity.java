package com.riderprofit.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.*;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(12,20,36));
        getWindow().setNavigationBarColor(Color.rgb(12,20,36));
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL); page.setPadding(24,32,24,24);
        page.setBackgroundColor(Color.rgb(12,20,36));
        TextView title=new TextView(this); title.setText("RIDE PROFIT AI");
        title.setTextSize(26); title.setTextColor(Color.WHITE); title.setTypeface(null,Typeface.BOLD); page.addView(title);
        TextView info=new TextView(this);
        info.setText("\nRapido ride screen par aate hi app visible text read karke ACCEPT / SKIP ka suggestion floating panel mein dikhane ki koshish karega.\n\nBike: 60 km/litre  |  Petrol: ₹103/litre\nTarget: ₹10 net profit per km\n\nStep 1: Screen reader ON karein.\nStep 2: Dusri apps ke upar dikhne ki permission dein.\nStep 3: Rapido kholkar ride offer ka wait karein.");
        info.setTextSize(16); info.setTextColor(Color.LTGRAY); page.addView(info);
        Button access=new Button(this); access.setText("1. TURN ON SCREEN READER");
        access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); page.addView(access);
        Button overlay=new Button(this); overlay.setText("2. ALLOW DISPLAY OVER OTHER APPS");
        overlay.setOnClickListener(v->{ if(android.os.Build.VERSION.SDK_INT>=23) startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()))); }); page.addView(overlay);
        TextView warning=new TextView(this);
        warning.setText("\nImportant: Rapido ki kuch screens text ko accessibility service se hide kar sakti hain. Aisi screen par automatic reading kaam nahi karegi; screenshot/OCR fallback aur asli Rapido ride screen par testing abhi baaki hai. App ride ko khud accept nahi karega.");
        warning.setTextSize(13); warning.setTextColor(Color.rgb(255,190,100)); page.addView(warning);
        setContentView(page);
    }
}