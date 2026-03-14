/**
 * @file      IRadioMediaDiagNotifications.java
 * @brief     This is the interface which contains all the notifications which is
 *            needs to be notified to media service when diag mode makes changes
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vivek Mampilly
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

/**
 * @brief Interfaces for the notifications to Media service.
 */
public interface IRadioMediaDiagNotifications {

    /**
     * @brief This function is notified when band change is called from diag service to radio service.
     * @param band : radio band.
     */
    void onDiagBandChange(int band);

}
