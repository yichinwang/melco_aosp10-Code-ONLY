/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.IBinder;
import android.os.RemoteException;
/**
 * Telematics Box Module listener for list of devices connected changes
 */
public class IFcaDeviceListChange {

    public static class Stub extends IFcaDeviceListChange implements IBinder {
        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IFcaDeviceListChange value which will be generated in this function
         */
        public static IFcaDeviceListChange asInterface(IBinder iBinder) {
            return new IFcaDeviceListChange();
        }
    };

    /**
     * Notification of list of devices change
     * @param deviceList - list of devices connected
     */
    public void onDeviceListChanged(String[] deviceList) throws RemoteException {
        if (deviceList.equals(null)) {
            throw new RemoteException();
        }
    }
}
