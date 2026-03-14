package com.mitsubishielectric.ahu.app.vehicle.presentation.view.camera;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;

import java.util.ArrayList;

public interface IVehicleCameraView {

    /**
     * @brief Interface to update the camera items.
     * @param controlItems : List of Control items that need to added in VehicleCameraFragment
     * @param kind : kind
     */
    void updateCameraList(ArrayList<ControlListItem> controlItems, int kind);

    /**
     * @brief Interface to update the Controls item status.
     *        Interface provided by VehicleControlsFragment Class to update the Controls items.
     * @param controlItem : Control item that need to updated in VehicleControlsFragment
     *                    Fragment.
     */
    void updateChangedCameraItem(ControlListItem controlItem);

    /**
     * @brief Interface to load camera main list.
     */
    void updateCameraMainList();

    /**
     * @brief Interface to launch rear view camera app.
     *        Interface provided by VehicleCameraFragment Class to update the Camera items.
     */
    void loadRearViewCamera();

    /**
     * @brief Interface to show/hide scroll bar button
     * @param isVisible visibility status
     */
    void showScrollButtonView(boolean isVisible);

    /**
     * @brief Interface to check whether control list is empty.
     */
    boolean isCameraListEmpty();

    /**
     * @brief Interface to launch Surround view camera app.
     *        Interface provided by VehicleCameraFragment Class to update the Camera items.
     */
    void loadSurroundViewCamera();

    /**
     * @brief Interface to launch Forward Facing camera app.
     *        Interface provided by VehicleCameraFragment Class to update the Camera items.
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
     * @brief Interface to load camera settings.
     * @param controlItems : List of Control items that need to added in VehicleCameraFragment
     */

    void loadCameraSettingsView(ArrayList<ControlListItem> controlItems);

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
