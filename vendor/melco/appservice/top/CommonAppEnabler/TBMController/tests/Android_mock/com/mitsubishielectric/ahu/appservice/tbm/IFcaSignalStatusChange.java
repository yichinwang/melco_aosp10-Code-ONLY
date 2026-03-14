/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;

/**
 * Telematics Box Module listener for signal status changes
 */
public class IFcaSignalStatusChange {
    public static class Stub extends IFcaSignalStatusChange implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IFcaWiFiStateChange value which will be generated in this function
         */
        public static IFcaSignalStatusChange asInterface(IBinder iBinder) {
            return new IFcaSignalStatusChange();
        }
    };
    /**
     * Notification of LTE status change
     * @param status - ELTEStatus
     */
    public void onLTEStatusChanged(ELTEStatus status) {
    }

    /**
     * Notification of signal strength change
     * @param status - ESignalStrength
     */
    public void onSigStatChanged(ESignalStrength status) {
    }
}
