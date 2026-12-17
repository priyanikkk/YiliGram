package com.yiligram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import org.json.JSONObject;
import org.telegram.ui.web.HttpGetTask;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;

public final class YiliBadges {
    private static final String OWNER = "707f0dca0909597e8156494fa4c567a89bf56f6403973e9cb70745661e3b3efd";
    private static final String KEY = "MIIBojANBgkqhkiG9w0BAQEFAAOCAY8AMIIBigKCAYEAsiIQJJCUFHJSTYwbVjtCPA84b6A9TgMl6pk++FLMEQNfEkq9h1dCr96ULbSgB79KIe3pNuGB5xyxelU6OgiUTykRb26lkfu/p3kHIlpTlKTJ5RHtGk3yZVfEA0uenAKNvxGnFXRjlAO9uxZ85kloAX5QkMnGM7ig+YkQrnUnD3xh5wXsQXwACH+DUHXN/F7K+6R0OZlBbG+IfXaFEYtCKqCA6hGH5aOozDVPnNkwaAuLfFbfQeZ+pg1R6MdJ1qaSF7md9ed/bBfXVrpOm+7YRyuElgGwH/51T/9Egbu+Ud6Fr1+8THVXt1URF7pE2AdWrVptTdeBzpPpbD2Tb6kVBCiX5/slhTCV9NbkJpDvrXbzGwsKTWq0orLzudXapv0FVH4rHxj6kFdFYwXgA4Cl6SoJGtC1GBMznFIvuThn2qTW+Mqk5KfLXlkHlHpPyquEvCaYrUjUvy8MJc7IOYs+zWVXkERD587L8yNOsPq/4l1cYB9QDg5tvZ4ZIDAbEuTRAgMBAAE=";
    private static final String URL = "https://raw.githubusercontent.com/priyanikkk/YiliGram/main/.github/yili-badges.json";
    private static final android.util.LruCache<Long,String> hashes = new android.util.LruCache<>(512);
    private static volatile Map<String,String> badges = Collections.singletonMap(OWNER,"0");
    private static long revision, nextCheck;
    private static boolean loaded;

    public static String number(long id) {
        if (id <= 0) return null;
        String hash = hashes.get(id);
        if (hash == null) {
            try {
                byte[] bytes = MessageDigest.getInstance("SHA-256").digest(("YiliGram/v1/" + id).getBytes(StandardCharsets.UTF_8));
                StringBuilder s = new StringBuilder(64);
                for (byte b : bytes) s.append(Character.forDigit((b & 255) >> 4,16)).append(Character.forDigit(b & 15,16));
                hashes.put(id, hash = s.toString());
            } catch (GeneralSecurityException e) { return null; }
        }
        return badges.get(hash);
    }

    private static synchronized boolean accept(String raw) {
        if (raw == null || raw.length() > 1000000) return false;
        try {
            JSONObject envelope = new JSONObject(raw);
            byte[] data = Base64.decode(envelope.getString("payload"), Base64.DEFAULT);
            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.decode(KEY,Base64.DEFAULT))));
            verifier.update(data);
            if (!verifier.verify(Base64.decode(envelope.getString("signature"),Base64.DEFAULT))) return false;
            JSONObject body = new JSONObject(new String(data, StandardCharsets.UTF_8));
            long rev = body.getLong("revision");
            if (rev <= revision) return false;
            JSONObject rows = body.getJSONObject("badges");
            if (!"0".equals(rows.optString(OWNER))) return false;
            Map<String,String> result = new HashMap<>();
            Set<String> used = new HashSet<>();
            Iterator<String> keys = rows.keys();
            while (keys.hasNext()) {
                String key = keys.next(), serial = rows.getString(key);
                if (!key.matches("[0-9a-f]{64}") || !serial.matches("0|[1-9][0-9]*") || !used.add(serial)) return false;
                result.put(key,serial);
            }
            badges = result;
            revision = rev;
            return true;
        } catch (Exception invalid) { return false; }
    }

    public static void refresh(Context context) {
        long now = android.os.SystemClock.elapsedRealtime();
        if (now < nextCheck) return;
        nextCheck = now + 900000L;
        SharedPreferences store = context.getSharedPreferences("yili_badges",0);
        if (!loaded) {
            loaded = true;
            accept(store.getString("signed",null));
        }
        new HttpGetTask(raw -> {
            if (raw != null && raw.contains("\"signature\"")) {
                new Thread(() -> {
                    if (accept(raw)) store.edit().putString("signed",raw).apply();
                }, "YiliBadgeVerify").start();
            }
        }).withTimeout(12000).executeOnExecutor(android.os.AsyncTask.THREAD_POOL_EXECUTOR,URL);
    }
}
