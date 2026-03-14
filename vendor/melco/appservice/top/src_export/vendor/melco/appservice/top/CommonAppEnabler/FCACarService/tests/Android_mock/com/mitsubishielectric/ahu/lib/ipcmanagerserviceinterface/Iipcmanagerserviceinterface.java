/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.IBinder;
import android.os.RemoteException;

/**
 * Mock of Iipcmanagerserviceinterface class
 */
public class Iipcmanagerserviceinterface implements IBinder {
    public static class Stub {
        public static Iipcmanagerserviceinterface asInterface(IBinder binder) {
            if (binder == null) {
                return null;
            }
            return (Iipcmanagerserviceinterface)binder;
        }
    }

    public IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface;
    public boolean mThrow = false;

    public IipcManagerTelematicRequestInterface getBinderForTelematicRequest() throws RemoteException {
        if (mThrow) {
            throw new RemoteException();
        }

        return mIipcManagerTelematicRequestInterface;
    }
}
