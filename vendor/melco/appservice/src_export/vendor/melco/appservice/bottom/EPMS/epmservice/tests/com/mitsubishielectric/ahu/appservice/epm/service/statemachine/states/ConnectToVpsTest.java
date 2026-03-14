/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IEnsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVehiclePowerService;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVpsSubscriptionConrol;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class ConnectToVpsTest {
    @Mock private IEpmsFsmContext mContextMock;

    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEnsSubscriptionControl mEnsSubscriptionControlMock;

    @Mock private IVpsSubscriptionConrol mVpsSubscriptionConrolMock;

    @Mock private IVehiclePowerService mVehiclePowerServiceMock;

    @InjectMocks private ConnectToVps mConnectToVps;

    @Before
    public void prepare() {
        when(mIEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
    }

    @Test
    public void onEnter() {
        mConnectToVps.onEnter();

        verify(mVpsSubscriptionConrolMock).subscribeVpsListener();
    }

    @Test
    public void onAppStartTransitionToWaitForUsbConnected() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(true);
        mConnectToVps.onAppStart();
        verify(mContextMock).setSubscribedToEns(true);
        verify(mIEpmsStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onAppStartTransitionToStartupFailed() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(false);
        mConnectToVps.onAppStart();
        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onAppRestartTransitionToWaitForUsbConnected() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(true);
        mConnectToVps.onAppRestart();
        verify(mContextMock).setSubscribedToEns(true);
        verify(mIEpmsStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onAppRestartTransitionToStartupFailed() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(false);
        mConnectToVps.onAppRestart();
        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onAppResumeTransitionToWaitForUsbConnected() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(true);
        mConnectToVps.onAppResume();
        verify(mContextMock).setSubscribedToEns(true);
        verify(mIEpmsStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onAppResumeTransitionToStartupFailed() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(false);
        mConnectToVps.onAppResume();
        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onAppStopTransitionToWaitForUsbConnected() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(true);
        mConnectToVps.onAppStop();
        verify(mContextMock).setSubscribedToEns(true);
        verify(mIEpmsStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onAppStopTransitionToStartupFailed() {
        when(mEnsSubscriptionControlMock.subscribeEnsListener()).thenReturn(false);
        mConnectToVps.onAppStop();
        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }
}
