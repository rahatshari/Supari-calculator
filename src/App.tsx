import React, { useState, useEffect, useCallback, useRef, Suspense, lazy } from 'react';
import { App as CapApp } from '@capacitor/app';
import {
  AppView,
  KachaItem,
  KachaHistoryRecord,
  ShuknoHistoryRecord,
  KroyDatabase,
  PendingKroyItem,
} from './types';
import { getTodayDateStr, toBnNum } from './utils/bengali';
import type { RenderMemoResult } from './utils/exportMemo';
import { Header } from './components/Header';
import { Footer } from './components/Footer';
import { Toast } from './components/Toast';
import { HomeView } from './components/HomeView';
import type { AppUpdateInfo } from './config/version';

const KachaPakaView = lazy(() =>
  import('./components/KachaPakaView').then((m) => ({ default: m.KachaPakaView }))
);
const ShuknoView = lazy(() =>
  import('./components/ShuknoView').then((m) => ({ default: m.ShuknoView }))
);
const KroyKhataView = lazy(() =>
  import('./components/KroyKhataView').then((m) => ({ default: m.KroyKhataView }))
);
const ConfirmModal = lazy(() =>
  import('./components/ConfirmModal').then((m) => ({ default: m.ConfirmModal }))
);
const ImagePreviewModal = lazy(() =>
  import('./components/ImagePreviewModal').then((m) => ({ default: m.ImagePreviewModal }))
);
const KroyConfirmModal = lazy(() =>
  import('./components/KroyConfirmModal').then((m) => ({ default: m.KroyConfirmModal }))
);
const IosInstallModal = lazy(() =>
  import('./components/IosInstallModal').then((m) => ({ default: m.IosInstallModal }))
);
const SettingsModal = lazy(() =>
  import('./components/SettingsModal').then((m) => ({ default: m.SettingsModal }))
);
const HistoryDrawer = lazy(() =>
  import('./components/HistoryDrawer').then((m) => ({ default: m.HistoryDrawer }))
);
const UpdateNotificationModal = lazy(() =>
  import('./components/UpdateNotificationModal').then((m) => ({
    default: m.UpdateNotificationModal,
  }))
);

const KACHA_HIST_KEY = 'supari_history_kacha';
const SHUKNO_HIST_KEY = 'supari_history_shukno';
const KROY_KHATA_DB_KEY = 'supari_kroy_khata_db';
const KROY_KHATA_ENABLED_KEY = 'supari_kroy_khata_enabled';
const AUTO_UPDATE_CHECK_KEY = 'supari_auto_update_check_enabled';

interface BeforeInstallPromptEvent extends Event {
  prompt: () => Promise<void>;
  userChoice: Promise<{ outcome: 'accepted' | 'dismissed'; platform: string }>;
}

