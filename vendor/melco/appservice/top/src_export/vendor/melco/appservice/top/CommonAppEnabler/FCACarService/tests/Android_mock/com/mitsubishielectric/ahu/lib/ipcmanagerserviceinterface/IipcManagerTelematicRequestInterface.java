/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.RemoteException;

/**
 * Mock of IipcManagerTelematicRequestInterface class
 */
public class IipcManagerTelematicRequestInterface {
    public int mKind;
    public int mValue;
    public boolean mThrow = false;

    public void setStatus(int kind, int value) throws RemoteException {
        if (mThrow) {
            throw new RemoteException();
        }

        mKind = kind;
        mValue = value;
    }
}
