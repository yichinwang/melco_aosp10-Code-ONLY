/**
 * @file       IVehicleMainView.java
 * @brief      This Class provides Interface details of VehicleMainFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of VehicleMainFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        VehicleMainFragment Class.
 */
public interface IVehicleMainView {

    /**
     * @brief Interface to update the Tabs.
     *        Interface provided by VehicleMainFragment Class to update the tabs.
     * @param tabList : List of Tabs that need to added in VehicleMainFragment.
     */
    void updateTabs(ArrayList<Integer> tabList);

    /**
     * @brief Interface to update the Tabs.
     *        Interface provided by VehicleMainFragment Class to update the tabs.
     */
    void updateControlTabs();

    /**
     * @brief Method to switch tab view.
     * @param tabId selected tab Id.
     */
    void switchTab(int tabId);

    /**
     * @brief Method to get VehicleHmi status.
     * @return boolean value
     */
    boolean isVehicleHmiOpen();

    /**
     * @brief Enable trip tab based on the Status
     * @param status : boolean type
     */
    void tripEnableStatus(boolean status);

    /**
     * @brief Rear Camera Opened Status
     * @param status : boolean type
     */
    void rearCameraOpened(boolean status);

    /**
     * @brief : This method is used to close the ignition popup.
     */
    void closeIgnPopup();
}
