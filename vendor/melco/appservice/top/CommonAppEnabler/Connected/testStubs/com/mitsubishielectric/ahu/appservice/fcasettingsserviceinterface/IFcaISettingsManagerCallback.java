/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaISettingsManagerCallback.aidl
package com.mitsubishielectric.ahu.appservice.fcasettingsserviceinterface;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

    /**
     * Callback interface for setting change events.
     */
public interface IFcaISettingsManagerCallback extends IInterface {
    void onDriveModeTransitionPopupsChange(boolean value) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaISettingsManagerCallback {
        @Override
        public IBinder asBinder () {return new Binder();}
    }
}
