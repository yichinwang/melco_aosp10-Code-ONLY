/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.DriverDistractionActivity;

/**
 * Created by sergii.muzychuk@globallogic.com on 29.10.21.
 */
public class CarInMotionIntentBuilder extends PackageLaunchIntentBuilder {

    private R1LApplication mApplication;

    public CarInMotionIntentBuilder(R1LApplication application) {
        super(application.getPackageName());
        mApplication = application;
    }

    @Override
    public Intent createIntent(Context context) {
        if (mApplication.isEnabled() && mApplication.isDisabledByCarInMotion()) {
            return createShowDdPopupIntent(context);
        } else {
            return super.createIntent(context);
        }
    }

    public static Intent createShowDdPopupIntent(Context context) {
        Intent intent = new Intent(context, DriverDistractionActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        return intent;
    }

}
