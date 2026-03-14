/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

/**
 * Provides TBM error popup layouts according to current {@link EDisplayType}
 */
public interface IPopupLayoutProvider {

    /**
     * Provides SystemFailSts popup layout.
     *
     * @return popup layout ID according to {@link EDisplayType}
     */
    int getSystemFailPopup();

    /**
     * Provides SosFailSts popup layout.
     *
     * @return popup layout ID according to {@link EDisplayType}
     */
    int getSosFailPopup();

    /**
     * Provides GpsFailSts popup layout.
     *
     * @return popup layout ID according to {@link EDisplayType}
     */
    int getGpsFailPopup();

    /**
     * Provides WifiFailSts popup layout.
     *
     * @return popup layout ID according to {@link EDisplayType}
     */
    int getWifiFailPopup();

    /**
     * Provides BubDownFailSts popup layout.
     *
     * @return popup layout ID according to {@link EDisplayType}
     */
    int getBubDownFailPopup();

    /**
     * Provides BubMaintenanceFailSts popup layout.
     *
     * @return popup layout ID according to {@link EDisplayType}
     */
    int getBubMaintenanceFailPopup();
}
