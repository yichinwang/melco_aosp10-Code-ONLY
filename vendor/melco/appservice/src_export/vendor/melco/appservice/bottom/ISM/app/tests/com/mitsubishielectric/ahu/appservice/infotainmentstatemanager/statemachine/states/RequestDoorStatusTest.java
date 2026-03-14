/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.ICpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ISplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.IHmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IIsmStateMachine;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class RequestDoorStatusTest {
    @Mock private IIsmStateMachine mIIsmStateMachineMock;

    @Mock private ICpuComSender mCpuComSenderMock;

    @Mock private ICpuCommandFactory mCpuCommandFactoryMock;

    @Mock private IHmiModeCommandSender mHmiModeCommandSenderMock;

    @Mock private ISplashBlackScreenDisabler mSplashBlackScreenDisablerMock;

    @InjectMocks private RequestDoorStatus mRequestDoorStatus;

    @Test
    public void onEnter() {
        mRequestDoorStatus.onEnter();

        verify(mCpuComSenderMock)
                .sendCommand(mCpuCommandFactoryMock.createDoorStatusGetRequestCommand());
    }

    @Test
    public void onDriverDoorClosed() {
        mRequestDoorStatus.onDriverDoorClosed();

        verify(mIIsmStateMachineMock).transitionTo(RequestStartupAnimationInUserOff.class);
    }

    @Test
    public void onAntitheftOrUserOn() {
        mRequestDoorStatus.onAntitheftOrUserOn();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInUserOn.class);
    }

    @Test
    public void onSystemStateIdle() {
        mRequestDoorStatus.onSystemStateIdle();

        verify(mHmiModeCommandSenderMock).sendSplashScreenCommand();
        verify(mSplashBlackScreenDisablerMock).splashScreenStatusChanged(true);
        verify(mIIsmStateMachineMock).transitionTo(RequestSplashInIdle.class);
    }
}
