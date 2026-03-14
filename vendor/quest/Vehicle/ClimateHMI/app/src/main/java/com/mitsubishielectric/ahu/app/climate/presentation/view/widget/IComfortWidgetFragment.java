/**
 * @file       IComfortWidgetFragment.java
 * @brief      IComfortWidgetFragment class manage structure of the comfort widget class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Suresh Kispotta.
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view.widget;

/**
 * @brief Class to represent the IComfortWidgetFragment structure class.
 */
public interface IComfortWidgetFragment {

    /**
     * @brief Method to load the loading page.
     */
    void showLoadingPage();

    /**
     * @brief Method to load the loading page.
     */
    void onReloadUpdatePage();

    /**
     * @brief Method to load the loading page.
     */
    void onComfortInitialize();

    /**
     * @breif Loading the details fragment for comfort for left hand driver widget.
     */
    void loadDetailsFragment();
}
