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

import com.supari.calculator.data.Models.KachaItem;
import com.supari.calculator.data.Models.PendingKroyItem;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.MemoTools;
import com.supari.calculator.util.UiKit;

import java.util.ArrayList;
import java.util.List;

public class KachaPakaView extends LinearLayout {
    private static final int TI_PER_GHA = 10;
    private static final String[] GHA_LABELS = {"২১ ঘা = ১ কুড়ি", "২০ ঘা = ১ কুড়ি"};
    private static final int[] GHA_VALUES = {21, 20};

    private final AppHost host;
    private String subtab = "main"; // "main" | "rate"
    private int rateCheckRule = 21;

    private TextView tabMainBtn;
    private TextView tabRateBtn;
    private LinearLayout mainContainer;
    private LinearLayout rateContainer;

    // Main inputs
    private EditText inputKuri, inputGha, inputTi, inputRate;
    private TextView liveGhaRateTv;
    private TextView recentBannerTv;
    private LinearLayout itemsContainer;
    private LinearLayout summaryCard;
    private LinearLayout exportRow;

    // Rate checker inputs
    private EditText findKuri, findGha, findTi, findPrice;
    private LinearLayout rateResultBox;

    public KachaPakaView(Context ctx, AppHost host) {
        super(ctx);
        this.host = host;
        setOrientation(VERTICAL);
        int pad = UiKit.dp(ctx, 16);
        setPadding(pad, pad, pad, pad);
        buildUi();
    }

    private void buildUi() {
        Context ctx = getContext();

        // Subtab Switcher
        LinearLayout tabs = new LinearLayout(ctx);
        tabs.setOrientation(HORIZONTAL);
        tabs.setBackground(UiKit.roundedBg(ctx, UiKit.BG_SLATE, 12));
        tabs.setPadding(UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));

        tabMainBtn = UiKit.label(ctx, "মূল হিসাব", 13.5f, UiKit.PRIMARY_DARK, true);
        tabMainBtn.setGravity(Gravity.CENTER);
        tabMainBtn.setPadding(0, UiKit.dp(ctx, 9), 0, UiKit.dp(ctx, 9));
        tabMainBtn.setOnClickListener(v -> switchSubtab("main"));

        tabRateBtn = UiKit.label(ctx, "দর যাচাই", 13.5f, UiKit.TEXT_MUTED, true);
        tabRateBtn.setGravity(Gravity.CENTER);
        tabRateBtn.setPadding(0, UiKit.dp(ctx, 9), 0, UiKit.dp(ctx, 9));
        tabRateBtn.setOnClickListener(v -> switchSubtab("rate"));

