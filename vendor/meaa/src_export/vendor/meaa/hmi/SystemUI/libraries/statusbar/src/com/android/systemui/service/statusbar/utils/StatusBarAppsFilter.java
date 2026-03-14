/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.utils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class StatusBarAppsFilter {

    private static final String TAG = StatusBarAppsFilter.class.getSimpleName();
    private static final Map<String, StatusBarSupport.StatusBarStyleEnum> mCurrentState = new HashMap<>();

    public static boolean canStatusBarStyleBeChanged(String callingApp) {
        String callingAppName = getAppName(callingApp);

        if (mCurrentState.isEmpty() || mCurrentState.containsKey(callingAppName)) {
            GLog.d(TAG, "mCurrentState.isEmpty or App the same => style can be changed");
            return true;
        } else {
            GLog.d(TAG, "Another app want to change current style");
            return !isCurrentStyleTransparent();
        }
    }

    private static boolean isCurrentStyleTransparent() {
        GLog.d(TAG, "isCurrentStyleTransparent = " + mCurrentState
                .containsValue(StatusBarSupport.StatusBarStyleEnum.THEME_TRANSPARENT));
        return mCurrentState.containsValue(StatusBarSupport.StatusBarStyleEnum.THEME_TRANSPARENT);
    }

    public static void saveCurrentState(String callingApp, int style) {
        GLog.d(TAG, String.format(Locale.US, "saveCurrentState(%s, %d)", callingApp, style));
        mCurrentState.clear();
        String appName = getAppName(callingApp);
        StatusBarSupport.StatusBarStyleEnum styleEnum = StatusBarSupport.StatusBarStyleEnum
                .getStatusBarStyle(style);
        mCurrentState.put(appName, styleEnum);
        GLog.d(TAG, "saved state = " + mCurrentState);
    }

    private static String getAppName(String packageName) {
        int lastSegmentIndexStart = packageName.lastIndexOf(".") + 1;
        return packageName.substring(lastSegmentIndexStart);
    }
}
