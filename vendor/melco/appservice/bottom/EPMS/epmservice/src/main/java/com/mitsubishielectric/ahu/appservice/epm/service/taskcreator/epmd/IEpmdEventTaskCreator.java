/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;

/** IEpmdEventTaskCreator an interface to create task to handle EPMS daemon events */
public interface IEpmdEventTaskCreator {
    /**
     * Create a task to handle "Check startup result" notification from EPM daemon
     *
     * @param status startup status
     * @return
     */
    Runnable createCheckStartupResultTask(EStartupResult status, boolean isGetStatusSupported);

    /**
     * Create a task to handle "Health check failure" notification from EPM daemon
     *
     * @return
     */
    Runnable createHealthCheckFailureTask();

    /**
     * Create a task to handle "Start audio stream result" notification from EPM daemon
     *
     * @param status start audio stream result
     * @return
     */
    Runnable createStartAudioStreamResultTask(EStartStopStreamResult status);

    /**
     * Create a task to handle "Stop audio stream result" notification from EPM daemon
     *
     * @param status stop audio stream result
     * @return
     */
    Runnable createStopAudioStreamResultTask(EStartStopStreamResult status);

    /**
     * Create a task to handle firmware and configuration update result notification from EPM daemon
     *
     * @param updateStatus firmware update status
     * @return
     */
    Runnable createUpdateResultTask(EUpdateStatus updateStatus);

    /**
     * Create a task to notify version request result.
     *
     * @param fwVersion Firmware version
     */
    Runnable createVersionRequestResultTask(FwVersion fwVersion);

    /**
     * Create a task to notify link status result.
     *
     * @param status link status
     */
    Runnable createLinkStatusNotificationTask(boolean status);

    /**
     * Create a task to notify about HW reset requested at EPMD side.
     *
     * @return
     */
    Runnable createHwResetRequestedTask();
}
