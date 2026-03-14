/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaLockoutCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcalockoutserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFcaLockoutCallback extends IInterface {
    /**
     * Notification that the vehicle speed lock state has been changed.
     * @param state true (locked out) or false ( not locked out)
     */
    void onLockoutStateChange(boolean state) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaLockoutCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
