/**
 * @file IClimateBaseView.java
 * @brief This Class provides Interface details of Climate Main Fragment Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author Ramzi
 */

package com.mitsubishielectric.ahu.app.climate.presentation.view;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of Climate Main Fragment Class.
 *        The below interface methods will be available for other classes to update the
 *        Climate Main Fragment Class.
 */
public interface IClimateBaseView {

    /**
     * @brief Interface to update the Tabs.
     *        Interface provided by Climate Main Fragment Class to update the tabs.
     * @param tabList List of Tabs that need to added in Climate Main Fragment.
     */
    void updateTabs(ArrayList<Integer> tabList);

    /**
     * @brief Method to update the service connection to the sub page.
     */
    void updateServiceConnection();

    /**
     * @brief Method to update the service connection to the sub page.
     */
    boolean isPageLoaded();

    /**
     * @brief Method to update the tab selection.
     */
    void updateRearTab(int data);
}
