/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;

public interface IEpmsState {
    /** onEnter - to be called when entering to the state. */
    void onEnter();

    /** onEnter - to be called when exiting from the state. */
    void onExit();

    /** Get state name */
    String stateName();

    /** Notifies start stream event */
    void onStartStream();

    /** Notifies stop stream event */
    void onStopStream();

    /** Notify service connected event */
    void onEsmConnected();

    /**
     * Notifies FOTA update request
     *
     * @param path path to update files
     */
    void onFotaUpdate(String path);

    /** Notify USB connected event */
    void onUsbConnected();

    /** Notify USB disconnected event */
    void onUsbDisconnected();

    /** Notify USB connection timeout event */
    void onUsbConnectionTimeout();

    /** onAppRestart - allows to handle the restart event which is received from VPS. */
    void onAppRestart();

    /** onAppResume - allows to handle the resume event which is received from VPS. */
    void onAppResume();

    /** onAppStart - allows to handle the start event which is received from VPS. */
    void onAppStart();

    /** onAppStop - allows to handle the stop event which is received from VPS. */
    void onAppStop();

    /**
     * Notifies "check startup result"
     *
     * @param result Startup result
     * @param isGetStatusSupported
     */
    void onCheckStartupResult(EStartupResult result, boolean isGetStatusSupported);

    /** Notifies "Health check failure" */
    void onHealtCheckFailure();

    /**
     * Notifies "Start stream request" result
     *
     * @param result
     */
    void onStartStreamResult(EStartStopStreamResult result);

    /**
     * Notifies "Stop stream request" result
     *
     * @param result
     */
    void onStopStreamResult(EStartStopStreamResult result);

    /**
     * Notifies "FW & CFG update" result
     *
     * @param updateStatus
     */
    void onUpdateResult(EUpdateStatus updateStatus);

    /**
     * Notify version request result.
     *
     * @param fwVersion Firmware version
     */
    void onVersionRequestResult(FwVersion fwVersion);

    /** Notify HW reset was requested by EPMD. */
    void onHwResetRequested();
}
