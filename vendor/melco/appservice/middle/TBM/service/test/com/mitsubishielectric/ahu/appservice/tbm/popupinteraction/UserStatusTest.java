/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IIsmAvailabilityChange;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class UserStatusTest {
    private IUserStatus mUserStatus;

    @Before
    public void setUp() throws Exception {
        mUserStatus = new UserStatus();
    }

    @Test
    public void isUserOff() throws RemoteException {
        IAvailabilityChangeListener iAvailabilityChangeListener = (IAvailabilityChangeListener)mUserStatus;

        iAvailabilityChangeListener.onAvailabilityChange(EAvailabilityType.BtWifiOnOff, true);
        assertTrue(mUserStatus.isUserOff());

        iAvailabilityChangeListener.onAvailabilityChange(EAvailabilityType.UserOnOff, true);
        assertFalse(mUserStatus.isUserOff());

        iAvailabilityChangeListener.onAvailabilityChange(EAvailabilityType.UserOnOff, false);
        assertTrue(mUserStatus.isUserOff());
    }
}