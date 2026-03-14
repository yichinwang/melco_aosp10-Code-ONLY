/**
 * @file       ITirePressurePresetsView.java
 * @brief      This Class provides Interface details of TirePressurePresetsFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure;

/**
 * @brief This Class provides Interface details of TirePressurePresetsFragment Class.
 *        The below interface methods will be available for other classes to update the
 *        TirePressureMonitorFragment Class.
 */

public interface ITirePressurePresetsView {

    /**
     * @brief Interface to update the Front axle pressure View.
     *        Interface provided by TirePressureMonitorFragment Class to update the Front
     *        axle pressure pressure
     * @param index preset mIndex
     * @param frontAxle Placard tire pressure front axle.
     * @param rearAxle Placard tire pressure rear axle.
     */

    void updatePresetPressures(int index, String frontAxle, String rearAxle);

    /**
     * @brief Interface to update the empty Presets pressure view.
     *        Interface provided by TirePressurePresetsFragment Class to update the empty presets view
     */
    void loadEmptyPresetsView();

    /**
     * @brief Interface to update the Presets pressure view.
     *        Interface provided by TirePressurePresetsFragment Class to update the presets view
     */
    void showPresetsView();

    /**
     * @brief Interface to update the single item empty Presets pressure view.
     *        Interface provided by TirePressurePresetsFragment Class to update the empty presets view
     */
    void loadEmptyPresetItemView(int index);

    /**
     * @brief Method to update Vehicle graphic according to DualRearWheel status.
     * @param dualRearWheelStatus DualRearWheel status
     */
    void updateDualRearWheelStatus(int dualRearWheelStatus);

    /**
     * @brief Method to handle back button.
     */
    void onBackKeyPress();

    /**
     * @brief : This method is used to update.
     */
    void updateDdChangeForStfa();

    /**
     * @brief : This method for popup close actions.
     */
    void actionOnDdPopupclose();
}
