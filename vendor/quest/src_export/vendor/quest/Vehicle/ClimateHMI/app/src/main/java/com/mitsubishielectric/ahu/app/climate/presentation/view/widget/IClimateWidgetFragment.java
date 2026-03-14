/**
 * @file       IClimateWidgetFragment.java
 * @brief      IClimateWidgetFragment class to provide the structure climate widget details page.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

/**
 * @brief Class to provide the structure of the view class.
 */
public interface IClimateWidgetFragment {

    /**
     * @brief Method to load the loading page.
     */
    void showLoadingPage();

    /**
     * @brief Method to load the loading page.
     */
    void onHvacInitialize();

    /**
     * @brief Method to load the loading page.
     */
    void onReloadUpdatePage();

    /**
     * @breif Loading the details fragment for climate widget.
     */
    void loadDetailsFragment();

    /**
     * @breif Loading the climate off fragment for climate widget.
     */
    void loadClimateOffPage();
}
