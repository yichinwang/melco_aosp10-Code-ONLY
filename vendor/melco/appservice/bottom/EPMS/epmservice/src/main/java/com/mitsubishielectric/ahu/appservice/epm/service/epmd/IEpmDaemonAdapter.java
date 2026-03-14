/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

/** Define an interface fro interaction with EPMD */
public interface IEpmDaemonAdapter {
    /**
     * Enable endpoint
     *
     * @return true if success
     */
    boolean enableEndpoint();

    /**
     * Enable endpoint
     *
     * @return true if success
     */
    boolean disableEndpoint();

    /**
     * HW reset endpoint
     *
     * @return true if success
     */
    boolean hwReset();

    /**
     * Enable endpoint
     *
     * @return true if success
     */
    boolean connect(String ifName);

    /**
     * Disable endpoint
     *
     * @return true if success
     */
    boolean disconnect();

    /**
     * Check if endpoint started up correctly
     *
     * @return true if success
     */
    boolean checkStartup();

    /**
     * Start health check
     *
     * @return true if success
     */
    boolean startHealthCheck();

    /**
     * Stop health check
     *
     * @return true if success
     */
    boolean stopHealthCheck();

    /**
     * Start reading diagnostic info from endpoint
     *
     * @return true if success
     */
    boolean startDiagRead();

    /**
     * Stop reading diagnostic info from endpoint
     *
     * @return true if success
     */
    boolean stopDiagRead();

    /**
     * Start audio stream
     *
     * @return true if success
     */
    boolean startAudioStream();

    /**
     * Stop audio stream
     *
     * @return true if success
     */
    boolean stopAudioStream();

    /**
     * Start FW and configuration update
     *
     * @return true if success
     */
    boolean startUpdate(String path);

    /** Request to continue update */
    boolean continueUpdate();

    /** Stop FW and configuration updating process */
    boolean stopUpdate();

    /**
     * Send request for version of current LAN9360 FW.
     *
     * @return
     */
    boolean requestVersion();

    /** Notify EPMD about connection timeout */
    boolean usbConnectionTimeout();
}
