/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
/*
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class ShortcutProjectionHelper {
    private static final String TAG = ShortcutProjectionHelper.class.getSimpleName();

    public static final String ACTION_AA = "_action_aa_";
    public static final String ACTION_CP = "_action_cp_";

    public final boolean isProjectionShortcut(R1LApplication application) {
        boolean result = false;
        if (isProjectionAaShortcut(application) || isProjectionCpShortcut(application)) {
            result = true;
        }
        return result;
    }

    public boolean isProjectionAaShortcut(R1LApplication application) {
        boolean result = false;
        String packageName = application.getUniqueName();
        if (Constants.PACKAGE_ANDROID_AUTO.equals(packageName)) {
            result = true;
        }
        return result;
    }

    public boolean isProjectionCpShortcut(R1LApplication application) {
        boolean result = false;
        String packageName = application.getUniqueName();
        if (Constants.PACKAGE_APPLE_CARPLAY.equals(packageName)) {
            result = true;
        }
        return result;
    }
}
