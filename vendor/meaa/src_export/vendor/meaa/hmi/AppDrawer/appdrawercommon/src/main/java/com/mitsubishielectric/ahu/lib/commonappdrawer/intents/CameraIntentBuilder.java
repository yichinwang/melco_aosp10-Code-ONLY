/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.EXTRA_CAMERA_LAUNCH_MODE;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_CAMERA;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class CameraIntentBuilder extends AppIntentBuilder {

    private int mId;

    public CameraIntentBuilder(int id) {
        mId = id;
    }

    @Override
    public Intent createIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE_CAMERA);
        if (intent != null) {
            intent.putExtra(EXTRA_CAMERA_LAUNCH_MODE, mId);
        }
        return intent;
    }
}
