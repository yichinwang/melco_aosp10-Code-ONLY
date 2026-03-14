/**
 * @file        IClimateRearBasePage.java
 * @brief       IClimateRearBasePage structure class for the  fragment for Climate Rear base tab view..
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.rear;

import com.mitsubishielectric.ahu.app.climate.presentation.view.IServiceConnectionUpdater;

/**
 * @breif Interface class for the ClimateRearBasePage class.
 */
public interface IClimateRearBasePage extends IServiceConnectionUpdater {

    /**
     * @breif Method to update the climate rear off page.
     */
    void loadClimateRearOffPage();

    /**
     * @brif Method to load the climate rear on page.
     */
    void loadClimateRearOnPage();


    /**
     * @brif Method to load the climate rear blower page.
     */
    void loadClimateRearBlowerPage();
}
