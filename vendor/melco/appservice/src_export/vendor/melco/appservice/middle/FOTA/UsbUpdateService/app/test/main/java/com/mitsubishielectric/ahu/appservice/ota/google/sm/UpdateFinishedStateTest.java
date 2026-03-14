/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;

import android.os.Message;
import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import com.mitsubishielectric.ahu.appservice.ota.common.rearcamera.RearCameraStateTracker;

public class UpdateFinishedStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private RearCameraStateTracker mockRearCamerStateTracker;

    UpdateFinishedState updateFinishedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        updateFinishedState = new UpdateFinishedState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void processMessage_SM_MESSAGE_REAR_CAMERA_NOT_DISPLAYED() throws Exception {
        when(mockOuterFacade.getRearCameraStateTracker()).thenReturn(mockRearCamerStateTracker);
        assertTrue(updateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_REAR_CAMERA_NOT_DISPLAYED)));
    }

    @Test
    public void processMessage_NOT_HANDLED() {
        assertFalse(updateFinishedState.processMessage(getMessage(SMMessage.SM_MESSAGE_USB_COPY_SERVICE_CONNECTED)));
    }
}
