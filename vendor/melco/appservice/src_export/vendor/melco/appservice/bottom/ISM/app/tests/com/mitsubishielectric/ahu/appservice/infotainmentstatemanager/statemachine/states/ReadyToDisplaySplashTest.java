/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ReadyToDisplaySplashTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ISystemUiWindowsControlInterface mHmiDisplayModeControllerMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @InjectMocks private ReadyToDisplaySplash mReadyToDisplaySplash;

    @Test
    public void onEnter() {
        mReadyToDisplaySplash.onEnter();

        verify(mHmiModeCommandSenderMock).sendBlackScreenCommand(true);
        verify(mHmiDisplayModeControllerMock).hideFullHmi();
    }

    @Test
    public void onAntitheftOrUserOn() {
        mReadyToDisplaySplash.onAntitheftOrUserOn();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSystemStateIdle() {
        mReadyToDisplaySplash.onSystemStateIdle();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInIdle.class);
    }
}
