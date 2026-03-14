/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVehiclePowerService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SuspendTest {
    @Mock private IEpmsFsmContext mContextMock;

    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IVehiclePowerService mVehiclePowerServiceMock;

    @InjectMocks private Suspend mSuspend;

    @Before
    public void prepare() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullVehiclePowerService() {
        mSuspend = new Suspend(mStateMachineMock, mStartStopRequestHandlerMock, null);
    }

    @Test
    public void onEnter() {
        mSuspend.onEnter();
    }

    @Test
    public void onAppResume() {
        when(mContextMock.getSubscribedToEns()).thenReturn(true);

        mSuspend.onAppResume();

        verify(mStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onAppRestart() {
        when(mContextMock.getSubscribedToEns()).thenReturn(true);

        mSuspend.onAppRestart();

        verify(mStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onAppResumeSubscribeToEnsFailed() {
        when(mContextMock.getSubscribedToEns()).thenReturn(false);

        mSuspend.onAppResume();

        verify(mStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onAppRestartSubscribeToEnsFailed() {
        when(mContextMock.getSubscribedToEns()).thenReturn(false);

        mSuspend.onAppRestart();

        verify(mStateMachineMock).transitionTo(StartupFailed.class);
    }

    private void verifyNoInteractionsWithDependencies() {
        verifyNoInteractions(mStateMachineMock);
        verifyNoInteractions(mStartStopRequestHandlerMock);
        verifyNoInteractions(mVehiclePowerServiceMock);
    }

    @Test
    public void doesNothingWhenUsbDisconnectionHappened() {
        mSuspend.onUsbDisconnected();

        verifyNoInteractionsWithDependencies();
    }

    @Test
    public void doesNothingWhenOnAppStopHappened() {
        mSuspend.onAppStop();

        verifyNoInteractionsWithDependencies();
    }
}
