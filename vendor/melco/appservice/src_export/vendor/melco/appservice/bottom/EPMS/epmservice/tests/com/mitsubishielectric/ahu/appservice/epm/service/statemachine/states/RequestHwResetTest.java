/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.times;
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
public class RequestHwResetTest {
    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmsFsmContext mContextMock;

    @InjectMocks private RequestHwReset mRequestHwReset;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEpmDaemon() {
        mRequestHwReset =
                new RequestHwReset(mIEpmsStateMachineMock, mStartStopRequestHandlerMock, null);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullStartStopRequestHandler() {
        mRequestHwReset = new RequestHwReset(mIEpmsStateMachineMock, null, mEpmDaemonMock);
    }

    @Test
    public void onEnterSuccess() {
        when(mIEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mEpmDaemonMock.hwReset()).thenReturn(true);
        when(mEpmDaemonMock.disconnect()).thenReturn(true);

        mRequestHwReset.onEnter();

        verify(mIEpmsStateMachineMock, times(0)).transitionTo(StartupFailed.class);
    }

    @Test
    public void onEnterFailedHwResetFailed() {
        when(mIEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mEpmDaemonMock.hwReset()).thenReturn(false);
        when(mEpmDaemonMock.disconnect()).thenReturn(true);

        mRequestHwReset.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onEnterFailedDisconnectFailed() {
        when(mIEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mEpmDaemonMock.disconnect()).thenReturn(false);

        mRequestHwReset.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }
}
