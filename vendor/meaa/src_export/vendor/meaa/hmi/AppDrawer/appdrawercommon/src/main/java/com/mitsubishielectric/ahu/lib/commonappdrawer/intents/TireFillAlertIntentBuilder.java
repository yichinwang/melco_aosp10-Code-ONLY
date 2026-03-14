/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;

/**
 * Created by artur.menchenko@globallogic.com on 03/09/20.
 */
public final class TireFillAlertIntentBuilder extends AppIntentBuilder {

    private static final String ACTIVITY_TO_LAUNCH =
            "com.mitsubishielectric.ahu.app.vehicle.TirePressureMonitorActivity";

    @Override
    public Intent createIntent(Context context) {
        Intent launchIntent = new Intent();
        launchIntent.setClassName(Constants.PACKAGE_VEHICLE, ACTIVITY_TO_LAUNCH);
        return launchIntent;
    }
}
