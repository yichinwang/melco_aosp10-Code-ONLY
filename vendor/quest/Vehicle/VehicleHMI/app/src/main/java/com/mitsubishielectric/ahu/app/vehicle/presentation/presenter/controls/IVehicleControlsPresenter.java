/**
 * @file      IVehicleControlsPresenter.java
 * @brief     IVehicleControlsPresenter class contains the interface from
 *            VehicleControlsPresenter to VehicleControlsModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.ControlListItem;

import java.util.ArrayList;

public interface IVehicleControlsPresenter {
    /**
     * @brief Interface to load control list items.
     *        Interface provided by VehicleControlsPresenter Class to load the control list item.
     */
    void loadControlsItemList();

    /**
     * @brief Interface for initializing Settings functionality.
     */
    void initialize(Context context);

    /**
     * @brief Interface for de-initializing Settings functionality.
     */
    void deInitialize(Context context);

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Control option view is selected
     * @param controlItem : clicked list item
     */
    void onControlViewSelected(ControlListItem controlItem);

    /**
     * @brief Camera favorite status changed
     * @param controlId : controlId
     * @param favoriteStatus : favoriteStatus
     */
    void onCameraFavoriteStatusChanged(int controlId, boolean favoriteStatus);


    /**
     * @brief Method to show/hide scroll bar button
     * @param itemCount total items
     */
    void showScrollButton(int itemCount);

    /**
     * @brief Method to check whether controls list
     */
    boolean isControlsListEmpty();

    /**
     * @brief Interface to notify presenter the Control Service is Connected.
     */
    void onControlServiceConnected();

    /**
     * @brief Interface to get control list items.
     */
    ArrayList<ControlListItem> getControlList();

    /**
     * @brief Load Camera settings List
     * @param settingsId : settingsId
     */
    default void loadCameraSettingsListItem(int settingsId){}

    /**
     * @brief Method to check whether controls list working condition changed
     */
    boolean isControlsWorkingConditonChanged();
}
