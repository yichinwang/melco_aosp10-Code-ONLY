/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.vpsnotification;

/**
 * The interface for listeners of AppResume notification from VPS.
 */
public interface IAppResumeListener {
    /**
     * Notifies the listener that AppResume received.
     */
    void onAppResume();
}
