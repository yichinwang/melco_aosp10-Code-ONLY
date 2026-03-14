/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.RemoteException;

import android.os.IBinder;

/**
 * Telematics Box Module listener for subscription status changes
 */
public class IFcaSubscriptionChange {
    public static class Stub extends IFcaSubscriptionChange implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IExtSrvMngService value which will be generated in this function
         */
        public static IFcaSubscriptionChange asInterface(IBinder iBinder) {
            return new IFcaSubscriptionChange();
        }
    };

    /**
     * Notification of call provisioning status change
     * @param status - ProvisioningStatus
     */
    public void onCallProvisioningChanged(boolean status) throws RemoteException {
        if (!status) {
            throw new RemoteException();
        }
    }

}
