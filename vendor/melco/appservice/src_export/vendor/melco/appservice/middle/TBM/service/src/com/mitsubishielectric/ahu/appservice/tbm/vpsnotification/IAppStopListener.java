/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

/**
 * The interface for listeners of AppStop notification from VPS.
 */
public interface IAppStopListener {
    /**
     * Notifies the listener that AppStop received.
     */
    void onAppStop();
}
