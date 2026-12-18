package com.supari.calculator.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.supari.calculator.data.Models.KachaHistoryRecord;
import com.supari.calculator.data.Models.KroyEntry;
import com.supari.calculator.data.Models.ShuknoHistoryRecord;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.UiKit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class HistoryDialog extends Dialog {
    private final AppHost host;
    private String activeTab;
    private TextView tabKacha, tabShukno, tabKroy;
    private LinearLayout listHolder;

    public HistoryDialog(Context ctx, AppHost host, String initialTab) {
        super(ctx);
        this.host = host;
        this.activeTab = initialTab;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        buildUi();
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
    }

    private void buildUi() {
        Context ctx = getContext();
        LinearLayout outer = new LinearLayout(ctx);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14), UiKit.dp(ctx, 14));

        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(UiKit.roundedBg(ctx, Color.WHITE, 18));
        box.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 16), UiKit.dp(ctx, 16), UiKit.dp(ctx, 16));

        // Header
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.addView(UiKit.label(ctx, "সেভ করা হিসাবের হিস্ট্রি", 16.5f, UiKit.TEXT_DARK, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView closeBtn = UiKit.label(ctx, "✕", 18f, UiKit.TEXT_MUTED, true);
        closeBtn.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));
        closeBtn.setOnClickListener(v -> dismiss());
        hdr.addView(closeBtn);
        box.addView(hdr);
        box.addView(UiKit.divider(ctx));

        // Tabs
        LinearLayout tabs = new LinearLayout(ctx);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setBackground(UiKit.roundedBg(ctx, UiKit.BG_SLATE, 10));
        tabs.setPadding(UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));

        tabKacha = makeTab("কাঁচা-পাকা", "kacha");
        tabShukno = makeTab("শুকনো সুপারি", "shukno");
        tabs.addView(tabKacha, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tabs.addView(tabShukno, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        if (host.isKroyKhataEnabled()) {
            tabKroy = makeTab("ক্রয় খাতা", "kroy");
            tabs.addView(tabKroy, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpT.bottomMargin = UiKit.dp(ctx, 12);
        box.addView(tabs, lpT);

        ScrollView sv = new ScrollView(ctx);
        listHolder = new LinearLayout(ctx);
        listHolder.setOrientation(LinearLayout.VERTICAL);
        sv.addView(listHolder);
        box.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(ctx, 360)));

        outer.addView(box, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(outer);
        renderList();
    }

    private TextView makeTab(String title, String key) {
        Context ctx = getContext();
        TextView tv = UiKit.label(ctx, title, 12.5f, UiKit.TEXT_MUTED, true);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, UiKit.dp(ctx, 8), 0, UiKit.dp(ctx, 8));
        tv.setOnClickListener(v -> {
            activeTab = key;
            renderList();
        });
        return tv;
    }

    private void renderList() {
        Context ctx = getContext();
        styleTab(tabKacha, "kacha".equals(activeTab));
        styleTab(tabShukno, "shukno".equals(activeTab));
        if (tabKroy != null) styleTab(tabKroy, "kroy".equals(activeTab));

        listHolder.removeAllViews();

        if ("kacha".equals(activeTab)) {
            List<KachaHistoryRecord> list = host.getKachaHistory();
            if (list.isEmpty()) {
                addEmpty("📭 কোনো সংরক্ষিত কাঁচা-পাকা হিসাব নেই।");
                return;
            }
            for (KachaHistoryRecord rec : list) {
                addCard(rec.title, rec.date, "সর্বমোট: ৳ " + BnFormat.toBnNum(rec.totalPrice), "লোড",
                        () -> { host.loadKachaHistoryRecord(rec); dismiss(); },
                        () -> { host.deleteKachaHistoryRecord(rec.id); renderList(); });
            }
        } else if ("shukno".equals(activeTab)) {
            List<ShuknoHistoryRecord> list = host.getShuknoHistory();
            if (list.isEmpty()) {
                addEmpty("📭 কোনো সংরক্ষিত শুকনো হিসাব নেই।");
                return;
            }
            for (ShuknoHistoryRecord rec : list) {
                addCard(rec.title, rec.date, "সর্বমোট: ৳ " + BnFormat.toBnNum(rec.totalPrice), "লোড",
                        () -> { host.loadShuknoHistoryRecord(rec); dismiss(); },
                        () -> { host.deleteShuknoHistoryRecord(rec.id); renderList(); });
            }
        } else if ("kroy".equals(activeTab)) {
            Map<String, List<KroyEntry>> db = host.getKroyDb();
            List<String> dates = new ArrayList<>(db.keySet());
            Collections.sort(dates, Collections.reverseOrder());
            boolean any = false;
            for (String d : dates) {
                List<KroyEntry> entries = db.get(d);
                if (entries == null || entries.isEmpty()) continue;
                any = true;
                double tot = 0;
                for (KroyEntry e : entries) tot += e.totalPrice;
                addCard("📅 " + BnFormat.formatBnDate(d),
                        BnFormat.toBnNum(entries.size()) + "টি চালান",
                        "দিনশেষে মোট খরচ: ৳ " + BnFormat.toBnIndian(Math.round(tot)),
                        "খাতা খুলুন",
                        () -> { host.loadKroyDate(d); dismiss(); },
                        () -> { host.deleteKroyDate(d); renderList(); });
            }
            if (!any) addEmpty("🛒 কোনো সংরক্ষিত ক্রয় খাতার হিসাব নেই।");
        }
    }

    private void addEmpty(String msg) {
        Context ctx = getContext();
        TextView tv = UiKit.label(ctx, msg, 13f, UiKit.TEXT_MUTED, false);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 40), UiKit.dp(ctx, 16), UiKit.dp(ctx, 40));
        listHolder.addView(tv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void addCard(String title, String sub, String summary, String loadLabel, Runnable onLoad, Runnable onDelete) {
        Context ctx = getContext();
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1.2f, 12));
        card.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 10), UiKit.dp(ctx, 12), UiKit.dp(ctx, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = UiKit.dp(ctx, 8);
        card.setLayoutParams(lp);

        card.addView(UiKit.label(ctx, title, 14f, UiKit.TEXT_DARK, true));
        card.addView(UiKit.label(ctx, sub, 11.5f, UiKit.TEXT_MUTED, false));
        TextView sum = UiKit.label(ctx, summary, 13.5f, UiKit.PRIMARY_DEEP, true);
        sum.setPadding(0, UiKit.dp(ctx, 4), 0, UiKit.dp(ctx, 8));
        card.addView(sum);

        LinearLayout acts = new LinearLayout(ctx);
        acts.setOrientation(LinearLayout.HORIZONTAL);
        TextView btnLoad = UiKit.pillButton(ctx, "📂 " + loadLabel, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_DEEP, UiKit.PRIMARY_BORDER, 8);
        btnLoad.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 6), UiKit.dp(ctx, 10), UiKit.dp(ctx, 6));
        btnLoad.setOnClickListener(v -> onLoad.run());

        TextView btnDel = UiKit.pillButton(ctx, "🗑️ মুছুন", UiKit.DANGER_BG, UiKit.DANGER, UiKit.DANGER_BORDER, 8);
        btnDel.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 6), UiKit.dp(ctx, 10), UiKit.dp(ctx, 6));
        btnDel.setOnClickListener(v -> onDelete.run());

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp1.rightMargin = UiKit.dp(ctx, 8);
        acts.addView(btnLoad, lp1);
        acts.addView(btnDel, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(acts);

        listHolder.addView(card);
    }

    private void styleTab(TextView tv, boolean active) {
        tv.setBackground(active ? UiKit.roundedBg(getContext(), Color.WHITE, 8) : null);
        tv.setTextColor(active ? UiKit.PRIMARY_DARK : UiKit.TEXT_MUTED);
    }
}
