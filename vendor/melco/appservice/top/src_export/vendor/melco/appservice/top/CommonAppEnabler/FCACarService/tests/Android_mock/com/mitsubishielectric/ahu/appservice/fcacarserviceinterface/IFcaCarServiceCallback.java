/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarserviceinterface;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;

import android.os.RemoteException;
import android.os.IBinder;

public interface IFcaCarServiceCallback {

    public static class Stub implements IBinder, IFcaCarServiceCallback {
        public void onSetFailed(int lid) {
        }

        public void onIntChange(int lid, int value, ErrNo errno) {
        }

        public void onFloatChange(int lid, float value, ErrNo errno) {
        }
    }

    default public void onSetFailed(int lid) throws RemoteException {

    }

    default public void onIntChange(int lid, int value, ErrNo errno) throws RemoteException {

    }

    default public void onFloatChange(int lid, float value, ErrNo errno) throws RemoteException {

    }

    default public void onLongChange(int lid, long value, ErrNo errno) throws RemoteException {

    }
}
