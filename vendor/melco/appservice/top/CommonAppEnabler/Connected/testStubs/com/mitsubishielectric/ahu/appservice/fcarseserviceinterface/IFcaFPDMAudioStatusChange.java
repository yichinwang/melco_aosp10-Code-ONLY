/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaFPDMAudioStatusChange.aidl
package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.RemoteException;

public interface IFcaFPDMAudioStatusChange {

    /**
    * Notification that the FPDM headset audio status for RSE has changed.
    *
    * @param audioStatus, FPDM audio status for the RSE.
    */
    void onFPDMAudioStatusChanged(int audioStatus) throws RemoteException;

}
