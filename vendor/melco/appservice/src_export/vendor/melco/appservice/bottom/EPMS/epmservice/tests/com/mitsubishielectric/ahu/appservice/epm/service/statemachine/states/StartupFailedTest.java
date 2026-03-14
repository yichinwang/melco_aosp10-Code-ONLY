/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateStatusNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class StartupFailedTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IEpmsFsmContext mContextMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;
    @Mock private IEpmDaemonAdapter mEpmDaemonAdapterMock;
    @Mock private IUpdateStatusNotifier mUpdateStatusNotifierMock;

    @InjectMocks private StartupFailed mStartupFailed;

    @Before
    public void setUp() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);
    }

    @Test
    public void constructorTest() {
        mStartupFailed =
                new StartupFailed(
                        mStateMachineMock, mStartStopRequestHandlerMock,
                        mEpmDaemonAdapterMock, mUpdateStatusNotifierMock);
    }

    @Test
    public void onEnterUnderUpdating() {
        when(mContextMock.getUpdating()).thenReturn(true);

        mStartupFailed.onEnter();

        verify(mEpmDaemonAdapterMock).stopUpdate();
        verify(mUpdateStatusNotifierMock).notifyStatus(EUpdateStatus.ENDPOINT_REBOOT_FAILED);
    }

    @Test
    public void onEnterNotUnderUpdating() {
        when(mContextMock.getUpdating()).thenReturn(false);

        mStartupFailed.onEnter();

        verifyZeroInteractions(mEpmDaemonAdapterMock);
        verifyZeroInteractions(mUpdateStatusNotifierMock);
    }
}
