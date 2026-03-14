/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFCAIHardKeyCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAIHardKeyCallback extends IInterface{

    /**
     * Notification of hard key (i.e. back key) state change.
     */
    void onKeyPress(int KeyCode) throws RemoteException;
    void onKeyUp(int KeyCode) throws RemoteException;

    public static abstract class Stub extends Binder implements IFCAIHardKeyCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
