/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CheckIfEndpointStartedUpCorrectlyTest {
    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IEndPointStatusHolder mEndPointStatusHolderMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmsFsmContext mContextMock;

    @InjectMocks private CheckIfEndpointStartedUpCorrectly mCheckIfEndpointStartedUpCorrectly;

    @Before
    public void setUp() {
        when(mIEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEpmDaemon() {
        mCheckIfEndpointStartedUpCorrectly =
                new CheckIfEndpointStartedUpCorrectly(
                        mIEpmsStateMachineMock,
                        mStartStopRequestHandlerMock,
                        null,
                        mEndPointStatusHolderMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullEndPointStatusHolder() {
        mCheckIfEndpointStartedUpCorrectly =
                new CheckIfEndpointStartedUpCorrectly(
                        mIEpmsStateMachineMock, mStartStopRequestHandlerMock, mEpmDaemonMock, null);
    }

    @Test
    public void onEnterSuccess() {
        when(mEpmDaemonMock.checkStartup()).thenReturn(true);

        mCheckIfEndpointStartedUpCorrectly.onEnter();

        verify(mIEpmsStateMachineMock, times(0)).transitionTo(StartupFailed.class);
    }

    @Test
    public void onEnterFailed() {
        mCheckIfEndpointStartedUpCorrectly.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onCheckStartupResultGetStatusSupportedTrue() {
        final boolean isGetStatusSupported = true;

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(
                EStartupResult.UNCONFIRMED, isGetStatusSupported);

        verify(mContextMock).setGetSupportedFlag(isGetStatusSupported);
    }

    @Test
    public void onCheckStartupResultGetStatusSupportedFalse() {
        final boolean isGetStatusSupported = false;

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(
                EStartupResult.UNCONFIRMED, isGetStatusSupported);

        verify(mContextMock).setGetSupportedFlag(isGetStatusSupported);
    }

    @Test
    public void onCheckStartupResultNoErrorNormalOperation() {
        final EStartupResult result = EStartupResult.NO_ERROR_NORMAL_OPERATION;

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mContextMock).setStartupResult(result);
        verify(mIEpmsStateMachineMock).transitionTo(GetCurrentVersion.class);
    }

    @Test
    public void onCheckStartupResultNoErrorUnderUpdate() {
        final EStartupResult result = EStartupResult.NO_ERROR_UNDER_UPDATE;

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mContextMock).setStartupResult(result);
        verify(mIEpmsStateMachineMock).transitionTo(GetCurrentVersion.class);
    }

    @Test
    public void onCheckStartupResultHwResetNotRequestedUnderUpdating() {
        final EStartupResult result = EStartupResult.BOOTLOADER_IS_CORRUPTED;
        when(mContextMock.getHwResetRequested()).thenReturn(false);
        when(mContextMock.getUpdating()).thenReturn(true);

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mContextMock).setStartupResult(result);
        verify(mIEpmsStateMachineMock).transitionTo(GetCurrentVersion.class);
    }

    @Test
    public void onCheckStartupResultHwResetNotRequestedNotUnderUpdating() {
        final EStartupResult result = EStartupResult.BOOTLOADER_IS_CORRUPTED;
        when(mContextMock.getHwResetRequested()).thenReturn(false);
        when(mContextMock.getUpdating()).thenReturn(false);

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mContextMock).setStartupResult(result);
        verify(mIEpmsStateMachineMock).transitionTo(RequestHwReset.class);
    }

    @Test
    public void onCheckStartupResultBootloaderIsCorruptedHwResetRequested() {
        final EStartupResult result = EStartupResult.BOOTLOADER_IS_CORRUPTED;
        when(mContextMock.getHwResetRequested()).thenReturn(true);

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onCheckStartupResultUnconfirmedHwResetRequested() {
        final EStartupResult result = EStartupResult.UNCONFIRMED;
        when(mContextMock.getHwResetRequested()).thenReturn(true);

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mIEpmsStateMachineMock).transitionTo(StartupFailed.class);
    }

    @Test
    public void onCheckStartupResultFwOrCfgCorruptedHwResetRequested() {
        final EStartupResult result = EStartupResult.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED;
        when(mContextMock.getHwResetRequested()).thenReturn(true);

        mCheckIfEndpointStartedUpCorrectly.onCheckStartupResult(result, true);

        verify(mEndPointStatusHolderMock).setEndPointStatus(result);
        verify(mIEpmsStateMachineMock).transitionTo(GetCurrentVersion.class);
    }
}
