package com.yiligram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.*;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.web.HttpGetFileTask;
import org.telegram.ui.web.HttpGetTask;
import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.Locale;

public final class YiliUpdates {
    private static final String REPO = "priyanikkk/YiliGram";
    private static final String URL = "https://api.github.com/repos/" + REPO + "/releases/latest";
    private static boolean checking, downloading;
    private static long checked;
    private static String text(int id) { return LocaleController.getString(id); }
    private static boolean alive(Activity a) { return !a.isFinishing() && !a.isDestroyed(); }
    private static void notifyUser(Activity a, int id) {
        if (alive(a)) Toast.makeText(a, text(id), Toast.LENGTH_SHORT).show();
    }

    public static void notes(Activity a) {
        SharedPreferences p = a.getSharedPreferences("yili_release_notes", Context.MODE_PRIVATE);
        String version = BuildConfig.VERSION_NAME;
        if (!alive(a) || version.equals(p.getString("seen_version", null))) return;
        try {
            android.content.pm.PackageInfo info = a.getPackageManager().getPackageInfo(a.getPackageName(), 0);
            if (info.lastUpdateTime > info.firstInstallTime) {
                new AlertDialog.Builder(a).setTitle(text(R.string.YiliNews) + " · YiliGram " + version)
                    .setMessage(text(R.string.YiliNotes)).setPositiveButton(text(R.string.OK), null).show();
            }
            p.edit().putString("seen_version", version).apply();
        } catch (Exception e) { FileLog.e(e); }
    }

    public static void check(Activity a, boolean manual, Browser.Progress progress) {
        if (checking || downloading || !manual && (SharedConfig.isWaitingForPasscodeEnter
                || !UserConfig.getInstance(UserConfig.selectedAccount).isClientActivated()
                || System.currentTimeMillis() - checked < 3600000L)) {
            if (progress != null) progress.end();
            return;
        }
        checking = true;
        if (progress != null) progress.init();
        new HttpGetTask(body -> AndroidUtilities.runOnUIThread(() -> {
            checking = false;
            if (progress != null) progress.end();
            if (!alive(a) || SharedConfig.isWaitingForPasscodeEnter) return;
            try {
                JSONObject release = new JSONObject(body);
                String tag = release.getString("tag_name");
                String version = tag.replaceFirst("^v", "");
                if (!version.matches("[0-9]+[.][0-9]+[.][0-9]+")) throw new IllegalArgumentException();
                checked = System.currentTimeMillis();
                if (SharedConfig.versionBiggerOrEqual(BuildConfig.VERSION_NAME, version)) {
                    if (manual) notifyUser(a, R.string.YourVersionIsLatest);
                    return;
                }
                JSONArray assets = release.getJSONArray("assets");
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject asset = assets.getJSONObject(i);
                    String url = asset.getString("browser_download_url");
                    String digest = asset.optString("digest");
                    if (!url.startsWith("https://github.com/" + REPO + "/releases/download/" + tag + "/YiliGram-")
                            || !url.endsWith(".apk") || !digest.matches("sha256:[0-9a-f]{64}")) continue;
                    new AlertDialog.Builder(a).setTitle("YiliGram " + version)
                        .setMessage(release.optString("body"))
                        .setPositiveButton(text(R.string.YiliDownload), (d, w) -> download(a, url, digest))
                        .setNegativeButton(text(R.string.Cancel), null).show();
                    return;
                }
            } catch (Exception e) { FileLog.e(e); }
            if (manual) notifyUser(a, R.string.ErrorOccurred);
        })).execute(URL);
    }

    private static boolean valid(File file, String digest) {
        if (file == null) return false;
        try (FileInputStream in = new FileInputStream(file)) {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            byte[] data = new byte[65536];
            int count;
            while ((count = in.read(data)) > 0) hash.update(data, 0, count);
            StringBuilder result = new StringBuilder("sha256:");
            for (byte b : hash.digest()) result.append(String.format(Locale.US, "%02x", b & 255));
            return result.toString().equals(digest);
        } catch (Exception e) { FileLog.e(e); return false; }
    }

    private static void download(Activity a, String url, String digest) {
        if (downloading || !ApplicationLoader.applicationLoaderInstance.checkApkInstallPermissions(a)) return;
        downloading = true;
        AlertDialog bar = new AlertDialog(a, AlertDialog.ALERT_TYPE_LOADING);
        bar.setMessage(text(R.string.YiliDownload));
        bar.setCancelable(false);
        bar.show();
        HttpGetFileTask task = new HttpGetFileTask(file -> Utilities.globalQueue.postRunnable(() -> {
            boolean ok = valid(file, digest);
            AndroidUtilities.runOnUIThread(() -> {
                downloading = false;
                if (!alive(a)) return;
                bar.dismiss();
                if (!ok) { notifyUser(a, R.string.ErrorOccurred); return; }
                new AlertDialog.Builder(a).setTitle("YiliGram")
                    .setPositiveButton(text(R.string.YiliInstall), (d, w) ->
                        AndroidUtilities.openForView(file, "YiliGram.apk", "application/vnd.android.package-archive", a, null, false))
                    .setNegativeButton(text(R.string.Cancel), null).show();
            });
        }), fraction -> { if (alive(a)) bar.setProgress(Math.round(fraction * 100)); });
        task.setOverrideExtension("apk").setMaxSize(512L << 20).execute(url);
    }
}
