package com.offlineprayer.widget;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

public class PrayerCalc {
    public static final String PREFS = "prayer_prefs";

    public static boolean isConfigured(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("configured", false);
    }

    public static String getLocationLabel(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String name = p.getString("loc_name", "");
        if (name != null && name.trim().length() > 0) return name.trim();
        double lat = safeDouble(p.getString("lat", "55.6761"), 55.6761);
        double lon = safeDouble(p.getString("lon", "12.5683"), 12.5683);
        return String.format(Locale.US, "%.2f, %.2f", lat, lon);
    }

    public static String[] getTimes(Context ctx, Calendar cal) { String[] base = getBaseTimes(ctx, cal); int off = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("min_offset", 0); if (off == 0) return base; String[] out = new String[base.length]; for (int i = 0; i < base.length; i++) { try { String[] p = base[i].split(":"); int m = (Integer.parseInt(p[0].trim()) * 60 + Integer.parseInt(p[1].trim()) + off + 1440) % 1440; out[i] = String.format(java.util.Locale.US, "%02d:%02d", m / 60, m % 60); } catch (Exception e) { out[i] = base[i]; } } return out; } private static String[] getBaseTimes(Context ctx, Calendar cal) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        double lat = safeDouble(p.getString("lat", "55.6761"), 55.6761);
        double lon = safeDouble(p.getString("lon", "12.5683"), 12.5683);
        int method = p.getInt("method", 0);
        boolean hanafi = p.getBoolean("hanafi", false);

        double fajrAngle = 18.0;
        double ishaAngle = 17.0;
        double ishaMins = 0.0;
        if (method == 1) { fajrAngle = 18.0; ishaAngle = 17.0; }
        else if (method == 2) { fajrAngle = 19.5; ishaAngle = 17.5; }
        else if (method == 3) { fajrAngle = 15.0; ishaAngle = 15.0; }
        else if (method == 4) { fajrAngle = 18.5; ishaMins = 90.0; }

        int y = cal.get(Calendar.YEAR);
        int m = cal.get(Calendar.MONTH) + 1;
        int d = cal.get(Calendar.DAY_OF_MONTH);
        double jd = julianDay(y, m, d) - lon / (15.0 * 24.0);

        TimeZone tz = cal.getTimeZone();
        double tzHours = tz.getOffset(cal.getTimeInMillis()) / 3600000.0;

        double[] sun = sunPosition(jd + 0.5);
        double decl = sun[0];
        double eqt = sun[1];

        double dhuhr = 12.0 + tzHours - lon / 15.0 - eqt;
        double sunrise = dhuhr - hourAngle(lat, decl, 0.833) / 15.0;
        double sunset = dhuhr + hourAngle(lat, decl, 0.833) / 15.0;

        double night = 24.0 - (sunset - sunrise);
        double fajrHa = hourAngle(lat, decl, fajrAngle);
        double fajr = Double.isNaN(fajrHa) ? (sunrise - (fajrAngle / 60.0) * night) : (dhuhr - fajrHa / 15.0);
        if (sunrise - fajr > (fajrAngle / 60.0) * night) {
            fajr = sunrise - (fajrAngle / 60.0) * night;
        }

        double asrFactor = hanafi ? 2.0 : 1.0;
        double asrAlt = Math.toDegrees(Math.atan(1.0 / (asrFactor + Math.tan(Math.toRadians(Math.abs(lat - decl))))));
        double asr = dhuhr + hourAngle(lat, decl, -asrAlt) / 15.0;

        double maghrib = sunset;
        double isha;
        if (ishaMins > 0) {
            isha = maghrib + ishaMins / 60.0;
        } else {
            double ishaHa = hourAngle(lat, decl, ishaAngle);
            isha = Double.isNaN(ishaHa) ? (sunset + (ishaAngle / 60.0) * night) : (dhuhr + ishaHa / 15.0);
            if (isha - sunset > (ishaAngle / 60.0) * night) {
                isha = sunset + (ishaAngle / 60.0) * night;
            }
        }

        return new String[] {
            fmt(fajr), fmt(sunrise), fmt(dhuhr),
            fmt(asr), fmt(maghrib), fmt(isha)
        };
    }

    private static double julianDay(int y, int m, int d) {
        if (m <= 2) { y -= 1; m += 12; }
        int a = y / 100;
        int b = 2 - a + (a / 4);
        return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + b - 1524.5;
    }

    private static double[] sunPosition(double jd) {
        double d = jd - 2451545.0;
        double g = fixAngle(357.529 + 0.98560028 * d);
        double q = fixAngle(280.459 + 0.98564736 * d);
        double l = fixAngle(q + 1.915 * Math.sin(Math.toRadians(g)) + 0.020 * Math.sin(Math.toRadians(2 * g)));
        double e = 23.439 - 0.00000036 * d;
        double ra = Math.toDegrees(Math.atan2(Math.cos(Math.toRadians(e)) * Math.sin(Math.toRadians(l)), Math.cos(Math.toRadians(l)))) / 15.0;
        ra = fixHour(ra);
        double decl = Math.toDegrees(Math.asin(Math.sin(Math.toRadians(e)) * Math.sin(Math.toRadians(l))));
        double eqt = q / 15.0 - ra;
        return new double[] { decl, eqt };
    }

    private static double hourAngle(double lat, double decl, double angle) {
        double num = -Math.sin(Math.toRadians(angle)) - Math.sin(Math.toRadians(lat)) * Math.sin(Math.toRadians(decl));
        double den = Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(decl));
        double v = num / den;
        if (v < -1.0 || v > 1.0) return Double.NaN;
        return Math.toDegrees(Math.acos(v));
    }

    private static double fixAngle(double a) { a -= 360.0 * Math.floor(a / 360.0); return a < 0 ? a + 360.0 : a; }
    private static double fixHour(double a) { a -= 24.0 * Math.floor(a / 24.0); return a < 0 ? a + 24.0 : a; }

    private static String fmt(double hours) {
        if (Double.isNaN(hours)) return "--:--";
        hours = fixHour(hours + 0.5 / 60.0);
        int h = (int) Math.floor(hours);
        int m = (int) Math.floor((hours - h) * 60.0);
        return String.format(Locale.US, "%02d:%02d", h, m);
    }

    private static double safeDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }
}