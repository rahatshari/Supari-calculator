package com.supari.calculator;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.supari.calculator.data.AppStorage;
import com.supari.calculator.data.Models.KachaHistoryRecord;
import com.supari.calculator.data.Models.KachaItem;
import com.supari.calculator.data.Models.KroyEntry;
import com.supari.calculator.data.Models.PendingKroyItem;
import com.supari.calculator.data.Models.ShuknoHistoryRecord;
import com.supari.calculator.data.Models.UpdateInfo;
import com.supari.calculator.ui.AppHost;
import com.supari.calculator.ui.HistoryDialog;
import com.supari.calculator.ui.HomeView;
import com.supari.calculator.ui.KachaPakaView;
import com.supari.calculator.ui.KroyKhataView;
import com.supari.calculator.ui.SettingsDialog;
import com.supari.calculator.ui.ShuknoView;
import com.supari.calculator.util.BnFormat;
import com.supari.calculator.util.MemoTools;
import com.supari.calculator.util.UiKit;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements AppHost {
    private String currentView = "home";
    private boolean kroyKhataEnabled;
    private boolean autoUpdateEnabled;
    private UpdateInfo latestUpdate;

    // App State
    private List<KachaItem> kachaItems;
    private int kachaRule;
    private AppStorage.ShuknoDraft shuknoDraft;
    private String activeKroyDate;
    private Map<String, List<KroyEntry>> kroyDb;
    private List<KachaHistoryRecord> kachaHistory;
    private List<ShuknoHistoryRecord> shuknoHistory;

    // Root UI
    private FrameLayout rootOverlay;
    private TextView headerLeftBtn;
    private TextView headerTitleTv;
    private ScrollView scrollView;
    private FrameLayout contentHolder;
    private TextView toastBanner;

    // Lazy Views (Only HomeView built on cold start for 0ms launch)
    private HomeView homeView;
    private KachaPakaView kachaPakaView;
    private ShuknoView shuknoView;
    private KroyKhataView kroyKhataView;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideToastRunnable = () -> {
        if (toastBanner != null) toastBanner.setVisibility(View.GONE);
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Minimal instant prefs load for Home screen
        kroyKhataEnabled = AppStorage.isKroyKhataEnabled(this);
        autoUpdateEnabled = AppStorage.isAutoUpdateEnabled(this);
        activeKroyDate = BnFormat.getTodayDateStr();

        buildRootShell();
        setContentView(rootOverlay);
        navigate("home");

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!"home".equals(currentView)) {
                    navigate("home");
                } else {
                    finish();
                }
            }
        });

        // Deferred non-blocking update check after instant first paint
        if (autoUpdateEnabled) {
            mainHandler.postDelayed(() -> {
                if (isFinishing()) return;
                MemoTools.checkGitHubUpdate(BuildConfig.GITHUB_REPO, BuildConfig.VERSION_NAME, info -> {
                    latestUpdate = info;
                    if (homeView != null) homeView.refreshState();
                    if (info.hasUpdate && !isFinishing()) {
                        showUpdateDialog(info);
                    }
                });
            }, 2500);
        }
    }

    private void buildRootShell() {
        rootOverlay = new FrameLayout(this);
        rootOverlay.setBackgroundColor(Color.WHITE);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        // Emerald Gradient Header Bar
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setBackground(UiKit.emeraldGradient(this, 0));
        header.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 12));

        headerLeftBtn = UiKit.label(this, "⚙️ সেটিংস", 12.5f, Color.WHITE, true);
        headerLeftBtn.setBackground(UiKit.roundedBorder(this, Color.parseColor("#38FFFFFF"), Color.parseColor("#6BFFFFFF"), 1f, 9));
        headerLeftBtn.setPadding(UiKit.dp(this, 10), UiKit.dp(this, 6), UiKit.dp(this, 10), UiKit.dp(this, 6));
        headerLeftBtn.setOnClickListener(v -> {
            if ("home".equals(currentView)) {
                openSettings();
            } else {
                navigate("home");
            }
        });

        headerTitleTv = UiKit.label(this, "সুপারি হিসাব অ্যাপ", 16.5f, Color.WHITE, true);
        headerTitleTv.setGravity(Gravity.CENTER);
        headerTitleTv.setSingleLine(true);

        TextView historyBtn = UiKit.label(this, "🕒 হিস্ট্রি", 12.5f, Color.WHITE, true);
        historyBtn.setBackground(UiKit.roundedBorder(this, Color.parseColor("#2EFFFFFF"), Color.parseColor("#55FFFFFF"), 1f, 9));
        historyBtn.setPadding(UiKit.dp(this, 10), UiKit.dp(this, 6), UiKit.dp(this, 10), UiKit.dp(this, 6));
        historyBtn.setOnClickListener(v -> openHistory());

        header.addView(headerLeftBtn);
        header.addView(headerTitleTv, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(historyBtn);

        page.addView(header, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // Scrollable Body + Footer
        scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout scrollContent = new LinearLayout(this);
        scrollContent.setOrientation(LinearLayout.VERTICAL);

        contentHolder = new FrameLayout(this);
        scrollContent.addView(contentHolder, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Footer matching Footer.tsx
        TextView footer = UiKit.label(this, "Created by Rahat Sharif", 12f, UiKit.TEXT_MUTED, false);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, UiKit.dp(this, 14), 0, UiKit.dp(this, 18));
        footer.setOnClickListener(v -> MemoTools.openUrl(this, "https://www.facebook.com/rahatsharif504"));
        scrollContent.addView(footer, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        scrollView.addView(scrollContent, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
        page.addView(scrollView, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        rootOverlay.addView(page, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Floating Toast Banner
        toastBanner = UiKit.label(this, "", 13f, Color.WHITE, true);
        toastBanner.setBackground(UiKit.roundedBg(this, Color.parseColor("#E60F172A"), 12));
        toastBanner.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 10), UiKit.dp(this, 16), UiKit.dp(this, 10));
        toastBanner.setGravity(Gravity.CENTER);
        toastBanner.setVisibility(View.GONE);
        FrameLayout.LayoutParams lpToast = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lpToast.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        lpToast.bottomMargin = UiKit.dp(this, 28);
        rootOverlay.addView(toastBanner, lpToast);
    }

    @Override
    public void navigate(String viewName) {
        currentView = viewName;
        contentHolder.removeAllViews();
        scrollView.scrollTo(0, 0);

        switch (viewName) {
            case "kacha-paka":
                headerLeftBtn.setText("← পিছনে");
                headerTitleTv.setText("কাঁচা-পাকা সুপারি হিসাব");
                if (kachaPakaView == null) {
                    kachaPakaView = new KachaPakaView(this, this);
                } else {
                    kachaPakaView.refreshView();
                }
                contentHolder.addView(kachaPakaView);
                break;

            case "shukno":
                headerLeftBtn.setText("← পিছনে");
                headerTitleTv.setText("শুকনো সুপারির হিসাব");
                if (shuknoView == null) {
                    shuknoView = new ShuknoView(this, this);
                } else {
                    shuknoView.refreshView();
                }
                contentHolder.addView(shuknoView);
                break;

            case "kroy-khata":
                headerLeftBtn.setText("← পিছনে");
                headerTitleTv.setText("দৈনিক সুপারি ক্রয় খাতা");
                if (kroyKhataView == null) {
                    kroyKhataView = new KroyKhataView(this, this);
                } else {
                    kroyKhataView.refreshView();
                }
                contentHolder.addView(kroyKhataView);
                break;

            default:
                headerLeftBtn.setText("⚙️ সেটিংস");
                headerTitleTv.setText("সুপারি হিসাব অ্যাপ");
                if (homeView == null) {
                    homeView = new HomeView(this, this);
                } else {
                    homeView.refreshState();
                }
                contentHolder.addView(homeView);
                break;
        }
    }

    @Override
    public void showToast(String msg) {
        toastBanner.setText(msg);
        toastBanner.setVisibility(View.VISIBLE);
        mainHandler.removeCallbacks(hideToastRunnable);
        mainHandler.postDelayed(hideToastRunnable, 2400);
    }

    @Override
    public void showConfirm(String title, String message, Runnable onOk) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("হ্যাঁ, নিশ্চিত", (d, w) -> onOk.run())
                .setNegativeButton("বাতিল", null)
                .show();
    }

    @Override
    public void openSettings() {
        new SettingsDialog(this, this).show();
    }

    @Override
    public void openHistory() {
        String initTab = "kacha";
        if ("shukno".equals(currentView)) initTab = "shukno";
        else if ("kroy-khata".equals(currentView) && kroyKhataEnabled) initTab = "kroy";
        new HistoryDialog(this, this, initTab).show();
    }

    @Override
    public void openKroyAddModal(PendingKroyItem item) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(UiKit.dp(this, 20), UiKit.dp(this, 12), UiKit.dp(this, 20), UiKit.dp(this, 4));
        box.addView(UiKit.label(this, "পরিমাণ: " + item.qtyText + "\nমোট টাকা: ৳ " + BnFormat.toBnIndian(Math.round(item.totalPrice)), 13.5f, UiKit.PRIMARY_DEEP, true));
        EditText sellerEt = UiKit.textInput(this, "বিক্রেতার নাম লিখুন (ঐচ্ছিক)");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = UiKit.dp(this, 10);
        box.addView(sellerEt, lp);

        new AlertDialog.Builder(this)
                .setTitle("🛒 ক্রয় খাতায় জমা করুন")
                .setView(box)
                .setPositiveButton("জমা দিন", (d, w) -> {
                    String seller = sellerEt.getText().toString().trim();
                    KroyEntry e = new KroyEntry();
                    e.id = System.currentTimeMillis();
                    e.time = BnFormat.formatBnTime(new Date());
                    e.seller = seller.isEmpty() ? "সাধারণ বিক্রেতা" : seller;
                    e.type = item.type;
                    e.qtyText = item.qtyText;
                    e.kuri = item.kuri;
                    e.bags = item.bags;
                    e.weightKg = item.weightKg;
                    e.rule = item.rule;
                    e.ruleText = item.ruleText;
                    e.hajarShotokText = item.hajarShotokText;
                    e.rate = item.rate;
                    e.rateText = item.rateText;
                    e.totalPrice = item.totalPrice;

                    Map<String, List<KroyEntry>> db = getKroyDb();
                    String today = BnFormat.getTodayDateStr();
                    if (!db.containsKey(today)) db.put(today, new ArrayList<>());
                    db.get(today).add(e);
                    persistKroyDb();
                    showToast("✅ দৈনিক ক্রয় খাতায় জমা হয়েছে!");
                })
                .setNegativeButton("বাতিল", null)
                .show();
    }

    @Override
    public void showMemoPreview(Bitmap bitmap, String fileName) {
        Dialog dlg = new Dialog(this);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 14), UiKit.dp(this, 14), UiKit.dp(this, 14));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(UiKit.roundedBg(this, Color.WHITE, 16));
        box.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 14), UiKit.dp(this, 14), UiKit.dp(this, 14));

        box.addView(UiKit.label(this, "🖼️ মেমো প্রিভিউ", 16f, UiKit.TEXT_DARK, true));
        ImageView iv = new ImageView(this);
        iv.setImageBitmap(bitmap);
        iv.setAdjustViewBounds(true);
        ScrollView sv = new ScrollView(this);
        sv.addView(iv);
        LinearLayout.LayoutParams lpSv = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(this, 360));
        lpSv.topMargin = UiKit.dp(this, 10);
        lpSv.bottomMargin = UiKit.dp(this, 12);
        box.addView(sv, lpSv);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        TextView btnSave = UiKit.primaryButton(this, "💾 গ্যালারিতে সেভ");
        btnSave.setOnClickListener(v -> {
            String path = MemoTools.saveMemoBitmapAsJpg(this, bitmap, fileName);
            showToast(path != null ? "✅ গ্যালারিতে সেভ হয়েছে!" : "⚠️ সেভ করতে সমস্যা হয়েছে");
            dlg.dismiss();
        });
        TextView btnShare = UiKit.pillButton(this, "📤 শেয়ার", UiKit.BG_SOFT, UiKit.TEXT_DARK, UiKit.BORDER, 12);
        btnShare.setOnClickListener(v -> MemoTools.shareMemoBitmap(this, bitmap, fileName));

        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f);
        lp1.rightMargin = UiKit.dp(this, 8);
        btns.addView(btnSave, lp1);
        btns.addView(btnShare, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(btns);

        TextView btnClose = UiKit.label(this, "বন্ধ করুন", 13f, UiKit.TEXT_MUTED, true);
        btnClose.setGravity(Gravity.CENTER);
        btnClose.setPadding(0, UiKit.dp(this, 10), 0, UiKit.dp(this, 2));
        btnClose.setOnClickListener(v -> dlg.dismiss());
        box.addView(btnClose);

        outer.addView(box);
        dlg.setContentView(outer);
        if (dlg.getWindow() != null) {
            dlg.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dlg.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        }
        dlg.show();
    }

    @Override
    public void showUpdateDialog(UpdateInfo info) {
        new AlertDialog.Builder(this)
                .setTitle("🚀 নতুন আপডেট উপলব্ধ (v" + BnFormat.toBnNum(info.latestVersion) + ")")
                .setMessage("সুপারি হিসাব অ্যাপের নতুন ভার্সন প্রকাশিত হয়েছে। দ্রুততম পারফরম্যান্স ও নতুন ফিচার পেতে এখনই আপডেট ডাউনলোড করুন।")
                .setPositiveButton("📥 ডাউনলোড করুন", (d, w) -> MemoTools.openUrl(this, info.apkUrl != null ? info.apkUrl : info.downloadUrl))
                .setNegativeButton("পরে", null)
                .show();
    }

    // Lazy state getters & persistence
    @Override public boolean isKroyKhataEnabled() { return kroyKhataEnabled; }
    @Override public void setKroyKhataEnabled(boolean enabled) {
        kroyKhataEnabled = enabled;
        AppStorage.setKroyKhataEnabled(this, enabled);
        if (homeView != null) homeView.refreshState();
        if (kachaPakaView != null) kachaPakaView.refreshView();
        if (shuknoView != null) shuknoView.refreshView();
        showToast(enabled ? "✅ দৈনিক সুপারি ক্রয় খাতা চালু করা হয়েছে" : "ℹ️ দৈনিক সুপারি ক্রয় খাতা বন্ধ করা হয়েছে");
    }

    @Override public boolean isAutoUpdateEnabled() { return autoUpdateEnabled; }
    @Override public void setAutoUpdateEnabled(boolean enabled) {
        autoUpdateEnabled = enabled;
        AppStorage.setAutoUpdateEnabled(this, enabled);
    }

    @Override public UpdateInfo getLatestUpdate() { return latestUpdate; }
    @Override public void setLatestUpdate(UpdateInfo info) {
        latestUpdate = info;
        if (homeView != null) homeView.refreshState();
    }

    @Override public List<KachaItem> getKachaItems() {
        if (kachaItems == null) kachaItems = AppStorage.loadKachaDraft(this);
        return kachaItems;
    }
    @Override public void setKachaItems(List<KachaItem> items) {
        kachaItems = items;
        AppStorage.saveKachaDraft(this, items);
    }
    @Override public int getKachaRule() {
        if (kachaRule == 0) kachaRule = AppStorage.loadKachaRule(this);
        return kachaRule;
    }
    @Override public void setKachaRule(int rule) {
        kachaRule = rule;
        AppStorage.saveKachaRule(this, rule);
    }

    @Override public void saveKachaHistory(List<KachaItem> items, int rule, String grandTotal) {
        List<KachaHistoryRecord> list = getKachaHistory();
        KachaHistoryRecord rec = new KachaHistoryRecord();
        rec.id = System.currentTimeMillis();
        rec.title = "কাঁচা-পাকা হিসাব (" + BnFormat.toBnNum(items.size()) + "টি আইটেম)";
        rec.date = BnFormat.formatBnDateTimeNow();
        rec.items = new ArrayList<>(items);
        rec.rule = rule;
        rec.totalPrice = grandTotal;
        list.add(0, rec);
        AppStorage.saveKachaHistory(this, list);
        showToast("💾 হিস্ট্রিতে সেভ করা হয়েছে!");
    }

    private AppStorage.ShuknoDraft ensureShuknoDraft() {
        if (shuknoDraft == null) shuknoDraft = AppStorage.loadShuknoDraft(this);
        return shuknoDraft;
    }
    @Override public List<Double> getShuknoBags() { return ensureShuknoDraft().bags; }
    @Override public void setShuknoBags(List<Double> bags) {
        ensureShuknoDraft().bags = bags;
        AppStorage.saveShuknoDraft(this, shuknoDraft);
    }
    @Override public int getShuknoRule() { return ensureShuknoDraft().rule; }
    @Override public void setShuknoRule(int rule) {
        ensureShuknoDraft().rule = rule;
        AppStorage.saveShuknoDraft(this, shuknoDraft);
    }
    @Override public String getShuknoRate() { return ensureShuknoDraft().rate; }
    @Override public void setShuknoRate(String rate) {
        ensureShuknoDraft().rate = rate;
        AppStorage.saveShuknoDraft(this, shuknoDraft);
    }
    @Override public double getShuknoEmptyKg() { return ensureShuknoDraft().deductedEmptyKg; }
    @Override public void setShuknoEmptyKg(double kg) {
        ensureShuknoDraft().deductedEmptyKg = kg;
        AppStorage.saveShuknoDraft(this, shuknoDraft);
    }

    @Override public void saveShuknoHistory(List<Double> bags, int rule, String rate, double emptyKg, String totalPrice) {
        List<ShuknoHistoryRecord> list = getShuknoHistory();
        ShuknoHistoryRecord rec = new ShuknoHistoryRecord();
        rec.id = System.currentTimeMillis();
        rec.title = "শুকনো সুপারি (" + BnFormat.toBnNum(bags.size()) + " বস্তা)";
        rec.date = BnFormat.formatBnDateTimeNow();
        rec.bags = new ArrayList<>(bags);
        rec.rule = rule;
        rec.pricePerHajar = rate;
        rec.emptyBagKg = emptyKg;
        rec.totalPrice = totalPrice;
        list.add(0, rec);
        AppStorage.saveShuknoHistory(this, list);
        showToast("💾 হিস্ট্রিতে সেভ করা হয়েছে!");
    }

    @Override public String getActiveKroyDate() { return activeKroyDate; }
    @Override public void setActiveKroyDate(String dateStr) { activeKroyDate = dateStr; }
    @Override public Map<String, List<KroyEntry>> getKroyDb() {
        if (kroyDb == null) kroyDb = AppStorage.loadKroyDb(this);
        return kroyDb;
    }
    @Override public void persistKroyDb() {
        if (kroyDb != null) AppStorage.saveKroyDb(this, kroyDb);
    }

    @Override public List<KachaHistoryRecord> getKachaHistory() {
        if (kachaHistory == null) kachaHistory = AppStorage.loadKachaHistory(this);
        return kachaHistory;
    }
    @Override public List<ShuknoHistoryRecord> getShuknoHistory() {
        if (shuknoHistory == null) shuknoHistory = AppStorage.loadShuknoHistory(this);
        return shuknoHistory;
    }

    @Override public void loadKachaHistoryRecord(KachaHistoryRecord rec) {
        setKachaItems(new ArrayList<>(rec.items));
        setKachaRule(rec.rule);
        navigate("kacha-paka");
        showToast("📂 হিস্ট্রি লোড করা হয়েছে");
    }
    @Override public void deleteKachaHistoryRecord(long id) {
        List<KachaHistoryRecord> list = getKachaHistory();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id == id) { list.remove(i); break; }
        }
        AppStorage.saveKachaHistory(this, list);
        showToast("🗑️ হিস্ট্রি মুছে ফেলা হয়েছে");
    }

    @Override public void loadShuknoHistoryRecord(ShuknoHistoryRecord rec) {
        setShuknoBags(new ArrayList<>(rec.bags));
        setShuknoRule(rec.rule);
        setShuknoRate(rec.pricePerHajar);
        setShuknoEmptyKg(rec.emptyBagKg);
        shuknoView = null;
        navigate("shukno");
        showToast("📂 হিস্ট্রি লোড করা হয়েছে");
    }
    @Override public void deleteShuknoHistoryRecord(long id) {
        List<ShuknoHistoryRecord> list = getShuknoHistory();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id == id) { list.remove(i); break; }
        }
        AppStorage.saveShuknoHistory(this, list);
        showToast("🗑️ হিস্ট্রি মুছে ফেলা হয়েছে");
    }

    @Override public void loadKroyDate(String dateStr) {
        setActiveKroyDate(dateStr);
        navigate("kroy-khata");
    }
    @Override public void deleteKroyDate(String dateStr) {
        getKroyDb().remove(dateStr);
        persistKroyDb();
        showToast("🗑️ ক্রয় খাতা মুছে ফেলা হয়েছে");
    }
}
