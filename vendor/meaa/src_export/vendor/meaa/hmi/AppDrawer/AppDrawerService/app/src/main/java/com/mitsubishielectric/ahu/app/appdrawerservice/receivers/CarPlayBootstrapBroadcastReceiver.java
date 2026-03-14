/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAR_PLAY_BOOTSTRAP_INTENT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAR_PLAY_ICON_TOUCH_ACTION;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SMART_PROJECTION_PACKAGE_NAME;

/**
 * Created by artur.menchenko@globallogic.com on 03/07/20.
 */
public final class CarPlayBootstrapBroadcastReceiver extends BroadcastReceiver {

    private static String TAG = CarPlayBootstrapBroadcastReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            GLog.d(TAG, "intent == null || intent.getAction() == null");
            return;
        }
        if (CAR_PLAY_BOOTSTRAP_INTENT.equals(intent.getAction())) {
            //To decrease the time between CarPlay icon pressing and
            //CarPlay launching send requestUI cmd to iPhone more
            //early, at the same time when app drawer starting activity.
            context.sendBroadcast(new Intent(CAR_PLAY_ICON_TOUCH_ACTION));
            GLog.d(TAG, "sendBroadcast() " + CAR_PLAY_ICON_TOUCH_ACTION);
            Intent cpIntent =
                    context.getPackageManager().getLaunchIntentForPackage(SMART_PROJECTION_PACKAGE_NAME);
            if (cpIntent != null) {
                context.startActivity(cpIntent);
                GLog.d(TAG, "startActivity() " + cpIntent.toString());
            } else {
                GLog.d(TAG, "cpIntent == null");
            }
        }
    }
}
