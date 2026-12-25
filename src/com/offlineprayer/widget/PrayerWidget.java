package com.offlineprayer.widget;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PrayerWidget extends AppWidgetProvider {
    public static final String ACTION_REFRESH = "com.offlineprayer.widget.ACTION_REFRESH";
    public static final String ACTION_TOGGLE_SET = "com.offlineprayer.widget.ACTION_TOGGLE_SET";
    public static final String ACTION_PRAYER_ALARM = "com.offlineprayer.widget.ACTION_PRAYER_ALARM";
    private static final String CHANNEL_ID = "prayer_times_alerts";
    private static final String[] NAMES = new String[] { "Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha" }; private static final String[][] LANG_NAMES = new String[][] { { "Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha" }, { "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء" }, { "فجر", "طلوع آفتاب", "ظہر", "عصر", "مغرب", "عشاء" }, { "İmsak", "Güneş", "Öğle", "İkindi", "Akşam", "Yatsı" }, { "Subuh", "Terbit", "Dzuhur", "Ashar", "Maghrib", "Isya" }, { "ফজর", "সূর্যোদয়", "যোহর", "আসর", "মাগরিব", "এশা" }, { "Fajr", "Lever", "Dhuhr", "Asr", "Maghrib", "Isha" }, { "صبح", "طلوع آفتاب", "ظهر", "عصر", "مغرب", "عشاء" }, { "Subax", "Qorrax soo bax", "Duhur", "Casar", "Maqrib", "Cishe" }, { "Fajr", "Solopgang", "Dhuhr", "Asr", "Maghrib", "Isha" } };

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager mgr, int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, mgr, appWidgetId, newOptions);
        context.getSharedPreferences(PrayerCalc.PREFS, Context.MODE_PRIVATE).edit().putBoolean("show_set", true).apply();
        updateWidgets(context, mgr, new int[] { appWidgetId }, true);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        updateWidgets(context, mgr, ids, false);
    }

    private void updateWidgets(Context context, AppWidgetManager mgr, int[] ids, boolean showSet) {
        Calendar now = Calendar.getInstance();
        String dateKey = new SimpleDateFormat("MM-dd", Locale.US).format(now.getTime());
        String timeKey = new SimpleDateFormat("HH:mm", Locale.US).format(now.getTime());
        String[] times = PrayerCalc.getTimes(context, now);
        int[] viewIds = new int[] { R.id.t_fajr, R.id.t_sun, R.id.t_dhuhr, R.id.t_asr, R.id.t_maghrib, R.id.t_isha }; int[] labelIds = new int[] { R.id.l_fajr, R.id.l_sun, R.id.l_dhuhr, R.id.l_asr, R.id.l_maghrib, R.id.l_isha };

        int nowMins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        int nextIdx = -1;
        for (int i = 0; i < 6; i++) {
            int m = parseMinutes(times[i]);
            if (m > nowMins) { nextIdx = i; break; }
        }

        SharedPreferences sp = context.getSharedPreferences(PrayerCalc.PREFS, Context.MODE_PRIVATE);
        int bgMode = sp.getInt("bg_mode", 0);
        int bgColor = (bgMode == 1) ? Color.parseColor("#590F172A")
                    : (bgMode == 2) ? Color.parseColor("#A60F172A")
                    : (bgMode == 3) ? Color.parseColor("#FF000000") : (bgMode == 4) ? Color.parseColor("#CC0F172A") : (bgMode == 5) ? Color.parseColor("#CC064E3B") : (bgMode == 6) ? Color.parseColor("#80FFFFFF")
                    : Color.TRANSPARENT;

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        boolean activeSet = sp.getBoolean("show_set", false) || !PrayerCalc.isConfigured(context);

        Intent toggleIntent = new Intent(context, PrayerWidget.class);
        toggleIntent.setAction(ACTION_TOGGLE_SET);
        toggleIntent.setComponent(new ComponentName(context, PrayerWidget.class));
        PendingIntent togglePi = PendingIntent.getBroadcast(context, 1, toggleIntent, flags);

        Intent setIntent = new Intent(context, SettingsActivity.class);
        setIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent setPi = PendingIntent.getActivity(context, 2, setIntent, flags);

        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_prayer);
            views.setInt(R.id.widget_root, "setBackgroundColor", bgColor);
            boolean isAr = sp.getInt("lang", 0) == 1; int fc = sp.getInt("font_color", 0); int baseCol = (fc == 1) ? Color.parseColor("#FFD54F") : (fc == 2) ? Color.parseColor("#111827") : (fc == 3) ? Color.parseColor("#38BDF8") : (fc == 4) ? Color.parseColor("#34D399") : Color.WHITE; int nextCol = (fc == 1) ? Color.WHITE : (fc == 2) ? Color.parseColor("#B45309") : Color.parseColor("#FFD54F"); int sz = sp.getInt("text_size", 1); float dSp = (sz == 0) ? 22f : (sz == 2) ? 30f : (sz == 3) ? 34f : 26f; float cSp = (sz == 0) ? 30f : (sz == 2) ? 40f : (sz == 3) ? 44f : 36f; float rSp = (sz == 0) ? 25f : (sz == 2) ? 34f : (sz == 3) ? 38f : 30f; String hDate = dateKey; if (sp.getInt("show_hijri", 0) == 1 && Build.VERSION.SDK_INT >= 26) { try { java.time.chrono.HijrahDate hd = java.time.chrono.HijrahDate.now(); hDate = dateKey + " • " + hd.get(java.time.temporal.ChronoField.DAY_OF_MONTH) + "/" + hd.get(java.time.temporal.ChronoField.MONTH_OF_YEAR); } catch (Exception ignored) {} } views.setTextViewText(R.id.title, hDate); views.setTextColor(R.id.title, baseCol); views.setTextViewTextSize(R.id.title, android.util.TypedValue.COMPLEX_UNIT_SP, dSp); views.setTextColor(R.id.clock, nextCol); views.setTextViewTextSize(R.id.clock, android.util.TypedValue.COMPLEX_UNIT_SP, cSp);
            views.setTextViewText(R.id.clock, timeKey);
                        
            
            for (int i = 0; i < 6; i++) {
                boolean isNext = (i == nextIdx);
                views.setTextViewText(labelIds[i], LANG_NAMES[Math.max(0, Math.min(9, sp.getInt("lang", 0)))][i]); views.setTextColor(labelIds[i], isNext ? nextCol : baseCol); views.setTextViewTextSize(labelIds[i], android.util.TypedValue.COMPLEX_UNIT_SP, rSp); views.setTextViewText(viewIds[i], (isNext ? "▶ " : "") + times[i]); views.setTextViewTextSize(viewIds[i], android.util.TypedValue.COMPLEX_UNIT_SP, rSp);
                views.setTextColor(viewIds[i], isNext ? nextCol : baseCol);
                
            }
            mgr.updateAppWidget(id, views);
        }
        scheduleNextMinuteAndAlarm(context, now, times);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String a = intent.getAction();
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, PrayerWidget.class));

        if (ACTION_TOGGLE_SET.equals(a)) { SharedPreferences sp = context.getSharedPreferences(PrayerCalc.PREFS, Context.MODE_PRIVATE); sp.edit().putBoolean("show_set", !sp.getBoolean("show_set", false)).apply(); updateWidgets(context, mgr, ids, true); return; }
        if (ACTION_PRAYER_ALARM.equals(a)) {
            int prayerIdx = intent.getIntExtra("prayer_idx", -1);
            String prayerTime = intent.getStringExtra("prayer_time");
            int mode = context.getSharedPreferences(PrayerCalc.PREFS, Context.MODE_PRIVATE).getInt("notif_mode", 0);
            if (mode != 4 && prayerIdx >= 0 && prayerIdx < 6 && prayerIdx != 1) {
                showPrayerNotification(context, NAMES[prayerIdx], prayerTime);
            }
        }
        if (ACTION_PRAYER_ALARM.equals(a) || ACTION_REFRESH.equals(a) ||
            Intent.ACTION_DATE_CHANGED.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a) ||
            Intent.ACTION_TIMEZONE_CHANGED.equals(a) || Intent.ACTION_BOOT_COMPLETED.equals(a)) {
            updateWidgets(context, mgr, ids, false);
        }
    }

    private void showPrayerNotification(Context context, String prayerName, String timeStr) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Prayer Times", NotificationManager.IMPORTANCE_HIGH);
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }
        String msg = prayerName + " at " + (timeStr != null ? timeStr : "");
        Notification.Builder nb = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(context, CHANNEL_ID) : new Notification.Builder(context);
        nb.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(msg).setContentText(msg).setAutoCancel(true);
        if (Build.VERSION.SDK_INT < 26) { nb.setPriority(Notification.PRIORITY_HIGH); nb.setDefaults(Notification.DEFAULT_ALL); }
        nm.notify(100 + prayerName.hashCode(), nb.build());
    }

    private void scheduleNextMinuteAndAlarm(Context context, Calendar now, String[] times) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);

        Calendar nextMin = (Calendar) now.clone();
        nextMin.add(Calendar.MINUTE, 1);
        nextMin.set(Calendar.SECOND, 0);
        nextMin.set(Calendar.MILLISECOND, 50);
        Intent tickIntent = new Intent(context, PrayerWidget.class).setAction(ACTION_REFRESH).setComponent(new ComponentName(context, PrayerWidget.class));
        PendingIntent tickPi = PendingIntent.getBroadcast(context, 10, tickIntent, flags);
        try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMin.getTimeInMillis(), tickPi); }
        catch (Exception ignored) { am.set(AlarmManager.RTC_WAKEUP, nextMin.getTimeInMillis(), tickPi); }

        int mode = context.getSharedPreferences(PrayerCalc.PREFS, Context.MODE_PRIVATE).getInt("notif_mode", 0);
        int offsetMins = (mode == 1) ? 5 : (mode == 2) ? 10 : (mode == 3) ? 15 : 0;
        int nowMins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE);
        Calendar target = (Calendar) now.clone();
        target.set(Calendar.SECOND, 0); target.set(Calendar.MILLISECOND, 0);

        int nextIdx = -1;
        for (int i = 0; i < 6; i++) {
            int m = parseMinutes(times[i]);
            int triggerM = (i == 1) ? m : (m - offsetMins);
            if (triggerM > nowMins) { target.set(Calendar.HOUR_OF_DAY, triggerM / 60); target.set(Calendar.MINUTE, triggerM % 60); nextIdx = i; break; }
        }
        if (nextIdx != -1) {
            Intent intent = new Intent(context, PrayerWidget.class).setAction(ACTION_PRAYER_ALARM).setComponent(new ComponentName(context, PrayerWidget.class));
            intent.putExtra("prayer_idx", nextIdx);
            intent.putExtra("prayer_time", times[nextIdx]);
            PendingIntent pi = PendingIntent.getBroadcast(context, 11, intent, flags);
            try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.getTimeInMillis(), pi); }
            catch (Exception ignored) { am.set(AlarmManager.RTC_WAKEUP, target.getTimeInMillis(), pi); }
        }
    }

    private int parseMinutes(String hhmm) {
        try { String[] parts = hhmm.split(":"); return Integer.parseInt(parts[0].trim()) * 60 + Integer.parseInt(parts[1].trim()); }
        catch (Exception e) { return -1; }
    }
}