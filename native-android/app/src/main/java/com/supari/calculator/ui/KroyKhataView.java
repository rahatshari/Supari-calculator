package com.supari.calculator.ui;

import android.app.DatePickerDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.supari.calculator.data.Models.KroyEntry;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.MemoTools;
import com.supari.calculator.util.UiKit;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class KroyKhataView extends LinearLayout {
    private static final int TI_PER_GHA = 10;
    private static final String[] GHA_LABELS = {"২১ ঘা = ১ কুড়ি", "২০ ঘা = ১ কুড়ি"};
    private static final int[] GHA_VALUES = {21, 20};
    private static final String[] SHUKNO_LABELS = {"৮২ কেজি = ১ হাজার", "৮০ কেজি = ১ হাজার"};
    private static final int[] SHUKNO_VALUES = {82, 80};

    private final AppHost host;
    private String currentTab = "kacha"; // "kacha" | "shukno" | "all"
    private int kachaRule = 21;
    private int shuknoRule = 82;

    private TextView dateDisplayTv;
    private TextView tabKachaBtn, tabShuknoBtn, tabAllBtn;
    private LinearLayout formContainer;
    private LinearLayout entriesContainer;
    private LinearLayout summaryContainer;
    private LinearLayout exportContainer;

    public KroyKhataView(Context ctx, AppHost host) {
        super(ctx);
        this.host = host;
        setOrientation(VERTICAL);
        int pad = UiKit.dp(ctx, 16);
        setPadding(pad, pad, pad, pad);
        buildUi();
    }

    private void buildUi() {
        Context ctx = getContext();

        // Date Picker Bar
        LinearLayout dateBar = new LinearLayout(ctx);
        dateBar.setOrientation(HORIZONTAL);
        dateBar.setGravity(Gravity.CENTER_VERTICAL);
        dateBar.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.2f, 14));
        dateBar.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10));

        dateDisplayTv = UiKit.label(ctx, "", 13.5f, UiKit.PRIMARY_DEEP, true);
        dateBar.addView(dateDisplayTv, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView btnPick = UiKit.pillButton(ctx, "📅 তারিখ", Color.WHITE, UiKit.PRIMARY_DEEP, UiKit.PRIMARY_BORDER, 8);
        btnPick.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 6), UiKit.dp(ctx, 10), UiKit.dp(ctx, 6));
        btnPick.setOnClickListener(v -> openDatePicker());

        TextView btnToday = UiKit.pillButton(ctx, "আজ", UiKit.PRIMARY_DARK, Color.WHITE, 0, 8);
        btnToday.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 6), UiKit.dp(ctx, 10), UiKit.dp(ctx, 6));
        btnToday.setOnClickListener(v -> {
            host.setActiveKroyDate(BnFormat.getTodayDateStr());
            refreshView();
        });

        LayoutParams lpP = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lpP.rightMargin = UiKit.dp(ctx, 6);
        dateBar.addView(btnPick, lpP);
        dateBar.addView(btnToday);

        LayoutParams lpDate = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpDate.bottomMargin = UiKit.dp(ctx, 12);
        addView(dateBar, lpDate);

        // 3 Tabs
        LinearLayout tabs = new LinearLayout(ctx);
        tabs.setOrientation(HORIZONTAL);
        tabs.setBackground(UiKit.roundedBg(ctx, UiKit.BG_SLATE, 12));
        tabs.setPadding(UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));

        tabKachaBtn = makeTab("কাঁচা-পাকা", "kacha");
        tabShuknoBtn = makeTab("শুকনো সুপারি", "shukno");
        tabAllBtn = makeTab("মোট হিসাব", "all");

        tabs.addView(tabKachaBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(tabShuknoBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(tabAllBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpTabs = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpTabs.bottomMargin = UiKit.dp(ctx, 14);
        addView(tabs, lpTabs);

        formContainer = new LinearLayout(ctx);
        formContainer.setOrientation(VERTICAL);
        addView(formContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        entriesContainer = new LinearLayout(ctx);
        entriesContainer.setOrientation(VERTICAL);
        addView(entriesContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        summaryContainer = new LinearLayout(ctx);
        summaryContainer.setOrientation(VERTICAL);
        LayoutParams lpS = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpS.topMargin = UiKit.dp(ctx, 10);
        addView(summaryContainer, lpS);

        exportContainer = new LinearLayout(ctx);
        exportContainer.setOrientation(VERTICAL);
        LayoutParams lpE = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpE.topMargin = UiKit.dp(ctx, 12);
        addView(exportContainer, lpE);

        refreshView();
    }

    private TextView makeTab(String title, String key) {
        Context ctx = getContext();
        TextView tv = UiKit.label(ctx, title, 12.5f, UiKit.TEXT_MUTED, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, UiKit.dp(ctx, 9), 0, UiKit.dp(ctx, 9));
        tv.setOnClickListener(v -> {
            currentTab = key;
            refreshView();
        });
        return tv;
    }

    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();
        String[] parts = host.getActiveKroyDate().split("-");
        if (parts.length == 3) {
            try {
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            } catch (Exception ignored) {}
        }
        new DatePickerDialog(getContext(), (view, y, m, d) -> {
            String ds = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            host.setActiveKroyDate(ds);
            refreshView();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    public void refreshView() {
        Context ctx = getContext();
        String activeDate = host.getActiveKroyDate();
        dateDisplayTv.setText("📅 " + BnFormat.formatBnDate(activeDate));

        styleTab(tabKachaBtn, "kacha".equals(currentTab));
        styleTab(tabShuknoBtn, "shukno".equals(currentTab));
        styleTab(tabAllBtn, "all".equals(currentTab));

        formContainer.removeAllViews();
        entriesContainer.removeAllViews();
        summaryContainer.removeAllViews();
        exportContainer.removeAllViews();

        if ("kacha".equals(currentTab)) {
            buildKachaDirectForm();
        } else if ("shukno".equals(currentTab)) {
            buildShuknoDirectForm();
        }

        Map<String, List<KroyEntry>> db = host.getKroyDb();
        List<KroyEntry> allEntries = db.containsKey(activeDate) ? db.get(activeDate) : new ArrayList<>();

        List<KroyEntry> filtered = new ArrayList<>();
        double totalKachaKuri = 0;
        double totalKachaSpent = 0;
        double totalShuknoWeight = 0;
        int totalShuknoBags = 0;
        double totalShuknoSpent = 0;

        for (KroyEntry e : allEntries) {
            boolean isShukno = "shukno".equals(e.type);
            if (isShukno) {
                totalShuknoWeight += e.weightKg;
                totalShuknoBags += Math.max(e.bags, 1);
                totalShuknoSpent += e.totalPrice;
            } else {
                totalKachaKuri += e.kuri;
                totalKachaSpent += e.totalPrice;
            }
            if ("all".equals(currentTab)
                    || ("kacha".equals(currentTab) && !isShukno)
                    || ("shukno".equals(currentTab) && isShukno)) {
                filtered.add(e);
            }
        }

        if (filtered.isEmpty()) {
            TextView empty = UiKit.label(ctx, "এই তারিখে কোনো ক্রয় এন্ট্রি নেই।", 13f, UiKit.TEXT_MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 22), UiKit.dp(ctx, 16), UiKit.dp(ctx, 22));
            empty.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1f, 14));
            entriesContainer.addView(empty, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        } else {
            for (int i = 0; i < filtered.size(); i++) {
                KroyEntry e = filtered.get(i);
                LinearLayout card = new LinearLayout(ctx);
                card.setOrientation(HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setBackground(UiKit.roundedBorder(ctx, Color.WHITE, UiKit.BORDER, 1.2f, 14));
                card.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10));
                LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = UiKit.dp(ctx, 8);
                card.setLayoutParams(lp);

                LinearLayout left = new LinearLayout(ctx);
                left.setOrientation(VERTICAL);
                String tag = "shukno".equals(e.type) ? "🪵 " : "🍃 ";
                left.addView(UiKit.label(ctx, tag + e.seller + " (" + e.time + ")", 13.5f, UiKit.TEXT_DARK, true));
                left.addView(UiKit.label(ctx, e.qtyText + " • " + (e.rateText != null ? e.rateText : ""), 11.5f, UiKit.TEXT_MUTED, false));
                card.addView(left, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

                LinearLayout right = new LinearLayout(ctx);
                right.setOrientation(VERTICAL);
                right.setGravity(Gravity.END);
                right.addView(UiKit.label(ctx, "৳ " + BnFormat.toBnIndian(Math.round(e.totalPrice)), 14.5f, UiKit.PRIMARY_DEEP, true));
                TextView del = UiKit.label(ctx, "🗑️ মুছুন", 11.5f, UiKit.DANGER, true);
                del.setPadding(UiKit.dp(ctx, 6), UiKit.dp(ctx, 4), 0, 0);
                del.setOnClickListener(v -> host.showConfirm("এন্ট্রি মুছুন", "এই ক্রয় এন্ট্রিটি মুছে ফেলবেন?", () -> {
                    List<KroyEntry> dayList = db.get(activeDate);
                    if (dayList != null) {
                        dayList.remove(e);
                        host.persistKroyDb();
                        host.showToast("🗑️ এন্ট্রি মুছে ফেলা হয়েছে");
                        refreshView();
                    }
                }));
                right.addView(del);
                card.addView(right);

                entriesContainer.addView(card);
            }
        }

        // Summary Card
        if (!allEntries.isEmpty()) {
            LinearLayout sumBox = new LinearLayout(ctx);
            sumBox.setOrientation(VERTICAL);
            sumBox.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.5f, 16));
            sumBox.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14));

            if (totalKachaKuri > 0) {
                sumBox.addView(UiKit.summaryRow(ctx, "🍃 মোট কাঁচা-পাকা:", BnFormat.toBnFixed2(totalKachaKuri) + " কুড়ি", false, UiKit.TEXT_DARK));
                sumBox.addView(UiKit.summaryRow(ctx, "কাঁচা-পাকা খরচ:", "৳ " + BnFormat.toBnIndian(Math.round(totalKachaSpent)), false, UiKit.PRIMARY_DEEP));
            }
            if (totalShuknoWeight > 0) {
                sumBox.addView(UiKit.summaryRow(ctx, "🪵 মোট শুকনো সুপারি:", BnFormat.toBnNum(totalShuknoBags) + " বস্তা (" + BnFormat.formatWeightKgGm(totalShuknoWeight) + ")", false, UiKit.TEXT_DARK));
                sumBox.addView(UiKit.summaryRow(ctx, "শুকনো সুপারি খরচ:", "৳ " + BnFormat.toBnIndian(Math.round(totalShuknoSpent)), false, UiKit.PRIMARY_DEEP));
            }
            sumBox.addView(UiKit.divider(ctx));
            double grand = totalKachaSpent + totalShuknoSpent;
            sumBox.addView(UiKit.summaryRow(ctx, "দিনশেষে সর্বমোট খরচ:", "৳ " + BnFormat.toBnIndian(Math.round(grand)), true, UiKit.PRIMARY_DARK));
            summaryContainer.addView(sumBox, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            // Export buttons
            LinearLayout expRow = new LinearLayout(ctx);
            expRow.setOrientation(HORIZONTAL);
            int gap = UiKit.dp(ctx, 8);
            final double fGrand = grand;

            TextView btnCopy = UiKit.pillButton(ctx, "📋 কপি", UiKit.BG_SOFT, UiKit.TEXT_DARK, UiKit.BORDER, 10);
            btnCopy.setOnClickListener(v -> {
                StringBuilder txt = new StringBuilder();
                txt.append("--- দৈনিক সুপারি ক্রয় খাতা ---\n");
                txt.append("তারিখ: ").append(BnFormat.formatBnDate(activeDate)).append("\n\n");
                for (int i = 0; i < allEntries.size(); i++) {
                    KroyEntry e = allEntries.get(i);
                    txt.append(BnFormat.toBnNum(i + 1)).append(". ").append(e.seller)
                            .append(" | ").append(e.qtyText)
                            .append(" | ৳ ").append(BnFormat.toBnIndian(Math.round(e.totalPrice))).append("\n");
                }
                txt.append("\nসর্বমোট খরচ: ৳ ").append(BnFormat.toBnIndian(Math.round(fGrand)));
                txt.append("\n\nCreated by Rahat Sharif\n");
                if (MemoTools.copyToClipboard(ctx, txt.toString())) {
                    host.showToast("📋 ক্রয় খাতার হিসাব কপি হয়েছে!");
                }
            });

            TextView btnJpg = UiKit.pillButton(ctx, "🖼️ JPG সেভ", Color.parseColor("#EEF2FF"), Color.parseColor("#4338CA"), Color.parseColor("#C7D2FE"), 10);
            btnJpg.setOnClickListener(v -> {
                List<MemoTools.MemoRow> rows = new ArrayList<>();
                for (int i = 0; i < allEntries.size(); i++) {
                    KroyEntry e = allEntries.get(i);
                    rows.add(new MemoTools.MemoRow(
                            BnFormat.toBnNum(i + 1),
                            e.seller,
                            e.qtyText,
                            "৳ " + BnFormat.toBnIndian(Math.round(e.totalPrice))
                    ));
                }
                List<MemoTools.SummaryLine> sums = new ArrayList<>();
                sums.add(new MemoTools.SummaryLine("মোট চালান:", BnFormat.toBnNum(allEntries.size()) + " টি", false));
                sums.add(new MemoTools.SummaryLine("দিনশেষে সর্বমোট খরচ:", "৳ " + BnFormat.toBnIndian(Math.round(fGrand)), true));
                Bitmap bmp = MemoTools.renderMemoBitmap(
                        ctx,
                        "দৈনিক সুপারি ক্রয় খাতা",
                        BnFormat.formatBnDate(activeDate),
                        new String[]{"নং", "বিক্রেতা", "পরিমাণ", "মোট টাকা"},
                        rows,
                        sums
                );
                host.showMemoPreview(bmp, "kroy_khata_" + activeDate + ".jpg");
            });

            LayoutParams lpH = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            lpH.rightMargin = gap;
            expRow.addView(btnCopy, lpH);
            expRow.addView(btnJpg, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            exportContainer.addView(expRow, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }
    }

    private void buildKachaDirectForm() {
        Context ctx = getContext();
        int gap = UiKit.dp(ctx, 8);
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(VERTICAL);
        card.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1.2f, 14));
        card.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12));
        LayoutParams lpC = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpC.bottomMargin = UiKit.dp(ctx, 12);

        card.addView(UiKit.label(ctx, "➕ সরাসরি কাঁচা-পাকা ক্রয় যোগ করুন", 13.5f, UiKit.PRIMARY_DEEP, true));

        LinearLayout ruleBar = UiKit.ruleDropdownBar(ctx, "নিয়ম:", GHA_LABELS, GHA_VALUES, kachaRule, v -> kachaRule = v);
        LayoutParams lpR = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpR.topMargin = UiKit.dp(ctx, 8);
        lpR.bottomMargin = UiKit.dp(ctx, 8);
        card.addView(ruleBar, lpR);

        EditText etSeller = UiKit.textInput(ctx, "বিক্রেতার নাম (ঐচ্ছিক)");
        LayoutParams lpS = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpS.bottomMargin = UiKit.dp(ctx, 8);
        card.addView(etSeller, lpS);

        LinearLayout qtyRow = new LinearLayout(ctx);
        qtyRow.setOrientation(HORIZONTAL);
        EditText etKuri = UiKit.bnNumberInput(ctx, "কুড়ি", false);
        EditText etGha = UiKit.bnNumberInput(ctx, "ঘা", false);
        EditText etTi = UiKit.bnNumberInput(ctx, "টি", false);
        LayoutParams lp1 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = gap;
        qtyRow.addView(etKuri, lp1);
        qtyRow.addView(etGha, lp1);
        qtyRow.addView(etTi, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpQ = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpQ.bottomMargin = UiKit.dp(ctx, 8);
        card.addView(qtyRow, lpQ);

        EditText etRate = UiKit.bnNumberInput(ctx, "প্রতি কুড়ির দর (৳)", true);
        card.addView(etRate, lpS);

        TextView btnAdd = UiKit.primaryButton(ctx, "ক্রয় খাতায় যোগ করুন");
        btnAdd.setOnClickListener(v -> {
            double k = BnFormat.parseBnFloat(etKuri.getText().toString());
            double g = BnFormat.parseBnFloat(etGha.getText().toString());
            double t = BnFormat.parseBnFloat(etTi.getText().toString());
            double r = BnFormat.parseBnFloat(etRate.getText().toString());
            long tiPerKuri = (long) kachaRule * TI_PER_GHA;
            long totalTi = Math.round(k * tiPerKuri + g * TI_PER_GHA + t);
            if (totalTi <= 0 || r <= 0) {
                host.showToast("⚠️ সঠিক পরিমাণ ও প্রতি কুড়ির দর দিন");
                return;
            }
            double calcKuri = (double) totalTi / tiPerKuri;
            double totalPrice = Math.round(calcKuri * r * 100.0) / 100.0;
            BnFormat.KachaQtyResult info = BnFormat.formatKachaItemQty(k, g, t, kachaRule, TI_PER_GHA);

            KroyEntry entry = new KroyEntry();
            entry.id = System.currentTimeMillis();
            entry.time = BnFormat.formatBnTime(new Date());
            String seller = etSeller.getText().toString().trim();
            entry.seller = seller.isEmpty() ? "সাধারণ বিক্রেতা" : seller;
            entry.type = "kacha";
            entry.qtyText = info.displayString;
            entry.kuri = calcKuri;
            entry.rule = kachaRule;
            entry.ruleText = BnFormat.toBnNum(kachaRule) + " ঘা = ১ কুড়ি";
            entry.rate = r;
            entry.rateText = "দর: ৳ " + BnFormat.toBnNum(r) + " / কুড়ি";
            entry.totalPrice = totalPrice;

            Map<String, List<KroyEntry>> db = host.getKroyDb();
            String date = host.getActiveKroyDate();
            if (!db.containsKey(date)) db.put(date, new ArrayList<>());
            db.get(date).add(entry);
            host.persistKroyDb();
            host.showToast("✅ কাঁচা-পাকা ক্রয় খাতায় যোগ হয়েছে");
            refreshView();
        });
        card.addView(btnAdd, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        formContainer.addView(card, lpC);
    }

    private void buildShuknoDirectForm() {
        Context ctx = getContext();
        int gap = UiKit.dp(ctx, 8);
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(VERTICAL);
        card.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1.2f, 14));
        card.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12));
        LayoutParams lpC = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpC.bottomMargin = UiKit.dp(ctx, 12);

        card.addView(UiKit.label(ctx, "➕ সরাসরি শুকনো সুপারি ক্রয় যোগ করুন", 13.5f, UiKit.PRIMARY_DEEP, true));

        LinearLayout ruleBar = UiKit.ruleDropdownBar(ctx, "নিয়ম:", SHUKNO_LABELS, SHUKNO_VALUES, shuknoRule, v -> shuknoRule = v);
        LayoutParams lpR = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpR.topMargin = UiKit.dp(ctx, 8);
        lpR.bottomMargin = UiKit.dp(ctx, 8);
        card.addView(ruleBar, lpR);

        EditText etSeller = UiKit.textInput(ctx, "বিক্রেতার নাম (ঐচ্ছিক)");
        LayoutParams lpS = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpS.bottomMargin = UiKit.dp(ctx, 8);
        card.addView(etSeller, lpS);

        LinearLayout wRow = new LinearLayout(ctx);
        wRow.setOrientation(HORIZONTAL);
        EditText etBags = UiKit.bnNumberInput(ctx, "বস্তা", false);
        EditText etKg = UiKit.bnNumberInput(ctx, "কেজি", false);
        EditText etGm = UiKit.bnNumberInput(ctx, "গ্রাম", false);
        LayoutParams lp1 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = gap;
        wRow.addView(etBags, lp1);
        wRow.addView(etKg, lp1);
        wRow.addView(etGm, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpW = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpW.bottomMargin = UiKit.dp(ctx, 8);
        card.addView(wRow, lpW);

        EditText etRate = UiKit.bnNumberInput(ctx, "প্রতি হাজার দর (৳)", true);
        card.addView(etRate, lpS);

        TextView btnAdd = UiKit.primaryButton(ctx, "ক্রয় খাতায় যোগ করুন");
        btnAdd.setOnClickListener(v -> {
            int bags = Math.max(1, (int) Math.round(BnFormat.parseBnFloat(etBags.getText().toString())));
            double w = BnFormat.parseBnFloat(etKg.getText().toString()) + BnFormat.parseBnFloat(etGm.getText().toString()) / 1000.0;
            double r = BnFormat.parseBnFloat(etRate.getText().toString());
            if (w <= 0 || r <= 0) {
                host.showToast("⚠️ সঠিক ওজন ও প্রতি হাজারের দর দিন");
                return;
            }
            BnFormat.ShuknoBreakdown b = BnFormat.calculateShuknoBreakdown(w, shuknoRule, r);
            KroyEntry entry = new KroyEntry();
            entry.id = System.currentTimeMillis();
            entry.time = BnFormat.formatBnTime(new Date());
            String seller = etSeller.getText().toString().trim();
            entry.seller = seller.isEmpty() ? "সাধারণ বিক্রেতা" : seller;
            entry.type = "shukno";
            entry.qtyText = BnFormat.toBnNum(bags) + " বস্তা (" + BnFormat.formatWeightKgGm(w) + ")";
            entry.bags = bags;
            entry.weightKg = w;
            entry.rule = shuknoRule;
            entry.ruleText = BnFormat.toBnNum(shuknoRule) + " কেজি = ১ হাজার";
            entry.hajarShotokText = b.textFormat;
            entry.rate = r;
            entry.rateText = "দর: ৳ " + BnFormat.toBnIndian(Math.round(r)) + " / হাজার";
            entry.totalPrice = b.totalPrice;

            Map<String, List<KroyEntry>> db = host.getKroyDb();
            String date = host.getActiveKroyDate();
            if (!db.containsKey(date)) db.put(date, new ArrayList<>());
            db.get(date).add(entry);
            host.persistKroyDb();
            host.showToast("✅ শুকনো সুপারি ক্রয় খাতায় যোগ হয়েছে");
            refreshView();
        });
        card.addView(btnAdd, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        formContainer.addView(card, lpC);
    }

    private void styleTab(TextView tv, boolean active) {
        tv.setBackground(active ? UiKit.roundedBg(getContext(), Color.WHITE, 9) : null);
        tv.setTextColor(active ? UiKit.PRIMARY_DARK : UiKit.TEXT_MUTED);
    }
}
