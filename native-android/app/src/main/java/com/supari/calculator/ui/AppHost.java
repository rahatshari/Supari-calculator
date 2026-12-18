package com.supari.calculator.ui;

import android.graphics.Bitmap;

import com.supari.calculator.data.Models.KachaHistoryRecord;
import com.supari.calculator.data.Models.KachaItem;
import com.supari.calculator.data.Models.KroyEntry;
import com.supari.calculator.data.Models.PendingKroyItem;
import com.supari.calculator.data.Models.ShuknoHistoryRecord;
import com.supari.calculator.data.Models.UpdateInfo;

import java.util.List;
import java.util.Map;

public interface AppHost {
    void navigate(String viewName);
    void showToast(String msg);
    void showConfirm(String title, String message, Runnable onOk);
    void openSettings();
    void openHistory();
    void openKroyAddModal(PendingKroyItem item);
    void showMemoPreview(Bitmap bitmap, String fileName);

    boolean isKroyKhataEnabled();
    void setKroyKhataEnabled(boolean enabled);
    boolean isAutoUpdateEnabled();
    void setAutoUpdateEnabled(boolean enabled);

    UpdateInfo getLatestUpdate();
    void setLatestUpdate(UpdateInfo info);
    void showUpdateDialog(UpdateInfo info);

    // Kacha state
    List<KachaItem> getKachaItems();
    void setKachaItems(List<KachaItem> items);
    int getKachaRule();
    void setKachaRule(int rule);
    void saveKachaHistory(List<KachaItem> items, int rule, String grandTotal);

    // Shukno state
    List<Double> getShuknoBags();
    void setShuknoBags(List<Double> bags);
    int getShuknoRule();
    void setShuknoRule(int rule);
    String getShuknoRate();
    void setShuknoRate(String rate);
    double getShuknoEmptyKg();
    void setShuknoEmptyKg(double kg);
    void saveShuknoHistory(List<Double> bags, int rule, String rate, double emptyKg, String totalPrice);

    // Kroy Khata state
    String getActiveKroyDate();
    void setActiveKroyDate(String dateStr);
    Map<String, List<KroyEntry>> getKroyDb();
    void persistKroyDb();

    // History lists
    List<KachaHistoryRecord> getKachaHistory();
    List<ShuknoHistoryRecord> getShuknoHistory();
    void loadKachaHistoryRecord(KachaHistoryRecord rec);
    void deleteKachaHistoryRecord(long id);
    void loadShuknoHistoryRecord(ShuknoHistoryRecord rec);
    void deleteShuknoHistoryRecord(long id);
    void loadKroyDate(String dateStr);
    void deleteKroyDate(String dateStr);
}
