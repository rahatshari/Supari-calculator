package com.supari.calculator.util;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class BnFormat {
    private static final char[] BN_DIGITS = {'০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯'};
    private static final String[] BN_MONTHS = {
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    };
    private static final String[] BN_WEEKDAYS = {
            "রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"
    };

    private BnFormat() {}

    public static String toBnNum(String input) {
        if (input == null || input.isEmpty()) return "০";
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(BN_DIGITS[c - '0']);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String toBnNum(long num) {
        return toBnNum(String.valueOf(num));
    }

    public static String toBnNum(int num) {
        return toBnNum(String.valueOf(num));
    }

    public static String toBnNum(double num) {
        if (Math.abs(num - Math.rint(num)) < 1e-9) {
            return toBnNum(String.valueOf((long) Math.rint(num)));
        }
        return toBnNum(String.format(Locale.US, "%.2f", num));
    }

    public static String toBnFixed2(double num) {
        return toBnNum(String.format(Locale.US, "%.2f", num));
    }

    public static String toBnIndian(long num) {
        boolean neg = num < 0;
        String s = String.valueOf(Math.abs(num));
        if (s.length() <= 3) {
            return (neg ? "-" : "") + toBnNum(s);
        }
        String last3 = s.substring(s.length() - 3);
        String rest = s.substring(0, s.length() - 3);
        StringBuilder sb = new StringBuilder();
        while (rest.length() > 2) {
            sb.insert(0, "," + rest.substring(rest.length() - 2));
            rest = rest.substring(0, rest.length() - 2);
        }
        if (!rest.isEmpty()) {
            sb.insert(0, rest);
        }
        sb.append(",").append(last3);
        return (neg ? "-" : "") + toBnNum(sb.toString());
    }

    public static String toEngNum(String str) {
        if (str == null || str.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(str.length());
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            int idx = -1;
            for (int j = 0; j < BN_DIGITS.length; j++) {
                if (BN_DIGITS[j] == c) {
                    idx = j;
                    break;
                }
            }
            if (idx >= 0) {
                sb.append((char) ('0' + idx));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static double parseBnFloat(String str) {
        if (str == null || str.trim().isEmpty()) return 0.0;
        String eng = toEngNum(str).replaceAll("[^\\d.]", "");
        if (eng.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(eng);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static String cleanBnInput(String val) {
        if (val == null || val.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(val.length());
        for (int i = 0; i < val.length(); i++) {
            char c = val.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(BN_DIGITS[c - '0']);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String formatWeightKgGm(double weightInKg) {
        if (weightInKg <= 0) return "০ কেজি";
        long totalGm = Math.round(weightInKg * 1000.0);
        long kg = totalGm / 1000L;
        long gm = totalGm % 1000L;
        List<String> parts = new ArrayList<>();
        if (kg > 0) parts.add(toBnNum(kg) + " কেজি");
        if (gm > 0) parts.add(toBnNum(gm) + " গ্রাম");
        return parts.isEmpty() ? "০ কেজি" : joinSpaces(parts);
    }

    public static String getTodayDateStr() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String formatBnDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "";
        String[] parts = dateStr.split("-");
        if (parts.length != 3) return dateStr;
        try {
            int y = Integer.parseInt(parts[0]);
            int m = Integer.parseInt(parts[1]) - 1;
            int d = Integer.parseInt(parts[2]);
            Calendar cal = Calendar.getInstance();
            cal.set(y, m, d);
            String wd = BN_WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK) - 1];
            String mn = (m >= 0 && m < 12) ? BN_MONTHS[m] : "";
            return wd + ", " + toBnNum(d) + " " + mn + " " + toBnNum(y);
        } catch (Exception e) {
            return dateStr;
        }
    }

    public static String formatBnDateNow() {
        Calendar cal = Calendar.getInstance();
        int d = cal.get(Calendar.DAY_OF_MONTH);
        int m = cal.get(Calendar.MONTH);
        int y = cal.get(Calendar.YEAR);
        return toBnNum(d) + " " + BN_MONTHS[m] + " " + toBnNum(y);
    }

    public static String formatBnDateTimeNow() {
        return formatBnDateNow() + ", " + formatBnTime(new Date());
    }

    public static String formatBnTime(Date dt) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(dt);
        int h = cal.get(Calendar.HOUR_OF_DAY);
        int m = cal.get(Calendar.MINUTE);
        String ampm = h >= 12 ? "বিকাল" : (h >= 6 ? "সকাল" : "ভোর");
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        String minStr = m < 10 ? "0" + m : String.valueOf(m);
        return ampm + " " + toBnNum(h12) + ":" + toBnNum(minStr);
    }

    public static class KachaQtyResult {
        public String displayString;
        public String rawString;
        public String normalizedString;
        public long normKuri;
        public long normGha;
        public long normTi;
        public long totalTi;
    }

    public static KachaQtyResult formatKachaItemQty(double kuri, double gha, double ti, int ghaRule, int tiPerGha) {
        long tiPerKuri = (long) ghaRule * tiPerGha;
        long totalTi = Math.round(kuri * tiPerKuri + gha * tiPerGha + ti);

        List<String> rawParts = new ArrayList<>();
        if (kuri > 0) rawParts.add(toBnNum(kuri) + " কুড়ি");
        if (gha > 0) rawParts.add(toBnNum(gha) + " ঘা");
        if (ti > 0) rawParts.add(toBnNum(ti) + " টি");
        String rawString = rawParts.isEmpty() ? toBnNum(totalTi) + " টি" : joinSpaces(rawParts);

        long normKuri = totalTi / tiPerKuri;
        long remAfterKuri = totalTi % tiPerKuri;
        long normGha = remAfterKuri / tiPerGha;
        long normTi = remAfterKuri % tiPerGha;

        List<String> normParts = new ArrayList<>();
        if (normKuri > 0) normParts.add(toBnNum(normKuri) + " কুড়ি");
        if (normGha > 0) normParts.add(toBnNum(normGha) + " ঘা");
        if (normTi > 0) normParts.add(toBnNum(normTi) + " টি");
        String normalizedString = normParts.isEmpty() ? "০ কুড়ি" : joinSpaces(normParts);

        String displayString = rawString;
        if (!rawString.equals(normalizedString) && (normKuri > 0 || gha >= ghaRule)) {
            displayString = rawString + " (" + normalizedString + ")";
        }

        KachaQtyResult res = new KachaQtyResult();
        res.displayString = displayString;
        res.rawString = rawString;
        res.normalizedString = normalizedString;
        res.normKuri = normKuri;
        res.normGha = normGha;
        res.normTi = normTi;
        res.totalTi = totalTi;
        return res;
    }

    public static class ShuknoBreakdown {
        public long totalPrice;
        public String priceStr;
        public String textFormat;
    }

    public static ShuknoBreakdown calculateShuknoBreakdown(double netWeightKg, int baseRule, double rateNum) {
        ShuknoBreakdown res = new ShuknoBreakdown();
        if (netWeightKg <= 0) {
            res.totalPrice = 0;
            res.priceStr = "০";
            res.textFormat = "০ কেজি";
            return res;
        }
        double totalPrice = (netWeightKg / baseRule) * rateNum;
        long hajar = (long) Math.floor(netWeightKg / baseRule);
        double remainderKg = netWeightKg % baseRule;
        double weightPerShotok = baseRule / 10.0;
        long shotok = (long) Math.floor(remainderKg / weightPerShotok);
        double remainingKgForFormat = remainderKg % weightPerShotok;

        StringBuilder sb = new StringBuilder();
        if (hajar > 0) sb.append(toBnNum(hajar)).append(" হাজার, ");
        if (shotok > 0 || hajar > 0) sb.append(toBnNum(shotok)).append(" শত, ");
        sb.append(formatWeightKgGm(remainingKgForFormat));

        res.totalPrice = Math.round(totalPrice);
        res.priceStr = toBnIndian(res.totalPrice);
        res.textFormat = sb.toString();
        return res;
    }

    private static String joinSpaces(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(list.get(i));
        }
        return sb.toString();
    }
}
