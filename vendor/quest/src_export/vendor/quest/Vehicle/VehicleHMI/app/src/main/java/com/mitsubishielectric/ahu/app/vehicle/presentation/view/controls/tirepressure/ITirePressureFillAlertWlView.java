/**
 * @file       ITirePressureFillAlertView.java
 * @brief      This Class provides Interface details of TirePressureMonitorFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure;

/**
 * @brief This Class provides Interface details of TirePressureFillAlertFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        TirePressureFillAlertFragment Class.
 */

public interface ITirePressureFillAlertWlView extends ITirePressureFillAlertView {

    /**
     * @brief Method to update the wl data and view changes for the
     *        WL.
     * @param value value change.
     */
    void updateFrontPressureViewForWl(String value);

    /**
     * @brief Method to update the wl data and view changes for the
     *        WL.
     * @param value value change.
     */
    void updateRearPressureViewForWl(String value);

    /**
     * @param dualRearWheelStatus DualRearWheel status
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     */
    void updateDualRearWheelStatus(int dualRearWheelStatus);

    /**
     * @brief Method to handle back button.
     */
    void onBackKeyPress();
    /**
     * @brief Method to update the wl data and view changes for rear button for
     *        WL.
     * @param enablePlus plus change value.
     * @param enableMinus minus change value.
     */

    void updateRearAxleVisibility(boolean enablePlus, boolean enableMinus);

    /**
     * @brief Method to update the wl data and view changes for front button for
     *        WL.
     * @param enablePlus plus change value.
     * @param enableMinus minus change value.
     */
    void updateFrontAxleVisibility(boolean enablePlus, boolean enableMinus);

    /**
     * @brief Method to update the wl data and view changes for front & rear button for
     *        WL.
     */
    void initAxleButtons();

    /**
     * @brief Method to handle actions on service connected
     */
    void onServiceConnected();

    /**
     * @brief : This method is used to update.
     */
    void updateDdChangeForStfa();

    /**
     * @brief : This method for popup close actions.
     */
    void actionOnDdPopupclose();

}
