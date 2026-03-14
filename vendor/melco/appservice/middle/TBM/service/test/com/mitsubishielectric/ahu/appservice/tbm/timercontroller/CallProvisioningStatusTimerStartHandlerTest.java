/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"com.mitsubishielectric.ahu.efw.lib.common.MLog", })
@PrepareForTest({TimerController.class})
public class CallProvisioningStatusTimerStartHandlerTest {
    @Mock
    private TimerController mTimerControllerMock;

    private CallProvisioningStatusTimerStartHandler mTimerStartHandler;

    @Before
    public void setUp() {
        mTimerStartHandler = new CallProvisioningStatusTimerStartHandler(mTimerControllerMock);
    }

    @Test(expected = NullPointerException.class)
    public void timerControllerIsNull() {
        mTimerStartHandler = new CallProvisioningStatusTimerStartHandler(null);
    }

    @Test
    public void startTimer() {
        mTimerStartHandler.onProvisioningChanged(true, ECallType.TYPE_CALL_ECALL);
        verify(mTimerControllerMock, times(1)).onProvisioningTrue();
    }

    @Test
    public void onProvisioningTimerNotStarted() {
        mTimerStartHandler.onProvisioningChanged(false, ECallType.TYPE_CALL_ECALL);
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void onCallTypeTimerNotStarted() {
        mTimerStartHandler.onProvisioningChanged(true, ECallType.TYPE_CALL_ASSIST);
        verifyZeroInteractions(mTimerControllerMock);
    }
}