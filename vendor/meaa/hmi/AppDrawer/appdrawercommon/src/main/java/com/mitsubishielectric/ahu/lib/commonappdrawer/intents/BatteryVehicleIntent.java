/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;
import android.content.Context;
import android.content.Intent;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.EXTRA_BATTERY_LAUNCH_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.EXTRA_BATTERY_LAUNCH_VALUE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_VEHICLE;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com) on 28/01/2022
 */
public class BatteryVehicleIntent extends AppIntentBuilder {

    @Override
    protected Intent createIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_VEHICLE);
        if (intent != null) {
            intent.putExtra(EXTRA_BATTERY_LAUNCH_KEY, EXTRA_BATTERY_LAUNCH_VALUE);
        }
        return intent;
    }
}