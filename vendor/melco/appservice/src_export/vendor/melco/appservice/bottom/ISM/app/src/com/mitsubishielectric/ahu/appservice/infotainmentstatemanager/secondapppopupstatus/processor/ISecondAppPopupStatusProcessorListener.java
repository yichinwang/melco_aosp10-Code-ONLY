/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;

/** Notification interface to inform internal subscribers on SecondAppPopupStatus changes */
public interface ISecondAppPopupStatusProcessorListener {
    /* Notifies listeners about second app popup status change */
    void onSecondAppPopupStatusChanged(ESecondAppPopupStatus secondAppPopupStatus);
}
