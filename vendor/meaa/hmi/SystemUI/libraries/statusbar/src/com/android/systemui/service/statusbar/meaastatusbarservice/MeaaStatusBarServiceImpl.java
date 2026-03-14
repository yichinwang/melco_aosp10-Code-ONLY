/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.Icon;
import android.widget.RemoteViews;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;

import java.util.Locale;

/**
 * Created by artur.menchenko@globallogic.com on 07.10.19.
 */
@SuppressWarnings("FieldCanBeLocal")
public final class MeaaStatusBarServiceImpl extends IMeaaStatusBarService.Stub {

    private static final String LOG_TAG = MeaaStatusBarServiceImpl.class.getSimpleName();

    private StatusBarShortcutsController mStatusBarShortcutsController;
    private InfoAreaDynamicContentController mInfoAreaDynamicContentController;
    private final TempInfoResolver mTempInfoResolver;
    private String mLocale = Locale.getDefault().getLanguage();
    private int mCurrentUIMode;

    MeaaStatusBarServiceImpl(Context c) {
        PlatformServicesManager platformServicesManager =
                SysUiServiceProvider.getComponent(c, PlatformServicesManager.class);
        if (platformServicesManager == null) {
            platformServicesManager = new PlatformServicesManager(c);
            GLog.d(LOG_TAG, "platformServicesManager is null, new instance="
                    + platformServicesManager);
        }
        mStatusBarShortcutsController = new StatusBarShortcutsController(c, platformServicesManager);
        mInfoAreaDynamicContentController = new InfoAreaDynamicContentController(c);
        mTempInfoResolver =  new TempInfoResolver(c, mStatusBarShortcutsController,
                mInfoAreaDynamicContentController, platformServicesManager);
        mCurrentUIMode = c.getResources().getConfiguration().uiMode;
    }

    @Override
    public boolean registerStatusBarDynamicContentListener(IStatusBarDynamicContentListener l) {
        return mInfoAreaDynamicContentController.registerStatusBarDynamicContentListener(l);
    }

    @Override
    public boolean unregisterStatusBarDynamicContentListener(IStatusBarDynamicContentListener l) {
        return mInfoAreaDynamicContentController.unregisterStatusBarDynamicContentListener(l);
    }

    @Override
    public void addInfoAreaView(RemoteViews view, int priority, String uniqueKey) {
        mInfoAreaDynamicContentController.setContentFromStatusBarSupport(view, priority, uniqueKey);
    }

    @Override
    public void removeInfoAreaView(String uniqueKey) {
        mInfoAreaDynamicContentController.removeContent(uniqueKey);
    }

    @Override
    public void addShortcut(StatusBarShortcut s) {
        mStatusBarShortcutsController.addShortcut(s);
    }

    @Override
    public void setShortcutView(RemoteViews rv, StatusBarShortcut s) {
        mStatusBarShortcutsController.setShortcutView(rv, s);
    }

    @Override
    public void removeShortcut(StatusBarShortcut s) {
        mStatusBarShortcutsController.removeShortcut(s);
    }

    @Override
    public void setDefaultShortcutIcon(StatusBarShortcut s) {
        mStatusBarShortcutsController.setDefaultShortcutIcon(s);
    }

    @Override
    public void subscribeShortcutsCallbacks(IShortcutsCallbacks c) {
        mStatusBarShortcutsController.subscribeShortcutsCallbacks(c);
    }

    @Override
    public void unsubscribeShortcutsCallbacks(IShortcutsCallbacks c) {
        mStatusBarShortcutsController.unsubscribeShortcutsCallbacks(c);
    }

    @Override
    public int addInfoAreaNotification(RemoteViews dynamicContentRv, int priority) {
        return mInfoAreaDynamicContentController.setContentFromSPA(dynamicContentRv, priority);
    }

    @Override
    public boolean updateInfoAreaNotification(int id, RemoteViews rv, int priority) {
        return mInfoAreaDynamicContentController.updateDynamicContent(id, rv, priority);
    }

    @Override
    public boolean removeInfoAreaNotification(int id) {
        return mInfoAreaDynamicContentController.removeDynamicContent(id);
    }

    @Override
    public void dynamicContentClicked() {
        mInfoAreaDynamicContentController.dynamicContentClicked();
    }

    @Override
    public void registerInfoAreaListener(IInfoAreaListener l) {
        mInfoAreaDynamicContentController.registerInfoAreaListener(l);
    }

    @Override
    public void unregisterInfoAreaListener(IInfoAreaListener l) {
        mInfoAreaDynamicContentController.unregisterInfoAreaListener(l);
    }

    @Override
    public void onShortcutClicked(StatusBarShortcut s) {
        mStatusBarShortcutsController.onShortcutClicked(s);
    }

    @Override
    public void onShortcutUnFavorited(StatusBarShortcut s) {
        mStatusBarShortcutsController.onShortcutRemoveFavorite(s);
    }

    @Override
    public void onShortcutFavorited(int position, StatusBarShortcut s) {
        mStatusBarShortcutsController.onShortcutSetFavorite(position, s);
    }

    @Override
    public void setShortcutIcon(int shortcut, Icon expandedIcon, Icon favoritesIcon, boolean isPersistent) {
        mStatusBarShortcutsController.setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);
    }

    @Override
    public void setShortcutText(int shortcut, String text, boolean isPersistent) {
        mStatusBarShortcutsController.setShortcutText(shortcut, text, isPersistent);
    }

    @Override
    public void setShortcutIconAvailability(int shortcut, boolean isEnabled) {
       mStatusBarShortcutsController.setShortcutIconAvailability(shortcut, isEnabled);
    }

    @Override
    public void updateOutsideTemperature(String value) {
        mTempInfoResolver.updateTemperature(value);
    }

    @Override
    public void loadShortcuts() {
        GLog.d(LOG_TAG, "loadShortcuts()");
        mStatusBarShortcutsController.reloadShortcuts();
    }

    void onConfigChanged(Configuration newConfig) {
        boolean isLanguageChanged = !mLocale.equals(Locale.getDefault().getLanguage());
        int newUIMode = newConfig.uiMode;
        GLog.d(LOG_TAG, "onConfigurationChanged(): newUIMode = " + newUIMode);
        boolean uiModeChanged = newUIMode != mCurrentUIMode;
        if (uiModeChanged) {
            GLog.d(LOG_TAG, "newUIMode != mCurrentUIMode");
            mCurrentUIMode = newUIMode;
        }
        if (isLanguageChanged || uiModeChanged) {
            GLog.d(LOG_TAG, "onLanguageChanged: old locale = " + mLocale +
                    ", new locale = " + Locale.getDefault().getLanguage());
            mLocale = Locale.getDefault().getLanguage();
            mStatusBarShortcutsController.onConfigChanged();
            mTempInfoResolver.onConfigChanged();
        }
    }

    public void onDestroy() {
        if (mStatusBarShortcutsController != null) {
            mStatusBarShortcutsController.onDestroy();
        }
        if (mTempInfoResolver != null) {
            mTempInfoResolver.tearDown();
        }
    }
}
