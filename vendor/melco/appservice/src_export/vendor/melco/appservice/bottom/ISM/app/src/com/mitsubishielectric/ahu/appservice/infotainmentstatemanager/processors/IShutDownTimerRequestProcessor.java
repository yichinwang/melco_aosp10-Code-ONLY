/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;

/** Processes shut down timer request status changing received from CommonAppEnabler */
public interface IShutDownTimerRequestProcessor {

    /**
     * Method to be called when shut down timer request status changes
     *
     * @param status, new shut down timer request status
     */
    void onShutDownTimerRequestStatusNotification(EShutDownTimerRequest status);
}
