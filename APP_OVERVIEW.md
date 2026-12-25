# Offline Prayers Time Widget (com.offlineprayer.widget)

## 1. Overview & Intended Purpose
**Offline Prayers Time Widget** is a lightweight, 100% offline Android home-screen widget designed to calculate and display daily Islamic prayer times, the Hijri date, and a live countdown to the next prayer without requiring an internet connection.

* **Zero Network Access:** Built without the INTERNET permission—no external servers, cloud APIs, ads, or analytics trackers are used.
* **Privacy-First Design:** All coordinates and preferences remain strictly on the user's device via Android SharedPreferences.
* **Single-Instance Home-Screen Widget:** Displays daily prayer schedules directly on the Android home screen and automatically refreshes at midnight and after device reboots.

## 2. Core Functionality
* **On-Device Astronomical Calculations:** Computes daily prayer times locally (PrayerCalc.java) using the device's system date, time, timezone, and stored latitude/longitude coordinates.
* **Hijri Date & Live Countdown:** Displays the current Hijri calendar date alongside a countdown timer to the upcoming prayer.
* **Exact Prayer Reminder Alerts:** Schedules local notifications (SCHEDULE_EXACT_ALARM and POST_NOTIFICATIONS) with optional vibration (VIBRATE) at configured prayer reminder times.
* **Automatic Reboot Recovery:** Restores scheduled prayer alarms and refreshes the widget display automatically when the phone restarts (RECEIVE_BOOT_COMPLETED).

## 3. Settings & Customization (SettingsActivity.java)
Users can tap the widget or open the app to configure all preferences locally:
* **Location Setup:** Tap **Detect My Location (GPS)** for on-demand coordinates (ACCESS_COARSE_LOCATION / ACCESS_FINE_LOCATION—never tracked in the background) or enter **Latitude and Longitude manually** with zero location permissions.
* **Calculation Method:** Choose the regional astronomical calculation standard (e.g., MWL, ISNA, Umm al-Qura, Egyptian, Karachi).
* **Asr Juristic Method:** Switch between Standard (Shafi'i, Maliki, Hanbali) and Hanafi Asr shadow calculations.
* **Minute Offsets:** Fine-tune individual prayer times by adding or subtracting minutes.
* **Appearance & Accessibility:** Customize the widget's **Language**, **Visual Theme**, and **Text Size**.
* **Notification Timing:** Configure when and how local prayer-time reminder alerts trigger.