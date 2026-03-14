/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmdEventListener;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import java.util.Objects;

public final class EpmdEventTaskCreator implements IEpmdEventTaskCreator {
    private final IEpmdEventListener mEpmdEventListener;
    private final ILinkStatusNotification mLinkStatusNotification;

    public EpmdEventTaskCreator(
            IEpmdEventListener epmdEventListener, ILinkStatusNotification linkStatusNotification) {
        this.mEpmdEventListener =
                Objects.requireNonNull(
                        epmdEventListener,
                        "EpmdEventTaskCreator constructor requires a non null argument");
        mLinkStatusNotification =
                Objects.requireNonNull(
                        linkStatusNotification,
                        "EpmdEventTaskCreator constructor requires a non null argument");
    }

    @Override
    public Runnable createCheckStartupResultTask(
            EStartupResult result, boolean isGetStatusSupported) {
        return new HealthCheckStartupResultTask(mEpmdEventListener, result, isGetStatusSupported);
    }

    @Override
    public Runnable createHealthCheckFailureTask() {
        return new HealthCheckFailureTask(mEpmdEventListener);
    }

    @Override
    public Runnable createStartAudioStreamResultTask(EStartStopStreamResult status) {
        return new StartAudioStreamResultTask(mEpmdEventListener, status);
    }

    @Override
    public Runnable createStopAudioStreamResultTask(EStartStopStreamResult status) {
        return new StopAudioStreamResultTask(mEpmdEventListener, status);
    }

    @Override
    public Runnable createUpdateResultTask(EUpdateStatus updateStatus) {
        return new UpdateResultTask(mEpmdEventListener, updateStatus);
    }

    @Override
    public Runnable createVersionRequestResultTask(FwVersion fwVersion) {
        return new VersionRequestResultTask(mEpmdEventListener, fwVersion);
    }

    @Override
    public Runnable createLinkStatusNotificationTask(boolean status) {
        return new LinkStatusNotificationTask(mLinkStatusNotification, status);
    }

    @Override
    public Runnable createHwResetRequestedTask() {
        return new HwResetRequestedTask(mEpmdEventListener);
    }
}
