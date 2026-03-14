/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com)
 */

public final class VehicleTabIntentBuilder extends AppIntentBuilder {

    private final int mTabNumber;

    public VehicleTabIntentBuilder(int tabNumber) {
        mTabNumber = tabNumber;
    }

    @Override
    public Intent createIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(Constants.PACKAGE_VEHICLE);
        intent.putExtra(Constants.EXTRA_SELECT_ROOT_SETTINGS_TAB, mTabNumber);
        return intent;
    }
}
