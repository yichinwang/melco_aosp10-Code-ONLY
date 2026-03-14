/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader;

import android.content.pm.LauncherApps;
import android.content.pm.ShortcutInfo;
import android.os.Process;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Collections;
import java.util.List;

import static android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC;
import static android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST;
import static android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 05.05.2021
 */

public final class AndroidShortcutsReaderImpl implements AndroidShortcutsReader {
    private static final String TAG = AndroidShortcutsReaderImpl.class.getSimpleName();
    private final LauncherApps mLauncherApps;

    public AndroidShortcutsReaderImpl(LauncherApps launcherApps) {
        mLauncherApps = launcherApps;
    }

    @Override
    public List<ShortcutInfo> getShortcutsByIds(List<String> shortcutIds, String packageName) {
        LauncherApps.ShortcutQuery shortcutQuery = new LauncherApps.ShortcutQuery();
        shortcutQuery.setQueryFlags(FLAG_MATCH_DYNAMIC | FLAG_MATCH_MANIFEST | FLAG_MATCH_PINNED);
        shortcutQuery.setShortcutIds(shortcutIds);
        shortcutQuery.setPackage(packageName);
        return mLauncherApps.getShortcuts(shortcutQuery, Process.myUserHandle());
    }

    @Override
    public ShortcutInfo getShortcutById(String shortcutId, String packageName) {
        List<ShortcutInfo> shortcuts = getShortcutsByIds(Collections.singletonList(shortcutId),
                packageName);
        if (shortcuts == null || shortcuts.size() == 0) {
            GLog.d(TAG, "getShortcutById, shortcut was not found id = " + shortcutId +
                    " , packageName = " + packageName);
            return null;
        }
        return shortcuts.get(0);
    }

    @Override
    public List<ShortcutInfo> getDynamicShortcuts(String packageName) {
        GLog.d(TAG, "getDynamicShortcuts");
        return provideShortcuts(packageName, FLAG_MATCH_DYNAMIC);
    }

    @Override
    public List<ShortcutInfo> getStaticShortcuts(String packageName) {
        GLog.d(TAG, "getStaticShortcuts");
        return provideShortcuts(packageName, FLAG_MATCH_MANIFEST);
    }

    @Override
    public List<ShortcutInfo> getPinnedShortcuts(String packageName) {
        GLog.d(TAG, "getPinnedShortcuts");
        return provideShortcuts(packageName, FLAG_MATCH_PINNED);
    }

    @Override
    public List<ShortcutInfo> getAllShortcuts(String packageName) {
        GLog.d(TAG, "getAllShortcuts");
        return provideShortcuts(packageName, FLAG_MATCH_DYNAMIC | FLAG_MATCH_MANIFEST |
                FLAG_MATCH_PINNED);
    }

    private List<ShortcutInfo> provideShortcuts(String packageName, int flag) {
        LauncherApps.ShortcutQuery shortcutQuery = new LauncherApps.ShortcutQuery();
        shortcutQuery.setQueryFlags(flag).setPackage(packageName);
        GLog.d(TAG, "provideShortcuts flag = " + flag + "packageName" + packageName);
        return mLauncherApps.getShortcuts(shortcutQuery, Process.myUserHandle());
    }
}
