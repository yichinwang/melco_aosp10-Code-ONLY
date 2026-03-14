/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.appsdisabler;

import android.content.Intent;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */
public class TBMAppsStatusHelper {

    public static final String BROADCAST_ACTION_CLICK =
            "com.mitsubishielectric.ahu.app.appdrawer.SOS_CALL_DISABLED_ITEM_CLICK";
    public static final String APP_CODE_EXTRA_KEY = "enableCodeKey";

    public static final String BROADCAST_ACTION_NOTIFY_LAUNCHER =
            "com.mitsubishielectric.ahu.launcher.TBM_STATUS_UPDATE";

    /**
     * Constant for indicating that app is enable by TBM
     */
    public static final int APP_CODE_AVAILABLE = 0x00000000;

    /**
     * Indicates whether app was disabled by TBM.
     */
    public static boolean isAppDisabledByTBM(int errorCode) {
        return errorCode != APP_CODE_AVAILABLE;
    }

    /**
     * Method is used to get broadcast intent for notifying when disabled by TBM
     * app is pushed.
     *
     * @param errorCode from TBM Service
     * @return an intent with error code from TBM Service in extras.
     */
    public static Intent getBroadcastIntent(int errorCode) {

        Intent broadcastIntent = new Intent(BROADCAST_ACTION_CLICK);
        broadcastIntent.putExtra(APP_CODE_EXTRA_KEY, errorCode);

        return broadcastIntent;
    }
}
