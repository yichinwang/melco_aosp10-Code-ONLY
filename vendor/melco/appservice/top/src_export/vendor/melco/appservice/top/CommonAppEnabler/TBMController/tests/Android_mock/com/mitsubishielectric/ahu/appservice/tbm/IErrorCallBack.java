/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;

/**
 * Telematics Box Module listener for system error status changes
 */
public class IErrorCallBack {

    public static class Stub extends IErrorCallBack implements IBinder {
        /**
         * Mock of asInterface() function of AIDL
        *
        * @param iBinder is not used in this function, it is needed for test environment
        * @return IFcaDeviceListChange value which will be generated in this function
        */
        public static IErrorCallBack asInterface(IBinder iBinder) {
            return new IErrorCallBack();
        }
    };

    /**
     * Notification of Backup Battery status change
     * @param status - EBUBFailStatus
     */
    public void onBubFailStsChanged(EBUBFailStatus status) {
    }
    /**
     * Notification of GPS status change
     * @param status - EFailStatus
     */
    public void onGpsFailStsChanged(EFailStatus status) {
    }
    /**
     * Notification of SOS status change
     * @param status - EFailStatus
     */
    public void onEcallFailStsChanged(EFailStatus status) {
    }
    /**
     * Notification of WiFi status change
     * @param status - EFailStatus
     */
    public void onWifiFailStsChanged(EFailStatus status) {
    }

    /**
     * Notification of System status change
     * @param status - EFailStatus
     */
    public void onSystemFailStsChanged(EFailStatus status) {
    }
}
