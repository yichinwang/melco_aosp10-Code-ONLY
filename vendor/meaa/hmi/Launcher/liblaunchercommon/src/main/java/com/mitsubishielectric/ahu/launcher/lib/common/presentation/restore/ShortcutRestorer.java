/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

import android.content.ComponentName;
import android.os.Bundle;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager.EXTRA_SHORTCUT_EDIT_MODE;
import static com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager.EXTRA_SHORTCUT_EXTERNAL_UPDATE;
import static com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager.EXTRA_SHORTCUT_IS_UPDATED;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutRestorer {
    private static final String TAG = ShortcutRestorer.class.getSimpleName();
    private final LauncherServiceProxy mLauncherServiceProxy;

    public ShortcutRestorer(LauncherServiceProxy launcherServiceProxy) {
        mLauncherServiceProxy = launcherServiceProxy;
    }

    public List<Shortcut> restoreShortcuts(Collection<RestorableItem> restorableShortcuts,
                                           List<Shortcut> originalShortcuts) {
        GLog.d(TAG, "restoreShortcuts()");
        List<Shortcut> restoredShortcuts = new ArrayList<>();
        restorableShortcuts.forEach(restorableShortcut -> {
            Optional<Shortcut> originalShortcutOptional = originalShortcuts.stream()
                    .filter(shortcut -> shortcut.getId() == restorableShortcut.getId())
                    .findFirst();
            originalShortcutOptional.ifPresent(shortcut -> {
                Shortcut restoredShortcut = restoreShortcut(restorableShortcut, shortcut);
                restoredShortcuts.add(restoredShortcut);
            });
        });
        return restoredShortcuts;
    }

    public Shortcut restoreShortcut(RestorableItem restorableShortcut,
                                    Shortcut originalShortcut) {
        GLog.d(TAG, "restoreShortcut()");
        ComponentName componentName = restorableShortcut.getComponentName();
        Bundle bundle = restorableShortcut.getBundle();
        bundle.putBoolean(ItemRestorerCommon.EXTRA_SHORTCUT_RECOVERY_MODE, true);
        bundle.putBoolean(EXTRA_SHORTCUT_EDIT_MODE, false);
        bundle.putBoolean(EXTRA_SHORTCUT_IS_UPDATED, false);
        RemoteViews remoteViews = restorableShortcut.getRemoteViews();
        int newId = mLauncherServiceProxy.recoverShortcut(componentName, bundle, remoteViews);
        Shortcut shortcut = new Shortcut(newId, originalShortcut.getPosition(), bundle);
        shortcut.setNeedToUpdateBundle(true);
        return shortcut;
    }
}
