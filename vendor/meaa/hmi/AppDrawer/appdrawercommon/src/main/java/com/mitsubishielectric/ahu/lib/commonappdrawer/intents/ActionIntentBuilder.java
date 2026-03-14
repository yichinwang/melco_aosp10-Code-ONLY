/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.lib.commonappdrawer.intents.AppIntentBuilder;

/**
 * Created by artur.menchenko@globallogic.com on 03/07/20.
 */
public final class ActionIntentBuilder extends AppIntentBuilder {

    private String mAction;

    public ActionIntentBuilder(String action) {
        mAction = action;
    }

    @Override
    public Intent createIntent(Context context) {
        Intent intent = new Intent();
        intent.setAction(mAction);
        intent.putExtra(IS_SEND_BROADCAST, true);
        return intent;
    }
}