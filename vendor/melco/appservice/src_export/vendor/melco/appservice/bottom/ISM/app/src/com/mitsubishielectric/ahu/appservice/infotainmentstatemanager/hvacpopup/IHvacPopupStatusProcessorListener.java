/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;

/** Notification interface to inform internal listeners on HVAC popup status changes */
public interface IHvacPopupStatusProcessorListener {

    /** Notify listener about HVAC popup status change */
    void hvacPopupStatusNotification(EHvacPopupStatus status);
}
