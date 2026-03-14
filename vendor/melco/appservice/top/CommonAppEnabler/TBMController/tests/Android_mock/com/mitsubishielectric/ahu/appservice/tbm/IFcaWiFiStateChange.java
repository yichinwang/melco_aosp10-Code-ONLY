/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;

/**
 * Telematics Box Module listener for WiFi status changes
 */
public class IFcaWiFiStateChange {

    public static class Stub extends IFcaWiFiStateChange implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IFcaWiFiStateChange value which will be generated in this function
         */
        public static IFcaWiFiStateChange asInterface(IBinder iBinder) {
            return new IFcaWiFiStateChange();
        }
    };

    /**
     * Notification of WiFi SSID change
     * @param ssid - service set identifier
     */
    public void onWiFiSSIDChanged(String ssid){
    }

    /**
     * Notification of WiFi password change
     */
    public void onWiFiPasswordChanged(String password){
    }

    /**
     * Notification of WiFi status change
     * @param status - EWifiStatus
     */
    public void onWiFiStsChanged(EWifiStatus status) {
    }

}
