/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public final class DDPopupService extends Service {
    private static final String TAG = DDPopupService.class.getSimpleName();
    private final IDDPopupService mDDPopupService = new DDPopupServiceImpl();
    DriverDistractionPopupProvider mDistractionPopupProvider =
            DriverDistractionPopupProvider.getInstance();

    @Override
    public void onCreate() {
        super.onCreate();
        mDistractionPopupProvider.init(getApplicationContext());
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mDDPopupService.asBinder();
    }

    private class DDPopupServiceImpl extends IDDPopupService.Stub {
        @Override
        public int showDDPopup(String source) {
            GLog.d(TAG, "show dd popup");
            return mDistractionPopupProvider.getDriverDistractionLockPopup().showPopup(null);
        }
    }
}
