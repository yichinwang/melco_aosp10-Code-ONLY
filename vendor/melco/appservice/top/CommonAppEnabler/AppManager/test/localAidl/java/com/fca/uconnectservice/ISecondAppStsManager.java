/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// ISecondAppStsManager.aidl
package com.fca.uconnectservice;

import android.os.Binder;
import android.os.RemoteException;

public interface ISecondAppStsManager {
    /**
     * Register callback on 2ndPartyApp status changes
     *
     * @param callback to be notified of 2ndPartyApp status changes.
     */
    void registerSecondAppStsListener(ISecondAppStsCallback callBack) throws RemoteException;

    /**
     * Unregister callback on 2ndPartyApp status changes
     *
     * @param callback to be notified of 2ndPartyApp status changes.
     */
    void unregisterSecondAppStsListener(ISecondAppStsCallback callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements ISecondAppStsManager {

    }

}
