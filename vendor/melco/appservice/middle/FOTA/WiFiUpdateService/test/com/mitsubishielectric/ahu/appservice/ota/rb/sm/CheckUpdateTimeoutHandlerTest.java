/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.os.Handler;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CheckUpdateTimeoutHandlerTest {
    @Mock private FOTAStateMachine mockStateMachine;
    private CheckUpdateTimeoutHandler mCheckUpdateTimeoutHandler;

    @Before
    public void setUp() {
        mCheckUpdateTimeoutHandler = new CheckUpdateTimeoutHandler(mockStateMachine);
    }

    @Test
    public void onTimeOut() {
        mCheckUpdateTimeoutHandler.onTimeOut();
        verify(mockStateMachine, times(1)).sendSMMessage(SMMessage.SM_MESSAGE_ESTIMATED_UPDATE_CHECK_TIME_PASSED);
    }
}
