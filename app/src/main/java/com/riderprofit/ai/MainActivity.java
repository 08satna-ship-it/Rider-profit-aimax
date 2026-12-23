package com.riderprofit.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.widget.*;

import java.util.Locale;

public class MainActivity extends Activity {
    private EditText fareInput, rideKmInput, pickupKmInput;
    private TextView resultTitle, resultDetails;
    private static final double MILEAGE = 60.0, PETROL_PRICE = 103.0, MIN_PROFIT_PER_KM = 10.0;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(12,20,36));
        getWindow().setNavigationBarColor(Color.rgb(12,20,36));
        buildScreen();
    }
    private TextView text(String value,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD); return t;
    }
    private EditText field(String hint) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setTextSize(17); e.setHint(hint);
        e.setInputType(8194); e.setPadding(18,12,18,12);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(120,140,170))); return e;
    }
    private void buildScreen() {
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(Color.rgb(12,20,36));
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(22,28,22,28); scroll.addView(page);
        page.addView(text("RIDE PROFIT AI",25,Color.WHITE,true));
        TextView sub=text("Rapido ride decision calculator • Version 2.0",13,Color.LTGRAY,false);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.bottomMargin=24; page.addView(sub,sp);
        page.addView(text("RIDE DETAILS",15,Color.rgb(89,190,255),true));
        fareInput=field("Ride fare (₹)"); addField(page,fareInput);
        rideKmInput=field("Ride distance (km)"); addField(page,rideKmInput);
        pickupKmInput=field("Pickup distance (km)"); addField(page,pickupKmInput);
        TextView note=text("Bike: 60 km/litre  |  Petrol: ₹103/litre\nMinimum target: ₹10 net profit per km",14,Color.LTGRAY,false);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=8; np.bottomMargin=18; page.addView(note,np);
        Button calculate=new Button(this); calculate.setText("CHECK RIDE PROFIT"); calculate.setTextSize(15);
        calculate.setOnClickListener(v->calculate()); page.addView(calculate,new LinearLayout.LayoutParams(-1,-2));
        resultTitle=text("Enter ride details to check profitability",20,Color.WHITE,true);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.topMargin=24; page.addView(resultTitle,rp);
        resultDetails=text("Fuel cost, net profit and profit per kilometre will appear here.",15,Color.LTGRAY,false);
        LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,-2); dp.topMargin=10; page.addView(resultDetails,dp);
        page.addView(text("\nEstimate only: excludes maintenance, traffic delays and other expenses. Consider the return trip and final drop location before accepting.",12,Color.GRAY,false));
        setContentView(scroll);
    }
    private void addField(LinearLayout page,EditText e) {
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=12; page.addView(e,p);
    }
    private double number(EditText e,String label) {
        String s=e.getText().toString().trim();
        if(s.isEmpty())throw new IllegalArgumentException("Please enter "+label+".");
        double n=Double.parseDouble(s); if(n<0)throw new IllegalArgumentException(label+" cannot be negative."); return n;
    }
    private void calculate() {
        try {
            double fare=number(fareInput,"ride fare"), rideKm=number(rideKmInput,"ride distance"), pickupKm=number(pickupKmInput,"pickup distance");
            double totalKm=rideKm+pickupKm; if(rideKm<=0||totalKm<=0)throw new IllegalArgumentException("Distance must be greater than zero.");
            double fuelCost=(totalKm/MILEAGE)*PETROL_PRICE, net=fare-fuelCost, perKm=net/totalKm;
            boolean profitable=perKm>=MIN_PROFIT_PER_KM;
            resultTitle.setText(profitable?"✓ ACCEPT RIDE (TARGET MET)":"✕ SKIP RIDE (LOW PROFIT)");
            resultTitle.setTextColor(profitable?Color.rgb(76,220,145):Color.rgb(255,105,105));
            resultDetails.setText(String.format(Locale.US,"Total distance: %.2f km\nEstimated petrol: ₹%.2f\nNet profit (before other costs): ₹%.2f\nNet profit per km: ₹%.2f\nRequired: ₹%.2f per km",totalKm,fuelCost,net,perKm,MIN_PROFIT_PER_KM));
        } catch(Exception ex) {
            resultTitle.setText("Check ride details"); resultTitle.setTextColor(Color.rgb(255,190,80));
            resultDetails.setText(ex instanceof IllegalArgumentException?ex.getMessage():"Please enter valid numbers.");
        }
    }
}
