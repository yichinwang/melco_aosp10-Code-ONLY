/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.app.Application;
import android.content.Intent;
import android.content.IntentFilter;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.SubscribeAppManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;

import com.mitsubishielectric.ahu.app.appdrawerservice.receivers.CarPlayBootstrapBroadcastReceiver;
import com.mitsubishielectric.ahu.app.appdrawerservice.receivers.DeviceManagerBootstrapBroadcastReceiver;
import com.mitsubishielectric.ahu.app.appdrawerservice.receivers.ScreenOffBootstrapBroadcastReceiver;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.CAR_PLAY_BOOTSTRAP_INTENT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.DEVICE_MANAGER_BOOTSTRAP_INTENT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.SCREEN_OFF_ACTION;

/**
 * Created by stepan.tarasenko@globallogic.com on 09/04/21.
 */
public class AppDrawerServiceApplication extends Application {
    public static final String TAG = AppDrawerServiceApplication.class.getSimpleName();
    private final SubscribeAppManagerHelper mAppManagerHelper
            = SubscribeAppManagerHelper.getInstance();

    @Override
    public void onCreate() {
        super.onCreate();
        GLog.initLogdog(Logger.MEAA_APPDRAWER_FUNCTION_ID);
        GLog.d(TAG, "onCreate()");
        mAppManagerHelper.init(getApplicationContext());
        startService(new Intent(getApplicationContext(), AppDrawerService.class));
        registerReceiver(new CarPlayBootstrapBroadcastReceiver(),
                new IntentFilter(CAR_PLAY_BOOTSTRAP_INTENT));
        registerReceiver(new DeviceManagerBootstrapBroadcastReceiver(),
                new IntentFilter(DEVICE_MANAGER_BOOTSTRAP_INTENT));
        registerReceiver(new ScreenOffBootstrapBroadcastReceiver(getApplicationContext()),
                new IntentFilter(SCREEN_OFF_ACTION));
        GLog.d(TAG, "onCreate() end");
    }
}
