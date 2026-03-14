/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.DisableEndPoint;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.WaitForUsbConnected;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class AbstractEpmsStateTest {
    @Mock(answer = Answers.CALLS_REAL_METHODS)
    private AbstractEpmsState mAbstractEpmsStateMock;

    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmsFsmContext mIEpmsFsmContextMock;

    private static final class EpmsConcreteState extends AbstractEpmsState {
        EpmsConcreteState(
                IEpmsStateMachine stateMachine, IStartStopRequestHandler startStopRequestHandler) {
            super(stateMachine, startStopRequestHandler);
        }
    }

    @InjectMocks private EpmsConcreteState mEpmsConcreteState;

    @Test
    public void transitionTo() {
        mEpmsConcreteState.transitionTo(EpmsConcreteState.class);

        verify(mIEpmsStateMachineMock).transitionTo(EpmsConcreteState.class);
        verify(mAbstractEpmsStateMock, times(0)).transitionTo(EpmsConcreteState.class);
    }

    @Test
    public void getContext() {
        doReturn(mIEpmsFsmContextMock).when(mIEpmsStateMachineMock).getContext();

        assertEquals(mIEpmsFsmContextMock, mEpmsConcreteState.getContext());

        verify(mAbstractEpmsStateMock, times(0)).getContext();
    }

    @Test
    public void onEnter() {
        mEpmsConcreteState.onEnter();

        verify(mAbstractEpmsStateMock, times(0)).onEnter();
    }

    @Test
    public void onExit() {
        mEpmsConcreteState.onExit();

        verify(mAbstractEpmsStateMock, times(0)).onExit();
    }

    @Test
    public void stateName() {
        assertEquals(EpmsConcreteState.class.getSimpleName(), mEpmsConcreteState.stateName());

        verify(mAbstractEpmsStateMock, times(0)).stateName();
    }

    @Test
    public void onStartStream() {
        mEpmsConcreteState.onStartStream();

        verify(mAbstractEpmsStateMock, times(0)).onStartStream();
    }

    @Test
    public void onStopStream() {
        mEpmsConcreteState.onStopStream();

        verify(mAbstractEpmsStateMock, times(0)).onStopStream();
    }

    @Test
    public void onEsmConnected() {
        mEpmsConcreteState.onEsmConnected();

        verify(mAbstractEpmsStateMock, times(0)).onEsmConnected();
    }

    @Test
    public void onFotaUpdate() {
        mEpmsConcreteState.onFotaUpdate("PATH");

        verify(mAbstractEpmsStateMock, times(0)).onFotaUpdate(anyString());
    }

    @Test
    public void onUsbConnected() {
        mEpmsConcreteState.onUsbConnected();

        verify(mAbstractEpmsStateMock, times(0)).onUsbConnected();
    }

    @Test
    public void onUsbDisconnected() {
        mEpmsConcreteState.onUsbDisconnected();

        verify(mAbstractEpmsStateMock, times(0)).onUsbDisconnected();
        verify(mIEpmsStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onUsbConnectionTimeout() {
        mEpmsConcreteState.onUsbConnectionTimeout();

        verify(mAbstractEpmsStateMock, times(0)).onUsbConnectionTimeout();
    }

    @Test
    public void onAppRestart() {
        mEpmsConcreteState.onAppRestart();

        verify(mAbstractEpmsStateMock, times(0)).onAppRestart();
    }

    @Test
    public void onAppResume() {
        mEpmsConcreteState.onAppResume();

        verify(mAbstractEpmsStateMock, times(0)).onAppResume();
    }

    @Test
    public void onAppStart() {
        mEpmsConcreteState.onAppStart();

        verify(mAbstractEpmsStateMock, times(0)).onAppStart();
    }

    @Test
    public void onAppStop() {
        doReturn(mIEpmsFsmContextMock).when(mIEpmsStateMachineMock).getContext();

        mEpmsConcreteState.onAppStop();

        verify(mIEpmsFsmContextMock, times(1)).setUpdating(false);
        verify(mIEpmsFsmContextMock).setHwResetRequested(false);
        verify(mIEpmsStateMachineMock).transitionTo(DisableEndPoint.class);
    }

    @Test
    public void onCheckStartupResult() {
        mEpmsConcreteState.onCheckStartupResult(EStartupResult.NO_ERROR_NORMAL_OPERATION, true);

        verify(mAbstractEpmsStateMock, times(0))
                .onCheckStartupResult(any(EStartupResult.class), anyBoolean());
    }

    @Test
    public void onHealtCheckFailure() {
        mEpmsConcreteState.onHealtCheckFailure();

        verify(mAbstractEpmsStateMock, times(0)).onHealtCheckFailure();
    }

    @Test
    public void onStartStreamResult() {
        mEpmsConcreteState.onStartStreamResult(EStartStopStreamResult.NO_ERROR);

        verify(mAbstractEpmsStateMock, times(0))
                .onStartStreamResult(any(EStartStopStreamResult.class));
    }

    @Test
    public void onStopStreamResult() {
        mEpmsConcreteState.onStopStreamResult(EStartStopStreamResult.NO_ERROR);

        verify(mAbstractEpmsStateMock, times(0))
                .onStopStreamResult(any(EStartStopStreamResult.class));
    }

    @Test
    public void onUpdateResult() {
        mEpmsConcreteState.onUpdateResult(EUpdateStatus.NO_ERROR);

        verify(mAbstractEpmsStateMock, times(0)).onUpdateResult(any());
    }

    @Test
    public void onVersionRequestResult() {
        mEpmsConcreteState.onVersionRequestResult(new FwVersion());

        verify(mAbstractEpmsStateMock, times(0)).onVersionRequestResult(any(FwVersion.class));
    }
}
