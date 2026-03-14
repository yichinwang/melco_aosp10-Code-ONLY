/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StartDiagReadTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IEpmsFsmContext mContextMock;

    @InjectMocks private StartDiagRead mStartDiagRead;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullDaemon() {
        mStartDiagRead = new StartDiagRead(mStateMachineMock, mStartStopRequestHandlerMock, null);
    }

    @Test
    public void onEnterGetStatusIsSupported() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mContextMock.isGetStatusSupported()).thenReturn(true);

        mStartDiagRead.onEnter();

        verify(mEpmDaemonMock).startHealthCheck();
        verify(mEpmDaemonMock).startDiagRead();
    }

    @Test
    public void onEnterGetStatusIsNotSupported() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mContextMock.isGetStatusSupported()).thenReturn(false);

        mStartDiagRead.onEnter();

        verify(mEpmDaemonMock).startDiagRead();
    }
}
