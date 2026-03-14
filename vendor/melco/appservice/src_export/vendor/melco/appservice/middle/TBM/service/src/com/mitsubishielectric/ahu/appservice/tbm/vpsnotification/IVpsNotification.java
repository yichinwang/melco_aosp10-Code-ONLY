/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

/**
 * Interface for VpsNotification class.
 * Should be used for subscribing related listeners.
 */
public interface IVpsNotification {
    /**
     * Subscribe a listener of AppResume notification from VPS
     * @param listener
     */
    void subscribeAppResume(IAppResumeListener listener);

    /**
     * Subscribe a listener of AppRestart notification from VPS
     * @param listener
     */
    void subscribeAppRestart(IAppRestartListener listener);

    /**
     * Subscribe a listener of AppStart notification from VPS
     * @param listener
     */
    void subscribeAppStart(IAppStartListener listener);

    /**
     * Subscribe a listener of AppStop notification from VPS
     * @param listener
     */
    void subscribeAppStop(IAppStopListener listener);
}
