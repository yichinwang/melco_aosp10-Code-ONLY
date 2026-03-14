/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;

/** Notification interface to inform internal subscribers on GeolocationPopupStatus changes */
public interface IGeolocationPopupStatusProcessorListener {

    /* Notifies listeners about geolocation popup status change */
    void onGeolocationPopupStatusChanged(EGeolocationPopupStatus status);
}
