/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_VEHICLE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.VEHICLE_CAMERAS_EXTRA;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class VehicleCameras extends AppIntentBuilder {

    @Override
    public Intent createIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_VEHICLE);
        if (intent != null) {
            intent.putExtra(VEHICLE_CAMERAS_EXTRA, true);
        }
        return intent;
    }
}
