/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.app.appdrawerservice.AppDrawerApplicationsManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Oleksandr Chubenko (oleksandr.chubenko@globallogic.com)
 */
public final class LocaleChangeReceiver extends BroadcastReceiver {

    private static final String TAG = LocaleChangeReceiver.class.getSimpleName();

    @Override
    public void onReceive(Context context, Intent intent) {
        GLog.d(TAG, "onReceive() locale = " +
                context.getResources().getConfiguration().getLocales().get(0));
        AppDrawerApplicationsManager.getInstance().onLocaleChanged();
    }
}
