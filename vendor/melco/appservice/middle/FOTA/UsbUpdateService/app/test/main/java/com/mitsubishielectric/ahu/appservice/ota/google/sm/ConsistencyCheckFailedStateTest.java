/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.sm;


import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.ota.google.status.IUpdateStatusSetter;
import com.mitsubishielectric.ahu.appservice.ota.google.status.UPDATE_STATUS;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ConsistencyCheckFailedStateTest {

    @Mock private OuterFacade mockOuterFacade;
    @Mock private USBAbstractSM mockStateMachine;
    @Mock private IUpdateStatusSetter mockIUpdateStatusSetter;

    private ConsistencyCheckFailedState mConsistencyCheckFailedState;

    private Message getMessage(SMMessage message) {
        return Message.obtain(mock(Handler.class), message.val);
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        when(mockOuterFacade.getUpdateStatusSetter()).thenReturn(mockIUpdateStatusSetter);

        mConsistencyCheckFailedState = new ConsistencyCheckFailedState(mockStateMachine, mockOuterFacade);
    }

    @Test
    public void test_UPDATE_STATUS_UPDATE_FAILED_CONSISTENCY_CHECK_FAILED_on_enter() {
        mConsistencyCheckFailedState.enter();
        verify(mockIUpdateStatusSetter).setStatus(UPDATE_STATUS.UPDATE_FAILED_CONSISTENCY_CHECK_FAILED);
    }
}
