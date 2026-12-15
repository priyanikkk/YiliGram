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
import org.telegram.ui.web.HttpGetTask;
import java.io.File;
import java.util.Locale;

public final class YiliUpdates {
    private static final String REPO = "priyanikkk/YiliGram";
    private static final String URL = "https://api.github.com/repos/" + REPO + "/releases/latest";
    private static boolean checking;
    private static volatile UpdateTransfer transfer;
    private static final java.util.concurrent.ExecutorService worker =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> new Thread(r, "YiliUpdates"));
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
        if (checking || transfer != null || !manual && (SharedConfig.isWaitingForPasscodeEnter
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
                    long size = asset.optLong("size");
                    if (size <= 0 || size > UpdateTransfer.LIMIT) continue;
                    if (!url.startsWith("https://github.com/" + REPO + "/releases/download/" + tag + "/YiliGram-")
                            || !url.endsWith(".apk") || !digest.matches("sha256:[0-9a-f]{64}")) continue;
                    new AlertDialog.Builder(a).setTitle("YiliGram " + version)
                        .setMessage(release.optString("body"))
                        .setPositiveButton(text(R.string.YiliDownload), (d, w) -> download(a, url, digest, size))
                        .setNeutralButton(text(R.string.YiliBrowser), (d, w) -> Browser.openInExternalBrowser(a, url, false))
                        .setNegativeButton(text(R.string.Cancel), null).show();
                    return;
                }
            } catch (Exception e) { FileLog.e(e); }
            if (manual) notifyUser(a, R.string.ErrorOccurred);
        })).withTimeout(20000).executeOnExecutor(android.os.AsyncTask.THREAD_POOL_EXECUTOR, URL);
    }

    private static void download(Activity a, String url, String digest, long size) {
        if (transfer != null || !alive(a)) return;
        UpdateTransfer job = new UpdateTransfer();
        transfer = job;
        AlertDialog bar = new AlertDialog(a, AlertDialog.ALERT_TYPE_LOADING);
        bar.setMessage(text(R.string.Connecting));
        bar.setProgress(0);
        bar.setNegativeButton(text(R.string.Cancel), (d,w) -> cancel(job));
        bar.setOnCancelListener(d -> cancel(job));
        bar.setCanceledOnTouchOutside(false);
        bar.show();
        worker.execute(() -> {
            File result = null;
            try {
                result = job.fetch(a.getCacheDir(), url, digest, size, (bytes, attempt) ->
                    AndroidUtilities.runOnUIThread(() -> {
                        if (transfer != job || !alive(a)) {
                            if (!job.cancelled()) job.cancel();
                            return;
                        }
                        bar.setProgress((int)(bytes * 100 / size));
                        String status = attempt == 0 ? text(R.string.YiliVerify) :
                            (attempt > 1 ? text(R.string.Retry) + " " + attempt + "/3 · " : "")
                            + String.format(Locale.getDefault(), "%.2f / %.2f MB", bytes / 1e6, size / 1e6);
                        bar.setMessage(status);
                    }));
            } catch (Exception e) {
                if (!job.cancelled()) FileLog.e(e);
            }
            File apk = result;
            AndroidUtilities.runOnUIThread(() -> {
                if (transfer != job) return;
                transfer = null;
                if (!alive(a)) return;
                bar.dismiss();
                if (job.cancelled()) return;
                if (apk == null) {
                    new AlertDialog.Builder(a).setTitle("YiliGram").setMessage(text(R.string.YiliFailed))
                        .setPositiveButton(text(R.string.Retry), (d,w) -> download(a,url,digest,size))
                        .setNeutralButton(text(R.string.YiliBrowser), (d,w) -> Browser.openInExternalBrowser(a,url,false))
                        .setNegativeButton(text(R.string.Cancel), null).show();
                    return;
                }
                new AlertDialog.Builder(a).setTitle("YiliGram").setMessage(text(R.string.YiliReady))
                    .setPositiveButton(text(R.string.YiliInstall), (d,w) -> {
                        if (ApplicationLoader.applicationLoaderInstance.checkApkInstallPermissions(a)) {
                            AndroidUtilities.openForView(apk, "YiliGram.apk", "application/vnd.android.package-archive", a, null, false);
                        }
                    }).setNegativeButton(text(R.string.Cancel), null).show();
            });
        });
    }

    private static void cancel(UpdateTransfer job) {
        if (transfer == job) transfer = null;
        job.cancel();
    }
}
