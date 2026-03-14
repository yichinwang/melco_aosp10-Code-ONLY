/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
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
public class ECallStateDialingTimerStartHandlerTest {
    @Mock
    private TimerController mTimerControllerMock;
    private ECallStateDialingTimerStartHandler mTimerStartHandler;

    @Before
    public void setUp() {
        mTimerStartHandler = new ECallStateDialingTimerStartHandler(mTimerControllerMock);
    }

    @Test(expected = NullPointerException.class)
    public void timerControllerIsNull() {
        mTimerStartHandler = new ECallStateDialingTimerStartHandler(null);
    }

    @Test
    public void startTimer() {
        mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_DIALING);
        verify(mTimerControllerMock, times(1)).onCallActionDialing();
    }

    @Test
    public void timerNotStartedWrongCallType() {
        for (ECallType callType : ECallType.values()) {
            if (callType != ECallType.TYPE_CALL_ECALL) {
                mTimerStartHandler.onCallStateChanged(callType, ECallStatus.STATE_CALL_DIALING);
            }
        }
        verifyZeroInteractions(mTimerControllerMock);
    }

    @Test
    public void timerNotStartedWrongCallStatus() {
        for (ECallStatus callStatus : ECallStatus.values()) {
            if (callStatus != ECallStatus.STATE_CALL_DIALING) {
                mTimerStartHandler.onCallStateChanged(ECallType.TYPE_CALL_ECALL, callStatus);
            }
        }
        verifyZeroInteractions(mTimerControllerMock);
    }
}