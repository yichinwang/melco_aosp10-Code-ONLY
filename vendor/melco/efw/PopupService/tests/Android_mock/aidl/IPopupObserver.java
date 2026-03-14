/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import android.os.IInterface;
import android.os.RemoteException;

public interface IPopupObserver extends IInterface {
    void onChange(PopupStatus popupStatus) throws RemoteException;
}