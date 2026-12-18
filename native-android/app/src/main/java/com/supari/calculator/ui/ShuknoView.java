package com.supari.calculator.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.supari.calculator.data.Models.PendingKroyItem;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.MemoTools;
import com.supari.calculator.util.UiKit;

import java.util.ArrayList;
import java.util.List;

public class ShuknoView extends LinearLayout {
    private static final String[] SHUKNO_LABELS = {"৮২ কেজি = ১ হাজার", "৮০ কেজি = ১ হাজার"};
    private static final int[] SHUKNO_VALUES = {82, 80};

    private final AppHost host;
    private String subtab = "basta";
    private boolean deductionOpen = false;

    private TextView tabBastaBtn, tabDirectBtn;
    private LinearLayout bastaContainer, directContainer;
    private EditText inputRatePerHajar;
    private EditText inputBagKg, inputBagGm;
    private TextView recentBannerTv;
    private LinearLayout bagsContainer;
    private LinearLayout summaryCard;
    private LinearLayout exportRow;

    // Direct weight
    private EditText inputDirectKg, inputDirectGm;
    private LinearLayout directResultBox;

    public ShuknoView(Context ctx, AppHost host) {
        super(ctx);
        this.host = host;
        setOrientation(VERTICAL);
        int pad = UiKit.dp(ctx, 16);
        setPadding(pad, pad, pad, pad);
        buildUi();
    }

