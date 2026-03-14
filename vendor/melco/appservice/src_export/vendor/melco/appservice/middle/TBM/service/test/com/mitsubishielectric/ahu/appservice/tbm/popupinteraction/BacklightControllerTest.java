/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IIsmErrorCallNotification;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BacklightControllerTest {

    private IIsmErrorCallNotification mIIsmErrorCallNotificationMock = mock(IIsmErrorCallNotification.class);

    private IBacklightController mBacklightController;

    public BacklightControllerTest() {
        mBacklightController = new BacklightController(mIIsmErrorCallNotificationMock);
    }

    @Test (expected = NullPointerException.class)
    public void createWithNullIIsmErrorCallNotification() {
        new BacklightController(null);
    }

    @Test
    public void turnOn() {
        mBacklightController.turnOn();

        verify(mIIsmErrorCallNotificationMock, times(1)).eCallErrorStatusChanged(EECallErrorStatus.ON);
    }

    @Test
    public void turnOff() {
        mBacklightController.turnOff();

        verify(mIIsmErrorCallNotificationMock, times(1)).eCallErrorStatusChanged(EECallErrorStatus.OFF);
    }
}