/**
 * @file        AlexaBroadcastReceiver.java
 * Class used to to handle broadcasts for alexa adapter.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;

/**
 * Class used to to handle broadcasts for alexa adapter.
 */
public class AlexaBroadcastReceiver extends BroadcastReceiver {

    /**
     * Constants to store the object of device id.
     */
    private static final String KEY_DEVICE_ID = "KEY_DEVICE_ID";

    /**
     * Member variable to keep instance of AlexaAdapterServiceManager.
     */
    private final AlexaAdapterServiceManager mAlexaServiceManager =
            AlexaAdapterServiceManager.getInstance();

    /**
     * This function is called when primary device is changed.
     * @param intent  : The Intent supplied to switch source
     * @param context : Context
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        AlexaAdapterLog logInstance = AlexaAdapterLog.getLogInstance();
        logInstance.info(AlexaAdapterServiceLogId.AAS_BROADCAST_ON_RECEIVE);
        if (intent != null) {
            final PendingResult result = goAsync();
            Thread thread = new Thread(() -> {
                synchronized (this) {
                    if (intent.getAction().equals(Constants.ACTION_NOTIFY_ACTIVE_PHONE)) {
                        String deviceId = intent.getStringExtra(KEY_DEVICE_ID);
                        logInstance.info(AlexaAdapterServiceLogId.AAS_BROADCAST_ON_RECEIVE_PRIMARY_DEVICE,
                                        deviceId);
                        if (!TextUtils.isEmpty(deviceId)) {
                            mAlexaServiceManager.onPrimaryPhoneChanged(deviceId);
                        } else {
                            logInstance.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                                            "AlexaBroadcastReceiver deviceId null");
                        }
                    } else if (intent.getAction().equals(Constants.ACTION_CLOSE_ALEXA_SESSION)) {
                        logInstance.info(AlexaAdapterServiceLogId.AAS_BROADCAST_CLOSE_ALEXA_SESSION);
                        mAlexaServiceManager.closeAlexaSessionFromPhone();
                    } else {
                        AlexaAdapterLog.log(Constants.TAG,
                                        "AlexaBroadcastReceiver intent.getAction not handled");
                    }
                    result.finish();
                }
            });
            thread.start();
        } else {
            logInstance
                    .warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                            "AlexaBroadcastReceiver intent null");
        }
    }
}