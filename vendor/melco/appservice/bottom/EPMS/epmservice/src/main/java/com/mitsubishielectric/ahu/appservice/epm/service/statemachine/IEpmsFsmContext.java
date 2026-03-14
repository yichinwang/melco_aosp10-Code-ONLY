/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;

/** IEpmsFsmContext - is an interface of holder for some persistent data in state machine. */
public interface IEpmsFsmContext {
    /**
     * Set the flag that update is currently in progress.
     *
     * @param isUpdating - current update state.
     */
    void setUpdating(boolean isUpdating);

    /**
     * Get is endpoint is currently updating.
     *
     * @return current update state.
     */
    boolean getUpdating();

    /**
     * Set the flag that HW reset was requested.
     *
     * @param isHwResetRequested - current HW reset state.
     */
    void setHwResetRequested(boolean isHwResetRequested);

    /**
     * Get whether current state is after HW reset request.
     *
     * @return current HW reset state.
     */
    boolean getHwResetRequested();

    /**
     * Set GetStatus supported flag
     *
     * @param isGetStatusSupported - current GetStatus supported state.
     */
    void setGetSupportedFlag(boolean isGetStatusSupported);

    /**
     * Get GetStatus supported flag
     *
     * @return current GetStatus supported flag value
     */
    boolean isGetStatusSupported();

    /**
     * Set endpoint EStartupResult
     *
     * @param result - StartupResult
     */
    void setStartupResult(EStartupResult result);

    /**
     * Get endpoint EStartupResult
     *
     * @return current StartupResult
     */
    EStartupResult getStartupResult();

    /**
     * Set that EPMS successfully subscribed to ENS.
     *
     * @param subscribedToEns - true if EPMS subscribed to ENS, false otherwise
     */
    void setSubscribedToEns(boolean subscribedToEns);

    /**
     * Get is EPMS subscribed to ENS.
     *
     * @return true if EPMS subscribed to ENS, false otherwise.
     */
    boolean getSubscribedToEns();
}
