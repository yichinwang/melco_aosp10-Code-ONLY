/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;

/** IEpmdEventListener an interface to notify EPM daemon events */
public interface IEpmdEventListener {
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

    /** Notify that EPMD has requested HW reset of LAN9360 */
    void onHwResetRequested();
}
