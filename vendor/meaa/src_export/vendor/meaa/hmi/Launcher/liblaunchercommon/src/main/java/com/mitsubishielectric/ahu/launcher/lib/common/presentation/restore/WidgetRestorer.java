/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore;

import android.content.ComponentName;
import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class WidgetRestorer {
    private static final String TAG = WidgetRestorer.class.getSimpleName();
    private final LauncherServiceProxy mLauncherServiceProxy;

    public WidgetRestorer(LauncherServiceProxy launcherServiceProxy) {
        mLauncherServiceProxy = launcherServiceProxy;
    }

    public int restore(RestorableItem restorableItem) {
        GLog.d(TAG, "restore(); id = " + restorableItem.getId());
        ComponentName componentName = restorableItem.getComponentName();
        Bundle bundle = restorableItem.getBundle();
        bundle.putBoolean(ItemRestorerCommon.EXTRA_SHORTCUT_RECOVERY_MODE, true);
        return mLauncherServiceProxy.allocateIdAndBindWidget(componentName, bundle);
    }
}
