/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IStartStopStreamResultNotifier;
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
public class NormalOperationTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IAmmSubscriptionControl mAmmSubscriptionControlMock;

    @Mock private IStartStopStreamResultNotifier mStartStopStreamResultNotifierMock;

    @Mock private IEpmsFsmContext mContextMock;

    @InjectMocks private NormalOperation mNormalOperation;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullDaemon() {
        mNormalOperation =
                new NormalOperation(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        null,
                        mAmmSubscriptionControlMock,
                        mStartStopStreamResultNotifierMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullAmmSubscriptionControl() {
        mNormalOperation =
                new NormalOperation(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mEpmDaemonMock,
                        null,
                        mStartStopStreamResultNotifierMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullStreamResultNotifier() {
        mNormalOperation =
                new NormalOperation(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mEpmDaemonMock,
                        mAmmSubscriptionControlMock,
                        null);
    }

    @Test
    public void onEnter() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);

        mNormalOperation.onEnter();

        verify(mContextMock).setHwResetRequested(false);
        verify(mAmmSubscriptionControlMock).subscribeAmmListener();
    }

    @Test
    public void onUsbDisconnected() {
        mNormalOperation.onUsbDisconnected();

        verify(mStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onHealtCheckFailure() {
        mNormalOperation.onHealtCheckFailure();

        verify(mStateMachineMock).transitionTo(WaitForUsbConnected.class);
    }

    @Test
    public void onStartStream() {
        mNormalOperation.onStartStream();

        verify(mStartStopRequestHandlerMock).startStream();
    }

    @Test
    public void onStopStream() {
        mNormalOperation.onStopStream();

        verify(mStartStopRequestHandlerMock).stopStream();
    }

    @Test
    public void onStartStreamResult() {
        mNormalOperation.onStartStreamResult(EStartStopStreamResult.NO_ERROR);
        verify(mStartStopStreamResultNotifierMock)
                .notifyStartResult(EStartStopStreamResult.NO_ERROR);
    }

    @Test
    public void onStopStreamResult() {
        mNormalOperation.onStopStreamResult(EStartStopStreamResult.NO_ERROR);
        verify(mStartStopStreamResultNotifierMock)
                .notifyStopResult(EStartStopStreamResult.NO_ERROR);
    }

    @Test
    public void onFotaUpdate() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);

        final String path = "PATH";
        mNormalOperation.onFotaUpdate(path);

        verify(mAmmSubscriptionControlMock).unsubscribeAmmListener();
        verify(mEpmDaemonMock).startUpdate(path);
        verify(mStateMachineMock).getContext();
        verify(mContextMock).setUpdating(true);
        verify(mStateMachineMock).transitionTo(SwUpdate.class);
    }
}
