package com.offlineprayer.widget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String[] NAMES = new String[] { "Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha" };
    private TextView statusView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!PrayerCalc.isConfigured(this)) {
            startActivity(new Intent(this, SettingsActivity.class));
            finish();
            return;
        }
        renderUi();
    }

    private void renderUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0F172A"));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(40), dp(20), dp(32));

        Calendar now = Calendar.getInstance();
        String dateKey = new SimpleDateFormat("MM-dd", Locale.US).format(now.getTime());
        String fullDate = new SimpleDateFormat("EEEE, MMM d", Locale.US).format(now.getTime());
        String[] times = PrayerCalc.getTimes(this, now);

        TextView header = new TextView(this);
        header.setText(PrayerCalc.getLocationLabel(this));
        header.setTextColor(Color.WHITE);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        header.setTypeface(null, Typeface.BOLD);
        container.addView(header);

        TextView sub = new TextView(this);
        sub.setText(fullDate + " (" + dateKey + ")");
        sub.setTextColor(Color.parseColor("#94A3B8"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        sub.setPadding(0, dp(4), 0, dp(20));
        container.addView(sub);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(12), dp(18), dp(12));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#1E293B"));
        cardBg.setCornerRadius(dp(16));
        card.setBackground(cardBg);

        int nowMins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int nextIdx = -1;
        int remMins = 0;
        for (int i = 0; i < 6; i++) {
            int m = parseMinutes(times[i]);
            if (m > nowMins) { nextIdx = i; remMins = m - nowMins; break; }
        }
        String[] displayTimes = times.clone();
        if (nextIdx == -1) {
            Calendar tmr = (Calendar) now.clone();
            tmr.add(Calendar.DAY_OF_YEAR, 1);
            String[] tmrTimes = PrayerCalc.getTimes(this, tmr);
            nextIdx = 0;
            displayTimes[0] = tmrTimes[0];
            int fMins = parseMinutes(tmrTimes[0]);
            remMins = (fMins >= 0) ? ((1440 - nowMins) + fMins) : 0;
        }
        String remTag = (remMins / 60 > 0) ? ("(" + (remMins / 60) + "h " + (remMins % 60) + "m) ") : ("(" + (remMins % 60) + "m) ");

        for (int i = 0; i < 6; i++) {
            boolean isNext = (i == nextIdx);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(6), dp(12), dp(6), dp(12));

            TextView nameTv = new TextView(this);
            nameTv.setText((isNext ? "▶ " : "") + NAMES[i]);
            nameTv.setTextColor(isNext ? Color.parseColor("#FFD54F") : Color.parseColor("#E2E8F0"));
            nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            if (isNext) nameTv.setTypeface(null, Typeface.BOLD);
            row.addView(nameTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView timeTv = new TextView(this);
            if (isNext) { android.text.SpannableString ss = new android.text.SpannableString(remTag + displayTimes[i]); ss.setSpan(new android.text.style.ForegroundColorSpan(0xFF00E5FF), 0, remTag.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); timeTv.setText(ss); } else { timeTv.setText(displayTimes[i]); }
            timeTv.setTextColor(isNext ? Color.parseColor("#FFD54F") : Color.WHITE);
            timeTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            timeTv.setTypeface(null, Typeface.BOLD);
            timeTv.setGravity(Gravity.END);
            row.addView(timeTv);

            card.addView(row);
        }
        container.addView(card);

        statusView = new TextView(this);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusView.setPadding(0, dp(18), 0, dp(12));
        container.addView(statusView);

        Button permBtn = makeButton("Enable Notifications", "#2563EB");
        permBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { requestNotif(); }
        });
        container.addView(permBtn);

        Button pinBtn = makeButton("Add Widget to Home Screen", "#059669");
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(10);
        container.addView(pinBtn, btnLp);
        pinBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pinWidget(); }
        });

        Button setBtn = makeButton("Settings (Location & Calculation)", "#334155");
        LinearLayout.LayoutParams setLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        setLp.topMargin = dp(10);
        container.addView(setBtn, setLp);
        setBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });

        scroll.addView(container);
        setContentView(scroll);
        refreshWidgetsDirectly();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (statusView != null) {
            updateStatus();
            refreshWidgetsDirectly();
        }
    }

    private void refreshWidgetsDirectly() {
        AppWidgetManager mgr = AppWidgetManager.getInstance(this);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(this, PrayerWidget.class));
        if (ids != null && ids.length > 0) {
            new PrayerWidget().onUpdate(this, mgr, ids);
        }
    }

    private void updateStatus() {
        boolean notifOk = Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED;
        statusView.setText(notifOk ? "✓ Prayer alerts & exact alarms are active." : "⚠ Tap below to allow prayer notifications.");
        statusView.setTextColor(Color.parseColor(notifOk ? "#4ADE80" : "#FBBF24"));
    }

    private void requestNotif() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { "android.permission.POST_NOTIFICATIONS" }, 101);
        }
        refreshWidgetsDirectly();
        updateStatus();
        Toast.makeText(this, "Prayer alerts active!", Toast.LENGTH_SHORT).show();
    }

    private void pinWidget() {
        if (Build.VERSION.SDK_INT >= 26) {
            AppWidgetManager awm = AppWidgetManager.getInstance(this);
            ComponentName provider = new ComponentName(this, PrayerWidget.class);
            if (awm.isRequestPinAppWidgetSupported()) {
                int[] cur = android.appwidget.AppWidgetManager.getInstance(this).getAppWidgetIds(new android.content.ComponentName(this, PrayerWidget.class)); if (cur != null && cur.length > 0) { android.widget.Toast.makeText(this, "Widget is already on your home screen", android.widget.Toast.LENGTH_LONG).show(); return; } awm.requestPinAppWidget(provider, null, null);
                return;
            }
        }
        Toast.makeText(this, "Long-press home screen -> Widgets -> Offline Prayers Time Widget", Toast.LENGTH_LONG).show();
    }

    private Button makeButton(String text, String hexColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        b.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(12));
        b.setBackground(bg);
        return b;
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private int parseMinutes(String hhmm) {
        try {
            String[] parts = hhmm.split(":");
            return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim());
        } catch (Exception e) { return -1; }
    }
}