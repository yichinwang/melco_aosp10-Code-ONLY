/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaPopupStateCallBack.aidl
package com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface;

import android.os.IInterface;
import android.os.RemoteException;

public interface IFCAPopupStateCallback extends IInterface {
    /**
     * Notification on state changed
     *
     * @param popupTypeID indicates the type of pop-up being displayed.
     * @param popupState of the pop-up.
     */
    void onPopupStateChange(int popupTypeID, int popupState) throws RemoteException;
}
