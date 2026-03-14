/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.support;

import android.app.Service;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import android.os.IBinder;
import androidx.annotation.Nullable;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.android.systemui.SystemUIApplication;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.IPrivacyCallback;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemBarsController;
import com.mitsubishielectric.ahu.hmi.support.systemui.ISystemBarsReadyListener;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class SystemBarsService extends Service implements MeaaSystemBars.OnSystemBarsReadyListener {

    private static final String TAG = SystemBarsService.class.getSimpleName();
    private final RemoteCallbackList<ISystemBarsReadyListener> mSystemBarsReadyListeners
            = new RemoteCallbackList<>();

    private final Consumer<ISystemBarsReadyListener> mNotifyNavBarReady  = (l) -> {
        try {
            l.onNavBarReady();
        } catch (RemoteException e) {
            GLog.d(TAG, "NotifyNavBarReady failed");
        }
    };
    private final Consumer<ISystemBarsReadyListener> mNotifyStatusBarReady  = (l) -> {
        try {
            l.onStatusBarReady();
        } catch (RemoteException e) {
            GLog.d(TAG, "NotifyStatusBarReady failed");
        }
    };

    private MeaaSystemBars mMeaaSystemBars;
    private boolean mIsNavBarReady;
    private boolean mIsStatusBarReady;

    @Override
    public void onCreate() {
        GLog.d(TAG, "onCreate:");
        super.onCreate();
        ((SystemUIApplication) getApplication()).startServicesIfNeeded();

        if (ensureSystemBarsNotNull()) {
            mMeaaSystemBars.setOnSystemBarsReadyListener(this);
        }
        GLog.d(TAG, "onCreate: mMeaaSystemBars = " + mMeaaSystemBars);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        GLog.d(TAG, "onStartCommand: flags = " + flags);
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(TAG, "onConfigurationChanged: " + newConfig);
        super.onConfigurationChanged(newConfig);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        GLog.d(TAG, "onBind: " + intent);
        return mBinder;
    }

    private void notifySystemBarsReady(Consumer<ISystemBarsReadyListener> consumer) {
        GLog.d(TAG, "notifySystemBarsReady()");
        int i = mSystemBarsReadyListeners.beginBroadcast();
        while (i > 0) {
            i--;
            consumer.accept(mSystemBarsReadyListeners.getBroadcastItem(i));
        }
        mSystemBarsReadyListeners.finishBroadcast();
    }

    private final ISystemBarsController.Stub mBinder = new ISystemBarsController.Stub() {

        @Override
        public void subscribeSystemBarsReadyListener(ISystemBarsReadyListener l) {
            synchronized (mSystemBarsReadyListeners) {
                mSystemBarsReadyListeners.register(l);
                if (mIsNavBarReady) {
                    mNotifyNavBarReady.accept(l);
                }
                if (mIsStatusBarReady) {
                    mNotifyStatusBarReady.accept(l);
                }
            }
        }

        @Override
        public void unsubscribeSystemBarsReadyListener(ISystemBarsReadyListener l) {
            mSystemBarsReadyListeners.unregister(l);
        }

        @Override
        public void updateItemIcon(String item, Icon icon, String label, String pkgToLaunch,
                                   String callingAppName) {
            GLog.d(TAG, String.format(Locale.US, "updateItemIcon(%s, %s, %s, %s, %s)",
                    item, icon, label, pkgToLaunch, callingAppName));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "updateItemIcon: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.updateItemIcon(item, icon, label, pkgToLaunch, callingAppName);
        }

        @Override
        public void updateItemIconByRes(String item, String resName, String packageName,
                                        String packageNameToLaunch, String label, String colorResName,
                                        String callingAppName) {
            GLog.d(TAG, String.format(Locale.US,
                    "updateItemIconByRes(%s, %s, %s, %s, %s, %s, %s)",
                    item, resName, packageName, packageNameToLaunch, label, colorResName,
                    callingAppName));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "updateItemIconByRes: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.updateItemIconByRes(item, resName, packageName, packageNameToLaunch,
                    label, colorResName, callingAppName);
        }

        @Override
        public void updateItemView(String item, @Nullable RemoteViews remoteViews,
                                   String callingAppName) {
            GLog.d(TAG, String.format(Locale.US, "updateItemView(%s, %s, %s)",
                    item, remoteViews, callingAppName));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "updateItemView: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.updateItemView(item, remoteViews, callingAppName);
        }

        @Override
        public String getItemPosition(String item) {
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "getItemPosition: rejected, mMeaaSystemBars = null");
                return null;
            }
            String result = mMeaaSystemBars.getItemPosition(item);
            GLog.d(TAG, String.format(Locale.US, "getItemPosition(%s) => %s", item, result));
            return result;
        }

        @Override
        public void setCaretState(String item, int state) {
            GLog.d(TAG, String.format(Locale.US, "setCaretState(%s, %d)", item, state));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "setCaretState: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.setCaretState(item, state);
        }

        @Override
        public void showPrivacyPopupWithType(int type, boolean mode) {
            GLog.d(TAG, String.format(Locale.US, "showPrivacyPopup(): type (%d), mode (%b)",
                    type, mode));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "showPrivacyPopup: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.showPrivacyPopupWithType(type, mode);
        }

        @Override
        public void cancelPrivacyPopup() {
            GLog.i(TAG, "cancelPrivacyPopup()");
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "cancelPrivacyPopup: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.cancelPrivacyPopup();
        }

        @Override
        public void registerPrivacyCallback(IPrivacyCallback callback) {
            GLog.i(TAG, "registerPrivacyCallback " + callback);
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "registerPrivacyCallback: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.registerPrivacyCallback(callback);
        }

        @Override
        public void setShortcutIcon(int shortcut, Icon expandedIcon, Icon favoritesIcon,
                                    boolean isPersistent) {
            GLog.d(TAG, String.format(Locale.US, "setShortcutIcon(%d, %s, %s, %b)",
                    shortcut, expandedIcon, favoritesIcon, isPersistent));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "setShortcutIcon: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);
        }

        @Override
        public void setShortcutText(int shortcut, String text, boolean isPersistent) {
            GLog.d(TAG, String.format(Locale.US,
                    "setShortcutText(%d, %s, %b)", shortcut, text, isPersistent));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "setShortcutText: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.setShortcutText(shortcut, text, isPersistent);
        }

        @Override
        public void setShortcutIconAvailability(int shortcut, boolean isEnabled) {
            GLog.d(TAG, String.format(Locale.US, "setShortcutIconAvailability(%d, %b)",
                    shortcut, isEnabled));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "setShortcutIconAvailability: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.setShortcutIconAvailability(shortcut, isEnabled);
        }

        @Override
        public void setStatusBarStyle(int style, String callingAppName) {
            GLog.d(TAG, String.format(Locale.US, "setStatusBarStyle(%d, %s)",
                    style, callingAppName));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "setStatusBarStyle: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.setStatusBarStyle(style, callingAppName);
        }

        @Override
        public boolean highlightMenuBarItem(String itemPackageName) {
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "highlightMenuBarItem: rejected, mMeaaSystemBars = null");
                return false;
            }
            boolean result = mMeaaSystemBars.highlightMenuBarItem(itemPackageName);

            GLog.d(TAG, String.format(Locale.US, "highlightMenuBarItem(%s) => %b",
                    itemPackageName, result));
            return result;
        }

        @Override
        public boolean removeMenuBarItemHighlighting(String itemPackageName) {
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "removeMenuBarItemHighlighting: rejected, mMeaaSystemBars = null");
                return false;
            }
            boolean result = mMeaaSystemBars.removeMenuBarItemHighlighting(itemPackageName);

            GLog.d(TAG, String.format(Locale.US, "removeMenuBarItemHighlighting(%s) => %b",
                    itemPackageName, result));
            return result;
        }

        @Override
        public void addStatusBarView(String category, String slot, Bundle viewData) {
            GLog.d(TAG, String.format(Locale.US, "addStatusBarView(%s, %s, %s)",
                    category, slot, viewData));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "addStatusBarView: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.addStatusBarView(category, slot, viewData);
        }

        @Override
        public void removeStatusBarView(String category, String slot) {
            GLog.d(TAG, String.format(Locale.US, "removeStatusBarView(%s, %s)",
                    category, slot));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "removeStatusBarView: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.removeStatusBarView(category, slot);
        }

        @Override
        public void addStatusBarTimeView(Bundle viewData, boolean show) {
            GLog.d(TAG, String.format(Locale.US, "addStatusBarTimeView(%s, %b)",
                    viewData, show));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "addStatusBarTimeView: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.addStatusBarTimeView(viewData, show);
        }

        @Override
        public void addInfoAreaView(Bundle viewData, int priority, String uniqueKey) {
            GLog.d(TAG, String.format(Locale.US, "addInfoAreaView(%s, %d, %s)",
                    viewData, priority, uniqueKey));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "addInfoAreaView: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.addInfoAreaView(viewData, priority, uniqueKey);
        }

        @Override
        public void removeInfoAreaView(String uniqueKey) {
            GLog.d(TAG, String.format(Locale.US, "removeInfoAreaView(%s)", uniqueKey));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "removeInfoAreaView: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.removeInfoAreaView(uniqueKey);
        }

        @Override
        public void updateOutsideTemperature(String value) {
            GLog.d(TAG, String.format(Locale.US, "updateOutsideTemperature(%s)", value));
            boolean isReady = ensureSystemBarsNotNull();
            if (!isReady) {
                GLog.d(TAG, "updateOutsideTemperature: rejected, mMeaaSystemBars = null");
                return;
            }
            mMeaaSystemBars.updateOutsideTemperature(value);
        }
    };

    private boolean ensureSystemBarsNotNull() {
        if (mMeaaSystemBars == null) {
            GLog.d(TAG, "ensureSystemBarsReady: mMeaaSystemBars = null. Try to retrieve it");
            mMeaaSystemBars = ((SystemUIApplication) getApplication())
                    .getComponent(MeaaSystemBars.class);
        }
        return mMeaaSystemBars != null;
    }

    @Override
    public void onNavBarReady() {
        synchronized (mSystemBarsReadyListeners) {
            notifySystemBarsReady(mNotifyNavBarReady);
            if (mIsStatusBarReady) {
                mMeaaSystemBars.setOnSystemBarsReadyListener(null);
            }
            mIsNavBarReady = true;
        }
    }

    @Override
    public void onStatusBarReady() {
        synchronized (mSystemBarsReadyListeners) {
            notifySystemBarsReady(mNotifyStatusBarReady);
            if (mIsNavBarReady) {
                mMeaaSystemBars.setOnSystemBarsReadyListener(null);
            }
            mIsStatusBarReady = true;
        }
    }
}
