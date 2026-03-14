/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiModeCbWrapperEnum.ON_AP_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiModeCbWrapperEnum.ON_STA_STATE_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WifiModeCbWrapperEnum.WIFI_MODE_CB_WRAPPER;

import android.os.RemoteException;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;

public class WifiModeCbWrapper {

    private static final LogdogCMS mLog = new LogdogCMSImpl(WIFI_MODE_CB_WRAPPER);
    private final IWifiModeCallback mWifiModeCallback;

    public WifiModeCbWrapper(@Nullable IWifiModeCallback cb) {
        mWifiModeCallback = cb;
    }

    public boolean onApStateChanged(int status) {
        mLog.i(ON_AP_STATE_CHANGED, "ap state: " + status);
        boolean result = false;
        if (mWifiModeCallback != null) {
            try {
                mLog.i(ON_AP_STATE_CHANGED, "onApStateChanged was notified with status: " + status);
                mWifiModeCallback.onApStateChanged(status);
                result = true;
            } catch (RemoteException e) {
                mLog.w(ON_AP_STATE_CHANGED, "Exception at ap cb: " + mWifiModeCallback);
            }
        } else {
            mLog.w(ON_AP_STATE_CHANGED, "IWifiModeCallback is null");
        }

        return result;
    }

    public boolean onStaStateChanged(int status) {
        mLog.i(ON_STA_STATE_CHANGED, " sta state: " + status);
        boolean result = false;
        if (mWifiModeCallback != null) {
            try {
                mLog.i(
                        ON_STA_STATE_CHANGED,
                        "onStaStateChanged was notified with status: " + status);
                mWifiModeCallback.onStaStateChanged(status);
                result = true;
            } catch (RemoteException e) {
                mLog.w(ON_STA_STATE_CHANGED, "Exception at sta cb: " + mWifiModeCallback);
            }
        } else {
            mLog.w(ON_STA_STATE_CHANGED, "IWifiModeCallback is null");
        }

        return result;
    }
}
