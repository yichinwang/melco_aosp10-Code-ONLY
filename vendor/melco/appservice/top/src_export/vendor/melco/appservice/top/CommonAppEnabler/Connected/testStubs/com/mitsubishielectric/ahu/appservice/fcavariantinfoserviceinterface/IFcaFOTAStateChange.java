/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaFOTAStateChange.aidl
package com.mitsubishielectric.ahu.appservice.fcavariantinfoserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFcaFOTAStateChange extends IInterface {

    /**
     * FOTA update state.
     *
     * @param state of the FOTA update.
     */
    void onFOTAStateChanged(int state) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaFOTAStateChange {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
