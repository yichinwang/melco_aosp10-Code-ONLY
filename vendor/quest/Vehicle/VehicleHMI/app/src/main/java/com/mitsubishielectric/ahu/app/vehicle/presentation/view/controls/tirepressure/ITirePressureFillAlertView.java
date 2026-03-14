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

public interface ITirePressureFillAlertView {

    /**
     * @brief Interface to update the Front axle pressure View.
     *        Interface provided by TirePressureMonitorFragment Class to update the Front
     *        axle pressure pressure
     * @param value value of front axle pressure.
     */

    void updateFrontAxlePressure(String value);

    /**
     * @brief Interface to update the Rear axle pressure View.
     *        Interface provided by TirePressureMonitorFragment Class to update the Rear
     *        axle pressure pressure
     * @param value value of front axle pressure.
     */
    void updateRearAxlePressure(String value);


    /**
     * @brief Interface to update the Presets pressure view when maximum presets reached.
     *        Interface provided by TirePressureFillAlertFragment Class to update the empty presets view
     */
    void loadMaximumPresetsReachedView();

}
