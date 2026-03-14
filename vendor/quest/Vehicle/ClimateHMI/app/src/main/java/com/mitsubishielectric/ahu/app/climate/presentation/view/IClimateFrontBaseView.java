/**
 * @file        IClimateFrontBaseView.java
 * @brief       This Class provides Interface details of Climate Front Base Fragment Class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Anila
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

/**
 * @brief This Class provides Interface details of Climate Front Base Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Climate Front Base Fragment Class.
 */
public interface IClimateFrontBaseView extends IServiceConnectionUpdater {

    /**
     * Method to load the climate page.
     */
    void loadClimatePage();

    /**
     * Method to load the climate off page.
     */
    void loadClimateOffPage();

}
