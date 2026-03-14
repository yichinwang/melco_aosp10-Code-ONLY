/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutResourceCleaner {
    private static final String TAG = ShortcutResourceCleaner.class.getSimpleName();
    private final LauncherServiceProxy mLauncherServiceProxy;

    public ShortcutResourceCleaner(LauncherServiceProxy launcherServiceProxy) {
        mLauncherServiceProxy = launcherServiceProxy;
    }

    public void clean(Shortcut shortcut) {
        GLog.d(TAG, "clean(); shortcut = " + shortcut);
        clean(shortcut.getId());
    }

    public void clean(int id) {
        GLog.d(TAG, "clean(); id = " + id);
        mLauncherServiceProxy.removeShortcutIdFromSystem(id);
    }
}
