/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.content.Context;
import android.content.Intent;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.NOTIFICATION_CENTER_ACTION;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com
 */

public final class NotificationCenterIntent extends AppIntentBuilder {

    @Override
    public Intent createIntent(Context context) {
        return new Intent(NOTIFICATION_CENTER_ACTION);
    }
}