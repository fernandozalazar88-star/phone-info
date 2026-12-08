package com.phoneinfo.app;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {

    private static final int ACCENT = 0xFFFFB020;

    private TextView batteryValue;
    private TextView storageValue;
    private TextView ramValue;
    private TextView deviceValue;
    private TextView androidValue;
    private TextView screenValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        refreshAll();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B0D12);
        applySystemBarPadding(root);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(10));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText("Phone Info");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22f);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        TextView subtitle = new TextView(this);
        subtitle.setText("This device at a glance");
        subtitle.setTextColor(0xFF9AA3B2);
        subtitle.setTextSize(13f);
        titles.addView(title);
        titles.addView(subtitle);
        header.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button refreshButton = new Button(this);
        refreshButton.setText("Refresh");
        refreshButton.setAllCaps(false);
        refreshButton.setTextColor(Color.WHITE);
        refreshButton.setBackgroundColor(0xFF262B36);
        refreshButton.setPadding(dp(16), dp(10), dp(16), dp(10));
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                refreshAll();
            }
        });
        header.addView(refreshButton);
        root.addView(header);

        // Accent line
        View line = new View(this);
        line.setBackgroundColor(ACCENT);
        LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(3));
        lineParams.setMargins(dp(16), 0, dp(16), dp(8));
        root.addView(line, lineParams);

        // Scrollable rows
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), dp(8), dp(16), dp(24));

        deviceValue = addRow(list, "Device");
        androidValue = addRow(list, "Android");
        screenValue = addRow(list, "Screen");
        batteryValue = addRow(list, "Battery");
        storageValue = addRow(list, "Storage");
        ramValue = addRow(list, "RAM");

        // Hint at bottom
        TextView hint = new TextView(this);
        hint.setText("Tap Refresh to update battery, storage, and RAM.");
        hint.setTextColor(0xFF9AA3B2);
        hint.setTextSize(13f);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(dp(8), dp(18), dp(8), dp(8));
        list.addView(hint);

        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Bottom refresh button (easy to tap, clear after testing)
        Button bottomButton = new Button(this);
        bottomButton.setText("Refresh");
        bottomButton.setAllCaps(false);
        bottomButton.setTextColor(0xFF10131A);
        bottomButton.setBackgroundColor(ACCENT);
        bottomButton.setTextSize(16f);
        bottomButton.setTypeface(bottomButton.getTypeface(), android.graphics.Typeface.BOLD);
        bottomButton.setPadding(dp(16), dp(12), dp(16), dp(12));
        bottomButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                refreshAll();
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bp.setMargins(dp(16), dp(8), dp(16), dp(16));
        root.addView(bottomButton, bp);

        setContentView(root);
    }

    private TextView addRow(LinearLayout parent, String label) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackgroundColor(0xFF151922);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rp.setMargins(0, 0, 0, dp(10));
        row.setLayoutParams(rp);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(ACCENT);
        labelView.setTextSize(13f);
        labelView.setAllCaps(true);
        labelView.setTypeface(labelView.getTypeface(), android.graphics.Typeface.BOLD);

        TextView valueView = new TextView(this);
        valueView.setTextColor(Color.WHITE);
        valueView.setTextSize(17f);
        valueView.setPadding(0, dp(4), 0, 0);

        row.addView(labelView);
        row.addView(valueView);
        parent.addView(row);
        return valueView;
    }

    private void refreshAll() {
        if (deviceValue != null) deviceValue.setText(readDevice());
        if (androidValue != null) androidValue.setText(readAndroid());
        if (screenValue != null) screenValue.setText(readScreen());
        if (batteryValue != null) batteryValue.setText(readBattery());
        if (storageValue != null) storageValue.setText(readStorage());
        if (ramValue != null) ramValue.setText(readRam());
    }

    private String readDevice() {
        try {
            String manufacturer = safe(Build.MANUFACTURER);
            String model = safe(Build.MODEL);
            if (manufacturer.length() > 0 && model.length() > 0
                    && !model.toLowerCase(Locale.US).startsWith(manufacturer.toLowerCase(Locale.US))) {
                return manufacturer + " " + model;
            }
            return model.length() > 0 ? model : manufacturer;
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String readAndroid() {
        try {
            String version = safe(Build.VERSION.RELEASE);
            return "Android " + (version.length() > 0 ? version : "?")
                    + " (SDK " + Build.VERSION.SDK_INT + ")";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String readScreen() {
        try {
            DisplayMetrics dm = getResources().getDisplayMetrics();
            return dm.widthPixels + " x " + dm.heightPixels + "  •  " + dm.densityDpi + " dpi";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String readBattery() {
        try {
            IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent battery = registerReceiver(null, ifilter);
            int level = -1;
            int scale = 100;
            String status = "";
            if (battery != null) {
                level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                int st = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
                if (st == BatteryManager.BATTERY_STATUS_CHARGING) status = "  •  Charging";
                else if (st == BatteryManager.BATTERY_STATUS_FULL) status = "  •  Full";
                else if (st == BatteryManager.BATTERY_STATUS_DISCHARGING) status = "  •  Discharging";
            }
            int percent = -1;
            if (level >= 0 && scale > 0) {
                percent = Math.round((level * 100f) / (float) scale);
            }
            if (percent < 0) {
                try {
                    BatteryManager bm = (BatteryManager) getSystemService(Context.BATTERY_SERVICE);
                    if (bm != null) {
                        int cap = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                        if (cap >= 0 && cap <= 100) percent = cap;
                    }
                } catch (Exception ignored) {
                }
            }
            if (percent >= 0) return percent + "%" + status;
            return "Unknown";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String readStorage() {
        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long total = stat.getTotalBytes();
            long free = stat.getAvailableBytes();
            if (total <= 0) return "Unknown";
            return formatBytes(total) + " total  •  " + formatBytes(free) + " free";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String readRam() {
        try {
            ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return "Unknown";
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            long total = mi.totalMem;
            long avail = mi.availMem;
            if (total <= 0) return "Unknown";
            return formatBytes(total) + " total  •  " + formatBytes(avail) + " available";
        } catch (Exception e) {
            return "Unknown";
        }
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private String formatBytes(long bytes) {
        if (bytes < 0) return "Unknown";
        double kb = bytes / 1024.0;
        double mb = kb / 1024.0;
        double gb = mb / 1024.0;
        double tb = gb / 1024.0;
        if (tb >= 1.0) return String.format(Locale.US, "%.2f TB", tb);
        if (gb >= 1.0) return String.format(Locale.US, "%.2f GB", gb);
        if (mb >= 1.0) return String.format(Locale.US, "%.1f MB", mb);
        if (kb >= 1.0) return String.format(Locale.US, "%.1f KB", kb);
        return bytes + " B";
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void applySystemBarPadding(final View root) {
        if (Build.VERSION.SDK_INT < 30) return;
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            }
        });
        root.requestApplyInsets();
    }
}
