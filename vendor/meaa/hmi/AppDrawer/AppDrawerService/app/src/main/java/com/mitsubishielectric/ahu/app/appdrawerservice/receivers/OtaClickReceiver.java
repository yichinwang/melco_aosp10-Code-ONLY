/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;

/**
 * Created by sergii.muzychuk@globallogic.com on 12.11.21.
 */
public class OtaClickReceiver extends BroadcastReceiver {

    private static final String TAG = OtaClickReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        GLog.d(TAG, "onReceive: ");
        context.sendBroadcast(new Intent(Constants.HU_FOTA_ACTION));
        context.sendBroadcast(new Intent(Constants.ROV_FOTA_ACTION));
    }
}
