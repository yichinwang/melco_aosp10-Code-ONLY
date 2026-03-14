/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionSetter;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.ITimer;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WaitForUsbConnectedTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IAvbInterfaceLinkStatusProvider mUsbInterfaceLinkStatusProviderMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IEndPointStatusHolder mEndPointStatusHolderMock;

    @Mock private ITimer mTimerMock;

    @Mock private IEpmsFsmContext mContextMock;

    @Mock private ILinkStatusNotification mLinkStatusNotification;

    @Mock private ISavedFwVersionSetter mSavedFwVersionSetter;

    @Mock private IAmmSubscriptionControl mAmmSubscriptionControl;

    @InjectMocks private WaitForUsbConnected mWaitForUsbConnected;

    @Before
    public void setUp() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullProvider() {
        mWaitForUsbConnected =
                new WaitForUsbConnected(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        null,
                        mEpmDaemonMock,
                        mEndPointStatusHolderMock,
                        mTimerMock,
                        mLinkStatusNotification,
                        mSavedFwVersionSetter,
                        mAmmSubscriptionControl);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullDaemon() {
        mWaitForUsbConnected =
                new WaitForUsbConnected(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mUsbInterfaceLinkStatusProviderMock,
                        null,
                        mEndPointStatusHolderMock,
                        mTimerMock,
                        mLinkStatusNotification,
                        mSavedFwVersionSetter,
                        mAmmSubscriptionControl);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEndPointStatusHolder() {
        mWaitForUsbConnected =
                new WaitForUsbConnected(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mUsbInterfaceLinkStatusProviderMock,
                        mEpmDaemonMock,
                        null,
                        mTimerMock,
                        mLinkStatusNotification,
                        mSavedFwVersionSetter,
                        mAmmSubscriptionControl);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullLinkStatusNotificator() {
        mWaitForUsbConnected =
                new WaitForUsbConnected(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mUsbInterfaceLinkStatusProviderMock,
                        mEpmDaemonMock,
                        mEndPointStatusHolderMock,
                        mTimerMock,
                        null,
                        mSavedFwVersionSetter,
                        mAmmSubscriptionControl);
    }

    public void constructorWithNullAmmSubscriptionControl() {
        mWaitForUsbConnected =
                new WaitForUsbConnected(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mUsbInterfaceLinkStatusProviderMock,
                        mEpmDaemonMock,
                        mEndPointStatusHolderMock,
                        mTimerMock,
                        mLinkStatusNotification,
                        mSavedFwVersionSetter,
                        null);
    }

    @Test
    public void onEnterNotifyLinkDown() {
        mWaitForUsbConnected.onEnter();

        verify(mLinkStatusNotification).notifyLinkStatus(false);
    }

    @Test
    public void onEnterStartsUsbConnectionTimer() {
        mWaitForUsbConnected.onEnter();

        verify(mTimerMock).start();
    }

    @Test
    public void onEnterSwUpdateTransitionToPrepareAvdeccComminication() {
        when(mContextMock.getUpdating()).thenReturn(true);
        when(mUsbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(true);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock).transitionTo(PrepareAvdeccComminication.class);
        verify(mEpmDaemonMock, times(0)).enableEndpoint();
    }

    @Test
    public void onSwUpdateEnterFailed() {
        when(mContextMock.getUpdating()).thenReturn(true);
        when(mUsbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(false);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock, times(0)).transitionTo(StartupFailed.class);
        verify(mStateMachineMock, times(0)).transitionTo(PrepareAvdeccComminication.class);
        verify(mEpmDaemonMock, times(0)).enableEndpoint();
    }

    @Test
    public void onEnterHwResetTransitionToPrepareAvdeccComminication() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getHwResetRequested()).thenReturn(true);
        when(mUsbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(true);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock).transitionTo(PrepareAvdeccComminication.class);
        verify(mEpmDaemonMock, times(0)).enableEndpoint();
    }

    @Test
    public void onHwResetEnterFailed() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getHwResetRequested()).thenReturn(true);
        when(mUsbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(false);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock, times(0)).transitionTo(StartupFailed.class);
        verify(mStateMachineMock, times(0)).transitionTo(PrepareAvdeccComminication.class);
        verify(mEpmDaemonMock, times(0)).enableEndpoint();
    }

    @Test
    public void onEnterTransitionToStartupFailed() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getHwResetRequested()).thenReturn(false);
        when(mEpmDaemonMock.enableEndpoint()).thenReturn(false);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onEnterTransitionToPrepareAvdeccComminication() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getHwResetRequested()).thenReturn(false);
        when(mEpmDaemonMock.enableEndpoint()).thenReturn(true);
        when(mUsbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(true);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock).transitionTo(PrepareAvdeccComminication.class);
    }

    @Test
    public void onEnterFailed() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getHwResetRequested()).thenReturn(false);
        when(mEpmDaemonMock.enableEndpoint()).thenReturn(true);
        when(mUsbInterfaceLinkStatusProviderMock.isEavbInterfaceConnected()).thenReturn(false);

        mWaitForUsbConnected.onEnter();

        onEnterCoreSequenceChecker();
        verify(mStateMachineMock, times(0)).transitionTo(StartupFailed.class);
        verify(mStateMachineMock, times(0)).transitionTo(PrepareAvdeccComminication.class);
    }

    public void onEnterCoreSequenceChecker() {
        verify(mTimerMock).start();
        verify(mContextMock).setStartupResult(EStartupResult.UNCONFIRMED);
        verify(mEndPointStatusHolderMock).setEndPointStatus(EStartupResult.UNCONFIRMED);
        verify(mEpmDaemonMock, times(1)).stopDiagRead();
        verify(mEpmDaemonMock, times(1)).stopHealthCheck();
        verify(mEpmDaemonMock, times(1)).disconnect();
        verify(mSavedFwVersionSetter, times(1)).setFwVersion(null);
        verify(mAmmSubscriptionControl, times(1)).unsubscribeAmmListener();
    }

    @Test
    public void onEnterCleanFwVersion() {
        mWaitForUsbConnected.onEnter();

        verify(mSavedFwVersionSetter, times(1)).setFwVersion(null);
    }

    @Test
    public void onUsbConnected() {
        mWaitForUsbConnected.onUsbConnected();

        verify(mStateMachineMock).transitionTo(PrepareAvdeccComminication.class);
    }

    @Test
    public void onUsbConnectionTimeout() {
        mWaitForUsbConnected.onUsbConnectionTimeout();

        verify(mStateMachineMock).transitionTo(UsbConnectionTimeout.class);
    }

    @Test
    public void onExit() {
        mWaitForUsbConnected.onExit();

        verify(mTimerMock).stop();
    }

    @Test
    public void appStopReceived() {
        mWaitForUsbConnected.onAppStop();

        verify(mStateMachineMock).transitionTo(DisableEndPoint.class);
    }

    @Test
    public void doesNothingWhenUsbDisconnectionHappened() {
        mWaitForUsbConnected.onUsbDisconnected();

        verifyNoInteractions(mStateMachineMock);
        verifyNoInteractions(mStartStopRequestHandlerMock);
        verifyNoInteractions(mUsbInterfaceLinkStatusProviderMock);
        verifyNoInteractions(mEpmDaemonMock);
        verifyNoInteractions(mEndPointStatusHolderMock);
        verifyNoInteractions(mTimerMock);
        verifyNoInteractions(mContextMock);
    }
}
