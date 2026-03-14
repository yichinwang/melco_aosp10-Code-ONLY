/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcacarserviceinterface;

import com.mitsubishielectric.ahu.appservice.fcacarserviceinterface.ErrNo;

import android.os.RemoteException;
import android.os.IBinder;

public interface IFcaCarServiceInterface {

    public static class Stub implements IBinder, IFcaCarServiceInterface {

        public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) {
        }

        public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) {
        }

        public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) {
        }

        public int getInt(int lid, ErrNo errno) {
            return 0;
        }

        public long getLong(int lid, ErrNo errno) {
            return 0;
        }

        public float getFloat(int lid, ErrNo errno) {
            return 0.0f;
        }

        public boolean registerChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) {
            return true;
        }

        public boolean unregisterChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) {
            return true;
        }
    }

    default public void setInt(int lid, int value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
    }

    default public void setLong(int lid, long value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
    }

    default public void setFloat(int lid, float value, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
    }

    default public int getInt(int lid, ErrNo errno) throws RemoteException {
        return 0;
    }

    default public long getLong(int lid, ErrNo errno) throws RemoteException {
        return 0;
    }

    default public float getFloat(int lid, ErrNo errno) throws RemoteException {
        return 0.0f;
    }

    default public boolean registerChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
        return true;
    }

    default public boolean unregisterChange(int lid, IFcaCarServiceCallback callback, ErrNo errno) throws RemoteException {
        return true;
    }
}
