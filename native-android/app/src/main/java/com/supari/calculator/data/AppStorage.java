package com.supari.calculator.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.supari.calculator.data.Models.KachaHistoryRecord;
import com.supari.calculator.data.Models.KachaItem;
import com.supari.calculator.data.Models.KroyEntry;
import com.supari.calculator.data.Models.ShuknoHistoryRecord;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AppStorage {
    private static final String PREF_NAME = "supari_native_prefs_v1";
    private static final String KEY_KROY_ENABLED = "kroy_khata_enabled";
    private static final String KEY_AUTO_UPDATE = "auto_update_enabled";
    private static final String KEY_KACHA_DRAFT = "kacha_draft_items";
    private static final String KEY_KACHA_RULE = "kacha_gha_rule";
    private static final String KEY_SHUKNO_DRAFT = "shukno_draft_state";
    private static final String KEY_KACHA_HIST = "supari_history_kacha";
    private static final String KEY_SHUKNO_HIST = "supari_history_shukno";
    private static final String KEY_KROY_DB = "supari_kroy_khata_db";

    private AppStorage() {}

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isKroyKhataEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_KROY_ENABLED, false);
    }

    public static void setKroyKhataEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_KROY_ENABLED, enabled).apply();
    }

    public static boolean isAutoUpdateEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_AUTO_UPDATE, true);
    }

    public static void setAutoUpdateEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_AUTO_UPDATE, enabled).apply();
    }

    public static int loadKachaRule(Context ctx) {
        return prefs(ctx).getInt(KEY_KACHA_RULE, 21);
    }

    public static void saveKachaRule(Context ctx, int rule) {
        prefs(ctx).edit().putInt(KEY_KACHA_RULE, rule).apply();
    }

    public static List<KachaItem> loadKachaDraft(Context ctx) {
        return parseKachaItems(prefs(ctx).getString(KEY_KACHA_DRAFT, "[]"));
    }

    public static void saveKachaDraft(Context ctx, List<KachaItem> items) {
        prefs(ctx).edit().putString(KEY_KACHA_DRAFT, serializeKachaItems(items).toString()).apply();
    }

    public static class ShuknoDraft {
        public List<Double> bags = new ArrayList<>();
        public int rule = 82;
        public String rate = "";
        public double deductedEmptyKg = 0;
    }

    public static ShuknoDraft loadShuknoDraft(Context ctx) {
        ShuknoDraft d = new ShuknoDraft();
        String raw = prefs(ctx).getString(KEY_SHUKNO_DRAFT, null);
        if (raw == null) return d;
        try {
            JSONObject obj = new JSONObject(raw);
            d.rule = obj.optInt("rule", 82);
            d.rate = obj.optString("rate", "");
            d.deductedEmptyKg = obj.optDouble("deductedEmptyKg", 0);
            JSONArray arr = obj.optJSONArray("bags");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    d.bags.add(arr.optDouble(i, 0));
                }
            }
        } catch (Exception ignored) {}
        return d;
    }

    public static void saveShuknoDraft(Context ctx, ShuknoDraft d) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("rule", d.rule);
            obj.put("rate", d.rate == null ? "" : d.rate);
            obj.put("deductedEmptyKg", d.deductedEmptyKg);
            JSONArray arr = new JSONArray();
            for (Double b : d.bags) arr.put(b);
            obj.put("bags", arr);
            prefs(ctx).edit().putString(KEY_SHUKNO_DRAFT, obj.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static List<KachaHistoryRecord> loadKachaHistory(Context ctx) {
        List<KachaHistoryRecord> list = new ArrayList<>();
        String raw = prefs(ctx).getString(KEY_KACHA_HIST, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                KachaHistoryRecord r = new KachaHistoryRecord();
                r.id = o.optLong("id");
                r.title = o.optString("title");
                r.date = o.optString("date");
                r.rule = o.optInt("rule", 21);
                r.totalPrice = o.optString("totalPrice", "0");
                JSONArray itemsArr = o.optJSONArray("items");
                if (itemsArr != null) r.items = parseKachaItems(itemsArr.toString());
                list.add(r);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static void saveKachaHistory(Context ctx, List<KachaHistoryRecord> list) {
        try {
            JSONArray arr = new JSONArray();
            for (KachaHistoryRecord r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("title", r.title);
                o.put("date", r.date);
                o.put("rule", r.rule);
                o.put("totalPrice", r.totalPrice);
                o.put("items", serializeKachaItems(r.items));
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY_KACHA_HIST, arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static List<ShuknoHistoryRecord> loadShuknoHistory(Context ctx) {
        List<ShuknoHistoryRecord> list = new ArrayList<>();
        String raw = prefs(ctx).getString(KEY_SHUKNO_HIST, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                ShuknoHistoryRecord r = new ShuknoHistoryRecord();
                r.id = o.optLong("id");
                r.title = o.optString("title");
                r.date = o.optString("date");
                r.rule = o.optInt("rule", 82);
                r.pricePerHajar = o.optString("pricePerHajar", "");
                r.emptyBagKg = o.optDouble("emptyBagKg", 0);
                r.totalPrice = o.optString("totalPrice", "0");
                JSONArray bagsArr = o.optJSONArray("bags");
                if (bagsArr != null) {
                    for (int j = 0; j < bagsArr.length(); j++) {
                        r.bags.add(bagsArr.optDouble(j, 0));
                    }
                }
                list.add(r);
            }
        } catch (Exception ignored) {}
        return list;
    }

    public static void saveShuknoHistory(Context ctx, List<ShuknoHistoryRecord> list) {
        try {
            JSONArray arr = new JSONArray();
            for (ShuknoHistoryRecord r : list) {
                JSONObject o = new JSONObject();
                o.put("id", r.id);
                o.put("title", r.title);
                o.put("date", r.date);
                o.put("rule", r.rule);
                o.put("pricePerHajar", r.pricePerHajar);
                o.put("emptyBagKg", r.emptyBagKg);
                o.put("totalPrice", r.totalPrice);
                JSONArray bagsArr = new JSONArray();
                for (Double b : r.bags) bagsArr.put(b);
                o.put("bags", bagsArr);
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY_SHUKNO_HIST, arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static Map<String, List<KroyEntry>> loadKroyDb(Context ctx) {
        Map<String, List<KroyEntry>> map = new LinkedHashMap<>();
        String raw = prefs(ctx).getString(KEY_KROY_DB, "{}");
        try {
            JSONObject root = new JSONObject(raw);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String dateKey = keys.next();
                JSONArray arr = root.optJSONArray(dateKey);
                List<KroyEntry> entries = new ArrayList<>();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);
                        KroyEntry e = new KroyEntry();
                        e.id = o.optLong("id");
                        e.time = o.optString("time");
                        e.seller = o.optString("seller", "সাধারণ বিক্রেতা");
                        e.type = o.optString("type", "kacha");
                        e.qtyText = o.optString("qtyText");
                        e.kuri = o.optDouble("kuri", 0);
                        e.bags = o.optInt("bags", 0);
                        e.weightKg = o.optDouble("weightKg", 0);
                        e.rule = o.optInt("rule", 21);
                        e.ruleText = o.optString("ruleText");
                        e.hajarShotokText = o.optString("hajarShotokText");
                        e.rate = o.optDouble("rate", 0);
                        e.rateText = o.optString("rateText");
                        e.totalPrice = o.optDouble("totalPrice", 0);
                        entries.add(e);
                    }
                }
                map.put(dateKey, entries);
            }
        } catch (Exception ignored) {}
        return map;
    }

    public static void saveKroyDb(Context ctx, Map<String, List<KroyEntry>> db) {
        try {
            JSONObject root = new JSONObject();
            for (Map.Entry<String, List<KroyEntry>> entry : db.entrySet()) {
                JSONArray arr = new JSONArray();
                for (KroyEntry e : entry.getValue()) {
                    JSONObject o = new JSONObject();
                    o.put("id", e.id);
                    o.put("time", e.time);
                    o.put("seller", e.seller);
                    o.put("type", e.type);
                    o.put("qtyText", e.qtyText);
                    o.put("kuri", e.kuri);
                    o.put("bags", e.bags);
                    o.put("weightKg", e.weightKg);
                    o.put("rule", e.rule);
                    o.put("ruleText", e.ruleText);
                    o.put("hajarShotokText", e.hajarShotokText);
                    o.put("rate", e.rate);
                    o.put("rateText", e.rateText);
                    o.put("totalPrice", e.totalPrice);
                    arr.put(o);
                }
                root.put(entry.getKey(), arr);
            }
            prefs(ctx).edit().putString(KEY_KROY_DB, root.toString()).apply();
        } catch (Exception ignored) {}
    }

    private static List<KachaItem> parseKachaItems(String json) {
        List<KachaItem> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                KachaItem item = new KachaItem();
                item.kuri = o.optDouble("kuri", 0);
                item.gha = o.optDouble("gha", 0);
                item.ti = o.optDouble("ti", 0);
                item.totalTi = o.optLong("totalTi", 0);
                item.totalKuri = o.optDouble("totalKuri", 0);
                item.rate = o.optDouble("rate", 0);
                item.ghaRate = o.optDouble("ghaRate", 0);
                item.totalPrice = o.optDouble("totalPrice", 0);
                item.qtyString = o.optString("qtyString", "");
                list.add(item);
            }
        } catch (Exception ignored) {}
        return list;
    }

    private static JSONArray serializeKachaItems(List<KachaItem> items) {
        JSONArray arr = new JSONArray();
        try {
            for (KachaItem item : items) {
                JSONObject o = new JSONObject();
                o.put("kuri", item.kuri);
                o.put("gha", item.gha);
                o.put("ti", item.ti);
                o.put("totalTi", item.totalTi);
                o.put("totalKuri", item.totalKuri);
                o.put("rate", item.rate);
                o.put("ghaRate", item.ghaRate);
                o.put("totalPrice", item.totalPrice);
                o.put("qtyString", item.qtyString);
                arr.put(o);
            }
        } catch (Exception ignored) {}
        return arr;
    }
}
