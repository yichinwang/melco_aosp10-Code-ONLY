/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;

/**
 * This class implements IAvailabilityChangeListener for receive user status changes
 */
public final class UserStatus extends IAvailabilityChangeListener.Stub implements IUserStatus {

    private boolean mUserStatusIsOn;

    @Override
    public boolean isUserOff() {
        return !mUserStatusIsOn;
    }

    @Override
    public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean status) throws RemoteException {
        if (eAvailabilityType == EAvailabilityType.UserOnOff) {
            mUserStatusIsOn = status;
        }
    }
}
