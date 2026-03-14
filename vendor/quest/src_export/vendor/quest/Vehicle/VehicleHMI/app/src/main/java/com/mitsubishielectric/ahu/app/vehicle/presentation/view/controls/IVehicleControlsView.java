/**
 * @file       IVehicleControlsView.java
 * @brief      This Class provides Interface details of VehicleControlsFragment Class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls;

import java.util.ArrayList;

public interface IVehicleControlsView {

    /**
     * @brief Interface to update the Controls items.
     *        Interface provided by VehicleControlsFragment Class to update the Controls items.
     * @param controlItems : List of Control items that need to added in VehicleControlsFragment
     *                    Fragment.
     */
    void updateControlsList(ArrayList<ControlListItem> controlItems);

    /**
     * @brief Interface to update the Controls item status.
     *        Interface provided by VehicleControlsFragment Class to update the Controls items.
     * @param controlItem : Control item that need to updated in VehicleControlsFragment
     *                    Fragment.
     */
    void updateChangedControlsItem(ControlListItem controlItem);

    /**
     * @brief Interface to launch rear view camera app.
     *        Interface provided by VehicleControlsFragment Class to update the Controls items.
     */
    void loadRearViewCamera();

    /**
     * @brief Interface to show Tire pressure monitor alert.
     *        Interface provided by VehicleControlsFragment Class to show the tire pressure alert.
     */
    void loadTirePressureMonitorAlert();

    /**
     * @brief Interface to show/hide scroll bar button
     * @param isVisible visibility status
     */
    void showScrollButtonView(boolean isVisible);

    /**
     * @brief Interface to switch off screen display on option select.
     */
    void switchScreenOff();

    /**
     * @brief Interface to check whether control list is empty.
     */
    boolean isControlListEmpty();

    /**
     * @brief Interface to launch Surround view camera app.
     *        Interface provided by VehicleControlsFragment Class to update the Controls items.
     */
    void loadSurroundViewCamera();

    /**
     * @brief Interface to launch Forward Facing camera app.
     *        Interface provided by VehicleControlsFragment Class to update the Controls items.
     */
    void loadFwdFacingCamera();

    /**
     * @brief Interface to launch Aux camera1 app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadAuxCameraOne();

    /**
     * @brief Interface to launch Aux camera2 app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadAuxCameraTwo();

    /**
     * @brief Interface to launch Left mirror view app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadLeftMirrorView();

    /**
     * @brief Interface to launch Right mirror view app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadRightMirrorView();

    /**
     * @brief Interface to launch Trailer Reverse Guidance camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadTrgCamera();

    /**
     * @brief Interface to launch Cargo camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadCargoCamera();

    /**
     * @brief Interface to launch 360 surround view camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void load360SurroundCamera();

    /**
     * @brief Interface to launch 360 surround view front camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void load360SurroundFrontCamera();

    /**
     * @brief Interface to launch 360 surround view rear camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void load360SurroundRearCamera();

    /**
     * @brief Interface to launch 360 surround view left camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void load360SurroundLeftCamera();

    /**
     * @brief Interface to launch 360 surround view right camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void load360SurroundRightCamera();

    /**
     * @brief : This method is used for retry to load the control list
     */
    void tryToReloadControlList();

    /**
     * @brief : This method is used for to hide progress bar.
     */
    void dismissProgressBar();

    /**
     * @brief Interface to launch Top Plus Front camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadTopPlusFrontCamera();

    /**
     * @brief Interface to launch Top Plus Rear camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadTopPlusRearCamera();

    /**
     * @brief Interface to launch Front Cross Path camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadFrontCrossPathCamera();

    /**
     * @brief Interface to launch Rear Cross Path camera app.
     *          Interface provided by VehicleCameraFragment class to update camera items
     */
    void loadRearCrossPathCamera();
}
