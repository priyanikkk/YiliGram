package com.yiligram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;

/** Local release notes, available even when the device is offline. */
public final class YiliWhatsNew {
    private static final String NOTES_VERSION = "0.2.0";
    private static final String SEEN_VERSION = "seen_version";

    private YiliWhatsNew() {
    }

    public static boolean showAfterUpgrade(Activity activity) {
        SharedPreferences preferences = activity.getSharedPreferences("yili_release_notes", Context.MODE_PRIVATE);
        if (NOTES_VERSION.equals(preferences.getString(SEEN_VERSION, null))) {
            return false;
        }
        try {
            PackageInfo app = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            if (app.lastUpdateTime <= app.firstInstallTime) {
                preferences.edit().putString(SEEN_VERSION, NOTES_VERSION).apply();
                return false;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
            return false;
        }
        show(activity);
        preferences.edit().putString(SEEN_VERSION, NOTES_VERSION).apply();
        return true;
    }

    public static void show(Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle(LocaleController.formatString(R.string.YiliWhatsNewTitle, NOTES_VERSION))
                .setMessage(LocaleController.getString(R.string.YiliWhatsNewNotes))
                .setPositiveButton(LocaleController.getString(R.string.Continue), null)
                .show();
    }
}
