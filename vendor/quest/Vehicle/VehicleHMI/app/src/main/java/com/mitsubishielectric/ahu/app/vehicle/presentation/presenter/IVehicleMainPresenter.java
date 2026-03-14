/**
 * @file       IVehicleMainPresenter.java
 * @brief      VehicleMainPresenter class contains the interface from VehicleMainPresenter to
 *             VehicleMainModel.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.FcaAppInfo;

import java.util.ArrayList;

/**
 * @brief IVehicleMainPresenter class contains the interface from VehicleMainPresenter to
 *        VehicleMainModel.
 */
public interface IVehicleMainPresenter {

    /**
     * @brief Interface to load the Tabs.
     *        Interface provided by VehicleMainPresenter Class to load the tabs.
     */
    void loadAvailableTabs();

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */
    void initialize(Context context);

    /**
     * @brief Method to initialize the Presenter
     * @param context : Reference to the Context.
     */

    void initializeTuneknob(Context context);

    /**
     * @brief Method to Un Subscribe External key Press.
     */
    void unSubscribeExternalKeyPress();

    /**
     * @brief Method to get the status of last mode.
     * @return int.
     */
    int getLastModeStatus();

    /**
     * @brief Method to update the last mode position.
     * @param position position value.
     */
    void updateLastMode(int position);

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
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Method to switch between trip and setting tab.
     * @param tabId selected tab Id.
     */
    void switchTab(int tabId);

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
     * @brief Method to set language change status
     * @param languageChange : status of language changes.
     */
    void setLanguageChange(boolean languageChange);

    /**
     * @brief : This method is used to close the ignition popup.
     */
    void closeIgnPopup();

    /**
     * @brief : This method is used to open pop up after module switch.
     */
    void moduleSwitchPopUp();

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
