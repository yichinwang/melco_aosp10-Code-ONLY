/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;

/** Processes second app popup status changing received from CommonAppEnabler */
public interface ISecondAppPopupStatusProcessor {
    /**
     * Method to be called when second app popup status changes
     *
     * @param status, new second app popup status
     */
    void onSecondAppPopupStatusNotification(ESecondAppPopupStatus status);
}
