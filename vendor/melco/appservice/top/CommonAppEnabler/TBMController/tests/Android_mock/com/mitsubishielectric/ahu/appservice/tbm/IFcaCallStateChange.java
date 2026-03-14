/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import android.os.RemoteException;

/**
 * Telematics Box Module listener for call status changes
 */
public class IFcaCallStateChange {
    public static class Stub extends IFcaCallStateChange implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IExtSrvMngService value which will be generated in this function
         */
        public static IFcaCallStateChange asInterface(IBinder iBinder) {
            return new IFcaCallStateChange();
        }
    };

    /**
     * Notification of call status change
     * @param callType - ECallType
     * @param status - ECallStatus
     */
    public void onCallStateChanged(ECallType callType, ECallStatus status) throws RemoteException {
        if (callType == ECallType.TYPE_CALL_ASSIST) {
            throw new RemoteException();
        }
    }
}
