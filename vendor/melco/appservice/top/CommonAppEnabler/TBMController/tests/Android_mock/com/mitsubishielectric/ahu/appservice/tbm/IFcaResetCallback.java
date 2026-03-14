/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.EResetType;

/**
 * Telematics Box Module listener for system error status changes
 */
public class IFcaResetCallback {

    public static class Stub extends IFcaResetCallback implements IBinder {
        /**
         * Mock of asInterface() function of AIDL
        *
        * @param iBinder is not used in this function, it is needed for test environment
        * @return IFcaDeviceListChange value which will be generated in this function
        */
        public static IFcaResetCallback asInterface(IBinder iBinder) {
            return new IFcaResetCallback();
        }
    };

    /**
     * Notification the reset state changed. The state change is indicated by the reset ack signal
     * received from the TBM
     *
     * @param eResetType type of reset
     */
    public void onResetAckReceived(EResetType eResetType) {
    }

   /**
    * Notification the reset state failed. The reset state fail is indicated by the reset ack signal
    * received from the TBM
    *
    * @param eResetType type of reset
    */
    public void onResetFail(EResetType eResetType) {
    }
}
