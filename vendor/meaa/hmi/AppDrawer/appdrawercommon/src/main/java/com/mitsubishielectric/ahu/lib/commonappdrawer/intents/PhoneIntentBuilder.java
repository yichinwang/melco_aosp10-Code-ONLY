/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;

/**
 * Created by Yelyzaveta Arkhypska (yelyzaveta.arkhypska@globallogic.com)
 */
public class PhoneIntentBuilder extends AppIntentBuilder {

    private boolean mIsShortcut;

    public PhoneIntentBuilder(boolean isShortcut) {
        mIsShortcut = isShortcut;
    }

    @Override
    public Intent createIntent(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(Constants.PACKAGE_PHONE);
        if (intent != null) {
            Bundle bundle = new Bundle();
            String bundleKey = mIsShortcut ? Constants.PHONE_SHORTCUT_BUNDLE_KEY
                    : Constants.PHONE_BUNDLE_KEY;
            intent.putExtra(bundleKey, bundle);
        }
        return intent;
    }
}
