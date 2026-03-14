/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.when;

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
public class FirmwareOrConfigurationCorruptedTest {
    @Mock private IEpmsStateMachine mStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IEpmsFsmContext mContextMock;

    @InjectMocks private FirmwareOrConfigurationCorrupted mFirmwareOrConfigurationCorrupted;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullDaemon() {
        mFirmwareOrConfigurationCorrupted =
                new FirmwareOrConfigurationCorrupted(
                        mStateMachineMock, mStartStopRequestHandlerMock, null);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullStartStopRequestHandler() {
        mFirmwareOrConfigurationCorrupted =
                new FirmwareOrConfigurationCorrupted(mStateMachineMock, null, mEpmDaemonMock);
    }

    @Test
    public void onEnter() {
        mFirmwareOrConfigurationCorrupted.onEnter();

        verifyNoInteractions(mContextMock);
        verifyNoInteractions(mEpmDaemonMock);
        verifyNoInteractions(mStateMachineMock);
    }

    @Test
    public void onFotaUpdate() {
        when(mStateMachineMock.getContext()).thenReturn(mContextMock);

        final String path = "PATH";
        mFirmwareOrConfigurationCorrupted.onFotaUpdate(path);

        verify(mContextMock).setUpdating(true);
        verify(mEpmDaemonMock).startUpdate(path);
        verify(mStateMachineMock).transitionTo(SwUpdate.class);
    }
}
