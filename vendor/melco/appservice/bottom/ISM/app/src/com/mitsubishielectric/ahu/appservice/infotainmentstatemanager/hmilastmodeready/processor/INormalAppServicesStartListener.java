/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor;

/** Notification interface to inform internal subscribers that Normal App Services started */
public interface INormalAppServicesStartListener {

    /* Notify listener when all Normal App Services started */
    void onNormalAppServicesStarted();
}
