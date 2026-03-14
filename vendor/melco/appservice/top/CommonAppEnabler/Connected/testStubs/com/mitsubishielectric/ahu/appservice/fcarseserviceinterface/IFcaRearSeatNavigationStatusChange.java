/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaRearSeatNavigationStatusChange.aidl
package com.mitsubishielectric.ahu.appservice.fcarseserviceinterface;

import android.os.RemoteException;

public interface IFcaRearSeatNavigationStatusChange {

    /**
    * Notification that the rear seat navigation status has changed.
    *
    * @param rearSeatNavStatus, REAR_SEAT_NAV_STATUS.
    */
    void onRearSeatNavigationStatusChanged(int rearSeatNavStatus) throws RemoteException;
}
