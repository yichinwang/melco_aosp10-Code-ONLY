/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;

import androidx.annotation.Nullable;


/**
 * Created by artur.menchenko@globallogic.com on 10/09/20.
 */
public class AndroidAutoAppIntentBuilder extends AppIntentBuilder {
    private static final String TAG = AndroidAutoAppIntentBuilder.class.getSimpleName();
    private final boolean mIsIntentForShortcut;
    private final boolean mIsDisabledByAntitheft;

    public AndroidAutoAppIntentBuilder(boolean isIntentForShortcut, boolean isDisabledByAntitheft) {
        mIsIntentForShortcut = isIntentForShortcut;
        mIsDisabledByAntitheft = isDisabledByAntitheft;
    }

    @Override
    @Nullable
    public Intent createIntent(Context context) {
        GLog.d(TAG, "createIntent(); mIsIntentForShortcut = " + mIsIntentForShortcut);
        Intent intent = new Intent();
        if (mIsIntentForShortcut) {
            intent.setAction(Constants.ANDROID_AUTO_TOUCH_LAUNCHER);
        } else if(!mIsDisabledByAntitheft){
            intent.setAction(Constants.ANDROID_AUTO_TOUCH_APP_DRAWER);
        } else {
            //no-op
        }
        intent.putExtra(IS_SEND_BROADCAST, true);
        return intent;
    }

    @Override
    protected Intent createUnavailableIntent(String label) {
        GLog.d(TAG, "createUnavailableIntent for label " + label);
        return createShortcutProviderIntent(ShortcutProjectionHelper.ACTION_AA, label);
    }

    @Override
    protected Intent createDisableIntent(String label) {
        GLog.d(TAG, "createDisableIntent for label " + label);
        if (mIsIntentForShortcut) {
            GLog.d(TAG, "disabled intent for shortcut provider");
            return createShortcutProviderIntent(ShortcutProjectionHelper.ACTION_AA, label);
        } else {
            GLog.d(TAG, "disabled intent for AA");
            Intent intent = new Intent(Constants.ANDROID_AUTO_TOUCH_APP_DRAWER);
            intent.putExtra(IS_SEND_BROADCAST, true);
            return intent;
        }
    }

    @Override
    protected Intent createAntiTheftIntent(String label) {
        GLog.d(TAG, "createAntiTheftIntent intent action");
        Intent intent = new Intent();
        intent.putExtra(IS_SEND_BROADCAST, true);
        return intent;
    }
}
