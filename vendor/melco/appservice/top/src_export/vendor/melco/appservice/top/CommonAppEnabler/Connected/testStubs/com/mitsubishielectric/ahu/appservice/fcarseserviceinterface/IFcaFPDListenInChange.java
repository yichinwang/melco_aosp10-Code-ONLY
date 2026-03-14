/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaFPDListenInChange.aidl
package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.RemoteException;

public interface IFcaFPDListenInChange {

    /**
    * Notification that the Front Passenger Display Listen In has changed.
    *
    * @param activated, true if the front passenger display Listen In has been activated and
    * false if it has been deactivated.
    */
    void onFPDListenInChanged(boolean activated) throws RemoteException;
}
