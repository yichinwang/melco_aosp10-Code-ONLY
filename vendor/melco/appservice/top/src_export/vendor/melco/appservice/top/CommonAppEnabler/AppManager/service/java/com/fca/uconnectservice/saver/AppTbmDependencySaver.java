/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.saver;

import android.annotation.NonNull;
import android.content.Context;

import com.fca.uconnectservice.AppManagerConstants;

/**
 * This unit must store the TBM_PRESENT status (required or not) of the specific application
 * that has successfully passed the InstallConditions check. Meanwhile, it ensures that this
 * data is preserved even after the reboot of the HU
 * by using SharedPreference (encapsulated in AppManagerSaver).
 *
 * It is used to determine whether an already installed app requires the TBM module:
 *     1) After successful installation as a result of the finished Restore process;
 *     2) During HU's startup that does not require the Restore process to be executed.
 */
public final class AppTbmDependencySaver extends AppManagerSaver {

    private final static String FILE_NAME =
            "com.fca.uconnectservice.installconditions.APP_TBM_DEPENDENCY";

    public AppTbmDependencySaver(@NonNull Context context) {
        super(context, FILE_NAME);
    }

    /**
     * Stores TBM_PRESENT status (required or not) for the specific app.
     */
    public void saveTbmPresenceStatusForApp(@NonNull String packageName, boolean isTbmRequired) {
        saveInt(packageName, isTbmRequired ?
                AppManagerConstants.TBM_PRESENT_TRUE_VAL :
                AppManagerConstants.TBM_PRESENT_FALSE_VAL);
    }

    /**
     * Returns TBM_PRESENT status (required or not) for the specific app.
     */
    public boolean getTbmPresenceStatusForApp(@NonNull String packageName) {
        return (getInt(packageName,
                AppManagerConstants.TBM_PRESENT_FALSE_VAL) ==
                        AppManagerConstants.TBM_PRESENT_TRUE_VAL);
    }
}
