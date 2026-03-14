/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.pm.LauncherApps;
import android.content.pm.ShortcutInfo;
import android.graphics.drawable.Drawable;
import android.os.Process;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public final class AndroidShortcutHelperImpl implements AndroidShortcutHelper {
    private final static String TAG = AndroidShortcutHelperImpl.class.getSimpleName();
    private final LauncherApps mLauncherApps;
    private final Context mContext;

    public AndroidShortcutHelperImpl(Context context, LauncherApps launcherApps) {
        mLauncherApps = launcherApps;
        mContext = context;
    }

    @Override
    public final Drawable loadShortcutIcon(ShortcutInfo shortcutInfo) {
        return mLauncherApps.getShortcutIconDrawable(shortcutInfo,
                mContext.getResources().getDisplayMetrics().densityDpi);
    }

    @Override
    public final void startShortcut(Shortcut shortcut) {
        try {
            mLauncherApps.startShortcut(shortcut.getAndroidShortcutPackage(),
                    shortcut.getAndroidShortcutId(), null, null, Process.myUserHandle());
        } catch (ActivityNotFoundException exception) {
            GLog.w(TAG, "Shortcut is not valid, package"
                    + shortcut.getAndroidShortcutPackage() + " id = " + shortcut.getId());
        }
    }
}
