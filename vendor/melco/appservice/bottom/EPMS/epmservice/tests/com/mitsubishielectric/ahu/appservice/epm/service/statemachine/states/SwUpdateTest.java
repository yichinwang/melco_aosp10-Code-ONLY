/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateStatusNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class SwUpdateTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IUpdateStatusNotifier mUpdateStatusNotifierMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IEpmsFsmContext mContextMock;

    @InjectMocks private SwUpdate mSwUpdate;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullUpdateStatusNotifier() {
        mSwUpdate =
                new SwUpdate(mStateMachineMock, mStartStopRequestHandlerMock, null, mEpmDaemonMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEpmDaemon() {
        mSwUpdate =
                new SwUpdate(
                        mStateMachineMock,
                        mStartStopRequestHandlerMock,
                        mUpdateStatusNotifierMock,
                        null);
    }

    @Test
    public void onEnterContinueUpdate() {
        mSwUpdate.onEnter();

        verify(mEpmDaemonMock).continueUpdate();
    }

    @Test
    public void onUpdateResultNoError() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);

        final EUpdateStatus updateStatus = EUpdateStatus.NO_ERROR;
        mSwUpdate.onUpdateResult(updateStatus);

        verify(mUpdateStatusNotifierMock).notifyStatus(updateStatus);
        verify(mStateMachineMock).getContext();
        verify(mContextMock).setUpdating(false);
        verify(mStateMachineMock).transitionTo(StartDiagRead.class);
    }

    @Test
    public void onUpdateResultAnyError() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);

        final EUpdateStatus updateStatus = EUpdateStatus.WRITE_CFG_FAILED;
        mSwUpdate.onUpdateResult(updateStatus);

        verify(mUpdateStatusNotifierMock).notifyStatus(updateStatus);
        verify(mStateMachineMock).getContext();
        verify(mContextMock).setUpdating(false);
        verify(mStateMachineMock).transitionTo(NormalOperation.class);
    }
}
