/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;

/** Processes geolocation popup status changing received from SystemSettingService */
public interface IGeolocationPopupStatusProcessor {
    /**
     * Method to be called when geolocation popup status changed
     *
     * @param status, new geolocation popup status
     */
    void onGeolocationPopupStatusNotification(EGeolocationPopupStatus status);
}
