/**
 * @file       IhvacAutoFragment.java
 * @brief      IhvacAutoFragment class provide the structure of the class of the auto page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto;

/**
 * @brief Interface class to provide the structure.
 */
public interface IhvacAutoFragment {

    /**
     * @brief Method to load the climate on page.
     */
    void loadClimateOnPage();

    /**
     * @brief Method to load the climate off page.
     */
    void loadClimateOffPage();
}
