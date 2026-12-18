package com.supari.calculator.util;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.core.content.FileProvider;

import com.supari.calculator.data.Models.UpdateInfo;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public final class MemoTools {
    private MemoTools() {}

    public static boolean copyToClipboard(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Supari Receipt", text));
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public static class MemoRow {
        public String col1;
        public String col2;
        public String col3;
        public String col4;

        public MemoRow(String c1, String c2, String c3, String c4) {
            this.col1 = c1;
            this.col2 = c2;
            this.col3 = c3;
            this.col4 = c4;
        }
    }

    public static class SummaryLine {
        public String label;
        public String value;
        public boolean highlight;

        public SummaryLine(String label, String value, boolean highlight) {
            this.label = label;
            this.value = value;
            this.highlight = highlight;
        }
    }

    public static Bitmap renderMemoBitmap(
            Context ctx,
            String title,
            String subtitle,
            String[] headers,
            List<MemoRow> rows,
            List<SummaryLine> summaries
    ) {
        Typeface tf = UiKit.getFont(ctx);
        int width = 900;
        int pad = 40;
        int rowH = 54;
        int headerH = 140;
        int tableHeaderH = 52;
        int summaryH = 36 + summaries.size() * 48 + 30;
        int footerH = 70;
        int height = headerH + tableHeaderH + (rows.size() * rowH) + summaryH + footerH + pad;

        Bitmap bmp = Bitmap.createBitmap(width, Math.max(height, 500), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        c.drawColor(Color.WHITE);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(tf);

        // Header banner
        p.setColor(Color.parseColor("#059669"));
        c.drawRect(0, 0, width, headerH, p);

        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(34f);
        p.setFakeBoldText(true);
        c.drawText(title, width / 2f, 64f, p);

        p.setTextSize(21f);
        p.setFakeBoldText(false);
        p.setColor(Color.parseColor("#D1FAE5"));
        c.drawText(subtitle, width / 2f, 108f, p);

        // Table Header
        int y = headerH + 18;
        p.setColor(Color.parseColor("#F1F5F9"));
        c.drawRect(pad, y, width - pad, y + tableHeaderH, p);

        p.setColor(Color.parseColor("#CBD5E1"));
        p.setStrokeWidth(2f);
        c.drawLine(pad, y, width - pad, y, p);
        c.drawLine(pad, y + tableHeaderH, width - pad, y + tableHeaderH, p);

        float x1 = pad + 14;
        float x2 = pad + 90;
        float x3 = pad + 420;
        float x4 = width - pad - 14;

        p.setColor(Color.parseColor("#334155"));
        p.setTextSize(22f);
        p.setFakeBoldText(true);
        p.setTextAlign(Paint.Align.LEFT);
        c.drawText(headers[0], x1, y + 34, p);
        c.drawText(headers[1], x2, y + 34, p);
        c.drawText(headers[2], x3, y + 34, p);
        p.setTextAlign(Paint.Align.RIGHT);
        c.drawText(headers[3], x4, y + 34, p);

        y += tableHeaderH;

        // Rows
        p.setFakeBoldText(false);
        p.setTextSize(21f);
        for (int i = 0; i < rows.size(); i++) {
            MemoRow r = rows.get(i);
            if (i % 2 == 1) {
                p.setColor(Color.parseColor("#F8FAFC"));
                c.drawRect(pad, y, width - pad, y + rowH, p);
            }
            p.setColor(Color.parseColor("#0F172A"));
            p.setTextAlign(Paint.Align.LEFT);
            c.drawText(r.col1, x1, y + 35, p);
            c.drawText(r.col2, x2, y + 35, p);
            p.setColor(Color.parseColor("#475569"));
            c.drawText(r.col3, x3, y + 35, p);
            p.setColor(Color.parseColor("#065F46"));
            p.setFakeBoldText(true);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText(r.col4, x4, y + 35, p);
            p.setFakeBoldText(false);

            p.setColor(Color.parseColor("#E2E8F0"));
            c.drawLine(pad, y + rowH, width - pad, y + rowH, p);
            y += rowH;
        }

        // Summary box
        y += 22;
        int boxBottom = y + 24 + summaries.size() * 48;
        p.setColor(Color.parseColor("#ECFDF5"));
        RectF rect = new RectF(pad, y, width - pad, boxBottom);
        c.drawRoundRect(rect, 18f, 18f, p);

        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.parseColor("#A7F3D0"));
        p.setStrokeWidth(2f);
        c.drawRoundRect(rect, 18f, 18f, p);
        p.setStyle(Paint.Style.FILL);

        int sy = y + 44;
        for (SummaryLine line : summaries) {
            p.setTextSize(line.highlight ? 26f : 22f);
            p.setFakeBoldText(line.highlight);
            p.setColor(line.highlight ? Color.parseColor("#065F46") : Color.parseColor("#334155"));
            p.setTextAlign(Paint.Align.LEFT);
            c.drawText(line.label, pad + 24, sy, p);

            p.setFakeBoldText(true);
            p.setColor(line.highlight ? Color.parseColor("#059669") : Color.parseColor("#0F172A"));
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText(line.value, width - pad - 24, sy, p);
            sy += 48;
        }

        // Footer
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(19f);
        p.setFakeBoldText(false);
        p.setColor(Color.parseColor("#64748B"));
        c.drawText("Created by Rahat Sharif • সুপারি হিসাব অ্যাপ", width / 2f, boxBottom + 44, p);

        return bmp;
    }

    public static String saveMemoBitmapAsJpg(Context ctx, Bitmap bitmap, String fileName) {
        try {
            if (!fileName.endsWith(".jpg")) fileName += ".jpg";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SupariCalculator");
                Uri uri = ctx.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream out = ctx.getContentResolver().openOutputStream(uri)) {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
                    }
                    return "Pictures/SupariCalculator/" + fileName;
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "SupariCalculator");
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, fileName);
                try (FileOutputStream out = new FileOutputStream(file)) {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
                }
                Intent mediaScan = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file));
                ctx.sendBroadcast(mediaScan);
                return file.getAbsolutePath();
            }
        } catch (Exception ignored) {}
        return null;
    }

    public static void shareMemoBitmap(Context ctx, Bitmap bitmap, String fileName) {
        try {
            File dir = new File(ctx.getCacheDir(), "memos");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, fileName.endsWith(".jpg") ? fileName : fileName + ".jpg");
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out);
            }
            Uri uri = FileProvider.getUriForFile(ctx, ctx.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/jpeg");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ctx.startActivity(Intent.createChooser(intent, "মেমো শেয়ার করুন"));
        } catch (Exception ignored) {}
    }

    public static void printHtml(Context ctx, String jobName, String htmlContent) {
        WebView wv = new WebView(ctx);
        wv.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                PrintManager pm = (PrintManager) ctx.getSystemService(Context.PRINT_SERVICE);
                if (pm != null) {
                    PrintDocumentAdapter adapter = view.createPrintDocumentAdapter(jobName);
                    pm.print(jobName, adapter, new PrintAttributes.Builder().build());
                }
            }
        });
        wv.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }

    public interface UpdateCallback {
        void onResult(UpdateInfo info);
    }

    public static void checkGitHubUpdate(String repoSlug, String currentVersion, UpdateCallback cb) {
        new Thread(() -> {
            UpdateInfo info = new UpdateInfo();
            info.hasUpdate = false;
            info.latestVersion = currentVersion;
            info.downloadUrl = "https://github.com/" + repoSlug + "/releases/latest";
            info.apkUrl = "https://github.com/" + repoSlug + "/releases/latest/download/supari-calculator-offline.apk";
            try {
                URL url = new URL("https://api.github.com/repos/" + repoSlug + "/releases/latest");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestProperty("Accept", "application/vnd.github+json");
                conn.setRequestProperty("User-Agent", "SupariCalculator-Android");
                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();
                    JSONObject obj = new JSONObject(sb.toString());
                    String tag = obj.optString("tag_name", "").replaceFirst("^v", "");
                    if (!tag.isEmpty()) {
                        info.latestVersion = tag;
                        info.releaseNotes = obj.optString("body", "");
                        info.downloadUrl = obj.optString("html_url", info.downloadUrl);
                        JSONArray assets = obj.optJSONArray("assets");
                        if (assets != null) {
                            for (int i = 0; i < assets.length(); i++) {
                                JSONObject a = assets.getJSONObject(i);
                                String name = a.optString("name", "");
                                if (name.endsWith(".apk")) {
                                    info.apkUrl = a.optString("browser_download_url", info.apkUrl);
                                    break;
                                }
                            }
                        }
                        info.hasUpdate = isNewerVersion(tag, currentVersion);
                    }
                }
                conn.disconnect();
            } catch (Exception ignored) {}
            new Handler(Looper.getMainLooper()).post(() -> cb.onResult(info));
        }).start();
    }

    private static boolean isNewerVersion(String remote, String local) {
        try {
            String[] r = remote.split("\\.");
            String[] l = local.split("\\.");
            int len = Math.max(r.length, l.length);
            for (int i = 0; i < len; i++) {
                int rv = i < r.length ? Integer.parseInt(r[i].replaceAll("[^0-9]", "")) : 0;
                int lv = i < l.length ? Integer.parseInt(l[i].replaceAll("[^0-9]", "")) : 0;
                if (rv > lv) return true;
                if (rv < lv) return false;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public static void openUrl(Context ctx, String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            ctx.startActivity(i);
        } catch (Exception ignored) {}
    }
}
