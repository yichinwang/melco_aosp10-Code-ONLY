/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Andrii Tunkin (andrii.tunkin@globallogic.com) on 11/06/2020
 */
public class ScreenOffBootstrapBroadcastReceiver extends BroadcastReceiver {
    private IInfotainmentStateManagerService mIsmService;
    private static String TAG = ScreenOffBootstrapBroadcastReceiver.class.getSimpleName();

    public ScreenOffBootstrapBroadcastReceiver() {
        PlatformServicesManager platformServicesManager = PlatformServicesManagerProvider
                .getInstance().getPlatformServicesManager();

        platformServicesManager.subscribeISMService(binder -> {
            if (binder == null) {
                GLog.d(TAG, "binder is null ! IsmService not subscribed");
                return;
            }
            mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
            GLog.d(TAG, "IsmService subscribed");
        });
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        GLog.d(TAG, "onReceive() ScreenOff action");
        try {
            if (mIsmService != null) {
                mIsmService.notifyBlackScreenState(true);
            } else {
                GLog.d(TAG, "mIsmService is null ! Notifying about ScreenOff action not sent");
            }
        } catch (RemoteException ignored) {
        }
    }
}
