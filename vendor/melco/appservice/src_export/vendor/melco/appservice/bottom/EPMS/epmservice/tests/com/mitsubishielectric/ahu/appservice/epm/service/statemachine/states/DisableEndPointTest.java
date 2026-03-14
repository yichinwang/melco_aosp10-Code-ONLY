/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DisableEndPointTest {
    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IAmmSubscriptionControl mAmmSubscriptionControlMock;

    @InjectMocks private DisableEndPoint mDisableEndPoint;

    @Test
    public void onEnter() {
        mDisableEndPoint.onEnter();

        verify(mEpmDaemonMock).stopUpdate();
        verify(mEpmDaemonMock).stopHealthCheck();
        verify(mEpmDaemonMock).stopDiagRead();
        verify(mAmmSubscriptionControlMock).unsubscribeAmmListener();
        verify(mEpmDaemonMock).disconnect();
        verify(mEpmDaemonMock).disableEndpoint();

        verify(mIEpmsStateMachineMock).transitionTo(Suspend.class);

        verifyNoMoreInteractionsWithDependencies();
    }

    private void verifyNoMoreInteractionsWithDependencies() {
        verifyNoMoreInteractions(mEpmDaemonMock);
        verifyNoMoreInteractions(mAmmSubscriptionControlMock);
        verifyNoMoreInteractions(mIEpmsStateMachineMock);
        verifyNoMoreInteractions(mStartStopRequestHandlerMock);
    }

    @Test
    public void doesNothingWhenUsbDisconnectionHappened() {
        mDisableEndPoint.onUsbDisconnected();

        verifyNoMoreInteractionsWithDependencies();
    }

    @Test
    public void doesNothingWhenOnAppStopHappened() {
        mDisableEndPoint.onAppStop();

        verifyNoMoreInteractionsWithDependencies();
    }
}
