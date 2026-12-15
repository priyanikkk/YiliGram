package com.yiligram;

import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.Locale;

final class UpdateTransfer {
    static final long LIMIT = 512L << 20;
    interface Progress { void update(long bytes, int attempt); }
    private volatile boolean cancelled;
    private volatile HttpURLConnection active;

    void cancel() {
        cancelled = true;
        HttpURLConnection c = active;
        if (c != null) new Thread(c::disconnect, "YiliCancel").start();
    }

    boolean cancelled() { return cancelled; }

    private HttpURLConnection connect(String link, long offset) throws IOException {
        URL url = new URL(link);
        for (int i = 0; i < 6 && !cancelled; i++) {
            if (!"https".equals(url.getProtocol())) throw new IOException("HTTPS required");
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            active = c;
            c.setConnectTimeout(15000);
            c.setReadTimeout(25000);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestProperty("Accept-Encoding", "identity");
            c.setRequestProperty("User-Agent", "YiliGram-Android");
            if (offset > 0) c.setRequestProperty("Range", "bytes=" + offset + "-");
            int status = c.getResponseCode();
            if (status == 200 || status == 206) return c;
            String location = c.getHeaderField("Location");
            c.disconnect();
            if (status < 300 || status >= 400 || location == null) throw new IOException("HTTP " + status);
            url = new URL(url, location);
        }
        throw new IOException("Redirect limit or cancelled");
    }

    File fetch(File cache, String url, String digest, long size, Progress progress) throws Exception {
        if (size <= 0 || size > LIMIT || !digest.matches("sha256:[0-9a-f]{64}")) throw new IOException("Invalid asset");
        File dir = new File(cache, "yili-updates");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("No update cache");
        String name = digest.substring(7);
        File part = new File(dir, name + ".part");
        File apk = new File(dir, name + ".apk");
        File[] files = dir.listFiles();
        if (files != null) for (File old : files) {
            if (!old.equals(part) && !old.equals(apk) && old.lastModified() < System.currentTimeMillis() - 86400000L) old.delete();
        }
        if (apk.isFile() && apk.length() == size && verify(apk, digest)) return apk;
        if (part.length() > size) part.delete();
        byte[] buffer = new byte[65536];
        for (int attempt = 1; attempt <= 3 && !cancelled && part.length() < size; attempt++) {
            long offset = part.length();
            progress.update(offset, attempt);
            try {
                HttpURLConnection c = connect(url, offset);
                if (c.getResponseCode() == 200) offset = 0;
                else if (!("bytes " + offset + "-" + (size - 1) + "/" + size).equals(c.getHeaderField("Content-Range"))) {
                    throw new IOException("Unexpected range");
                }
                try (InputStream input = c.getInputStream(); FileOutputStream out = new FileOutputStream(part, offset > 0)) {
                    long next = 0;
                    while (!cancelled && offset < size) {
                        int n = input.read(buffer);
                        if (n < 0) throw new EOFException();
                        if (offset + n > size) throw new IOException("Oversized response");
                        out.write(buffer, 0, n);
                        offset += n;
                        long now = System.nanoTime();
                        if (now >= next || offset == size) {
                            next = now + 150000000L;
                            progress.update(offset, attempt);
                        }
                    }
                }
            } catch (IOException e) {
                if (attempt == 3 || cancelled) throw e;
            } finally {
                if (active != null) active.disconnect();
                active = null;
            }
        }
        if (cancelled) throw new InterruptedIOException();
        progress.update(size, 0);
        if (part.length() != size || !verify(part, digest)) {
            part.delete();
            throw new IOException("Invalid APK checksum");
        }
        if (!part.renameTo(apk)) throw new IOException("Could not save APK");
        return apk;
    }

    private boolean verify(File file, String digest) throws Exception {
        try (FileInputStream in = new FileInputStream(file)) {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            byte[] data = new byte[65536];
            int count;
            while ((count = in.read(data)) > 0) {
                if (cancelled) throw new InterruptedIOException();
                hash.update(data, 0, count);
            }
            StringBuilder result = new StringBuilder("sha256:");
            for (byte b : hash.digest()) result.append(String.format(Locale.US, "%02x", b & 255));
            return result.toString().equals(digest);
        }
    }
}
