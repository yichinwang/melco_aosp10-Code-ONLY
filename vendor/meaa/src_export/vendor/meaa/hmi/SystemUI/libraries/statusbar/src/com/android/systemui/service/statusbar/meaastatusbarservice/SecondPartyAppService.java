/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by artur.menchenko@globallogic.com on 08.10.19.
 */
public final class SecondPartyAppService extends Service {
    private static final String LOG_TAG = SecondPartyAppService.class.getSimpleName();

    private SecondPartyAppServiceImpl mSecondPartyAppServiceImpl;

    @Override
    public void onCreate() {
        GLog.d(LOG_TAG, "onCreate()");
        mSecondPartyAppServiceImpl = new SecondPartyAppServiceImpl(getApplicationContext());
        super.onCreate();
        mSecondPartyAppServiceImpl.registerSamStatusReceiver();
    }

    @Override
    public void onDestroy() {
        mSecondPartyAppServiceImpl.unregisterSamStatusReceiver();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        /*
          Since onBind() may be called with a remote identity,
          we clear that calling identity before requesting the SAM status
          and restore it after the request. This approach allows to be sure that
          we check the SAM permissions (for this particular request)
          with a local SecondPartyAppService identity.
         */
        long identity = Binder.clearCallingIdentity();
        try {
            mSecondPartyAppServiceImpl.requestSamStatus();
        } catch (Exception ignored) {
            GLog.d(LOG_TAG, "requestSamStatus() failed");
        }
        Binder.restoreCallingIdentity(identity);
        return mSecondPartyAppServiceImpl.asBinder();
    }
}
