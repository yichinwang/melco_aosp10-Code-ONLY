/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
@PrepareForTest({MLog.class})
public class EpmsStateMachineTest {
    private static class DummyState1 extends AbstractEpmsState {
        public DummyState1(IEpmsStateMachine sm, IStartStopRequestHandler handler) {
            super(sm, handler);
        }
    }

    private static class DummyState2 extends AbstractEpmsState {
        public DummyState2(IEpmsStateMachine sm, IStartStopRequestHandler handler) {
            super(sm, handler);
        }
    }

    @Mock private IEpmsStateFactory mStateFactoryMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmsFsmContext mContextMock;

    @Mock private DummyState1 mStateMock1;
    @Mock private DummyState2 mStateMock2;

    @InjectMocks private EpmsStateMachine mEpmsStateMachine;

    @Before
    public void setUp() {

        when(mStateFactoryMock.getState(DummyState1.class, mEpmsStateMachine))
                .thenReturn(mStateMock1);
        when(mStateFactoryMock.getState(DummyState2.class, mEpmsStateMachine))
                .thenReturn(mStateMock2);

        MemberModifier.suppress(MemberMatcher.method(MLog.class, "i"));

        mEpmsStateMachine.transitionTo(DummyState1.class);
    }

    @Test
    public void transitionTo() {

        mEpmsStateMachine.transitionTo(DummyState2.class);

        verify(mStateMock1).onExit();
        verify(mStateMock2).onEnter();
    }

    @Test
    public void getContext() {
        assertEquals(mContextMock, mEpmsStateMachine.getContext());
    }

    @Test
    public void onStartStream() {

        mEpmsStateMachine.onStartStream();

        verify(mStateMock1).onStartStream();
    }

    @Test
    public void onStopStream() {

        mEpmsStateMachine.onStopStream();

        verify(mStateMock1).onStopStream();
    }

    @Test
    public void onCheckStartupResult() {

        mEpmsStateMachine.onCheckStartupResult(EStartupResult.NO_ERROR_NORMAL_OPERATION, true);

        verify(mStateMock1).onCheckStartupResult(EStartupResult.NO_ERROR_NORMAL_OPERATION, true);
    }

    @Test
    public void onHealtCheckFailure() {

        mEpmsStateMachine.onHealtCheckFailure();

        verify(mStateMock1).onHealtCheckFailure();
    }

    @Test
    public void onStartStreamResult() {

        mEpmsStateMachine.onStartStreamResult(EStartStopStreamResult.NO_ERROR);

        verify(mStateMock1).onStartStreamResult(EStartStopStreamResult.NO_ERROR);
    }

    @Test
    public void onStopStreamResult() {

        mEpmsStateMachine.onStopStreamResult(EStartStopStreamResult.NO_ERROR);

        verify(mStateMock1).onStopStreamResult(EStartStopStreamResult.NO_ERROR);
    }

    @Test
    public void onUpdateResult() {
        final EUpdateStatus updateStatus = EUpdateStatus.NO_ERROR;

        mEpmsStateMachine.onUpdateResult(EUpdateStatus.NO_ERROR);

        verify(mStateMock1).onUpdateResult(EUpdateStatus.NO_ERROR);
    }

    @Test
    public void onVersionRequestResult() {

        mEpmsStateMachine.onVersionRequestResult(new FwVersion());
    }

    @Test
    public void onEsmConnected() {

        mEpmsStateMachine.onEsmConnected();

        verify(mStateMock1).onEsmConnected();
    }

    @Test
    public void onFotaUpdate() {

        mEpmsStateMachine.onFotaUpdate("PATH");

        verify(mStateMock1).onFotaUpdate("PATH");
    }

    @Test
    public void onUsbConnected() {

        mEpmsStateMachine.onUsbConnected();

        verify(mStateMock1).onUsbConnected();
    }

    @Test
    public void onUsbDisconnected() {

        mEpmsStateMachine.onUsbDisconnected();

        verify(mStateMock1).onUsbDisconnected();
    }

    @Test
    public void onUsbConnectionTimeout() {
        mEpmsStateMachine.onUsbConnectionTimeout();

        verify(mStateMock1).onUsbConnectionTimeout();
    }

    @Test
    public void onAppStart() {

        mEpmsStateMachine.onAppStart();

        verify(mStateMock1).onAppStart();
    }

    @Test
    public void onAppStop() {

        mEpmsStateMachine.onAppStop();

        verify(mStateMock1).onAppStop();
    }

    @Test
    public void onAppResume() {

        mEpmsStateMachine.onAppResume();

        verify(mStateMock1).onAppResume();
    }

    @Test
    public void onAppRestart() {

        mEpmsStateMachine.onAppRestart();

        verify(mStateMock1).onAppRestart();
    }
}
