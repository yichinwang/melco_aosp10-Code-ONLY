/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;

/** This interface describe method to process new HVAC popup status, received from VehicleService */
public interface IHvacPopupStatusProcessor {

    void onHvacPopupStatusChanged(EHvacPopupStatus status);
}
