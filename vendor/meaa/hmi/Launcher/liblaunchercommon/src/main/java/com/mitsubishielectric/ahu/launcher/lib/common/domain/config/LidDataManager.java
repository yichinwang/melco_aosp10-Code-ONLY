/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.config;

import android.os.RemoteException;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.ILidDataProvider;
import com.mitsubishielectric.ahu.appservice.liddataproviderinterface.LidMatchCheckResult;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.List;
import java.util.Map;

/**
 * Created by Volodymyr Maifet (volodymyr.maifet@globallogic.com)
 */
public class LidDataManager {
    private static final String TAG = LidDataManager.class.getSimpleName();

    private final PlatformServicesManager mPlatformServicesManager;
    private ILidDataProvider mLidDataProvider;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;

    public LidDataManager(PlatformServicesManager platformServicesManager) {
        mPlatformServicesManager = platformServicesManager;

    }

    @Nullable
    public List<LidMatchCheckResult> checkLidValueMap(Map<String, String> expectedValues) {
        if (expectedValues.isEmpty() || !isConnected()) {
            return null;
        }
        try {
            List<LidMatchCheckResult> lidMatchCheckResults
                    = mLidDataProvider.checkLidValueMap(expectedValues);
            lidMatchCheckResults.forEach(lidMatchCheckResult -> {
                if (lidMatchCheckResult.isError()) {
                    GLog.d(TAG, lidMatchCheckResult.getName() + ": " +
                            lidMatchCheckResult.getError().toString());
                }
            });
            return lidMatchCheckResults;
        } catch (RemoteException e) {
            GLog.d(TAG, "checkLidValueMap: Request to LidDataProvider failed");
        }
        return null;
    }

    public void init() {
        if (mServiceStateChangedCallback == null) {
            mServiceStateChangedCallback = iBinder -> {
                if (iBinder != null) {
                    GLog.d(TAG, "LidDataProvider connected");
                    mLidDataProvider = ILidDataProvider.Stub.asInterface(iBinder);
                }
            };
            mPlatformServicesManager.subscribeLidDataProvider(mServiceStateChangedCallback);
        }
    }

    public void destroy() {
        if (mServiceStateChangedCallback != null) {
            mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
        }
        mServiceStateChangedCallback = null;
    }

    private boolean isConnected() {
        if (mLidDataProvider == null) {
            GLog.d(TAG, "isConnected: false");
        }
        return mLidDataProvider != null;
    }
}
