/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// ISecondAppStsCallback.aidl
package com.fca.uconnectservice;

import android.os.IInterface;
import android.os.RemoteException;

public interface ISecondAppStsCallback extends IInterface {

    /**
    * Notification that the 2ndPartyApp status has been changed.
    * @param array of SecondAppSts instances having package names of 2ndPartyApps
    * and appropriate status value for them
    */
    void onSecondAppStsChange(SecondAppSts[] updateStatus) throws RemoteException;

}
