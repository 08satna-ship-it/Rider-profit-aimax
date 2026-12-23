package com.riderprofit.ai;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.WindowManager;
import android.view.Gravity;
import android.graphics.PixelFormat;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.view.View;
import android.widget.TextView;
import android.content.Context;
import java.util.regex.*;
import java.util.*;

public class RideScreenReaderService extends AccessibilityService {
    private WindowManager wm;
    private TextView panel;
    private String lastText="";
    private static final double MILEAGE=60.0, PETROL=103.0, TARGET=10.0;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        show("Ride Profit AI active\nRapido ride offer ka wait kar raha hai…", Color.WHITE);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if(event==null) return;
        int type=event.getEventType();
        if(type!=AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
           type!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
           type!=AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return;
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null) return;
        StringBuilder all=new StringBuilder();
        collect(root,all,0);
        String text=all.toString();
        if(text.length()<5 || text.equals(lastText)) return;
        lastText=text;
        String lower=text.toLowerCase(Locale.ROOT);
        if(lower.contains("₹") || lower.contains("rs") || lower.contains("km") ||
           lower.contains("ride") || lower.contains("pickup") || lower.contains("drop")) {
            evaluate(text);
        }
    }
    private void collect(AccessibilityNodeInfo node,StringBuilder out,int depth) {
        if(node==null || depth>35 || out.length()>12000) return;
        CharSequence t=node.getText(), d=node.getContentDescription();
        if(t!=null && t.length()>0) out.append(t).append(" ");
        if(d!=null && d.length()>0) out.append(d).append(" ");
        for(int i=0;i<node.getChildCount();i++) collect(node.getChild(i),out,depth+1);
    }
    private void evaluate(String text) {
        // Rapido shows multiple ride cards on one screen. Focus on the first visible Bike Boost card.
        String card=text;
        int boost=text.toLowerCase(Locale.ROOT).indexOf("bike boost");
        if(boost>=0) {
            int from=Math.max(0,boost-120);
            int next=text.toLowerCase(Locale.ROOT).indexOf("bike boost",boost+10);
            card=text.substring(from,next>boost?next:text.length());
        }

        Matcher kmMatcher=Pattern.compile("([0-9]+(?:\\\\.[0-9]+)?)\\\\s*km",Pattern.CASE_INSENSITIVE).matcher(card);
        ArrayList<Double> kms=new ArrayList<>();
        while(kmMatcher.find() && kms.size()<2) kms.add(Double.parseDouble(kmMatcher.group(1)));
        if(kms.size()<2) {
            show("RIDE OFFER DETECTED\\nPickup ya ride distance poori nahi mili.\\n"+shorten(card),Color.rgb(255,190,90));
            return;
        }

        // Add base fare, boost and customer-added extra, counting duplicate visual labels only once.
        Matcher money=Pattern.compile("(?:₹|Rs\\\\.?\\\\s*)([0-9]{1,5}(?:\\\\.[0-9]{1,2})?)",Pattern.CASE_INSENSITIVE).matcher(card);
        LinkedHashSet<Double> amounts=new LinkedHashSet<>();
        while(money.find()) amounts.add(Double.parseDouble(money.group(1)));
        if(amounts.isEmpty()) {
            show("RIDE OFFER DETECTED\\nFare text nahi mila.\\n"+shorten(card),Color.rgb(255,190,90));
            return;
        }
        double fare=0; for(double amount:amounts) fare+=amount;
        double pickupKm=kms.get(0), rideKm=kms.get(1), total=pickupKm+rideKm;
        if(total<=0) return;
        double fuel=(total/MILEAGE)*PETROL;
        double net=fare-fuel, perKm=net/total;
        boolean good=perKm>=TARGET;
        String msg=(good?"✓ ACCEPT SUGGESTION":"✕ SKIP SUGGESTION")+
            "\\nFare incl. boost/extra: ₹"+String.format(Locale.US,"%.2f",fare)+
            "\\nPickup: "+String.format(Locale.US,"%.2f",pickupKm)+" km"+
            "\\nRide: "+String.format(Locale.US,"%.2f",rideKm)+" km"+
            "\\nTotal: "+String.format(Locale.US,"%.2f",total)+" km"+
            "\\nFuel estimate: ₹"+String.format(Locale.US,"%.2f",fuel)+
            "\\nNet before other costs: ₹"+String.format(Locale.US,"%.2f",net)+
            "\\nNet/km: ₹"+String.format(Locale.US,"%.2f",perKm)+
            "\\nTarget: ₹10/km";
        show(msg,good?Color.rgb(30,150,85):Color.rgb(175,45,45));
    }
    private String shorten(String s) { return s.length()>180?s.substring(0,180)+"…":s; }
    private void show(String message,int color) {
        if(wm==null) wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        if(Build.VERSION.SDK_INT>=23 && !android.provider.Settings.canDrawOverlays(this)) return;
        if(panel==null) {
            panel=new TextView(this);
            panel.setTextColor(Color.WHITE); panel.setTextSize(14); panel.setPadding(22,18,22,18);
            panel.setTypeface(null,Typeface.BOLD);
            panel.setBackgroundColor(Color.rgb(25,35,52));
            int flag=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
            int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
            WindowManager.LayoutParams p=new WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT,WindowManager.LayoutParams.WRAP_CONTENT,type,flag,PixelFormat.TRANSLUCENT);
            p.gravity=Gravity.TOP; p.y=80;
            try { wm.addView(panel,p); } catch(Exception ignored) {}
        }
        if(panel!=null) { panel.setText(message); panel.setBackgroundColor(color); }
    }
    @Override public void onInterrupt() { }
    @Override public void onDestroy() { if(panel!=null && wm!=null) try{wm.removeView(panel);}catch(Exception ignored){} super.onDestroy(); }
}