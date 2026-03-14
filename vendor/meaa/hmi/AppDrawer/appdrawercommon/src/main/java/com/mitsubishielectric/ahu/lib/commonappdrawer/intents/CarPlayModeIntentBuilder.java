/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAR_PLAY_BOOTSTRAP_INTENT;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public final class CarPlayModeIntentBuilder extends AppIntentBuilder {

    private boolean mIsIntentForShortcut;

    public CarPlayModeIntentBuilder(boolean isIntentForShortcut) {
        mIsIntentForShortcut = isIntentForShortcut;
    }

    @Override
    public Intent createIntent(Context context) {
        Intent intent = new Intent();
        if (mIsIntentForShortcut) {
            intent.setAction(Constants.CAR_PLAY_TOUCH_LAUNCHER);
        } else {
            //To decrease the time between CarPlay icon pressing and
            //CarPlay launching send requestUI cmd to iPhone more
            //early, at the same time when app drawer starting activity.
            intent.setAction(CAR_PLAY_BOOTSTRAP_INTENT);
        }
        intent.putExtra(IS_SEND_BROADCAST, true);
        return intent;
    }

    @Override
    protected Intent createUnavailableIntent(String label) {
        return createShortcutProviderIntent(ShortcutProjectionHelper.ACTION_CP, label);
    }

    @Override
    protected Intent createDisableIntent(String label) {
        return createShortcutProviderIntent(ShortcutProjectionHelper.ACTION_CP, label);
    }
}