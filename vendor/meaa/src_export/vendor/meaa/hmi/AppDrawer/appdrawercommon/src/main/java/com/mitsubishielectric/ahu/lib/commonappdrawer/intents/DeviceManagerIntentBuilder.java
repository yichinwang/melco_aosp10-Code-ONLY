/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_BOOTSTRAP_INTENT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_BUNDLE_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_DATA_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_SHORTCUT_BUNDLE_KEY;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_TAB_POSITION;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com
 */
public final class DeviceManagerIntentBuilder extends AppIntentBuilder {

    private final boolean mIsIntentForShortcut;

    public DeviceManagerIntentBuilder(boolean isIntentForShortcut) {
        mIsIntentForShortcut = isIntentForShortcut;
    }

    @Override
    public Intent createIntent(Context context) {
        Bundle bundle = new Bundle();
        bundle.putInt(DEVICE_MANAGER_DATA_KEY, DEVICE_MANAGER_TAB_POSITION);
        String bundleKey = mIsIntentForShortcut ? DEVICE_MANAGER_SHORTCUT_BUNDLE_KEY
                : DEVICE_MANAGER_BUNDLE_KEY;

        Intent intent = new Intent();
        intent.setAction(DEVICE_MANAGER_BOOTSTRAP_INTENT);
        intent.putExtra(IS_SEND_BROADCAST, true);
        intent.putExtra(bundleKey, bundle);
        return intent;
    }
}