    private void buildUi() {
        Context ctx = getContext();
        int gap = UiKit.dp(ctx, 8);

        // Top config card: Rule + Price per Hajar
        LinearLayout topRow = new LinearLayout(ctx);
        topRow.setOrientation(HORIZONTAL);
        topRow.setGravity(Gravity.BOTTOM);

        LinearLayout ruleCol = new LinearLayout(ctx);
        ruleCol.setOrientation(VERTICAL);
        TextView rLbl = UiKit.label(ctx, "হিসাবের নিয়ম", 12f, UiKit.TEXT_BODY, true);
        rLbl.setPadding(0, 0, 0, UiKit.dp(ctx, 4));
        ruleCol.addView(rLbl);
        TextView ruleDrop = UiKit.compactRuleDropdown(ctx, SHUKNO_LABELS, SHUKNO_VALUES, host.getShuknoRule(), val -> {
            host.setShuknoRule(val);
            refreshView();
        });
        ruleCol.addView(ruleDrop, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        inputRatePerHajar = UiKit.bnNumberInput(ctx, "প্রতি হাজার দর (৳)", true);
        inputRatePerHajar.setText(host.getShuknoRate());
        inputRatePerHajar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                host.setShuknoRate(s.toString());
                refreshView();
            }
        });
        LinearLayout rateCol = UiKit.labeledInputBox(ctx, "প্রতি হাজার দর (৳)", inputRatePerHajar);

        LayoutParams lpRule = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lpRule.rightMargin = gap;
        topRow.addView(ruleCol, lpRule);
        topRow.addView(rateCol, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpTop = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpTop.bottomMargin = UiKit.dp(ctx, 14);
        addView(topRow, lpTop);

        // Subtab switcher
        LinearLayout tabs = new LinearLayout(ctx);
        tabs.setOrientation(HORIZONTAL);
        tabs.setBackground(UiKit.roundedBg(ctx, UiKit.BG_SLATE, 12));
        tabs.setPadding(UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));

        tabBastaBtn = UiKit.label(ctx, "বস্তার হিসাব", 13.5f, UiKit.PRIMARY_DARK, true);
        tabBastaBtn.setGravity(Gravity.CENTER);
        tabBastaBtn.setPadding(0, UiKit.dp(ctx, 9), 0, UiKit.dp(ctx, 9));
        tabBastaBtn.setOnClickListener(v -> switchSubtab("basta"));

        tabDirectBtn = UiKit.label(ctx, "সরাসরি ওজন", 13.5f, UiKit.TEXT_MUTED, true);
        tabDirectBtn.setGravity(Gravity.CENTER);
        tabDirectBtn.setPadding(0, UiKit.dp(ctx, 9), 0, UiKit.dp(ctx, 9));
        tabDirectBtn.setOnClickListener(v -> switchSubtab("direct"));

        tabs.addView(tabBastaBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(tabDirectBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpTabs = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpTabs.bottomMargin = UiKit.dp(ctx, 14);
        addView(tabs, lpTabs);

        bastaContainer = new LinearLayout(ctx);
        bastaContainer.setOrientation(VERTICAL);
        buildBastaTab();
        addView(bastaContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        directContainer = new LinearLayout(ctx);
        directContainer.setOrientation(VERTICAL);
        buildDirectTab();
        addView(directContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        switchSubtab("basta");
        refreshView();
    }

    private void switchSubtab(String tab) {
        subtab = tab;
        Context ctx = getContext();
        boolean isBasta = "basta".equals(tab);
        tabBastaBtn.setBackground(isBasta ? UiKit.roundedBg(ctx, Color.WHITE, 9) : null);
        tabBastaBtn.setTextColor(isBasta ? UiKit.PRIMARY_DARK : UiKit.TEXT_MUTED);
        tabDirectBtn.setBackground(!isBasta ? UiKit.roundedBg(ctx, Color.WHITE, 9) : null);
        tabDirectBtn.setTextColor(!isBasta ? UiKit.PRIMARY_DARK : UiKit.TEXT_MUTED);
        bastaContainer.setVisibility(isBasta ? VISIBLE : GONE);
        directContainer.setVisibility(!isBasta ? VISIBLE : GONE);
    }

    private void buildBastaTab() {
        Context ctx = getContext();
        int gap = UiKit.dp(ctx, 8);

        LinearLayout inputRow = new LinearLayout(ctx);
        inputRow.setOrientation(HORIZONTAL);
        inputRow.setGravity(Gravity.BOTTOM);

        inputBagKg = UiKit.bnNumberInput(ctx, "কেজি", false);
        inputBagGm = UiKit.bnNumberInput(ctx, "গ্রাম", false);
        TextView btnAdd = UiKit.primaryButton(ctx, "➕ বস্তা যোগ");
        btnAdd.setOnClickListener(v -> handleAddBag());

        LayoutParams lpKg = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lpKg.rightMargin = gap;
        LayoutParams lpGm = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lpGm.rightMargin = gap;
        inputRow.addView(UiKit.labeledInputBox(ctx, "কেজি", inputBagKg), lpKg);
        inputRow.addView(UiKit.labeledInputBox(ctx, "গ্রাম", inputBagGm), lpGm);
        inputRow.addView(btnAdd, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1.2f));
        LayoutParams lpRow = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpRow.bottomMargin = UiKit.dp(ctx, 12);
        bastaContainer.addView(inputRow, lpRow);

        recentBannerTv = UiKit.label(ctx, "", 12.5f, UiKit.PRIMARY_DEEP, false);
        recentBannerTv.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.2f, 12));
        recentBannerTv.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10));
        recentBannerTv.setVisibility(GONE);
        LayoutParams lpBan = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpBan.bottomMargin = UiKit.dp(ctx, 12);
        bastaContainer.addView(recentBannerTv, lpBan);

        bagsContainer = new LinearLayout(ctx);
        bagsContainer.setOrientation(VERTICAL);
        bastaContainer.addView(bagsContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        summaryCard = new LinearLayout(ctx);
        summaryCard.setOrientation(VERTICAL);
        summaryCard.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.5f, 16));
        summaryCard.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14));
        LayoutParams lpSum = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpSum.topMargin = UiKit.dp(ctx, 10);
        bastaContainer.addView(summaryCard, lpSum);

        exportRow = new LinearLayout(ctx);
        exportRow.setOrientation(VERTICAL);
        LayoutParams lpExp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpExp.topMargin = UiKit.dp(ctx, 12);
        bastaContainer.addView(exportRow, lpExp);
    }

    private void handleAddBag() {
        double kg = BnFormat.parseBnFloat(inputBagKg.getText().toString());
        double gm = BnFormat.parseBnFloat(inputBagGm.getText().toString());
        double gross = kg + gm / 1000.0;
        if (gross <= 0) {
            host.showToast("⚠️ দয়া করে সঠিক বস্তার ওজন লিখুন");
            return;
        }
        List<Double> bags = new ArrayList<>(host.getShuknoBags());
        bags.add(gross);
        host.setShuknoBags(bags);

        double rateNum = BnFormat.parseBnFloat(host.getShuknoRate());
        BnFormat.ShuknoBreakdown b = BnFormat.calculateShuknoBreakdown(gross, host.getShuknoRule(), rateNum);
        recentBannerTv.setText("সর্বশেষ যোগ: " + BnFormat.formatWeightKgGm(gross)
                + "\nপরিমাণ: " + b.textFormat + "\nমোট: ৳ " + b.priceStr);
        recentBannerTv.setVisibility(VISIBLE);

        inputBagKg.setText("");
        inputBagGm.setText("");
        host.showToast("✅ বস্তা যোগ করা হয়েছে");
        refreshView();
    }

    public void refreshView() {
        Context ctx = getContext();
        List<Double> bags = host.getShuknoBags();
        int baseRule = host.getShuknoRule();
        double rateNum = BnFormat.parseBnFloat(host.getShuknoRate());
        double emptyKg = host.getShuknoEmptyKg();

        bagsContainer.removeAllViews();
        summaryCard.removeAllViews();
        exportRow.removeAllViews();

        if (bags.isEmpty()) {
            TextView empty = UiKit.label(ctx, "এখনো কোনো বস্তা যোগ করা হয়নি।\nউপরে বস্তার ওজন (কেজি/গ্রাম) দিয়ে 'বস্তা যোগ' বাটনে ট্যাপ করুন।", 13f, UiKit.TEXT_MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 24), UiKit.dp(ctx, 16), UiKit.dp(ctx, 24));
            empty.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1f, 14));
            bagsContainer.addView(empty, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            summaryCard.setVisibility(GONE);
            exportRow.setVisibility(GONE);
            return;
        }

        double totalGross = 0;
        for (int i = 0; i < bags.size(); i++) {
            final int idx = i;
            double gross = bags.get(i);
            totalGross += gross;
            BnFormat.ShuknoBreakdown row = BnFormat.calculateShuknoBreakdown(gross, baseRule, rateNum);

            LinearLayout rowCard = new LinearLayout(ctx);
            rowCard.setOrientation(HORIZONTAL);
            rowCard.setGravity(Gravity.CENTER_VERTICAL);
            rowCard.setBackground(UiKit.roundedBorder(ctx, Color.WHITE, UiKit.BORDER, 1.2f, 14));
            rowCard.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10));
            LayoutParams lpRow = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lpRow.bottomMargin = UiKit.dp(ctx, 8);
            rowCard.setLayoutParams(lpRow);

            LinearLayout left = new LinearLayout(ctx);
            left.setOrientation(VERTICAL);
            left.addView(UiKit.label(ctx, "বস্তা " + BnFormat.toBnNum(i + 1) + ": " + BnFormat.formatWeightKgGm(gross), 14f, UiKit.TEXT_DARK, true));
            left.addView(UiKit.label(ctx, row.textFormat, 11.5f, UiKit.TEXT_MUTED, false));
            rowCard.addView(left, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout right = new LinearLayout(ctx);
            right.setOrientation(VERTICAL);
            right.setGravity(Gravity.END);
            right.addView(UiKit.label(ctx, "৳ " + row.priceStr, 14.5f, UiKit.PRIMARY_DEEP, true));

            LinearLayout mini = new LinearLayout(ctx);
            mini.setOrientation(HORIZONTAL);
            mini.setPadding(0, UiKit.dp(ctx, 4), 0, 0);

            TextView editBtn = UiKit.label(ctx, "✏️", 14f, UiKit.ACCENT, true);
            editBtn.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 3), UiKit.dp(ctx, 8), UiKit.dp(ctx, 3));
            editBtn.setOnClickListener(v -> {
                long totalGm = Math.round(gross * 1000.0);
                long kg = totalGm / 1000L;
                long gm = totalGm % 1000L;
                inputBagKg.setText(kg > 0 ? BnFormat.toBnNum(kg) : "");
                inputBagGm.setText(gm > 0 ? BnFormat.toBnNum(gm) : "");
                List<Double> next = new ArrayList<>(host.getShuknoBags());
                next.remove(idx);
                host.setShuknoBags(next);
                host.showToast("✏️ এডিট করার জন্য ওজন ইনপুট বক্সে নেওয়া হয়েছে");
                refreshView();
            });

            TextView delBtn = UiKit.label(ctx, "🗑️", 14f, UiKit.DANGER, true);
            delBtn.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 3), UiKit.dp(ctx, 4), UiKit.dp(ctx, 3));
            delBtn.setOnClickListener(v -> host.showConfirm("বস্তা মুছুন", "আপনি কি নিশ্চিত যে এই বস্তার হিসাবটি মুছতে চান?", () -> {
                List<Double> next = new ArrayList<>(host.getShuknoBags());
                if (idx < next.size()) next.remove(idx);
                host.setShuknoBags(next);
                host.showToast("🗑️ বস্তা মুছে ফেলা হয়েছে");
                refreshView();
            }));

            mini.addView(editBtn);
            mini.addView(delBtn);
            right.addView(mini);
            rowCard.addView(right);

            bagsContainer.addView(rowCard);
        }

        final double netWeight = Math.max(0, totalGross - emptyKg);
        final BnFormat.ShuknoBreakdown finalB = BnFormat.calculateShuknoBreakdown(netWeight, baseRule, rateNum);
        final double finalTotalGross = totalGross;

        summaryCard.setVisibility(VISIBLE);
        summaryCard.addView(UiKit.summaryRow(ctx, "মোট বস্তা:", BnFormat.toBnNum(bags.size()) + " টি", false, UiKit.TEXT_DARK));
        if (emptyKg > 0) {
            summaryCard.addView(UiKit.summaryRow(ctx, "বস্তাসহ মোট ওজন:", BnFormat.formatWeightKgGm(finalTotalGross), false, UiKit.TEXT_BODY));
            summaryCard.addView(UiKit.summaryRow(ctx, "বাদ দেওয়া খালি বস্তা:", "- " + BnFormat.formatWeightKgGm(emptyKg), false, UiKit.DANGER));
        }
        summaryCard.addView(UiKit.summaryRow(ctx, "সুপারির নিট ওজন:", BnFormat.formatWeightKgGm(netWeight), false, UiKit.TEXT_DARK));
        summaryCard.addView(UiKit.summaryRow(ctx, "মোট সুপারি:", finalB.textFormat, false, UiKit.PRIMARY_DEEP));
        summaryCard.addView(UiKit.divider(ctx));
        summaryCard.addView(UiKit.summaryRow(ctx, "সর্বমোট দাম:", "৳ " + finalB.priceStr, true, UiKit.PRIMARY_DARK));

        if (host.isKroyKhataEnabled()) {
            TextView kroyBtn = UiKit.primaryButton(ctx, "🛒 এই শুকনো সুপারি হিসাবটি ক্রয় খাতায় যোগ করুন");
            LayoutParams lpK = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lpK.topMargin = UiKit.dp(ctx, 10);
            kroyBtn.setOnClickListener(v -> {
                PendingKroyItem p = new PendingKroyItem();
                p.type = "shukno";
                p.qtyText = BnFormat.toBnNum(bags.size()) + " বস্তা (" + BnFormat.formatWeightKgGm(netWeight) + ")";
                p.bags = bags.size();
                p.weightKg = netWeight;
                p.rule = baseRule;
                p.ruleText = BnFormat.toBnNum(baseRule) + " কেজি = ১ হাজার";
                p.hajarShotokText = finalB.textFormat;
                p.rate = rateNum;
                p.rateText = "দর: ৳ " + BnFormat.toBnIndian(Math.round(rateNum)) + " / হাজার";
                p.totalPrice = finalB.totalPrice;
                host.openKroyAddModal(p);
            });
            summaryCard.addView(kroyBtn, lpK);
        }

        // Collapsible empty bag deduction panel
        TextView dedToggle = UiKit.pillButton(
                ctx,
                (deductionOpen ? "▲ " : "▼ ") + "বস্তার ওজন বাদ দিন (খালি বস্তা)",
                UiKit.WARNING_BG,
                UiKit.WARNING,
                UiKit.WARNING_BORDER,
                10
        );
        LayoutParams lpDed = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpDed.topMargin = UiKit.dp(ctx, 10);
        dedToggle.setOnClickListener(v -> {
            deductionOpen = !deductionOpen;
            refreshView();
        });
        summaryCard.addView(dedToggle, lpDed);

        if (deductionOpen) {
            LinearLayout dedPanel = new LinearLayout(ctx);
            dedPanel.setOrientation(VERTICAL);
            dedPanel.setBackground(UiKit.roundedBorder(ctx, Color.WHITE, UiKit.WARNING_BORDER, 1.2f, 12));
            dedPanel.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10), UiKit.dp(ctx, 10));
            LayoutParams lpP = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lpP.topMargin = UiKit.dp(ctx, 8);

            LinearLayout dHeader = new LinearLayout(ctx);
            dHeader.setOrientation(HORIZONTAL);
            dHeader.addView(UiKit.label(ctx, "খালি বস্তার মোট ওজন লিখুন", 12f, UiKit.TEXT_BODY, true), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            TextView clr = UiKit.label(ctx, "মুছে দিন", 12f, UiKit.DANGER, true);
            clr.setOnClickListener(v -> {
                host.setShuknoEmptyKg(0);
                host.showToast("🗑️ খালি বস্তার বাদ দেওয়া ওজন ক্লিয়ার করা হয়েছে");
                refreshView();
            });
            dHeader.addView(clr);
            dedPanel.addView(dHeader);

            LinearLayout dRow = new LinearLayout(ctx);
            dRow.setOrientation(HORIZONTAL);
            dRow.setPadding(0, UiKit.dp(ctx, 8), 0, 0);
            EditText eKg = UiKit.bnNumberInput(ctx, "কেজি", false);
            EditText eGm = UiKit.bnNumberInput(ctx, "গ্রাম", false);
            TextView applyBtn = UiKit.pillButton(ctx, "বাদ দিন", UiKit.WARNING, Color.WHITE, 0, 10);
            applyBtn.setOnClickListener(v -> {
                double w = BnFormat.parseBnFloat(eKg.getText().toString()) + BnFormat.parseBnFloat(eGm.getText().toString()) / 1000.0;
                host.setShuknoEmptyKg(w);
                host.showToast(w > 0 ? "✅ খালি বস্তার ওজন " + BnFormat.formatWeightKgGm(w) + " বাদ দেওয়া হয়েছে" : "ℹ️ কোনো ওজন বাদ দেওয়া হয়নি");
                refreshView();
            });
            int gap = UiKit.dp(ctx, 6);
            LayoutParams lp1 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            lp1.rightMargin = gap;
            dRow.addView(eKg, lp1);
            dRow.addView(eGm, lp1);
            dRow.addView(applyBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            dedPanel.addView(dRow);

            summaryCard.addView(dedPanel, lpP);
        }

        // Export Buttons
        exportRow.setVisibility(VISIBLE);
        int gap = UiKit.dp(ctx, 8);
        LinearLayout r1 = new LinearLayout(ctx);
        r1.setOrientation(HORIZONTAL);
        TextView btnCopy = UiKit.pillButton(ctx, "📋 কপি করুন", UiKit.BG_SOFT, UiKit.TEXT_DARK, UiKit.BORDER, 10);
        btnCopy.setOnClickListener(v -> {
            StringBuilder txt = new StringBuilder();
            txt.append("--- শুকনো সুপারি বিক্রির রসিদ ---\n");
            txt.append("হিসাবের নিয়ম: ১ হাজার = ").append(BnFormat.toBnNum(baseRule)).append(" কেজি | দর: ৳ ")
                    .append(BnFormat.toBnIndian(Math.round(rateNum))).append("\n\n");
            for (int i = 0; i < bags.size(); i++) {
                BnFormat.ShuknoBreakdown b = BnFormat.calculateShuknoBreakdown(bags.get(i), baseRule, rateNum);
                txt.append("বস্তা ").append(BnFormat.toBnNum(i + 1)).append(": ").append(BnFormat.formatWeightKgGm(bags.get(i)))
                        .append(" | ").append(b.textFormat).append(" | ৳ ").append(b.priceStr).append("\n");
            }
            txt.append("\nমোট বস্তা: ").append(BnFormat.toBnNum(bags.size())).append("টি");
            if (emptyKg > 0) {
                txt.append("\nবস্তাসহ মোট ওজন: ").append(BnFormat.formatWeightKgGm(finalTotalGross));
                txt.append("\nবাদ দেওয়া বস্তার ওজন: ").append(BnFormat.formatWeightKgGm(emptyKg));
            }
            txt.append("\nসুপারির নিট ওজন: ").append(BnFormat.formatWeightKgGm(netWeight));
            txt.append("\nমোট সুপারি: ").append(finalB.textFormat);
            txt.append("\nসর্বমোট দাম: ৳ ").append(finalB.priceStr);
            txt.append("\n\nCreated by Rahat Sharif\n");
            if (MemoTools.copyToClipboard(ctx, txt.toString())) {
                host.showToast("📋 শুকনো সুপারি রসিদ কপি হয়েছে!");
            }
        });

        TextView btnJpg = UiKit.pillButton(ctx, "🖼️ JPG সেভ", Color.parseColor("#EEF2FF"), Color.parseColor("#4338CA"), Color.parseColor("#C7D2FE"), 10);
        btnJpg.setOnClickListener(v -> {
            List<MemoTools.MemoRow> rows = new ArrayList<>();
            for (int i = 0; i < bags.size(); i++) {
                BnFormat.ShuknoBreakdown b = BnFormat.calculateShuknoBreakdown(bags.get(i), baseRule, rateNum);
                rows.add(new MemoTools.MemoRow(
                        BnFormat.toBnNum(i + 1),
                        BnFormat.formatWeightKgGm(bags.get(i)),
                        b.textFormat,
                        "৳ " + b.priceStr
                ));
            }
            List<MemoTools.SummaryLine> sums = new ArrayList<>();
            sums.add(new MemoTools.SummaryLine("মোট বস্তা:", BnFormat.toBnNum(bags.size()) + " টি", false));
            if (emptyKg > 0) {
                sums.add(new MemoTools.SummaryLine("খালি বস্তা বাদ:", "- " + BnFormat.formatWeightKgGm(emptyKg), false));
            }
            sums.add(new MemoTools.SummaryLine("নিট ওজন:", BnFormat.formatWeightKgGm(netWeight), false));
            sums.add(new MemoTools.SummaryLine("মোট সুপারি:", finalB.textFormat, false));
            sums.add(new MemoTools.SummaryLine("সর্বমোট দাম:", "৳ " + finalB.priceStr, true));
            Bitmap bmp = MemoTools.renderMemoBitmap(
                    ctx,
                    "শুকনো সুপারি হিসাব রসিদ",
                    BnFormat.formatBnDateTimeNow() + " • নিয়ম: " + BnFormat.toBnNum(baseRule) + " কেজি • দর: ৳" + BnFormat.toBnIndian(Math.round(rateNum)),
                    new String[]{"বস্তা", "ওজন", "পরিমাণ (হাজার/শত)", "টাকা"},
                    rows,
                    sums
            );
            host.showMemoPreview(bmp, "shukno_supari_" + System.currentTimeMillis() + ".jpg");
        });

        LayoutParams lpHalf = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lpHalf.rightMargin = gap;
        r1.addView(btnCopy, lpHalf);
        r1.addView(btnJpg, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpR1 = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpR1.bottomMargin = gap;
        exportRow.addView(r1, lpR1);

        LinearLayout r2 = new LinearLayout(ctx);
        r2.setOrientation(HORIZONTAL);
        TextView btnPrint = UiKit.pillButton(ctx, "🖨️ প্রিন্ট করুন", Color.parseColor("#F0F9FF"), Color.parseColor("#0369A1"), Color.parseColor("#BAE6FD"), 10);
        btnPrint.setOnClickListener(v -> {
            StringBuilder html = new StringBuilder();
            html.append("<html><body style='font-family:sans-serif;padding:20px;'>");
            html.append("<h2 style='text-align:center;color:#059669;'>শুকনো সুপারি হিসাব রসিদ</h2>");
            html.append("<p style='text-align:center;'>").append(BnFormat.formatBnDateTimeNow())
                    .append(" | নিয়ম: ").append(BnFormat.toBnNum(baseRule)).append(" কেজি</p>");
            html.append("<table style='width:100%;border-collapse:collapse;' border='1' cellpadding='6'>");
            html.append("<tr style='background:#f1f5f9;'><th>বস্তা</th><th>ওজন</th><th>পরিমাণ</th><th>টাকা</th></tr>");
            for (int i = 0; i < bags.size(); i++) {
                BnFormat.ShuknoBreakdown b = BnFormat.calculateShuknoBreakdown(bags.get(i), baseRule, rateNum);
                html.append("<tr><td>").append(BnFormat.toBnNum(i + 1)).append("</td><td>")
                        .append(BnFormat.formatWeightKgGm(bags.get(i))).append("</td><td>").append(b.textFormat)
                        .append("</td><td style='text-align:right;'>৳ ").append(b.priceStr).append("</td></tr>");
            }
            html.append("</table><h3>নিট ওজন: ").append(BnFormat.formatWeightKgGm(netWeight))
                    .append("<br/>মোট সুপারি: ").append(finalB.textFormat)
                    .append("<br/>সর্বমোট দাম: ৳ ").append(finalB.priceStr)
                    .append("</h3><p style='text-align:center;color:#777;'>Created by Rahat Sharif</p></body></html>");
            MemoTools.printHtml(ctx, "শুকনো সুপারি রসিদ", html.toString());
        });

        TextView btnSave = UiKit.pillButton(ctx, "💾 সেভ করুন", UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_DEEP, UiKit.PRIMARY_BORDER, 10);
        btnSave.setOnClickListener(v -> host.saveShuknoHistory(bags, baseRule, host.getShuknoRate(), emptyKg, finalB.priceStr));

        r2.addView(btnPrint, lpHalf);
        r2.addView(btnSave, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpR2 = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpR2.bottomMargin = gap;
        exportRow.addView(r2, lpR2);

        TextView btnReset = UiKit.pillButton(ctx, "🗑️ রিসেট করুন (ক্লিয়ার)", UiKit.DANGER_BG, UiKit.DANGER, UiKit.DANGER_BORDER, 10);
        btnReset.setOnClickListener(v -> host.showConfirm("রিসেট করুন", "আপনি কি নিশ্চিত যে শুকনো সুপারি হিসাব রিসেট করতে চান?", () -> {
            host.setShuknoBags(new ArrayList<>());
            host.setShuknoEmptyKg(0);
            recentBannerTv.setVisibility(GONE);
            host.showToast("🗑️ সম্পূর্ণ হিসাব মুছে ফেলা হয়েছে");
            refreshView();
        }));
        exportRow.addView(btnReset, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    private void buildDirectTab() {
        Context ctx = getContext();
        int gap = UiKit.dp(ctx, 8);

        TextView lbl = UiKit.label(ctx, "সুপারির মোট ওজন", 13f, UiKit.TEXT_DARK, true);
        lbl.setPadding(0, 0, 0, UiKit.dp(ctx, 6));
        directContainer.addView(lbl);

        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(HORIZONTAL);
        inputDirectKg = UiKit.bnNumberInput(ctx, "কেজি", false);
        inputDirectGm = UiKit.bnNumberInput(ctx, "গ্রাম", false);
        LayoutParams lp1 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = gap;
        row.addView(inputDirectKg, lp1);
        row.addView(inputDirectGm, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpRow = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpRow.bottomMargin = UiKit.dp(ctx, 12);
        directContainer.addView(row, lpRow);

        LinearLayout acts = new LinearLayout(ctx);
        acts.setOrientation(HORIZONTAL);
        TextView btnCalc = UiKit.primaryButton(ctx, "হিসাব করুন");
        btnCalc.setOnClickListener(v -> handleDirectCalc());
        TextView btnClear = UiKit.pillButton(ctx, "ক্লিয়ার", UiKit.DANGER_BG, UiKit.DANGER, UiKit.DANGER_BORDER, 12);
        btnClear.setOnClickListener(v -> {
            inputDirectKg.setText("");
            inputDirectGm.setText("");
            directResultBox.removeAllViews();
            directResultBox.setVisibility(GONE);
        });
        LayoutParams lpCalc = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 2f);
        lpCalc.rightMargin = gap;
        acts.addView(btnCalc, lpCalc);
        acts.addView(btnClear, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        directContainer.addView(acts, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        directResultBox = new LinearLayout(ctx);
        directResultBox.setOrientation(VERTICAL);
        directResultBox.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.5f, 16));
        directResultBox.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14));
        directResultBox.setVisibility(GONE);
        LayoutParams lpRes = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpRes.topMargin = UiKit.dp(ctx, 14);
        directContainer.addView(directResultBox, lpRes);
    }

    private void handleDirectCalc() {
        double w = BnFormat.parseBnFloat(inputDirectKg.getText().toString())
                + BnFormat.parseBnFloat(inputDirectGm.getText().toString()) / 1000.0;
        if (w <= 0) {
            host.showToast("⚠️ দয়া করে সঠিক ওজন লিখুন");
            return;
        }
        int baseRule = host.getShuknoRule();
        double rateNum = BnFormat.parseBnFloat(host.getShuknoRate());
        BnFormat.ShuknoBreakdown b = BnFormat.calculateShuknoBreakdown(w, baseRule, rateNum);

        Context ctx = getContext();
        directResultBox.removeAllViews();
        directResultBox.setVisibility(VISIBLE);
        directResultBox.addView(UiKit.summaryRow(ctx, "মোট ওজন:", BnFormat.formatWeightKgGm(w), false, UiKit.TEXT_DARK));
        directResultBox.addView(UiKit.summaryRow(ctx, "পরিমাণ:", b.textFormat, false, UiKit.PRIMARY_DEEP));
        directResultBox.addView(UiKit.divider(ctx));
        directResultBox.addView(UiKit.summaryRow(ctx, "মোট দাম:", "৳ " + b.priceStr, true, UiKit.PRIMARY_DARK));

        if (host.isKroyKhataEnabled()) {
            TextView btnKroy = UiKit.primaryButton(ctx, "🛒 ক্রয় খাতায় জমা করুন");
            LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lp.topMargin = UiKit.dp(ctx, 10);
            btnKroy.setOnClickListener(v -> {
                PendingKroyItem p = new PendingKroyItem();
                p.type = "shukno";
                p.qtyText = BnFormat.formatWeightKgGm(w);
                p.bags = 1;
                p.weightKg = w;
                p.rule = baseRule;
                p.ruleText = BnFormat.toBnNum(baseRule) + " কেজি = ১ হাজার";
                p.hajarShotokText = b.textFormat;
                p.rate = rateNum;
                p.rateText = "দর: ৳ " + BnFormat.toBnIndian(Math.round(rateNum)) + " / হাজার";
                p.totalPrice = b.totalPrice;
                host.openKroyAddModal(p);
            });
            directResultBox.addView(btnKroy, lp);
        }
    }
}
