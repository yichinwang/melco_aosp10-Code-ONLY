/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice.controllers;

import static com.mitsubishielectric.ahu.hmi.common.constants.SystemUIConstants.PACKAGE_ASSIST;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerApplicationsManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;

import java.util.Arrays;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */
public class TBMAppsStatusManager {
    private static final String TAG = TBMAppsStatusManager.class.getSimpleName();
    /**
     * The list of apps to be disabled during E/A call.
     */
    static final String[] TBM_APPS = new String[]{
            Constants.PACKAGE_DEVICE_MANAGER,
            Constants.PACKAGE_PHONE,
            Constants.PACKAGE_BLUETOOTH,
            Constants.PACKAGE_APPLE_CARPLAY,
            Constants.PACKAGE_ANDROID_AUTO,
            Constants.PACKAGE_CP_MEDIA,
            Constants.PACKAGE_AA_MEDIA
    };

    private Context mApplicationContext;

    private static class HOLDER {
        private static final TBMAppsStatusManager sInstance = new TBMAppsStatusManager();
    }

    public static TBMAppsStatusManager getInstance() {
        return HOLDER.sInstance;
    }

    public void setApplicationContext(Context context) {
        mApplicationContext = context.getApplicationContext();
    }

    /**
     * Set enable code for apps from {@link #TBM_APPS} to send broadcast each time disabled
     * app is pushed during E/A call.
     */
    public void setApplicationEnabledByTBMWithCode(int enableCode) {
        GLog.d(TAG, "setApplicationEnabledByTBMWithCode: " + enableCode);
        Arrays.stream(TBM_APPS).forEach(
                app -> AppDrawerApplicationsManager.getInstance().setApplicationEnabledByTBM(app, enableCode));
        if (enableCode == DisabledAppsPopupManager.AppCode.ECALL_ACTIVE.mAppCode) {
            GLog.d(TAG, "setApplicationEnabledByTBMWithCode: enable|disable assist");
            AppDrawerApplicationsManager.getInstance().setApplicationEnabledByTBM(PACKAGE_ASSIST, enableCode);
        } else {
            AppDrawerApplicationsManager.getInstance().setApplicationEnabledByTBM(PACKAGE_ASSIST,
                    DisabledAppsPopupManager.AppCode.AVAILABLE.mAppCode);
        }
        mApplicationContext.sendBroadcast(getLauncherIntent(enableCode));
    }

    private Intent getLauncherIntent(int enableCode) {
        Intent intent = new Intent(TBMAppsStatusHelper.BROADCAST_ACTION_NOTIFY_LAUNCHER);
        intent.putExtra(TBMAppsStatusHelper.APP_CODE_EXTRA_KEY, enableCode);
        return intent;
    }
}
