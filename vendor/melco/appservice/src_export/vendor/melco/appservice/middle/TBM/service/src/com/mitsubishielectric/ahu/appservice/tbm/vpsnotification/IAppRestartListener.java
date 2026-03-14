/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

/**
 * The interface for listeners of AppRestart notification from VPS.
 */
public interface IAppRestartListener {
    /**
     * Notifies the listener that AppRestart received.
     */
    void onAppRestart();
}
