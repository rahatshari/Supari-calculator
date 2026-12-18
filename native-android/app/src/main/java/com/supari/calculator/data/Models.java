package com.supari.calculator.data;

import java.util.ArrayList;
import java.util.List;

public final class Models {
    private Models() {}

    public static class KachaItem {
        public double kuri;
        public double gha;
        public double ti;
        public long totalTi;
        public double totalKuri;
        public double rate;
        public double ghaRate;
        public double totalPrice;
        public String qtyString;
    }

    public static class KachaHistoryRecord {
        public long id;
        public String title;
        public String date;
        public List<KachaItem> items = new ArrayList<>();
        public int rule = 21;
        public String totalPrice = "0";
    }

    public static class ShuknoHistoryRecord {
        public long id;
        public String title;
        public String date;
        public List<Double> bags = new ArrayList<>();
        public int rule = 82;
        public String pricePerHajar = "";
        public double emptyBagKg = 0;
        public String totalPrice = "0";
    }

    public static class KroyEntry {
        public long id;
        public String time;
        public String seller;
        public String type; // "kacha" or "shukno"
        public String qtyText;
        public double kuri;
        public int bags;
        public double weightKg;
        public int rule;
        public String ruleText;
        public String hajarShotokText;
        public double rate;
        public String rateText;
        public double totalPrice;
    }

    public static class PendingKroyItem {
        public String type; // "kacha" or "shukno"
        public String qtyText;
        public double kuri;
        public int bags;
        public double weightKg;
        public int rule;
        public String ruleText;
        public String hajarShotokText;
        public double rate;
        public String rateText;
        public double totalPrice;
    }

    public static class UpdateInfo {
        public boolean hasUpdate;
        public String latestVersion;
        public String releaseNotes;
        public String apkUrl;
        public String downloadUrl;
    }
}
