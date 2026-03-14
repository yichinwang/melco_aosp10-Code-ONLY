/**
 * @file      IVehicleTirePressurePresetsPresenter.java
 * @brief     IVehicleTirePressurePresetsPresenter class contains the interface from
 *            VehicleTirePressurePresetsPresenter to IVehicleTirePressurePresetModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import android.content.Context;

public interface IVehicleTirePressurePresetsPresenter {

    /**
     * @brief Interface to load saved preset front/rear axle pressures.
     *        Interface provided by VehicleTirePressurePresetPresenter Class to load the list.
     */
    void loadTirePressurePresetList();

    /**
     * @brief Method to load rear tire image.
     */
    void loadRearTireImage();

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface to be invoked on apply button click.
     * @param presetIndex Preset mIndex
     */
    void onApplySelected(int presetIndex);

    /**
     * @brief Interface to be invoked on delete button click.
     * @param presetIndex Preset mIndex
     */
    void onDeleteSelected(int presetIndex);

    /**
     * @breif Method to check the wl vehicle or not.
     * @return Is WL.
     */
    boolean isWlScreen();

    /**
     * @brief Method to unbind the Service
     * @param context : Reference to the Context.
     */
    void unBindService(Context context);

    /**
     * @brief : This method is used to show dd popup for STFA.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    void showDdPopupForStfa(int kind, int value);

    /**
     * @brief : This method is used to close dd popup.
     * @param kind : Dd popup kind value.
     * @param value : Dd popup value.
     */
    void dismissDdPopupForStfa(int kind, int value);

    /**
     * @brief Method to get status of kind
     * @param propertyId : Control option id.
     */
    int getStatus(int propertyId);

}
