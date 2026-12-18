package com.supari.calculator.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.supari.calculator.R;
import com.supari.calculator.data.Models.UpdateInfo;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.UiKit;

public class HomeView extends LinearLayout {
    private final AppHost host;
    private LinearLayout updateBannerHolder;
    private View kroyCard;

    public HomeView(Context ctx, AppHost host) {
        super(ctx);
        this.host = host;
        setOrientation(VERTICAL);
        int pad = UiKit.dp(ctx, 16);
        setPadding(pad, pad, pad, pad);
        buildUi();
    }

    private void buildUi() {
        Context ctx = getContext();

        // Update banner placeholder
        updateBannerHolder = new LinearLayout(ctx);
        updateBannerHolder.setOrientation(VERTICAL);
        addView(updateBannerHolder, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Hero section
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(0, UiKit.dp(ctx, 18), 0, UiKit.dp(ctx, 18));

        ImageView logo = new ImageView(ctx);
        logo.setImageResource(R.drawable.supari_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int logoSize = UiKit.dp(ctx, 84);
        LayoutParams lpLogo = new LayoutParams(logoSize, logoSize);
        lpLogo.bottomMargin = UiKit.dp(ctx, 12);
        hero.addView(logo, lpLogo);

        TextView title = UiKit.label(ctx, "সুপারি হিসাব অ্যাপ", 22f, UiKit.TEXT_DARK, true);
        title.setGravity(Gravity.CENTER);
        hero.addView(title);

        TextView sub = UiKit.label(ctx, "আপনি কোন হিসাবটি করতে চান নিচে নির্বাচন করুন", 13f, UiKit.TEXT_MUTED, false);
        sub.setGravity(Gravity.CENTER);
        LayoutParams lpSub = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lpSub.topMargin = UiKit.dp(ctx, 4);
        hero.addView(sub, lpSub);

        addView(hero, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Module 1: কাঁচা-পাকা সুপারি
        addView(buildModuleCard(
                "🟠",
                Color.parseColor("#FFF7ED"),
                Color.parseColor("#FDBA74"),
                "কাঁচা-পাকা সুপারি হিসাব",
                "কুড়ি, ঘা ও পিস অনুযায়ী হিসাব এবং দর যাচাই",
                false,
                () -> host.navigate("kacha-paka")
        ));

        // Module 2: শুকনো সুপারি
        addView(buildModuleCard(
                "🟤",
                Color.parseColor("#FEF3C7"),
                Color.parseColor("#D97706"),
                "শুকনো সুপারির হিসাব",
                "বস্তা ও মোট ওজন হিসাব এবং খালি বস্তার ওজন বাদ",
                false,
                () -> host.navigate("shukno")
        ));

        // Module 3: দৈনিক সুপারি ক্রয় খাতা (conditional)
        kroyCard = buildModuleCard(
                "🛒",
                UiKit.PRIMARY_LIGHT,
                UiKit.PRIMARY_BORDER,
                "দৈনিক সুপারি ক্রয় খাতা",
                "ক্রয়কৃত সুপারি ট্র্যাকিং, মোট কুড়ি ও দিনশেষের মোট খরচের হিসাব",
                true,
                () -> host.navigate("kroy-khata")
        );
        addView(kroyCard);

        refreshState();
    }

    private LinearLayout buildModuleCard(
            String emoji,
            int iconBg,
            int iconBorder,
            String titleText,
            String descText,
            boolean showNewBadge,
            Runnable onClick
    ) {
        Context ctx = getContext();
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(UiKit.roundedBorder(ctx, Color.WHITE, UiKit.BORDER, 1.5f, 18));
        card.setPadding(UiKit.dp(ctx, 16), UiKit.dp(ctx, 16), UiKit.dp(ctx, 16), UiKit.dp(ctx, 16));
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(v -> onClick.run());

        LayoutParams lpCard = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpCard.bottomMargin = UiKit.dp(ctx, 14);
        card.setLayoutParams(lpCard);

        TextView iconBox = UiKit.label(ctx, emoji, 26f, UiKit.TEXT_DARK, false);
        iconBox.setGravity(Gravity.CENTER);
        iconBox.setBackground(UiKit.roundedBorder(ctx, iconBg, iconBorder, 1.2f, 14));
        int boxSize = UiKit.dp(ctx, 56);
        LayoutParams lpIcon = new LayoutParams(boxSize, boxSize);
        lpIcon.rightMargin = UiKit.dp(ctx, 14);
        card.addView(iconBox, lpIcon);

        LinearLayout info = new LinearLayout(ctx);
        info.setOrientation(VERTICAL);

        LinearLayout titleRow = new LinearLayout(ctx);
        titleRow.setOrientation(HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = UiKit.label(ctx, titleText, 16f, UiKit.TEXT_DARK, true);
        titleRow.addView(title);

        if (showNewBadge) {
            TextView badge = UiKit.label(ctx, "নতুন", 10f, Color.WHITE, true);
            badge.setBackground(UiKit.roundedBg(ctx, UiKit.PRIMARY, 10));
            badge.setPadding(UiKit.dp(ctx, 7), UiKit.dp(ctx, 2), UiKit.dp(ctx, 7), UiKit.dp(ctx, 2));
            LayoutParams lpB = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            lpB.leftMargin = UiKit.dp(ctx, 8);
            titleRow.addView(badge, lpB);
        }

        info.addView(titleRow);

        TextView desc = UiKit.label(ctx, descText, 12.5f, UiKit.TEXT_MUTED, false);
        LayoutParams lpD = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lpD.topMargin = UiKit.dp(ctx, 3);
        info.addView(desc, lpD);

        card.addView(info, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    public void refreshState() {
        kroyCard.setVisibility(host.isKroyKhataEnabled() ? VISIBLE : GONE);
        updateBannerHolder.removeAllViews();
        UpdateInfo info = host.getLatestUpdate();
        if (info != null && info.hasUpdate) {
            Context ctx = getContext();
            LinearLayout banner = new LinearLayout(ctx);
            banner.setOrientation(HORIZONTAL);
            banner.setGravity(Gravity.CENTER_VERTICAL);
            banner.setBackground(UiKit.emeraldGradient(ctx, 16));
            banner.setPadding(UiKit.dp(ctx, 14), UiKit.dp(ctx, 12), UiKit.dp(ctx, 14), UiKit.dp(ctx, 12));
            banner.setOnClickListener(v -> host.showUpdateDialog(info));

            LinearLayout left = new LinearLayout(ctx);
            left.setOrientation(VERTICAL);
            left.addView(UiKit.label(ctx, "✨ নতুন আপডেট উপলব্ধ (v" + BnFormat.toBnNum(info.latestVersion) + ")!", 13.5f, Color.WHITE, true));
            left.addView(UiKit.label(ctx, "নতুন ফিচার পেতে এখনই ডাউনলোড ও আপডেট করুন", 11f, Color.parseColor("#E2FBE8"), false));
            banner.addView(left, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

            TextView btn = UiKit.label(ctx, "আপডেট করুন", 12f, UiKit.PRIMARY_DEEP, true);
            btn.setBackground(UiKit.roundedBg(ctx, Color.WHITE, 8));
            btn.setPadding(UiKit.dp(ctx, 10), UiKit.dp(ctx, 6), UiKit.dp(ctx, 10), UiKit.dp(ctx, 6));
            banner.addView(btn);

            LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = UiKit.dp(ctx, 14);
            updateBannerHolder.addView(banner, lp);
        }
    }
}