        tabs.addView(tabMainBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(tabRateBtn, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpTabs = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpTabs.bottomMargin = UiKit.dp(ctx, 14);
        addView(tabs, lpTabs);

        mainContainer = new LinearLayout(ctx);
        mainContainer.setOrientation(VERTICAL);
        buildMainTab();
        addView(mainContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        rateContainer = new LinearLayout(ctx);
        rateContainer.setOrientation(VERTICAL);
        buildRateTab();
        addView(rateContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        switchSubtab("main");
        refreshView();
    }

    private void switchSubtab(String tab) {
        subtab = tab;
        Context ctx = getContext();
        boolean isMain = "main".equals(tab);
        tabMainBtn.setBackground(isMain ? UiKit.roundedBg(ctx, Color.WHITE, 9) : null);
        tabMainBtn.setTextColor(isMain ? UiKit.PRIMARY_DARK : UiKit.TEXT_MUTED);
        tabRateBtn.setBackground(!isMain ? UiKit.roundedBg(ctx, Color.WHITE, 9) : null);
        tabRateBtn.setTextColor(!isMain ? UiKit.PRIMARY_DARK : UiKit.TEXT_MUTED);
        mainContainer.setVisibility(isMain ? VISIBLE : GONE);
        rateContainer.setVisibility(!isMain ? VISIBLE : GONE);
    }

    private void buildMainTab() {
        Context ctx = getContext();

        LinearLayout ruleBar = UiKit.ruleDropdownBar(ctx, "হিসাবের নিয়ম:", GHA_LABELS, GHA_VALUES, host.getKachaRule(), val -> {
            host.setKachaRule(val);
            updateLiveGhaRate();
            refreshView();
        });
        LayoutParams lpBar = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpBar.bottomMargin = UiKit.dp(ctx, 14);
        mainContainer.addView(ruleBar, lpBar);

        // 3 inputs: কুড়ি, ঘা, টি
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(HORIZONTAL);
        inputKuri = UiKit.bnNumberInput(ctx, "০", false);
        inputGha = UiKit.bnNumberInput(ctx, "০", false);
        inputTi = UiKit.bnNumberInput(ctx, "০", false);

        LinearLayout b1 = UiKit.labeledInputBox(ctx, "কুড়ি", inputKuri);
        LinearLayout b2 = UiKit.labeledInputBox(ctx, "ঘা", inputGha);
        LinearLayout b3 = UiKit.labeledInputBox(ctx, "টি (পিস)", inputTi);
        int gap = UiKit.dp(ctx, 8);
        LayoutParams lp1 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = gap;
        LayoutParams lp2 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp2.rightMargin = gap;
        LayoutParams lp3 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        grid.addView(b1, lp1);
        grid.addView(b2, lp2);
        grid.addView(b3, lp3);
        LayoutParams lpGrid = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpGrid.bottomMargin = UiKit.dp(ctx, 12);
        mainContainer.addView(grid, lpGrid);

        // Rate input
        inputRate = UiKit.bnNumberInput(ctx, "০", true);
        inputRate.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { updateLiveGhaRate(); }
        });
        LinearLayout rateBox = UiKit.labeledInputBox(ctx, "প্রতি কুড়ির দর (টাকা ৳)", inputRate);
        mainContainer.addView(rateBox, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        liveGhaRateTv = UiKit.label(ctx, "", 12.5f, UiKit.PRIMARY_DEEP, true);
        liveGhaRateTv.setGravity(Gravity.CENTER);
        liveGhaRateTv.setPadding(0, UiKit.dp(ctx, 6), 0, UiKit.dp(ctx, 4));
        liveGhaRateTv.setVisibility(GONE);
        mainContainer.addView(liveGhaRateTv);

        // Action Buttons: রিসেট + যোগ করুন
        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(HORIZONTAL);
        TextView btnReset = UiKit.pillButton(ctx, "রিসেট", UiKit.DANGER_BG, UiKit.DANGER, UiKit.DANGER_BORDER, 12);
        btnReset.setOnClickListener(v -> handleResetReport());
        TextView btnAdd = UiKit.primaryButton(ctx, "➕ যোগ করুন");
        btnAdd.setOnClickListener(v -> handleAddItem());

        LayoutParams lpR = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lpR.rightMargin = gap;
        actions.addView(btnReset, lpR);
        actions.addView(btnAdd, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 2f));
        LayoutParams lpAct = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpAct.topMargin = UiKit.dp(ctx, 12);
        lpAct.bottomMargin = UiKit.dp(ctx, 12);
        mainContainer.addView(actions, lpAct);

        // Recent banner
        recentBannerTv = UiKit.label(ctx, "", 12.5f, UiKit.PRIMARY_DEEP, false);
        recentBannerTv.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.2f, 12));
        recentBannerTv.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10));
        recentBannerTv.setVisibility(GONE);
        LayoutParams lpBan = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpBan.bottomMargin = UiKit.dp(ctx, 12);
        mainContainer.addView(recentBannerTv, lpBan);

        // Items list
        itemsContainer = new LinearLayout(ctx);
        itemsContainer.setOrientation(VERTICAL);
        mainContainer.addView(itemsContainer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Summary Card
        summaryCard = new LinearLayout(ctx);
        summaryCard.setOrientation(VERTICAL);
        summaryCard.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.5f, 16));
        summaryCard.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14));
        LayoutParams lpSum = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpSum.topMargin = UiKit.dp(ctx, 10);
        mainContainer.addView(summaryCard, lpSum);

        // Export Grid
        exportRow = new LinearLayout(ctx);
        exportRow.setOrientation(VERTICAL);
        LayoutParams lpExp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpExp.topMargin = UiKit.dp(ctx, 12);
        mainContainer.addView(exportRow, lpExp);
    }

    private void updateLiveGhaRate() {
        double rate = BnFormat.parseBnFloat(inputRate.getText().toString());
        if (rate > 0) {
            double ghaRate = rate / host.getKachaRule();
            liveGhaRateTv.setText("প্রতি ঘা: ৳ " + BnFormat.toBnFixed2(ghaRate) + " (" + BnFormat.toBnNum(host.getKachaRule()) + " ঘা নিয়ম)");
            liveGhaRateTv.setVisibility(VISIBLE);
        } else {
            liveGhaRateTv.setVisibility(GONE);
        }
    }

    private void handleAddItem() {
        double kuri = BnFormat.parseBnFloat(inputKuri.getText().toString());
        double gha = BnFormat.parseBnFloat(inputGha.getText().toString());
        double ti = BnFormat.parseBnFloat(inputTi.getText().toString());
        double rate = BnFormat.parseBnFloat(inputRate.getText().toString());

        int ghaRule = host.getKachaRule();
        long tiPerKuri = (long) ghaRule * TI_PER_GHA;
        long totalTi = Math.round(kuri * tiPerKuri + gha * TI_PER_GHA + ti);

        if (totalTi <= 0 || rate <= 0) {
            host.showToast("⚠️ সঠিক পরিমাণ ও প্রতি কুড়ির দর (টাকা) লিখুন");
            return;
        }

        double totalKuri = (double) totalTi / tiPerKuri;
        double totalPrice = Math.round(totalKuri * rate * 100.0) / 100.0;
        double ghaRateVal = rate / ghaRule;
        BnFormat.KachaQtyResult qtyInfo = BnFormat.formatKachaItemQty(kuri, gha, ti, ghaRule, TI_PER_GHA);

        KachaItem item = new KachaItem();
        item.kuri = kuri;
        item.gha = gha;
        item.ti = ti;
        item.totalTi = totalTi;
        item.totalKuri = totalKuri;
        item.rate = rate;
        item.ghaRate = ghaRateVal;
        item.totalPrice = totalPrice;
        item.qtyString = qtyInfo.displayString;

        List<KachaItem> list = new ArrayList<>(host.getKachaItems());
        list.add(item);
        host.setKachaItems(list);

        recentBannerTv.setText("সর্বশেষ যোগ: " + item.qtyString
                + "\nকুড়ির দর: " + BnFormat.toBnNum(rate) + " ৳ (প্রতি ঘা: ৳ " + BnFormat.toBnFixed2(ghaRateVal) + ")"
                + "\nমোট: ৳ " + BnFormat.toBnFixed2(totalPrice));
        recentBannerTv.setVisibility(VISIBLE);

        inputKuri.setText("");
        inputGha.setText("");
        inputTi.setText("");
        inputRate.setText("");
        host.showToast("✅ কাঁচা-পাকা হিসাব যোগ করা হয়েছে");
        refreshView();
    }

    private void handleResetReport() {
        if (host.getKachaItems().isEmpty()) {
            host.showToast("ℹ️ রিপোর্ট ইতিমধ্যে ফাঁকা আছে");
            return;
        }
        host.showConfirm("রিপোর্ট মুছুন", "আপনি কি নিশ্চিত যে সম্পূর্ণ কাঁচা-পাকা সুপারি রিপোর্ট মুছে ফেলতে চান?", () -> {
            host.setKachaItems(new ArrayList<>());
            recentBannerTv.setVisibility(GONE);
            host.showToast("🗑️ সম্পূর্ণ রিপোর্ট মুছে ফেলা হয়েছে");
            refreshView();
        });
    }

    public void refreshView() {
        Context ctx = getContext();
        List<KachaItem> items = host.getKachaItems();
        int ghaRule = host.getKachaRule();
        itemsContainer.removeAllViews();
        summaryCard.removeAllViews();
        exportRow.removeAllViews();

        if (items.isEmpty()) {
            TextView empty = UiKit.label(ctx, "এখনো কোনো হিসাব যোগ করা হয়নি।\nউপরে পরিমাণ ও দর দিয়ে 'যোগ করুন' বাটনে ট্যাপ করুন।", 13f, UiKit.TEXT_MUTED, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 24), UiKit.dp(ctx, 16), UiKit.dp(ctx, 24));
            empty.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1f, 14));
            itemsContainer.addView(empty, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            summaryCard.setVisibility(GONE);
            exportRow.setVisibility(GONE);
            return;
        }

        long totalTi = 0;
        double totalKuri = 0;
        double grandTotal = 0;

        for (int i = 0; i < items.size(); i++) {
            final int idx = i;
            KachaItem item = items.get(i);
            totalTi += item.totalTi;
            totalKuri += item.totalKuri;
            grandTotal += item.totalPrice;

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
            left.addView(UiKit.label(ctx, BnFormat.toBnNum(i + 1) + ". " + item.qtyString, 14f, UiKit.TEXT_DARK, true));
            double gRate = item.ghaRate > 0 ? item.ghaRate : (item.rate / ghaRule);
            left.addView(UiKit.label(ctx, "দর: ৳ " + BnFormat.toBnNum(item.rate) + " / কুড়ি (ঘা: ৳ " + BnFormat.toBnFixed2(gRate) + ")", 11.5f, UiKit.TEXT_MUTED, false));
            rowCard.addView(left, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout right = new LinearLayout(ctx);
            right.setOrientation(VERTICAL);
            right.setGravity(Gravity.END);
            right.addView(UiKit.label(ctx, "৳ " + BnFormat.toBnFixed2(item.totalPrice), 14.5f, UiKit.PRIMARY_DEEP, true));

            LinearLayout miniBtns = new LinearLayout(ctx);
            miniBtns.setOrientation(HORIZONTAL);
            miniBtns.setPadding(0, UiKit.dp(ctx, 4), 0, 0);

            TextView editBtn = UiKit.label(ctx, "✏️", 14f, UiKit.ACCENT, true);
            editBtn.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 3), UiKit.dp(ctx, 8), UiKit.dp(ctx, 3));
            editBtn.setOnClickListener(v -> {
                inputKuri.setText(item.kuri > 0 ? BnFormat.toBnNum(item.kuri) : "");
                inputGha.setText(item.gha > 0 ? BnFormat.toBnNum(item.gha) : "");
                inputTi.setText(item.ti > 0 ? BnFormat.toBnNum(item.ti) : "");
                inputRate.setText(item.rate > 0 ? BnFormat.toBnNum(item.rate) : "");
                List<KachaItem> next = new ArrayList<>(host.getKachaItems());
                next.remove(idx);
                host.setKachaItems(next);
                host.showToast("✏️ পরিবর্তনের জন্য ইনপুট বক্সে নেওয়া হয়েছে");
                refreshView();
            });

            TextView delBtn = UiKit.label(ctx, "🗑️", 14f, UiKit.DANGER, true);
            delBtn.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 3), UiKit.dp(ctx, 4), UiKit.dp(ctx, 3));
            delBtn.setOnClickListener(v -> host.showConfirm("আইটেম মুছুন", "আপনি কি নিশ্চিত যে এই হিসাবটি তালিকা থেকে মুছতে চান?", () -> {
                List<KachaItem> next = new ArrayList<>(host.getKachaItems());
                if (idx < next.size()) next.remove(idx);
                host.setKachaItems(next);
                host.showToast("🗑️ হিসাবটি মুছে ফেলা হয়েছে");
                refreshView();
            }));

            miniBtns.addView(editBtn);
            miniBtns.addView(delBtn);
            right.addView(miniBtns);
            rowCard.addView(right);

            itemsContainer.addView(rowCard);
        }

        long tiPerKuri = (long) ghaRule * TI_PER_GHA;
        long finalKuri = totalTi / tiPerKuri;
        long remAfterKuri = totalTi % tiPerKuri;
        long finalGha = remAfterKuri / TI_PER_GHA;
        long finalTi = remAfterKuri % TI_PER_GHA;

        List<String> parts = new ArrayList<>();
        if (finalKuri > 0) parts.add(BnFormat.toBnNum(finalKuri) + " কুড়ি");
        if (finalGha > 0) parts.add(BnFormat.toBnNum(finalGha) + " ঘা");
        if (finalTi > 0) parts.add(BnFormat.toBnNum(finalTi) + " টি");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(parts.get(i));
        }
        final String finalQtyText = parts.isEmpty() ? "০ কুড়ি" : sb.toString();
        final double avgGhaRate = totalKuri > 0 ? (grandTotal / totalKuri / ghaRule) : 0;
        final double avgKuriRate = totalKuri > 0 ? (grandTotal / totalKuri) : 0;
        final double finalGrandTotal = grandTotal;
        final double finalTotalKuri = totalKuri;

        summaryCard.setVisibility(VISIBLE);
        summaryCard.addView(UiKit.summaryRow(ctx, "সর্বমোট সুপারি:", finalQtyText, false, UiKit.TEXT_DARK));
        summaryCard.addView(UiKit.summaryRow(ctx, "প্রতি ঘায়ের গড় দাম:", "৳ " + BnFormat.toBnFixed2(avgGhaRate), false, UiKit.PRIMARY_DEEP));
        summaryCard.addView(UiKit.divider(ctx));
        summaryCard.addView(UiKit.summaryRow(ctx, "সর্বমোট দাম:", "৳ " + BnFormat.toBnFixed2(finalGrandTotal), true, UiKit.PRIMARY_DARK));

        if (host.isKroyKhataEnabled()) {
            TextView kroyBtn = UiKit.primaryButton(ctx, "🛒 এই সম্পূর্ণ হিসাবটি ক্রয় খাতায় যোগ করুন");
            LayoutParams lpK = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lpK.topMargin = UiKit.dp(ctx, 10);
            kroyBtn.setOnClickListener(v -> {
                PendingKroyItem p = new PendingKroyItem();
                p.type = "kacha";
                p.qtyText = finalQtyText;
                p.kuri = finalTotalKuri;
                p.rule = ghaRule;
                p.ruleText = BnFormat.toBnNum(ghaRule) + " ঘা = ১ কুড়ি";
                p.rate = Math.round(avgKuriRate * 100.0) / 100.0;
                p.rateText = "গড় দর: ৳ " + BnFormat.toBnNum(Math.round(avgKuriRate)) + " / কুড়ি";
                p.totalPrice = finalGrandTotal;
                host.openKroyAddModal(p);
            });
            summaryCard.addView(kroyBtn, lpK);
        }

        // Export 2x2 Grid
        exportRow.setVisibility(VISIBLE);
        int gap = UiKit.dp(ctx, 8);
        LinearLayout r1 = new LinearLayout(ctx);
        r1.setOrientation(HORIZONTAL);
        TextView btnCopy = UiKit.pillButton(ctx, "📋 কপি করুন", UiKit.BG_SOFT, UiKit.TEXT_DARK, UiKit.BORDER, 10);
        btnCopy.setOnClickListener(v -> {
            StringBuilder txt = new StringBuilder();
            txt.append("--- কাঁচা-পাকা সুপারি হিসাব রসিদ ---\n");
            txt.append("তারিখ: ").append(BnFormat.formatBnDateNow()).append("\n");
            txt.append("হিসাবের নিয়ম: ").append(BnFormat.toBnNum(ghaRule)).append(" ঘা = ১ কুড়ি\n\n");
            for (int i = 0; i < items.size(); i++) {
                KachaItem it = items.get(i);
                double gR = it.ghaRate > 0 ? it.ghaRate : (it.rate / ghaRule);
                txt.append(BnFormat.toBnNum(i + 1)).append(". ").append(it.qtyString)
                        .append(" | দর: ").append(BnFormat.toBnNum(it.rate)).append(" ৳ / কুড়ি (১ ঘা = ")
                        .append(BnFormat.toBnFixed2(gR)).append(" ৳) | দাম: ")
                        .append(BnFormat.toBnFixed2(it.totalPrice)).append(" ৳\n");
            }
            txt.append("\nসর্বমোট সুপারি: ").append(finalQtyText);
            txt.append("\nপ্রতি ঘায়ের গড় দাম: ৳ ").append(BnFormat.toBnFixed2(avgGhaRate));
            txt.append("\nসর্বমোট দাম: ৳ ").append(BnFormat.toBnFixed2(finalGrandTotal));
            txt.append("\n\nCreated by Rahat Sharif\n");
            if (MemoTools.copyToClipboard(ctx, txt.toString())) {
                host.showToast("📋 কাঁচা-পাকা রসিদ কপি হয়েছে!");
            }
        });

        TextView btnJpg = UiKit.pillButton(ctx, "🖼️ JPG সেভ", Color.parseColor("#EEF2FF"), Color.parseColor("#4338CA"), Color.parseColor("#C7D2FE"), 10);
        btnJpg.setOnClickListener(v -> {
            List<MemoTools.MemoRow> rows = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                KachaItem it = items.get(i);
                double gR = it.ghaRate > 0 ? it.ghaRate : (it.rate / ghaRule);
                rows.add(new MemoTools.MemoRow(
                        BnFormat.toBnNum(i + 1),
                        it.qtyString,
                        "৳" + BnFormat.toBnNum(it.rate) + " (ঘা: ৳" + BnFormat.toBnFixed2(gR) + ")",
                        "৳ " + BnFormat.toBnFixed2(it.totalPrice)
                ));
            }
            List<MemoTools.SummaryLine> sums = new ArrayList<>();
            sums.add(new MemoTools.SummaryLine("সর্বমোট সুপারি:", finalQtyText, false));
            sums.add(new MemoTools.SummaryLine("প্রতি ঘায়ের গড় দাম:", "৳ " + BnFormat.toBnFixed2(avgGhaRate), false));
            sums.add(new MemoTools.SummaryLine("সর্বমোট দাম:", "৳ " + BnFormat.toBnFixed2(finalGrandTotal), true));
            Bitmap bmp = MemoTools.renderMemoBitmap(
                    ctx,
                    "কাঁচা-পাকা সুপারি হিসাব রসিদ",
                    BnFormat.formatBnDateTimeNow() + " • নিয়ম: " + BnFormat.toBnNum(ghaRule) + " ঘা = ১ কুড়ি",
                    new String[]{"নং", "পরিমাণ", "দর (কুড়ি / ঘা)", "মোট টাকা"},
                    rows,
                    sums
            );
            host.showMemoPreview(bmp, "kacha_supari_" + System.currentTimeMillis() + ".jpg");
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
            html.append("<h2 style='text-align:center;color:#059669;'>কাঁচা-পাকা সুপারি হিসাব রসিদ</h2>");
            html.append("<p style='text-align:center;color:#555;'>").append(BnFormat.formatBnDateTimeNow())
                    .append(" | নিয়ম: ").append(BnFormat.toBnNum(ghaRule)).append(" ঘা = ১ কুড়ি</p>");
            html.append("<table style='width:100%;border-collapse:collapse;font-size:14px;' border='1' cellpadding='6'>");
            html.append("<tr style='background:#f1f5f9;'><th>নং</th><th>পরিমাণ</th><th>দর</th><th>মোট টাকা</th></tr>");
            for (int i = 0; i < items.size(); i++) {
                KachaItem it = items.get(i);
                html.append("<tr><td>").append(BnFormat.toBnNum(i + 1)).append("</td><td>").append(it.qtyString)
                        .append("</td><td>৳ ").append(BnFormat.toBnNum(it.rate)).append("</td><td style='text-align:right;'>৳ ")
                        .append(BnFormat.toBnFixed2(it.totalPrice)).append("</td></tr>");
            }
            html.append("</table><h3>সর্বমোট সুপারি: ").append(finalQtyText)
                    .append("<br/>সর্বমোট দাম: ৳ ").append(BnFormat.toBnFixed2(finalGrandTotal))
                    .append("</h3><p style='text-align:center;color:#777;'>Created by Rahat Sharif</p></body></html>");
            MemoTools.printHtml(ctx, "কাঁচা-পাকা সুপারি রসিদ", html.toString());
        });

        TextView btnSave = UiKit.pillButton(ctx, "💾 সেভ করুন", UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_DEEP, UiKit.PRIMARY_BORDER, 10);
        btnSave.setOnClickListener(v -> host.saveKachaHistory(items, ghaRule, BnFormat.toBnFixed2(finalGrandTotal)));

        r2.addView(btnPrint, lpHalf);
        r2.addView(btnSave, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        exportRow.addView(r2, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    private void buildRateTab() {
        Context ctx = getContext();

        LinearLayout ruleBar = UiKit.ruleDropdownBar(ctx, "হিসাবের নিয়ম:", GHA_LABELS, GHA_VALUES, rateCheckRule, val -> rateCheckRule = val);
        LayoutParams lpBar = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpBar.bottomMargin = UiKit.dp(ctx, 10);
        rateContainer.addView(ruleBar, lpBar);

        TextView hint = UiKit.label(ctx, "ক্রেতা নির্দিষ্ট পরিমাণের যে দাম বলেছে তা লিখুন। এক কুড়ির দাম বের হয়ে যাবে।", 12.5f, UiKit.TEXT_MUTED, false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, 0, 0, UiKit.dp(ctx, 12));
        rateContainer.addView(hint);

        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(HORIZONTAL);
        findKuri = UiKit.bnNumberInput(ctx, "০", false);
        findGha = UiKit.bnNumberInput(ctx, "০", false);
        findTi = UiKit.bnNumberInput(ctx, "০", false);
        int gap = UiKit.dp(ctx, 8);
        LayoutParams lp1 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = gap;
        LayoutParams lp2 = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lp2.rightMargin = gap;
        grid.addView(UiKit.labeledInputBox(ctx, "কুড়ি", findKuri), lp1);
        grid.addView(UiKit.labeledInputBox(ctx, "ঘা", findGha), lp2);
        grid.addView(UiKit.labeledInputBox(ctx, "টি (পিস)", findTi), new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LayoutParams lpG = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpG.bottomMargin = UiKit.dp(ctx, 12);
        rateContainer.addView(grid, lpG);

        findPrice = UiKit.bnNumberInput(ctx, "০", true);
        rateContainer.addView(UiKit.labeledInputBox(ctx, "উক্ত পরিমাণের দাম (৳)", findPrice));

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(HORIZONTAL);
        TextView btnClear = UiKit.pillButton(ctx, "ক্লিয়ার", UiKit.BG_SLATE, UiKit.TEXT_BODY, UiKit.BORDER, 12);
        btnClear.setOnClickListener(v -> {
            findKuri.setText("");
            findGha.setText("");
            findTi.setText("");
            findPrice.setText("");
            rateResultBox.removeAllViews();
            rateResultBox.setVisibility(GONE);
        });
        TextView btnCalc = UiKit.primaryButton(ctx, "দর যাচাই করুন");
        btnCalc.setOnClickListener(v -> handleCalculateRate());

        LayoutParams lpC = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        lpC.rightMargin = gap;
        actions.addView(btnClear, lpC);
        actions.addView(btnCalc, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 2f));
        LayoutParams lpA = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpA.topMargin = UiKit.dp(ctx, 12);
        rateContainer.addView(actions, lpA);

        rateResultBox = new LinearLayout(ctx);
        rateResultBox.setOrientation(VERTICAL);
        rateResultBox.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.5f, 14));
        rateResultBox.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14));
        rateResultBox.setVisibility(GONE);
        LayoutParams lpRes = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpRes.topMargin = UiKit.dp(ctx, 14);
        rateContainer.addView(rateResultBox, lpRes);
    }

    private void handleCalculateRate() {
        double kuri = BnFormat.parseBnFloat(findKuri.getText().toString());
        double gha = BnFormat.parseBnFloat(findGha.getText().toString());
        double ti = BnFormat.parseBnFloat(findTi.getText().toString());
        double totalPrice = BnFormat.parseBnFloat(findPrice.getText().toString());

        long tiPerKuri = (long) rateCheckRule * TI_PER_GHA;
        long totalTi = Math.round(kuri * tiPerKuri + gha * TI_PER_GHA + ti);
        if (totalTi <= 0 || totalPrice <= 0) {
            host.showToast("⚠️ সঠিক পরিমাণ এবং মোট দাম লিখুন");
            return;
        }

        double totalKuri = (double) totalTi / tiPerKuri;
        double pricePerKuri = totalPrice / totalKuri;
        double pricePerGha = pricePerKuri / rateCheckRule;
        BnFormat.KachaQtyResult qtyInfo = BnFormat.formatKachaItemQty(kuri, gha, ti, rateCheckRule, TI_PER_GHA);

        Context ctx = getContext();
        rateResultBox.removeAllViews();
        rateResultBox.setVisibility(VISIBLE);
        rateResultBox.addView(UiKit.label(ctx, "পরিমাণ: " + qtyInfo.displayString + " (মোট দাম: ৳ " + BnFormat.toBnNum(totalPrice) + ")", 13f, UiKit.TEXT_BODY, false));
        rateResultBox.addView(UiKit.summaryRow(ctx, "১ কুড়ির দাম:", BnFormat.toBnNum(Math.round(pricePerKuri)) + " ৳", true, UiKit.DANGER));
        rateResultBox.addView(UiKit.divider(ctx));
        rateResultBox.addView(UiKit.summaryRow(ctx, "১ ঘার দাম:", BnFormat.toBnFixed2(pricePerGha) + " ৳", false, UiKit.PRIMARY_DEEP));

        TextView btnAddMain = UiKit.primaryButton(ctx, "➕ কাঁচা-পাকা মূল হিসাব তালিকায় যোগ করুন");
        LayoutParams lpBtn = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpBtn.topMargin = UiKit.dp(ctx, 12);
        btnAddMain.setOnClickListener(v -> {
            KachaItem item = new KachaItem();
            item.kuri = kuri;
            item.gha = gha;
            item.ti = ti;
            item.totalTi = totalTi;
            item.totalKuri = totalKuri;
            item.rate = Math.round(pricePerKuri * 100.0) / 100.0;
            item.ghaRate = pricePerGha;
            item.totalPrice = totalPrice;
            item.qtyString = qtyInfo.displayString;
            List<KachaItem> list = new ArrayList<>(host.getKachaItems());
            list.add(item);
            host.setKachaItems(list);
            host.setKachaRule(rateCheckRule);
            host.showToast("✅ মূল হিসাব তালিকায় যোগ করা হয়েছে");
            switchSubtab("main");
            refreshView();
        });
        rateResultBox.addView(btnAddMain, lpBtn);

        if (host.isKroyKhataEnabled()) {
            TextView btnKroy = UiKit.pillButton(ctx, "🛒 এই হিসাবটি দৈনিক ক্রয় খাতায় জমা করুন", Color.WHITE, UiKit.PRIMARY_DEEP, UiKit.PRIMARY_BORDER, 12);
            LayoutParams lpK = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lpK.topMargin = UiKit.dp(ctx, 8);
            btnKroy.setOnClickListener(v -> {
                PendingKroyItem p = new PendingKroyItem();
                p.type = "kacha";
                p.qtyText = qtyInfo.displayString;
                p.kuri = totalKuri;
                p.rule = rateCheckRule;
                p.ruleText = BnFormat.toBnNum(rateCheckRule) + " ঘা = ১ কুড়ি";
                p.rate = Math.round(pricePerKuri);
                p.rateText = "দর: ৳ " + BnFormat.toBnNum(Math.round(pricePerKuri)) + " / কুড়ি";
                p.totalPrice = totalPrice;
                host.openKroyAddModal(p);
            });
            rateResultBox.addView(btnKroy, lpK);
        }
    }
}
