package com.supari.calculator.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.supari.calculator.BuildConfig;
import com.supari.calculator.data.Models.UpdateInfo;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.MemoTools;
import com.supari.calculator.util.UiKit;

public class SettingsDialog extends Dialog {
    private final AppHost host;
    private TextView statusTv;
    private TextView checkBtn;

    public SettingsDialog(Context ctx, AppHost host) {
        super(ctx);
        this.host = host;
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
        outer.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 16), UiKit.dp(ctx, 16), UiKit.dp(ctx, 16));

        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(UiKit.roundedBg(ctx, Color.WHITE, 18));
        box.setPadding(UiKit.dp(ctx, 18), UiKit.dp(ctx, 18), UiKit.dp(ctx, 18), UiKit.dp(ctx, 18));

        // Header
        LinearLayout hdr = new LinearLayout(ctx);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.addView(UiKit.label(ctx, "⚙️ অ্যাপ সেটিংস", 17f, UiKit.TEXT_DARK, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView closeX = UiKit.label(ctx, "✕", 18f, UiKit.TEXT_MUTED, true);
        closeX.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4), UiKit.dp(ctx, 4));
        closeX.setOnClickListener(v -> dismiss());
        hdr.addView(closeX);
        box.addView(hdr);
        box.addView(UiKit.divider(ctx));

        // Card 1: দৈনিক সুপারি ক্রয় খাতা
        LinearLayout card1 = new LinearLayout(ctx);
        card1.setOrientation(LinearLayout.HORIZONTAL);
        card1.setGravity(Gravity.CENTER_VERTICAL);
        card1.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1.2f, 14));
        card1.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12));

        LinearLayout c1Left = new LinearLayout(ctx);
        c1Left.setOrientation(LinearLayout.VERTICAL);
        c1Left.addView(UiKit.label(ctx, "🛒 দৈনিক সুপারি ক্রয় খাতা", 14f, UiKit.TEXT_DARK, true));
        c1Left.addView(UiKit.label(ctx, "ক্রয় চালান ট্র্যাকিং ও দিনশেষের মোট খরচের হিসাব", 11.5f, UiKit.TEXT_MUTED, false));
        card1.addView(c1Left, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Switch swKroy = new Switch(ctx);
        swKroy.setChecked(host.isKroyKhataEnabled());
        swKroy.setOnCheckedChangeListener((buttonView, isChecked) -> host.setKroyKhataEnabled(isChecked));
        card1.addView(swKroy);

        LinearLayout.LayoutParams lpC1 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpC1.topMargin = UiKit.dp(ctx, 6);
        lpC1.bottomMargin = UiKit.dp(ctx, 12);
        box.addView(card1, lpC1);

        // Card 2: App Update & Auto Check
        LinearLayout card2 = new LinearLayout(ctx);
        card2.setOrientation(LinearLayout.VERTICAL);
        card2.setBackground(UiKit.roundedBorder(ctx, UiKit.BG_SOFT, UiKit.BORDER, 1.2f, 14));
        card2.setPadding(UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12), UiKit.dp(ctx, 12));

        LinearLayout verRow = new LinearLayout(ctx);
        verRow.setOrientation(LinearLayout.HORIZONTAL);
        verRow.setGravity(Gravity.CENTER_VERTICAL);
        verRow.addView(UiKit.label(ctx, "✨ অ্যাপ আপডেট (অফলাইন নেটিভ)", 13.5f, UiKit.TEXT_DARK, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView verBadge = UiKit.label(ctx, "v" + BnFormat.toBnNum(BuildConfig.VERSION_NAME), 12f, UiKit.PRIMARY_DEEP, true);
        verBadge.setBackground(UiKit.roundedBorder(ctx, UiKit.PRIMARY_LIGHT, UiKit.PRIMARY_BORDER, 1f, 10));
        verBadge.setPadding(UiKit.dp(ctx, 8), UiKit.dp(ctx, 3), UiKit.dp(ctx, 8), UiKit.dp(ctx, 3));
        verRow.addView(verBadge);
        card2.addView(verRow);

        LinearLayout autoRow = new LinearLayout(ctx);
        autoRow.setOrientation(LinearLayout.HORIZONTAL);
        autoRow.setGravity(Gravity.CENTER_VERTICAL);
        autoRow.setPadding(0, UiKit.dp(ctx, 10), 0, UiKit.dp(ctx, 10));
        autoRow.addView(UiKit.label(ctx, "অটোমেটিক আপডেট চেক করুন", 13f, UiKit.TEXT_BODY, true),
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Switch swAuto = new Switch(ctx);
        swAuto.setChecked(host.isAutoUpdateEnabled());
        swAuto.setOnCheckedChangeListener((b, isChecked) -> host.setAutoUpdateEnabled(isChecked));
        autoRow.addView(swAuto);
        card2.addView(autoRow);

        checkBtn = UiKit.pillButton(ctx, "🔄 আপডেট চেক করুন ও ইনস্টল করুন", Color.WHITE, UiKit.PRIMARY_DARK, UiKit.PRIMARY_DARK, 10);
        checkBtn.setOnClickListener(v -> {
            checkBtn.setText("⏳ আপডেট চেক হচ্ছে...");
            checkBtn.setEnabled(false);
            MemoTools.checkGitHubUpdate(BuildConfig.GITHUB_REPO, BuildConfig.VERSION_NAME, info -> {
                checkBtn.setEnabled(true);
                checkBtn.setText("🔄 আপডেট চেক করুন ও ইনস্টল করুন");
                host.setLatestUpdate(info);
                if (info.hasUpdate) {
                    statusTv.setText("✅ নতুন আপডেট পাওয়া গেছে: v" + BnFormat.toBnNum(info.latestVersion));
                    statusTv.setVisibility(android.view.View.VISIBLE);
                    host.showUpdateDialog(info);
                } else {
                    statusTv.setText("✅ আপনার অ্যাপটি সর্বশেষ ভার্সনে আছে (v" + BnFormat.toBnNum(BuildConfig.VERSION_NAME) + ")");
                    statusTv.setVisibility(android.view.View.VISIBLE);
                }
            });
        });
        card2.addView(checkBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        statusTv = UiKit.label(ctx, "", 12f, UiKit.PRIMARY_DEEP, true);
        statusTv.setGravity(Gravity.CENTER);
        statusTv.setPadding(0, UiKit.dp(ctx, 8), 0, 0);
        statusTv.setVisibility(android.view.View.GONE);
        card2.addView(statusTv);

        LinearLayout.LayoutParams lpC2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpC2.bottomMargin = UiKit.dp(ctx, 12);
        box.addView(card2, lpC2);

        // Tip box
        TextView tip = UiKit.label(ctx, "💡 টিপস: আপনি যদি শুধু কেনা-বেচার সাধারণ হিসাব করতে চান তবে ক্রয় খাতা বন্ধ রাখতে পারেন।", 12f, Color.parseColor("#92400E"), false);
        tip.setBackground(UiKit.roundedBorder(ctx, UiKit.WARNING_BG, UiKit.WARNING_BORDER, 1f, 12));
        tip.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 8), UiKit.dp(ctx, 10), UiKit.dp(ctx, 8));
        LinearLayout.LayoutParams lpTip = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpTip.bottomMargin = UiKit.dp(ctx, 14);
        box.addView(tip, lpTip);

        TextView okBtn = UiKit.primaryButton(ctx, "ঠিক আছে");
        okBtn.setOnClickListener(v -> dismiss());
        box.addView(okBtn, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        outer.addView(box, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(outer);
    }
}
