/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaCabinAudioStatusChange.aidl
package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.RemoteException;

public interface IFcaCabinAudioStatusChange {

    /**
    * Notification that the cabin audio status for RSE has changed.
    *
    * @param audioStatus, cabin audio status for the RSE.
    */
    void onCabinAudioStatusChanged(int audioStatus) throws RemoteException;
}
