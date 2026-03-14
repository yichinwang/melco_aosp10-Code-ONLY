/**
 * @file       VehicleControlsModel.java
 * @brief      VehicleControlsModel to notify interfaces for VehicleControlsModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;

import java.util.ArrayList;

/**
 * @brief IVehicleControlsModel class provides notify interface definitions of
 *        VehicleControlsModel class.
 */
public interface IVehicleControlsModel {

    /**
     * @brief Interface to get the Controls list.
     * @return ControlListItem : List of Controls item.
     */
    ArrayList<ControlListItem> getControlItemsList();

    /**
     * @brief Interface to get the Camera list.
     * @return ControlListItem : List of Controls item.
     */
    ArrayList<ControlListItem> getCameraItemsList();

    /**
     * @brief Interface to update controls item.
     * @param controlId control option Id
     * @param controlValue control option status
     */
    void setControlsListItem(int controlId, int controlValue);

    /**
     * @brief Interface to set camera favorite status changed
     * @param controlId : controlId
     * @param favoriteStatus : favoriteStatus
     */
    void setCameraFavoriteStatusChanged(int controlId, boolean favoriteStatus);

    /**
     * @brief Interface to initialize binding Vsm Service
     */
    void initializeControl(Context context);

    /**
     * @brief Interface to notify ExternalInputKey event to presenter.
     */
    void onExternalInputKeyObserved(int externalInputKeyValue);

    /**
     * @breif Interface to be invoked when Vsm Service is Connected.
     */
    void onControlServiceConnected();

    /**
     * @brief Interface for de-initializing Settings functionality.
     */
    void deInitializeControl(Context context);

    /**
     * Interface to get Camera main settings details list.
     * @return ControlListItem: List of camera main settings list.
     */
    ArrayList<ControlListItem> getCameraControlList(int settingsId);
}
