/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    EpmdEventTaskCreator.class,
    FwVersion.class,
    HealthCheckStartupResultTask.class,
    HealthCheckFailureTask.class,
    StartAudioStreamResultTask.class,
    StopAudioStreamResultTask.class,
    UpdateResultTask.class,
    VersionRequestResultTask.class,
    LinkStatusNotificationTask.class,
    HwResetRequestedTask.class
})
public class EpmdEventTaskCreatorTest {
    @Mock private IEpmdEventListener mEpmdEventListenerMock;

    @Mock private ILinkStatusNotification mLinkStatusNotificationMock;

    @Mock private HealthCheckStartupResultTask mHealthCheckStartupResultTaskMock;

    @Mock private HealthCheckFailureTask mHealthCheckFailureTaskMock;

    @Mock private StartAudioStreamResultTask mStartAudioStreamResultTaskMock;

    @Mock private StopAudioStreamResultTask mStopAudioStreamResultTaskMock;

    @Mock private UpdateResultTask mUpdateResultTaskMock;

    @Mock private VersionRequestResultTask mVersionRequestResultTaskMock;

    @Mock private LinkStatusNotificationTask mLinkStatusNotificationTaskMock;

    @Mock private HwResetRequestedTask mHwResetRequestedTaskMock;

    @Mock private FwVersion mFwVersionMock;

    @InjectMocks private EpmdEventTaskCreator mEpmdEventTaskCreator;

    @Test(expected = NullPointerException.class)
    public void constructorEpmdEventListenerIsNull() {
        mEpmdEventTaskCreator = new EpmdEventTaskCreator(null, null);
    }

    @Test
    public void createCheckStartupResultTask() throws Exception {
        whenNew(HealthCheckStartupResultTask.class)
                .withArguments(
                        mEpmdEventListenerMock, EStartupResult.NO_ERROR_NORMAL_OPERATION, true)
                .thenReturn(mHealthCheckStartupResultTaskMock);

        assertEquals(
                mHealthCheckStartupResultTaskMock,
                mEpmdEventTaskCreator.createCheckStartupResultTask(
                        EStartupResult.NO_ERROR_NORMAL_OPERATION, true));
    }

    @Test
    public void createHealthCheckFailureTask() throws Exception {
        whenNew(HealthCheckFailureTask.class)
                .withArguments(mEpmdEventListenerMock)
                .thenReturn(mHealthCheckFailureTaskMock);

        assertEquals(
                mHealthCheckFailureTaskMock, mEpmdEventTaskCreator.createHealthCheckFailureTask());
    }

    @Test
    public void createStartAudioStreamResultTask() throws Exception {
        whenNew(StartAudioStreamResultTask.class)
                .withArguments(mEpmdEventListenerMock, EStartStopStreamResult.NO_ERROR)
                .thenReturn(mStartAudioStreamResultTaskMock);

        assertEquals(
                mStartAudioStreamResultTaskMock,
                mEpmdEventTaskCreator.createStartAudioStreamResultTask(
                        EStartStopStreamResult.NO_ERROR));
    }

    @Test
    public void createStopAudioStreamResultTask() throws Exception {
        whenNew(StopAudioStreamResultTask.class)
                .withArguments(mEpmdEventListenerMock, EStartStopStreamResult.NO_ERROR)
                .thenReturn(mStopAudioStreamResultTaskMock);

        assertEquals(
                mStopAudioStreamResultTaskMock,
                mEpmdEventTaskCreator.createStopAudioStreamResultTask(
                        EStartStopStreamResult.NO_ERROR));
    }

    @Test
    public void createUpdateResultTask() throws Exception {
        final EUpdateStatus updateStatus = EUpdateStatus.NO_ERROR;

        whenNew(UpdateResultTask.class)
                .withArguments(mEpmdEventListenerMock, EUpdateStatus.NO_ERROR)
                .thenReturn(mUpdateResultTaskMock);

        assertEquals(
                mUpdateResultTaskMock,
                mEpmdEventTaskCreator.createUpdateResultTask(EUpdateStatus.NO_ERROR));
    }

    @Test
    public void createVersionRequestResultTask() throws Exception {
        whenNew(VersionRequestResultTask.class)
                .withArguments(mEpmdEventListenerMock, mFwVersionMock)
                .thenReturn(mVersionRequestResultTaskMock);

        assertEquals(
                mVersionRequestResultTaskMock,
                mEpmdEventTaskCreator.createVersionRequestResultTask(mFwVersionMock));
    }

    @Test
    public void createLinkStatusNotificationTask() throws Exception {
        whenNew(LinkStatusNotificationTask.class)
                .withAnyArguments()
                .thenReturn(mLinkStatusNotificationTaskMock);

        assertEquals(
                mLinkStatusNotificationTaskMock,
                mEpmdEventTaskCreator.createLinkStatusNotificationTask(true));
    }

    @Test
    public void createHwResetRequestedTask() throws Exception {
        whenNew(HwResetRequestedTask.class)
                .withAnyArguments()
                .thenReturn(mHwResetRequestedTaskMock);

        assertEquals(mHwResetRequestedTaskMock, mEpmdEventTaskCreator.createHwResetRequestedTask());
    }
}
