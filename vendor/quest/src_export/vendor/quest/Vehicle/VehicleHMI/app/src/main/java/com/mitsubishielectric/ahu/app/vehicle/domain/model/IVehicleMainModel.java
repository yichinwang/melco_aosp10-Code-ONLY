/**
 * @file       IVehicleMainModel.java
 * @brief      IVehicleMainModel class provides notify interface definitions of
 *             VehicleMainModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.VehicleMainPresenter;

import java.util.ArrayList;

/**
 * @brief IVehicleMainModel class provides interface definitions of VehicleMainModel class.
 */
public interface IVehicleMainModel {

    /**
     * @brief Interface to get the list of tabs.
     */
    ArrayList<Integer> getAvailableTabList();

    /**
     * Method to initialize the Vehicle service
     * @param context : Reference to the Context.
     */
    void initializeService(Context context);

    /**
     * Method to initialize the Vehicle service for Tune Knob
     * @param context : Reference to the Context.
     */
    void initializeServiceTuneKnob(Context context);

    /**
     * Method to check status of service connected
     * @param b : boolean
     */
    void onServiceConnectedStatus(boolean b);

    /**
     * @brief For adding main vehicle presenter
     * @param vehicleMainPresenter : Instance  of VehicleMainPresenter
     */
    void addVehicleMainPresenter(VehicleMainPresenter vehicleMainPresenter);

    /**
     * @brief Method to Un Subscribe External Key Press
     */
    void unSubscribeExternalKeyPress();

    /**
     * @brief Method to get the last mode.
     * @return Integer.
     */
    int getLastModeStatus();

    /**
     * @brief Method to update the last mode.
     * @param position value of last mode position.
     */
    void updateLastMode(int position);

    /**
     * @breif Interface to be invoked when Vsm Service is Connected.
     */
    void onVsmServiceConnected();

    /**
     * @breif Interface to be invoked when SystemSettingService is Connected.
     */
    void onSystemSettingServiceServiceConnected();

    /**
     * @brief Interface to be called when setting tab is selected.
     */
    void settingTabSelected();

    /**
     * @brief Method to update the Selected tab.
     * @param tabId selected tab Id.
     */
    void updateSelectedPage(int tabId);

    /**
     * @brief Interface to hide popup related to Ign Off Status
     */
    void hideIgnOffPopup();

    /**
     * @brief Interface to be called when setting detail tab is selected.
     * @return Integer.
     */
    int getIgnStatus();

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
     * @brief Interface to get Fca tab availability
     * @return FcaAppInfo list : Fca app information
     */
    ArrayList<FcaAppInfo> getFcaTabAvailability();

    /**
     * @brief Interface to set tab no
     * @param tabNo : Tab No
     */
    void setTabNo(int tabNo);

    /**
     * @brief Interface to set tab no
     * @return  int : Tab No
     */
    int getTabNo();

    /**
     * @brief Method to set language change status
     * @param languageChange : status of language changes.
     */
    void setLanguageChange(boolean languageChange);

    /**
     * @brief : This method is used to close the ignition popup.
     */
    void closeIgnitionPopup();

    /**
     * @brief : This method is used to show the ignition popup.
     */
    void showModuleSwitchPopup();

    /**
     * @brief Method to get vehicle model.
     * @return int : Returns vehicle model.
     */
    int getVehicleModel();

    /**
     * @brief Method to show cancelable Ignition Off popup
     */
    void showCancelableIgnOffPopup();

}
