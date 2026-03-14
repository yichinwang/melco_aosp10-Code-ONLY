/**
 * @file      IVehicleTirePressureAlertPresenter.java
 * @brief     IVehicleTirePressureAlertPresenter class contains the interface from
 *            VehicleTirePressureFillAlertPresenter to IVehicleTirePressureMonitorModel.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Merlin
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import android.content.Context;

public interface IVehicleTirePressureAlertPresenter {

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */
    void initialize(Context context);

    /**
     * @brief Interface to load front/rear axle pressures.
     *        Interface provided by VehicleTirePressureFillAlertPresenter Class to load the tire pressure values.
     */
    void loadTirePressureValues();

    /**
     * @brief Interface to load front/rear axle pressures for Wl.
     *        Interface provided by VehicleTirePressureFillAlertPresenter Class to load the tire pressure values.
     */
    void loadTirePressureValuesForWl();

    /**
     * @brief Interface to load rear tire image for Wl.
     *        Interface provided by VehicleTirePressureFillAlertPresenter Class to load the rear tire image.
     */
    void loadRearTireImageForWl();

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
     */
    void onApplyAndSaveSelected();

    /**
     * @brief Interface to increment rear axle Pressure value.
     */
    void onRearPressureIncremented();

    /**
     * @brief Interface to decrement rear axle Pressure value.
     */
    void onRearPressureDecremented();

    /**
     * @brief Interface to increment front axle Pressure value.
     */
    void onFrontPressureIncremented();

    /**
     * @brief Interface to decrement front axle Pressure value.
     */
    void onFrontPressureDecremented();

    /**
     * @brief Interface to increment rear axle Pressure value.
     */
    void onRearPressureIncrementedForWl();

    /**
     * @brief Interface to decrement rear axle Pressure value.
     */
    void onRearPressureDecrementedForWl();

    /**
     * @brief Interface to increment front axle Pressure value.
     */
    void onFrontPressureIncrementedForWl();

    /**
     * @brief Interface to decrement front axle Pressure value.
     */
    void onFrontPressureDecrementedForWl();

    /**
     * @brief Method to unbind the Service
     * @param context : Reference to the Context.
     */
    void unBindService(Context context);

    /**
     * @brief Interface to notify presenter the Control Service is Connected.
     */
    void onControlServiceConnected();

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
