/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
public class UsbConnectionTimeoutTest {
    @Mock private IEpmsStateMachine mEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IUpdateStatusNotifier mUpdateStatusNotifierMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonAdapterMock;

    @InjectMocks private UsbConnectionTimeout mUsbConnectionTimeout;

    @Mock private IEpmsFsmContext mContextMock;

    @Test
    public void onEnter() {
        when(mEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mContextMock.getUpdating()).thenReturn(false);

        mUsbConnectionTimeout.onEnter();
        verify(mEpmsStateMachineMock).transitionTo(RequestHwReset.class);
    }

    @Test
    public void onEnterUnderUpdating() {
        when(mEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
        when(mContextMock.getUpdating()).thenReturn(true);

        mUsbConnectionTimeout.onEnter();
        verify(mEpmDaemonAdapterMock).usbConnectionTimeout();
    }

    @Test
    public void onUsbConnected() {
        mUsbConnectionTimeout.onUsbConnected();
        verify(mEpmsStateMachineMock).transitionTo(PrepareAvdeccComminication.class);
    }

    @Test
    public void doesNothingOnUsbDisconnected() {
        mUsbConnectionTimeout.onUsbDisconnected();

        verifyNoInteractions(mEpmsStateMachineMock);
        verifyNoInteractions(mStartStopRequestHandlerMock);
        verifyNoInteractions(mEpmDaemonAdapterMock);
    }

    @Test
    public void notifyFotaWithStatus() {
        final EUpdateStatus updateResult = EUpdateStatus.CHECK_VERSION_FAILED;
        when(mEpmsStateMachineMock.getContext()).thenReturn(mContextMock);

        mUsbConnectionTimeout.onUpdateResult(updateResult);

        verify(mUpdateStatusNotifierMock).notifyStatus(updateResult);
        verify(mContextMock).setUpdating(false);
    }
}
