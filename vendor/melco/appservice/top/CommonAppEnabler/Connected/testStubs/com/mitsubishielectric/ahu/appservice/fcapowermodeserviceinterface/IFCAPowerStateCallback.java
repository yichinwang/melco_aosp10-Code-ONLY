/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaCallStateChangeCallBack.aidl
package com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAPowerStateCallback extends IInterface {
    /**
     * Notification on state changed
     *
     * @param state setting power state notifications
     */
    void onStateChange(int state) throws RemoteException;

    public static abstract class Stub extends Binder implements IFCAPowerStateCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