export const App: React.FC = () => {
  // Navigation
  const [currentView, setCurrentView] = useState<AppView>('home');

  // Feature Toggle: দৈনিক সুপারি ক্রয় খাতা (Default is FALSE / OFF)
  const [kroyKhataEnabled, setKroyKhataEnabled] = useState<boolean>(() => {
    try {
      const saved = localStorage.getItem(KROY_KHATA_ENABLED_KEY);
      return saved === 'true'; // Default is false if null or not 'true'
    } catch {
      return false;
    }
  });

  // Feature Toggle: অটোমেটিক আপডেট চেক (Default is TRUE / ON)
  const [autoUpdateEnabled, setAutoUpdateEnabled] = useState<boolean>(() => {
    try {
      const saved = localStorage.getItem(AUTO_UPDATE_CHECK_KEY);
      return saved !== 'false';
    } catch {
      return true;
    }
  });

  const [isSettingsOpen, setIsSettingsOpen] = useState(false);

  // Kacha State
  const [kachaItems, setKachaItems] = useState<KachaItem[]>(() => {
    try {
      const saved = localStorage.getItem('kacha_draft_items');
      return saved ? JSON.parse(saved) : [];
    } catch {
      return [];
    }
  });

  const [kachaGhaRule, setKachaGhaRule] = useState<number>(() => {
    try {
      const saved = localStorage.getItem('kacha_gha_rule');
      return saved ? parseInt(saved, 10) : 21;
    } catch {
      return 21;
    }
  });

  // Shukno State (read & parse localStorage strictly once on initial mount)
  const [initialShukno] = useState<{
    bags?: number[];
    rule?: number;
    rate?: string;
    deductedEmptyKg?: number;
  }>(() => {
    try {
      const saved = localStorage.getItem('shukno_draft_state');
      if (saved) return JSON.parse(saved);
    } catch {}
    return {};
  });

  const [shuknoBags, setShuknoBags] = useState<number[]>(initialShukno.bags || []);
  const [shuknoBaseRule, setShuknoBaseRule] = useState<number>(initialShukno.rule || 82);
  const [shuknoPricePerHajar, setShuknoPricePerHajar] = useState<string>(initialShukno.rate || '');
  const [shuknoDeductedEmptyKg, setShuknoDeductedEmptyKg] = useState<number>(
    initialShukno.deductedEmptyKg || 0
  );

  // Kroy Khata Database & Active Date
  const [activeKroyDate, setActiveKroyDate] = useState<string>(getTodayDateStr());
  const [kroyDb, setKroyDb] = useState<KroyDatabase>(() => {
    try {
      const saved = localStorage.getItem(KROY_KHATA_DB_KEY);
      return saved ? JSON.parse(saved) : {};
    } catch {
      return {};
    }
  });

  // History State
  const [kachaHistory, setKachaHistory] = useState<KachaHistoryRecord[]>(() => {
    try {
      const saved = localStorage.getItem(KACHA_HIST_KEY);
      return saved ? JSON.parse(saved) : [];
    } catch {
      return [];
    }
  });

  const [shuknoHistory, setShuknoHistory] = useState<ShuknoHistoryRecord[]>(() => {
    try {
      const saved = localStorage.getItem(SHUKNO_HIST_KEY);
      return saved ? JSON.parse(saved) : [];
    } catch {
      return [];
    }
  });

  const [isHistoryOpen, setIsHistoryOpen] = useState(false);

  // Modals & Feedback
  const [toastMessage, setToastMessage] = useState<string | React.ReactNode | null>(null);
  const [toastTimer, setToastTimer] = useState<ReturnType<typeof setTimeout> | null>(null);

  const [confirmModal, setConfirmModal] = useState<{
    isOpen: boolean;
    title: string;
    message: string;
    onOk: () => void;
  }>({
    isOpen: false,
    title: '',
    message: '',
    onOk: () => {},
  });

  const [pendingKroyItem, setPendingKroyItem] = useState<PendingKroyItem | null>(null);
  const [imagePreviewData, setImagePreviewData] = useState<RenderMemoResult | null>(null);
  const [isIosModalOpen, setIsIosModalOpen] = useState(false);
  const [updateInfo, setUpdateInfo] = useState<AppUpdateInfo | null>(null);
  const [isUpdateModalOpen, setIsUpdateModalOpen] = useState(false);

  // PWA Install state
  const [deferredPrompt, setDeferredPrompt] = useState<BeforeInstallPromptEvent | null>(null);
  const [canInstall, setCanInstall] = useState(false);

  // Toast helper
  const showToast = useCallback((msg: string | React.ReactNode) => {
    setToastMessage(msg);
    if (toastTimer) clearTimeout(toastTimer);
    const timer = setTimeout(() => {
      setToastMessage(null);
    }, 3200);
    setToastTimer(timer);
  }, [toastTimer]);

  // Handle Feature Toggle
  const handleToggleKroyKhata = (enabled: boolean) => {
    setKroyKhataEnabled(enabled);
    localStorage.setItem(KROY_KHATA_ENABLED_KEY, String(enabled));
    if (enabled) {
      showToast('✅ দৈনিক সুপারি ক্রয় খাতা সক্রিয় করা হয়েছে');
    } else {
      showToast('ℹ️ দৈনিক সুপারি ক্রয় খাতা বন্ধ করা হয়েছে');
      if (currentView === 'kroy-khata') {
        navigate('home');
      }
    }
  };

  const handleToggleAutoUpdate = (enabled: boolean) => {
    setAutoUpdateEnabled(enabled);
    try {
      localStorage.setItem(AUTO_UPDATE_CHECK_KEY, String(enabled));
    } catch {}
    if (enabled) {
      showToast('✅ অটোমেটিক আপডেট চেক চালু করা হয়েছে');
    } else {
      showToast('ℹ️ অটোমেটিক আপডেট চেক বন্ধ করা হয়েছে');
    }
  };

  // Preload lazy views & common modals in background right after first paint so tapping is 0ms instant
  useEffect(() => {
    const preload = () => {
      import('./components/KachaPakaView');
      import('./components/ShuknoView');
      import('./components/HistoryDrawer');
      import('./components/SettingsModal');
      if (kroyKhataEnabled) {
        import('./components/KroyKhataView');
      }
    };
    const timer = window.setTimeout(preload, 300);
    return () => window.clearTimeout(timer);
  }, [kroyKhataEnabled]);

  // Sync Drafts (skip redundant writes on initial mount; debounce typing-driven shukno state)
  const mountedRef = useRef(false);
  useEffect(() => {
    if (!mountedRef.current) return;
    localStorage.setItem('kacha_draft_items', JSON.stringify(kachaItems));
  }, [kachaItems]);

  useEffect(() => {
    if (!mountedRef.current) return;
    localStorage.setItem('kacha_gha_rule', kachaGhaRule.toString());
  }, [kachaGhaRule]);

  useEffect(() => {
    if (!mountedRef.current) return;
    const t = window.setTimeout(() => {
      localStorage.setItem(
        'shukno_draft_state',
        JSON.stringify({
          bags: shuknoBags,
          rule: shuknoBaseRule,
          rate: shuknoPricePerHajar,
          deductedEmptyKg: shuknoDeductedEmptyKg,
        })
      );
    }, 200);
    return () => window.clearTimeout(t);
  }, [shuknoBags, shuknoBaseRule, shuknoPricePerHajar, shuknoDeductedEmptyKg]);

  useEffect(() => {
    if (!mountedRef.current) return;
    localStorage.setItem(KROY_KHATA_DB_KEY, JSON.stringify(kroyDb));
  }, [kroyDb]);

  useEffect(() => {
    if (!mountedRef.current) return;
    localStorage.setItem(KACHA_HIST_KEY, JSON.stringify(kachaHistory));
  }, [kachaHistory]);

  useEffect(() => {
    if (!mountedRef.current) return;
    localStorage.setItem(SHUKNO_HIST_KEY, JSON.stringify(shuknoHistory));
  }, [shuknoHistory]);

  useEffect(() => {
    mountedRef.current = true;
  }, []);

  // URL Hash & History routing
  const navigate = useCallback((view: AppView, updateHash = true) => {
    if (view === 'kroy-khata' && !kroyKhataEnabled) {
      showToast('ℹ️ দৈনিক সুপারি ক্রয় খাতা বন্ধ আছে, সেটিংস থেকে চালু করুন');
      setCurrentView('home');
      if (updateHash) window.history.pushState({ view: 'home' }, '', '#home');
      return;
    }
    setCurrentView(view);
    if (updateHash) {
      const targetHash = view === 'home' ? '#home' : `#${view}`;
      window.history.pushState({ view }, '', targetHash);
    }
    window.scrollTo(0, 0);
  }, [kroyKhataEnabled, showToast]);

  // Native Android Hardware Back Button Handling (Capacitor)
  useEffect(() => {
    let removeListener: (() => void) | null = null;

    try {
      CapApp.addListener('backButton', () => {
        if (isUpdateModalOpen) {
          setIsUpdateModalOpen(false);
        } else if (imagePreviewData) {
          setImagePreviewData(null);
        } else if (pendingKroyItem) {
          setPendingKroyItem(null);
        } else if (confirmModal.isOpen) {
          setConfirmModal((prev) => ({ ...prev, isOpen: false }));
        } else if (isSettingsOpen) {
          setIsSettingsOpen(false);
        } else if (isHistoryOpen) {
          setIsHistoryOpen(false);
        } else if (isIosModalOpen) {
          setIsIosModalOpen(false);
        } else if (currentView !== 'home') {
          navigate('home');
        } else {
          CapApp.exitApp();
        }
      }).then((handle) => {
        removeListener = () => handle.remove();
      }).catch(() => {});
    } catch {}

    return () => {
      if (removeListener) removeListener();
    };
  }, [
    isUpdateModalOpen,
    imagePreviewData,
    pendingKroyItem,
    confirmModal.isOpen,
    isSettingsOpen,
    isHistoryOpen,
    isIosModalOpen,
    currentView,
    navigate,
  ]);

  // Automatic In-App Update Check (Runs automatically on launch + whenever internet reconnects)
  useEffect(() => {
    const runAutoUpdateCheck = async () => {
      try {
        if (!autoUpdateEnabled) return;
        if (!navigator.onLine) return;
        const { checkForUpdates } = await import('./utils/updateChecker');
        const info = await checkForUpdates();
        if (info.hasUpdate) {
          setUpdateInfo(info);
          setIsUpdateModalOpen(true);
        }
      } catch {
        // Silently ignore if offline
      }
    };

    // Auto-check 1.2s after launch
    const timer = setTimeout(runAutoUpdateCheck, 1200);

    // Auto-check whenever phone reconnects to internet
    window.addEventListener('online', runAutoUpdateCheck);

    return () => {
      clearTimeout(timer);
      window.removeEventListener('online', runAutoUpdateCheck);
    };
  }, [autoUpdateEnabled]);

  // Browser History & Popstate (Swipe back / Browser back button)
  useEffect(() => {
    const handlePopState = (e: PopStateEvent) => {
      if (isUpdateModalOpen) {
        setIsUpdateModalOpen(false);
        return;
      }
      if (imagePreviewData) {
        setImagePreviewData(null);
        return;
      }
      if (pendingKroyItem) {
        setPendingKroyItem(null);
        return;
      }
      if (confirmModal.isOpen) {
        setConfirmModal((prev) => ({ ...prev, isOpen: false }));
        return;
      }
      if (isSettingsOpen) {
        setIsSettingsOpen(false);
        return;
      }
      if (isHistoryOpen) {
        setIsHistoryOpen(false);
        return;
      }

      const stateView = e.state?.view as AppView | undefined;
      const hash = window.location.hash;
      if (stateView) {
        setCurrentView(stateView);
      } else if (hash === '#kacha-paka') {
        setCurrentView('kacha-paka');
      } else if (hash === '#shukno') {
        setCurrentView('shukno');
      } else if (hash === '#kroy-khata' && kroyKhataEnabled) {
        setCurrentView('kroy-khata');
      } else {
        setCurrentView('home');
      }
    };

    window.addEventListener('popstate', handlePopState);
    return () => window.removeEventListener('popstate', handlePopState);
  }, [
    imagePreviewData,
    pendingKroyItem,
    confirmModal.isOpen,
    isSettingsOpen,
    isHistoryOpen,
    kroyKhataEnabled,
  ]);

  // PWA & Connectivity listeners (Disabled inside mobile APK)
  useEffect(() => {
    // Check if running inside installed APK, Capacitor, or Standalone PWA
    const isCapacitorNative =
      Boolean((window as unknown as { Capacitor?: { isNativePlatform?: () => boolean } }).Capacitor?.isNativePlatform?.()) ||
      window.location.protocol === 'capacitor:' ||
      (window.location.hostname === 'localhost' && window.location.port === '');

    const isAndroidApp =
      window.navigator.userAgent.includes('wv') ||
      (document.referrer && document.referrer.includes('android-app://'));

    const isStandalone =
      window.matchMedia('(display-mode: standalone)').matches ||
      ('standalone' in window.navigator && (window.navigator as unknown as { standalone: boolean }).standalone === true);

    const isAlreadyInstalled =
      isCapacitorNative ||
      isAndroidApp ||
      isStandalone ||
      localStorage.getItem('pwa_installed') === 'true';

    // In mobile APK / installed app, NEVER show install prompts
    if (isAlreadyInstalled) {
      setCanInstall(false);
      return;
    }

    setCanInstall(true);

    const handleBeforeInstallPrompt = (e: Event) => {
      if (isAlreadyInstalled) {
        e.preventDefault();
        setCanInstall(false);
        return;
      }
      e.preventDefault();
      setDeferredPrompt(e as BeforeInstallPromptEvent);
      setCanInstall(true);
    };

    const handleAppInstalled = () => {
      setCanInstall(false);
      localStorage.setItem('pwa_installed', 'true');
      setDeferredPrompt(null);
      showToast('🎉 অ্যাপটি সফলভাবে আপনার ডিভাইসে ইনস্টল হয়েছে!');
    };

    const handleOnline = () => showToast('🌐 ইন্টারনেট সংযোগ ফিরে এসেছে');
    const handleOffline = () => showToast('📶 অফলাইন মোড সক্রিয়: নেট ছাড়া হিসাব চলবে');

    window.addEventListener('beforeinstallprompt', handleBeforeInstallPrompt);
    window.addEventListener('appinstalled', handleAppInstalled);
    window.addEventListener('online', handleOnline);
    window.addEventListener('offline', handleOffline);

    // Ensure any stale service workers are cleared to avoid cache lockups
    if ('serviceWorker' in navigator) {
      navigator.serviceWorker.getRegistrations().then((registrations) => {
        for (const registration of registrations) {
          registration.unregister();
        }
      });
    }

    return () => {
      window.removeEventListener('beforeinstallprompt', handleBeforeInstallPrompt);
      window.removeEventListener('appinstalled', handleAppInstalled);
      window.removeEventListener('online', handleOnline);
      window.removeEventListener('offline', handleOffline);
    };
  }, [showToast]);

  const handleInstallClick = async () => {
    if (deferredPrompt) {
      try {
        await deferredPrompt.prompt();
        const { outcome } = await deferredPrompt.userChoice;
        if (outcome === 'accepted') {
          setCanInstall(false);
          localStorage.setItem('pwa_installed', 'true');
          showToast('✅ অ্যাপ ইনস্টল করা হচ্ছে...');
        }
        setDeferredPrompt(null);
      } catch (err) {
        console.warn(err);
      }
    } else {
      const isIos = /iPad|iPhone|iPod/.test(navigator.userAgent) && !('MSStream' in window);
      if (isIos) {
        setIsIosModalOpen(true);
      } else {
        showToast('ℹ️ ব্রাউজারের মেনু (⋮ বা Share) থেকে "Install app" বা "Add to Home screen" চাপুন');
      }
    }
  };

  // History operations
  const handleSaveKachaHistory = (itemsToSave: KachaItem[], rule: number, grandTotal: string) => {
    if (itemsToSave.length === 0) {
      showToast('⚠️ সেভ করার জন্য কোনো হিসাব নেই');
      return;
    }
    const dateOptions: Intl.DateTimeFormatOptions = {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    };
    const dateStr = toBnNum(new Date().toLocaleDateString('bn-BD', dateOptions));

    const record: KachaHistoryRecord = {
      id: Date.now(),
      title: `কাঁচা-পাকা (${toBnNum(kachaHistory.length + 1)})`,
      date: dateStr,
      items: JSON.parse(JSON.stringify(itemsToSave)),
      rule,
      totalPrice: grandTotal,
    };

    setKachaHistory((prev) => [record, ...prev]);
    showToast('💾 হিসাব হিস্ট্রিতে সেভ করা হয়েছে!');
  };

  const handleSaveShuknoHistory = (
    bagsToSave: number[],
    rule: number,
    priceHajar: string,
    emptyBagKg: number,
    totalPrice: string
  ) => {
    if (bagsToSave.length === 0) {
      showToast('⚠️ সেভ করার জন্য কোনো হিসাব নেই');
      return;
    }
    const dateOptions: Intl.DateTimeFormatOptions = {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    };
    const dateStr = toBnNum(new Date().toLocaleDateString('bn-BD', dateOptions));

    const record: ShuknoHistoryRecord = {
      id: Date.now(),
      title: `শুকনো সুপারি (${toBnNum(shuknoHistory.length + 1)})`,
      date: dateStr,
      bags: [...bagsToSave],
      rule,
      pricePerHajar: priceHajar,
      emptyBagKg,
      totalPrice,
    };

    setShuknoHistory((prev) => [record, ...prev]);
    showToast('💾 শুকনো সুপারি হিসাব হিস্ট্রিতে সেভ করা হয়েছে!');
  };

  const handleLoadKacha = (record: KachaHistoryRecord) => {
    setKachaItems(JSON.parse(JSON.stringify(record.items)));
    setKachaGhaRule(record.rule || 21);
    setIsHistoryOpen(false);
    navigate('kacha-paka');
    showToast('✅ কাঁচা-পাকা হিসাব লোড করা হয়েছে');
  };

  const handleDeleteKacha = (id: number) => {
    setConfirmModal({
      isOpen: true,
      title: 'হিসাব মুছুন',
      message: 'আপনি কি নিশ্চিত যে এই হিস্ট্রি রেকর্ডটি মুছে ফেলতে চান?',
      onOk: () => {
        setKachaHistory((prev) => prev.filter((i) => i.id !== id));
        showToast('🗑️ হিসাবটি মুছে ফেলা হয়েছে');
      },
    });
  };

  const handleLoadShukno = (record: ShuknoHistoryRecord) => {
    setShuknoBags([...record.bags]);
    setShuknoBaseRule(record.rule || 82);
    setShuknoPricePerHajar(record.pricePerHajar || '');
    setShuknoDeductedEmptyKg(record.emptyBagKg || 0);
    setIsHistoryOpen(false);
    navigate('shukno');
    showToast('✅ শুকনো সুপারি হিসাব লোড করা হয়েছে');
  };

  const handleDeleteShukno = (id: number) => {
    setConfirmModal({
      isOpen: true,
      title: 'হিসাব মুছুন',
      message: 'আপনি কি নিশ্চিত যে এই হিস্ট্রি রেকর্ডটি মুছে ফেলতে চান?',
      onOk: () => {
        setShuknoHistory((prev) => prev.filter((i) => i.id !== id));
        showToast('🗑️ হিসাবটি মুছে ফেলা হয়েছে');
      },
    });
  };

  const handleLoadKroyDate = (dateStr: string) => {
    if (!kroyKhataEnabled) {
      showToast('ℹ️ দৈনিক সুপারি ক্রয় খাতা বন্ধ আছে, সেটিংস থেকে চালু করুন');
      return;
    }
    setActiveKroyDate(dateStr);
    setIsHistoryOpen(false);
    navigate('kroy-khata');
    showToast(`📅 খাতা লোড করা হয়েছে`);
  };

  const handleDeleteKroyDate = (dateStr: string) => {
    setConfirmModal({
      isOpen: true,
      title: 'খাতা মুছুন',
      message: `${dateStr}-এর সম্পূর্ণ ক্রয় হিসাব কি মুছে ফেলতে চান?`,
      onOk: () => {
        setKroyDb((prev) => {
          const copy = { ...prev };
          delete copy[dateStr];
          return copy;
        });
        showToast('🗑️ ক্রয় খাতা রেকর্ড মুছে ফেলা হয়েছে');
      },
    });
  };

  // Confirm addition to Kroy Khata from modal
  const handleConfirmSaveToKroy = (sellerName: string) => {
    if (!pendingKroyItem) return;
    const today = getTodayDateStr();

    const newEntry = {
      id: Date.now(),
      time: toBnNum(new Date().toLocaleTimeString('bn-BD', { hour: '2-digit', minute: '2-digit' })),
      seller: sellerName || 'সাধারণ বিক্রেতা',
      type: pendingKroyItem.type,
      qtyText: pendingKroyItem.qtyText,
      kuri: pendingKroyItem.kuri || 0,
      bags: pendingKroyItem.bags || 1,
      weightKg: pendingKroyItem.weightKg || 0,
      rule: pendingKroyItem.rule,
      ruleText: pendingKroyItem.ruleText,
      hajarShotokText: pendingKroyItem.hajarShotokText,
      rate: pendingKroyItem.rate,
      rateText: pendingKroyItem.rateText,
      totalPrice: pendingKroyItem.totalPrice,
    };

    setKroyDb((prev) => ({
      ...prev,
      [today]: [...(prev[today] || []), newEntry],
    }));

    setPendingKroyItem(null);
    showToast(
      <span>
        🛒 আজকের ক্রয় খাতায় জমা হয়েছে! (মোট: ৳ {toBnNum(newEntry.totalPrice.toFixed(0))}){' '}
        <button
          onClick={() => navigate('kroy-khata')}
          style={{
            marginLeft: '6px',
            background: '#ffffff',
            color: '#065f46',
            border: 'none',
            padding: '2px 8px',
            borderRadius: '4px',
            fontWeight: 800,
            cursor: 'pointer',
          }}
        >
          খাতা দেখুন ➔
        </button>
      </span>
    );
  };

  return (
    <div className="app-wrapper">
      <Header
        currentView={currentView}
        onNavigate={navigate}
        canInstall={canInstall}
        onInstall={handleInstallClick}
        onOpenHistory={() => setIsHistoryOpen(true)}
        onOpenSettings={() => setIsSettingsOpen(true)}
      />

      {currentView === 'home' && (
        <HomeView
          onNavigate={navigate}
          canInstall={canInstall}
          onInstall={handleInstallClick}
          kroyKhataEnabled={kroyKhataEnabled}
          updateInfo={updateInfo}
          onOpenUpdateModal={() => setIsUpdateModalOpen(true)}
        />
      )}

      <Suspense fallback={<div className="view-panel active" style={{ minHeight: '60vh' }} />}>
        {currentView === 'kacha-paka' && (
          <KachaPakaView
            items={kachaItems}
            setItems={setKachaItems}
            ghaRule={kachaGhaRule}
            setGhaRule={setKachaGhaRule}
            kroyKhataEnabled={kroyKhataEnabled}
            onOpenConfirmModal={(title, msg, onOk) =>
              setConfirmModal({ isOpen: true, title, message: msg, onOk })
            }
            onToast={showToast}
            onSaveHistory={handleSaveKachaHistory}
            onOpenKroyAddModal={(item) => setPendingKroyItem(item)}
            onShowImagePreview={(data) => setImagePreviewData(data)}
            onOpenSettings={() => setIsSettingsOpen(true)}
          />
        )}

        {currentView === 'shukno' && (
          <ShuknoView
            bags={shuknoBags}
            setBags={setShuknoBags}
            baseRule={shuknoBaseRule}
            setBaseRule={setShuknoBaseRule}
            pricePerHajar={shuknoPricePerHajar}
            setPricePerHajar={setShuknoPricePerHajar}
            deductedEmptyKg={shuknoDeductedEmptyKg}
            setDeductedEmptyKg={setShuknoDeductedEmptyKg}
            kroyKhataEnabled={kroyKhataEnabled}
            onOpenConfirmModal={(title, msg, onOk) =>
              setConfirmModal({ isOpen: true, title, message: msg, onOk })
            }
            onToast={showToast}
            onSaveHistory={handleSaveShuknoHistory}
            onOpenKroyAddModal={(item) => setPendingKroyItem(item)}
            onShowImagePreview={(data) => setImagePreviewData(data)}
          />
        )}

        {currentView === 'kroy-khata' && (
          <KroyKhataView
            kroyDb={kroyDb}
            setKroyDb={setKroyDb}
            activeDate={activeKroyDate}
            setActiveDate={setActiveKroyDate}
            onOpenConfirmModal={(title, msg, onOk) =>
              setConfirmModal({ isOpen: true, title, message: msg, onOk })
            }
            onToast={showToast}
            onShowImagePreview={(data) => setImagePreviewData(data)}
          />
        )}
      </Suspense>

      <Footer />

      {/* Global Modals & Notifications */}
      <Toast message={toastMessage} />

      <Suspense fallback={null}>
        {confirmModal.isOpen && (
          <ConfirmModal
            isOpen={confirmModal.isOpen}
            title={confirmModal.title}
            message={confirmModal.message}
            onConfirm={() => {
              confirmModal.onOk();
              setConfirmModal((prev) => ({ ...prev, isOpen: false }));
            }}
            onCancel={() => setConfirmModal((prev) => ({ ...prev, isOpen: false }))}
          />
        )}

        {imagePreviewData && (
          <ImagePreviewModal
            data={imagePreviewData}
            onClose={() => setImagePreviewData(null)}
            onToast={showToast}
          />
        )}

        {pendingKroyItem && (
          <KroyConfirmModal
            pendingItem={pendingKroyItem}
            onConfirm={handleConfirmSaveToKroy}
            onCancel={() => setPendingKroyItem(null)}
          />
        )}

        {isIosModalOpen && (
          <IosInstallModal
            isOpen={isIosModalOpen}
            onClose={() => setIsIosModalOpen(false)}
          />
        )}

        {isSettingsOpen && (
          <SettingsModal
            isOpen={isSettingsOpen}
            onClose={() => setIsSettingsOpen(false)}
            kroyKhataEnabled={kroyKhataEnabled}
            onToggleKroyKhata={handleToggleKroyKhata}
            autoUpdateEnabled={autoUpdateEnabled}
            onToggleAutoUpdate={handleToggleAutoUpdate}
            onShowUpdateModal={(info) => {
              setUpdateInfo(info);
              setIsUpdateModalOpen(true);
            }}
            onToast={showToast}
          />
        )}

        {isUpdateModalOpen && (
          <UpdateNotificationModal
            isOpen={isUpdateModalOpen}
            updateInfo={updateInfo}
            onClose={() => {
              setIsUpdateModalOpen(false);
              if (updateInfo?.latestVersion) {
                sessionStorage.setItem('dismissed_app_update', updateInfo.latestVersion);
              }
            }}
          />
        )}

        {isHistoryOpen && (
          <HistoryDrawer
            isOpen={isHistoryOpen}
            onClose={() => setIsHistoryOpen(false)}
            kachaHistory={kachaHistory}
            shuknoHistory={shuknoHistory}
            kroyDb={kroyDb}
            kroyKhataEnabled={kroyKhataEnabled}
            onLoadKacha={handleLoadKacha}
            onDeleteKacha={handleDeleteKacha}
            onLoadShukno={handleLoadShukno}
            onDeleteShukno={handleDeleteShukno}
            onLoadKroyDate={handleLoadKroyDate}
            onDeleteKroyDate={handleDeleteKroyDate}
            currentView={currentView}
          />
        )}
      </Suspense>
    </div>
  );
};
