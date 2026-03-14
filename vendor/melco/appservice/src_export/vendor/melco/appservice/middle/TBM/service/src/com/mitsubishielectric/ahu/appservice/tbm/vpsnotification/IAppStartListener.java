/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

/**
 * The interface for listeners of AppStart notification from VPS.
 */
public interface IAppStartListener {
    /**
     * Notifies the listener that AppStart received.
     */
    void onAppStart();
}
