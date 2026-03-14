/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaIFrontCameraFailCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcafrontcameraserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

public interface IFcaIFrontCameraFailCallback extends IInterface {
    /**
     * Notification on state changed
     */
    void onActivateFrontCameraFailed() throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaIFrontCameraFailCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
