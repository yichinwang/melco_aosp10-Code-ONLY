/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.EpmdEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.HealthCheckStartupResultTask;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.HwResetRequestedTask;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.LinkStatusNotificationTask;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.StartAudioStreamResultTask;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.StopAudioStreamResultTask;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.UpdateResultTask;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.VersionRequestResultTask;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.concurrent.Executor;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    IEpmdCallback.Stub.class,
    EpmdEventTaskCreator.class,
    HealthCheckStartupResultTask.class,
    StartAudioStreamResultTask.class,
    StopAudioStreamResultTask.class,
    UpdateResultTask.class,
    LinkStatusNotificationTask.class,
    VersionRequestResultTask.class,
    HwResetRequestedTask.class,
    MLog.class
})
public class EpmdCallbackTest {
    private final Executor mExecutorMock;
    private final EpmdEventTaskCreator mEpmdEventTaskCreatorMock;
    private final HealthCheckStartupResultTask mHealthCheckStartupResultTaskMock;
    private final StartAudioStreamResultTask mStartAudioStreamResultTaskMock;
    private final StopAudioStreamResultTask mStopAudioStreamResultTaskMock;
    private final LinkStatusNotificationTask mLinkStatusNotificationTask;
    private final UpdateResultTask mUpdateResultTaskMock;
    private final VersionRequestResultTask mVersionRequestResultTaskMock;
    private final HwResetRequestedTask mHwResetRequestedTaskMock;

    private final EpmdCallback mEpmdCallback;

    public EpmdCallbackTest() {
        MemberModifier.suppress(MemberMatcher.everythingDeclaredIn(IEpmdCallback.Stub.class));
        mockStatic(MLog.class);

        mExecutorMock = mock(Executor.class);
        mEpmdEventTaskCreatorMock = mock(EpmdEventTaskCreator.class);

        mEpmdCallback = new EpmdCallback(mExecutorMock, mEpmdEventTaskCreatorMock);

        mHealthCheckStartupResultTaskMock = mock(HealthCheckStartupResultTask.class);
        mStartAudioStreamResultTaskMock = mock(StartAudioStreamResultTask.class);
        mStopAudioStreamResultTaskMock = mock(StopAudioStreamResultTask.class);
        mLinkStatusNotificationTask = mock(LinkStatusNotificationTask.class);
        mUpdateResultTaskMock = mock(UpdateResultTask.class);
        mVersionRequestResultTaskMock = mock(VersionRequestResultTask.class);
        mHwResetRequestedTaskMock = mock(HwResetRequestedTask.class);
    }

    @Test
    public void onCheckStartupResult() throws RemoteException {
        when(mEpmdEventTaskCreatorMock.createCheckStartupResultTask(
                        EStartupResult.NO_ERROR_UNDER_UPDATE, true))
                .thenReturn(mHealthCheckStartupResultTaskMock);

        final byte checkStartupResult = 1;
        mEpmdCallback.onCheckStartupResult(checkStartupResult, true);

        verify(mExecutorMock).execute(mHealthCheckStartupResultTaskMock);
    }

    @Test
    public void onCheckStartupResultInvalidValue() throws RemoteException {
        final byte wrongCheckStartupResult = 6;
        mEpmdCallback.onCheckStartupResult(wrongCheckStartupResult, true);

        verifyZeroInteractions(mExecutorMock);
    }

    @Test
    public void onStartAudioStreamResult() throws RemoteException {
        final byte response = 0;
        final EStartStopStreamResult result = EStartStopStreamResult.fromInt(response);

        when(mEpmdEventTaskCreatorMock.createStartAudioStreamResultTask(result))
                .thenReturn(mStartAudioStreamResultTaskMock);

        mEpmdCallback.onStartAudioStreamResult(response);

        verify(mExecutorMock).execute(mStartAudioStreamResultTaskMock);
    }

    @Test
    public void onStopAudioStreamResult() throws RemoteException {
        final byte response = 0;
        final EStartStopStreamResult result = EStartStopStreamResult.fromInt(response);

        when(mEpmdEventTaskCreatorMock.createStopAudioStreamResultTask(result))
                .thenReturn(mStopAudioStreamResultTaskMock);

        mEpmdCallback.onStopAudioStreamResult(response);

        verify(mExecutorMock).execute(mStopAudioStreamResultTaskMock);
    }

    @Test
    public void onUpdateResultTest() throws RemoteException {
        final byte b = 0;

        when(mEpmdEventTaskCreatorMock.createUpdateResultTask(EUpdateStatus.values()[b]))
                .thenReturn(mUpdateResultTaskMock);

        mEpmdCallback.onUpdateResult(b);

        verify(mExecutorMock).execute(mUpdateResultTaskMock);
    }

    @Test
    public void onVersionRequestResult() throws RemoteException {
        final FwVersion version = new FwVersion();

        when(mEpmdEventTaskCreatorMock.createVersionRequestResultTask(any()))
                .thenReturn(mVersionRequestResultTaskMock);

        mEpmdCallback.onVersionRequestResult(version);

        verify(mExecutorMock).execute(mVersionRequestResultTaskMock);
    }

    @Test
    public void onLinkStatusChanged() throws RemoteException {
        when(mEpmdEventTaskCreatorMock.createLinkStatusNotificationTask(true))
                .thenReturn(mLinkStatusNotificationTask);

        mEpmdCallback.onLinkStatusChanged(true);

        verify(mExecutorMock).execute(mLinkStatusNotificationTask);
    }

    @Test
    public void onHwResetRequested() throws RemoteException {
        when(mEpmdEventTaskCreatorMock.createHwResetRequestedTask())
                .thenReturn(mHwResetRequestedTaskMock);

        mEpmdCallback.onHwResetRequested();

        verify(mExecutorMock).execute(mHwResetRequestedTaskMock);
    }
}
