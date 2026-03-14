/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.ACTION_APP_DRAWER_CAMERA_SELECT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAMERA_TYPE_BUNDLE_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAMERA_TYPE_BUNDLE_VALUE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.EXTRA_CAMERA_LAUNCH_MODE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.TRAILER_SURROUND_CAM;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class TrailerSurroundCameraIntentBuilder extends AppIntentBuilder {

    @Override
    public Intent createIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_CAMERA);
        if (intent != null) {
            intent.putExtra(EXTRA_CAMERA_LAUNCH_MODE, TRAILER_SURROUND_CAM);
        }
        return intent;
    }

    @Override
    protected Intent createDisableIntent(String label) {
        Intent intent = new Intent(ACTION_APP_DRAWER_CAMERA_SELECT);
        intent.putExtra(CAMERA_TYPE_BUNDLE_KEY, CAMERA_TYPE_BUNDLE_VALUE);
        intent.putExtra(IS_SEND_BROADCAST, true);
        intent.putExtra(APP_LABEL, label);
        return intent;
    }
}
