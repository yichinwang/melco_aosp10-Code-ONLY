/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.support;

import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import androidx.annotation.Nullable;
import android.widget.RemoteViews;

import com.android.systemui.service.navigationbar.NavBar;
import com.android.systemui.service.statusbar.StatusBar;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import com.mitsubishielectric.ahu.hmi.support.systemui.IPrivacyCallback;

import java.util.Locale;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_REMOTE_VIEW;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class MeaaSystemBars {
    private static final String TAG = MeaaSystemBars.class.getSimpleName();

    private StatusBar mStatusBar;
    private NavBar mNavBar;
    private final StatusBarServiceProxy mStatusBarServiceProxy;
    private OnSystemBarsReadyListener mOnSystemBarsReadyListener;

    public MeaaSystemBars(Context context) {
        mStatusBarServiceProxy = new StatusBarServiceProxy(context);
    }

    public final void setStatusBar(StatusBar statusBar) {
        GLog.d(TAG, "setStatusBar = " + statusBar);
        mStatusBar = statusBar;
        if (mOnSystemBarsReadyListener != null) {
            mOnSystemBarsReadyListener.onStatusBarReady();
        }
    }

    public final void setNavBar(NavBar navBar) {
        GLog.d(TAG, "setNavBar = " + navBar);
        mNavBar = navBar;
        if (mOnSystemBarsReadyListener != null) {
            mOnSystemBarsReadyListener.onNavBarReady();
        }
    }

    void setOnSystemBarsReadyListener(OnSystemBarsReadyListener onSystemBarsReadyListener) {
        mOnSystemBarsReadyListener = onSystemBarsReadyListener;
        if (onSystemBarsReadyListener == null) {
            return;
        }
        if (mNavBar != null) {
            mOnSystemBarsReadyListener.onNavBarReady();
        }
        if (mStatusBar != null) {
            mOnSystemBarsReadyListener.onStatusBarReady();
        }
    }

    //NavBar support methods

    final void updateItemIcon(String item, Icon icon, String label, String packageToLaunch,
                              String callingAppName) {
        if (ensureNavBarIsReady()) {
            mNavBar.updateItemIcon(item, icon, label, packageToLaunch, -1, callingAppName,
                    null);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
    }

    final void updateItemIconByRes(String item, String resName, String packageName,
                                   String packageNameToLaunch, String label, String colorResName,
                                   String callingAppName) {
        if (ensureNavBarIsReady()) {
            mNavBar.updateItemIconByRes(item, resName, packageName, packageNameToLaunch, label,
                    colorResName, callingAppName);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
    }

    final void updateItemView(String item, @Nullable RemoteViews remoteViews, String callingAppName) {
        if (ensureNavBarIsReady()) {
            mNavBar.updateItemView(item, remoteViews, callingAppName);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
    }

    final String getItemPosition(String item) {
        String result;
        if (ensureNavBarIsReady()) {
            result = mNavBar.getItemPosition(item);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
            result = null;
        }
        return result;
    }

    final void setCaretState(String item, int state) {
        if (ensureNavBarIsReady()) {
            mNavBar.setCaretState(item, state);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
    }

    final void showPrivacyPopupWithType(int type, boolean mode) {
        if (ensureStatusBarIsReady()) {
            mStatusBar.showPrivacyPopup(type, mode);
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void cancelPrivacyPopup() {
        if (ensureStatusBarIsReady()) {
            mStatusBar.cancelPrivacyPopup();
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void registerPrivacyCallback(IPrivacyCallback callback) {
        if (ensureStatusBarIsReady()) {
            mStatusBar.registerPrivacyCallback(callback);
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void setStatusBarStyle(int style, String callingAppName) {
        if (ensureStatusBarIsReady()) {
            mStatusBar.setStatusBarStyle(style, callingAppName);
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void setShortcutIcon(int shortcut, Icon expandedIcon, Icon favoritesIcon,
                               boolean isPersistent) {
        mStatusBarServiceProxy.setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);
    }

    final void setShortcutText(int shortcut, String text, boolean isPersistent) {
        mStatusBarServiceProxy.setShortcutText(shortcut, text, isPersistent);
    }

    final void setShortcutIconAvailability(int shortcut, boolean isEnabled) {
        mStatusBarServiceProxy.setShortcutIconAvailability(shortcut, isEnabled);
    }

    final boolean highlightMenuBarItem(String itemPackageName) {
        boolean result;
        if (ensureNavBarIsReady()) {
            result = mNavBar.highlightMenuBarItem(itemPackageName);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
            result = false;
        }
        return result;
    }

    final boolean removeMenuBarItemHighlighting(String itemPackageName) {
        boolean result;
        if (ensureNavBarIsReady()) {
            result = mNavBar.removeMenuBarItemHighlighting(itemPackageName);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
            result = false;
        }
        return result;
    }

    public void startIgnoringApplicationsFor(long millis) {
        if (ensureNavBarIsReady()) {
            mNavBar.startIgnoringApplicationsFor(millis);
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
    }

    public void stopIgnoringApplications() {
        if (ensureNavBarIsReady()) {
            mNavBar.stopIgnoringApplications();
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
    }

    public String getLastClickedAppPackageName() {
        String result = null;
        if (ensureNavBarIsReady()) {
            result = mNavBar.getLastClickedAppPackageName();
        } else {
            GLog.d(TAG, "mNavBar is not ready");
        }
        return result;
    }

    final void addStatusBarView(String category, String slot, Bundle viewData) {
        if (ensureStatusBarIsReady()) {
            mStatusBar.addStatusBarView(category, slot, viewData);
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void removeStatusBarView(String category, String slot) {
        if (ensureStatusBarIsReady()) {
            mStatusBar.removeStatusBarView(category, slot);
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void addStatusBarTimeView(Bundle viewData, boolean show) {
        if (ensureStatusBarIsReady()) {
            mStatusBar.addStatusBarTimeView(viewData, show);
        } else {
            GLog.d(TAG, "mStatusBar is not ready");
        }
    }

    final void addInfoAreaView(Bundle viewData, int priority, String uniqueKey) {
        final RemoteViews remoteViews = viewData.getParcelable(EXTRA_REMOTE_VIEW);
        mStatusBarServiceProxy.addInfoAreaView(remoteViews, priority, uniqueKey);
    }

    final void removeInfoAreaView(String uniqueKey) {
        mStatusBarServiceProxy.removeInfoAreaView(uniqueKey);
    }

    final void updateOutsideTemperature(String value) {
        mStatusBarServiceProxy.updateOutsideTemperature(value);
    }

    private boolean ensureNavBarIsReady() {
        return mNavBar != null;
    }

    private boolean ensureStatusBarIsReady() {
        return mStatusBar != null;
    }

    interface OnSystemBarsReadyListener {
        void onNavBarReady();
        void onStatusBarReady();
    }
}
