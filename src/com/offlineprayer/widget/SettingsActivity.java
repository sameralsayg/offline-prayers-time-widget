package com.offlineprayer.widget;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Locale;

public class SettingsActivity extends Activity {
    private EditText latInput, lonInput;
    private Spinner langSpinner, methodSpinner, asrSpinner, bgSpinner, fontSpinner, sizeSpinner, offsetSpinner, hijriSpinner, notifSpinner;
    private TextView gpsStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
                super.onCreate(savedInstanceState);
        int incomingWid = getIntent().getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID);
        if (incomingWid != android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID) {
            int[] allWids = android.appwidget.AppWidgetManager.getInstance(this).getAppWidgetIds(new android.content.ComponentName(this, PrayerWidget.class));
            if (allWids != null && allWids.length > 1) {
                Toast.makeText(this, "Only one Offline Prayers Time Widget widget is allowed", Toast.LENGTH_LONG).show();
                setResult(RESULT_CANCELED);
                finish();
                return;
            }
        }
        SharedPreferences sp = getSharedPreferences(PrayerCalc.PREFS, MODE_PRIVATE);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0F172A"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(36), dp(20), dp(36));

        TextView title = new TextView(this);
                int li = Math.max(0, Math.min(9, sp.getInt("lang", 0)));
        String[][] UI = new String[][] {
            { "Offline Prayers Time Widget Setup", "Detect My Location Once (GPS)", "Widget Background Color", "Font Color", "Text Size", "Minute Offset (-5 to +5 min)", "Hijri Date Display", "Save & Continue" },
            { "إعدادات أوقات الصلاة", "تحديد موقعي الآن (GPS)", "لون الخلفية والشفافية", "لون الخط", "حجم الخط", "تعديل الدقائق (-5 إلى +5)", "التاريخ الهجري", "حفظ ومتابعة" },
            { "نماز کے اوقات کی ترتیبات", "میرا مقام معلوم کریں (GPS)", "پس منظر کا رنگ", "فونٹ کا رنگ", "حروف کا سائز", "منٹ کی تبدیلی (-5 سے +5)", "ہجری تاریخ", "محفوظ کریں" },
            { "Namaz Vakitleri Ayarları", "Konumumu Bul (GPS)", "Arka Plan Rengi", "Yazı Rengi", "Yazı Boyutu", "Dakika Ayarı (-5 ile +5)", "Hicri Tarih", "Kaydet ve Devam Et" },
            { "Pengaturan Waktu Sholat", "Deteksi Lokasi Saya (GPS)", "Warna Latar Belakang", "Warna Teks", "Ukuran Teks", "Penyesuaian Menit (-5 s/d +5)", "Tanggal Hijriah", "Simpan & Lanjutkan" },
            { "নামাজের সময় সেটিংস", "আমার অবস্থান নির্ণয় করুন (GPS)", "পটভূমির রঙ", "ফন্টের রঙ", "লেখার আকার", "মিনিট সমন্বয় (-৫ থেকে +৫)", "হিজরি তারিখ", "সংরক্ষণ করুন" },
            { "Paramètres des Prières", "Détecter ma position (GPS)", "Couleur de fond", "Couleur du texte", "Taille du texte", "Décalage minutes (-5 à +5)", "Date Hégirienne", "Enregistrer" },
            { "تنظیمات اوقات شرعی", "تشخیص موقعیت من (GPS)", "رنگ پس‌زمینه", "رنگ متن", "اندازه متن", "تنظیم دقیقه (-۵ تا +۵)", "تاریخ هجری", "ذخیره و ادامه" },
            { "Dejinta Waqtiyada Salaadda", "Hel Goobtayda (GPS)", "Midabka Gadaasha", "Midabka Qoraalka", "Cabbirka Qoraalka", "Isbeddelka Daqiiqadda (-5 ilaa +5)", "Taariikhda Hijriga", "Kaydi oo Sii Wad" },
            { "Bedetider Indstillinger", "Find min placering (GPS)", "Baggrundsfarve", "Skriftfarve", "Tekststørrelse", "Minutjustering (-5 til +5 min)", "Hijri-dato", "Gem og fortsæt" }
        };
                String[][] UI2 = new String[][] {
            { "Latitude (e.g. 55.7311)", "Longitude (e.g. 12.3633)", "Calculation Method", "Asr Juristic Method", "Widget Background", "Prayer Notifications" },
            { "خط العرض (مثال 55.7311)", "خط الطول (مثال 12.3633)", "طريقة الحساب", "مذهب العصر", "خلفية الويدجت", "تنبيهات الصلاة" },
            { "عرض البلد (مثلاً 55.7311)", "طول البلد (مثلاً 12.3633)", "طریقہ حساب", "فقہی مسلک (عصر)", "وجیٹ کا پس منظر", "نماز کے اعلانات" },
            { "Enlem (örn. 55.7311)", "Boylam (örn. 12.3633)", "Hesaplama Yöntemi", "İkindi Mezhebi", "Widget Arka Planı", "Namaz Bildirimleri" },
            { "Garis Lintang (mis. 55.7311)", "Garis Bujur (mis. 12.3633)", "Metode Perhitungan", "Mazhab Ashar", "Latar Belakang Widget", "Notifikasi Sholat" },
            { "অক্ষাংশ (যেমন 55.7311)", "দ্রাঘিমাংশ (যেমন 12.3633)", "হিসাবের পদ্ধতি", "আসরের মাযহাব", "উইজেট পটভূমি", "নামাজের বিজ্ঞপ্তি" },
            { "Latitude (ex. 55.7311)", "Longitude (ex. 12.3633)", "Méthode de calcul", "Méthode Asr", "Arrière-plan du widget", "Notifications de prière" },
            { "عرض جغرافیایی (مثلاً 55.7311)", "طول جغرافیایی (مثلاً 12.3633)", "روش محاسبه", "مذهب عصر", "پس‌زمینه ویجت", "اعلان‌های نماز" },
            { "Loolka (tusaale 55.7311)", "Dhigaha (tusaale 12.3633)", "Habka Xisaabinta", "Habka Casarka", "Gadaasha Widget-ka", "Ogeysiisyada Salaadda" },
            { "Breddegrad (f.eks. 55.7311)", "Længdegrad (f.eks. 12.3633)", "Beregningsmetode", "Asr-metode", "Widget-baggrund", "Bøn-notifikationer" }
        };
        title.setText(UI[li][0]);
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        root.addView(makeLabel((li == 1) ? "اللغة / Language" : "Language / اللغة")); langSpinner = makeSpinner(new String[] { "English", "العربية (Arabic)", "اردو (Urdu)", "Türkçe (Turkish)", "Bahasa Indonesia / Melayu", "বাংলা (Bengali)", "Français (French)", "فارسی (Persian)", "Soomaali (Somali)", "Dansk (Danish)" }, sp.getInt("lang", 0)); root.addView(langSpinner); final int initLang = sp.getInt("lang", 0); langSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() { @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) { if (pos != initLang) { getSharedPreferences(PrayerCalc.PREFS, MODE_PRIVATE).edit().putInt("lang", pos).apply(); recreate(); } } @Override public void onNothingSelected(android.widget.AdapterView<?> p) {} }); Button gpsBtn = makeButton(UI[li][1], "#2563EB");
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        topLp.topMargin = dp(16);
        root.addView(gpsBtn, topLp);
        gpsBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { detectLocationOnce(); }
        });

        gpsStatus = new TextView(this);
        gpsStatus.setTextColor(Color.parseColor("#94A3B8"));
        gpsStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        gpsStatus.setPadding(0, dp(6), 0, dp(10));
        root.addView(gpsStatus);

        root.addView(makeLabel(UI2[li][0]));
        latInput = makeEdit(sp.getString("lat", ""), true);
        root.addView(latInput);

        root.addView(makeLabel(UI2[li][1]));
        lonInput = makeEdit(sp.getString("lon", ""), true);
        root.addView(lonInput);

        root.addView(makeLabel(UI2[li][2]));
        methodSpinner = makeSpinner(new String[] {
            "Muslim World League (MWL - Europe)",
            "ISNA (North America)",
            "Umm al-Qura (Makkah)",
            "Egyptian General Authority",
            "University of Karachi"
        }, sp.getInt("method", 0));
        root.addView(methodSpinner);

        root.addView(makeLabel(UI2[li][3]));
        asrSpinner = makeSpinner(new String[] {
            "Standard (Shafi, Maliki, Hanbali)",
            "Hanafi"
        }, sp.getInt("asr_method", 0));
        root.addView(asrSpinner);

        root.addView(makeLabel(UI2[li][4]));
        bgSpinner = makeSpinner(new String[] {
            "Transparent (0% - Wallpaper Only)",
            "Dark Glass (35% Tint)",
            "Dark Tint (65% Tint)",
            "Solid Black (100%)", "Deep Navy", "Forest Green", "Light Glass (50% White)"
        }, sp.getInt("bg_mode", 0));
        root.addView(bgSpinner); root.addView(makeLabel(UI[li][3])); fontSpinner = makeSpinner((li == 1) ? new String[] { "أبيض (افتراضي)", "ذهبي", "أسود / فحمي", "سماوي فاتح", "أخضر زمردي" } : new String[] { "White (Default)", "Gold", "Black / Charcoal", "Soft Cyan", "Emerald Green" }, sp.getInt("font_color", 0)); root.addView(fontSpinner); root.addView(makeLabel(UI[li][4])); sizeSpinner = makeSpinner((li == 1) ? new String[] { "صغير", "افتراضي (متوسط)", "كبير", "كبير جداً" } : new String[] { "Small", "Default (Medium)", "Large", "Extra Large" }, sp.getInt("text_size", 1)); root.addView(sizeSpinner); root.addView(makeLabel(UI[li][5])); offsetSpinner = makeSpinner(new String[] { "-5 min", "-4 min", "-3 min", "-2 min", "-1 min", "0 min (Default)", "+1 min", "+2 min", "+3 min", "+4 min", "+5 min" }, sp.getInt("min_offset", 0) + 5); root.addView(offsetSpinner); root.addView(makeLabel(UI[li][6])); hijriSpinner = makeSpinner((li == 1) ? new String[] { "ميلادي فقط (MM-dd)", "ميلادي + هجري" } : new String[] { "Gregorian Only (MM-dd)", "Gregorian + Hijri" }, sp.getInt("show_hijri", 0)); root.addView(hijriSpinner);

        root.addView(makeLabel(UI2[li][5]));
        notifSpinner = makeSpinner(new String[] {
            "At exact prayer time",
            "5 minutes before",
            "10 minutes before",
            "15 minutes before",
            "Off (Silent)"
        }, sp.getInt("notif_mode", 0));
        root.addView(notifSpinner);

        Button saveBtn = makeButton(UI[li][7], "#059669");
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        saveLp.topMargin = dp(24);
        root.addView(saveBtn, saveLp);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { saveSettings(); }
        });

        scroll.addView(root);
        setContentView(scroll);
    }

    private void detectLocationOnce() {
        if (Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] { "android.permission.ACCESS_COARSE_LOCATION", "android.permission.ACCESS_FINE_LOCATION" }, 201);
            return;
        }
        try {
            LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
            if (lm == null) return;
            boolean enabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
            if (!enabled) {
                gpsStatus.setText("Location is OFF. Opening Location Settings...");
                startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                return;
            }
            Location best = null;
            List<String> providers = lm.getProviders(true);
            for (String p : providers) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getAccuracy() < best.getAccuracy())) best = l;
            }
            if (best != null) {
                latInput.setText(String.format(Locale.US, "%.4f", best.getLatitude()));
                lonInput.setText(String.format(Locale.US, "%.4f", best.getLongitude()));
                gpsStatus.setText("✓ Location detected.");
            } else {
                gpsStatus.setText("Open Maps once to lock GPS, or enter coordinates below.");
            }
        } catch (Exception e) {
            gpsStatus.setText("Enter coordinates manually below.");
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == 201 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) detectLocationOnce();
    }

    private void saveSettings() {
        try {
            double lat = Double.parseDouble(latInput.getText().toString().trim().replace(',', '.'));
            double lon = Double.parseDouble(lonInput.getText().toString().trim().replace(',', '.'));
            if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) throw new IllegalArgumentException();

            getSharedPreferences(PrayerCalc.PREFS, MODE_PRIVATE).edit()
                .putString("lat", String.format(Locale.US, "%.4f", lat))
                .putString("lon", String.format(Locale.US, "%.4f", lon))
                .putInt("method", methodSpinner.getSelectedItemPosition())
                .putInt("asr_method", asrSpinner.getSelectedItemPosition())
                .putInt("lang", langSpinner.getSelectedItemPosition()).putInt("bg_mode", bgSpinner.getSelectedItemPosition()).putInt("font_color", fontSpinner.getSelectedItemPosition()).putInt("text_size", sizeSpinner.getSelectedItemPosition()).putInt("min_offset", offsetSpinner.getSelectedItemPosition() - 5).putInt("show_hijri", hijriSpinner.getSelectedItemPosition())
                .putInt("notif_mode", notifSpinner.getSelectedItemPosition()).putBoolean("show_set", false)
                .apply();

            Intent refresh = new Intent(this, PrayerWidget.class);
            refresh.setAction(PrayerWidget.ACTION_REFRESH);
            sendBroadcast(refresh);

            int wid = getIntent().getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID); if (wid != android.appwidget.AppWidgetManager.INVALID_APPWIDGET_ID) { Intent res = new Intent(); res.putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, wid); setResult(RESULT_OK, res); } else { startActivity(new Intent(this, MainActivity.class)); }
            finish();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid Latitude and Longitude", Toast.LENGTH_LONG).show();
        }
    }

    private TextView makeLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.parseColor("#CBD5E1"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setPadding(0, dp(12), 0, dp(4));
        return tv;
    }

    private EditText makeEdit(String value, boolean numeric) {
        EditText et = new EditText(this);
        et.setText(value);
        et.setTextColor(Color.WHITE);
        et.setHintTextColor(Color.parseColor("#64748B"));
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (numeric) et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E293B"));
        bg.setCornerRadius(dp(10));
        et.setBackground(bg);
        return et;
    }

    private Spinner makeSpinner(String[] items, int selected) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, items);
        s.setAdapter(ad);
        if (selected >= 0 && selected < items.length) s.setSelection(selected);
        return s;
    }

    private Button makeButton(String text, String hexColor) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        b.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        return b;
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
}