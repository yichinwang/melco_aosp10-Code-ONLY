/**
 * @file IVehicleSettingsDetailView.java
 * @brief This Class provides Interface details of VehicleSettingsDetailFragment Class.
 * The below interface methods will be available for other classes to update the
 * VehicleSettingsDetailFragment Class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import java.util.ArrayList;

/**
 * @brief This Class provides Interface details of VehicleSettingsDetailFragment Class.
   The below interface methods will be available for other classes to update the
   VehicleSettingsDetailFragment Class.
 */
public interface IVehicleSettingsDetailView {

    /**
     * @param settingId : int setting Id
     * @brief Interface updates the header of setting detail detail list.
     */
    void updateSettingsDetailsHeader(int settingId);

    /**
     * @param settingListItems : ArrayList setting list item
     * @brief Interface to update setting Detail list.
     */
    void updateSettingsDetailList(ArrayList<SettingsListItem> settingListItems);

    /**
     * @param settingsListItems : ArrayList  List of settings detail.
     * @brief Interface to update changed settings detail list.
     */
    void updateChangedSettingsDetails(ArrayList<SettingsListItem> settingsListItems);

    /**
     * @param settingsDetailList : ArrayList  List of settings detail.
     * @brief Interface to update changed list in the same view.
     */
    void updateListDetails(ArrayList<SettingsListItem> settingsDetailList);

    /**
     * @brief Interface to show the restriction mode pop up.
     */
    void showRestrictionModePopUp();

    /**
     * @brief Method to start Wifi client settings app.
     */
    void startWifiClientSettings();

    /**
     * @brief Method to send Broadcast to FOTA app.
     */
    void sendCheckforUpdateIntent();

    /**
     * @brief Method to handle tune knob enter pressed.
     */
    void onTuneKnobEnterPressed();

    /**
     * @brief Method to handle tune knob right scroll.
     */
    void onTuneKnobRightScroll();

    /**
     * @brief Method to handle tune knob left scroll.
     */
    void onTuneKnobLeftScroll();

    /**
     * @brief Method to handle back button.
     */
    void onBackKeyPress();

    /**
     * @param status : Status to show whether functionality is implemented or not.
     * @brief Interface to update implementation status.
     */
    void updateImplementationStatus(Boolean status);

    /**
     * @brief Interface to load Device Manager View.
     */
    void loadDeviceManagerView();

    /**
     * @param position : selected position.
     * @brief Interface to update TuneKnob position.
     */
    void updateTuneKnobSelectedPosition(int position);

    /**
     * @brief Interface to load My Profile More Options View.
     */
    void loadMyProfileMoreOptions();

    /**
     * @brief Method to show progressbar.
     */
    void showProgressbar();

    /**
     * @brief Method to hide progressbar.
     */
    void hideProgressbar();

    /**
     * @brief Method to show scrollbar buttons.
     */
    void showScrollButton(Boolean visibility);

    /**
     * @brief Method to show Developer Options tap count.
     */
    void onDeveloperOptionTap(int count);

    /**
     * @brief Method to show Developer Options is enabled.
     */
    void onDeveloperOptionEnabled();

    /**
     * @brief Method to show Developer Options is already enabled.
     */
    void onDeveloperOptionAlreadyEnabled();

    /**
     * @brief Method to check SAM disabled.
     */
    void onSamDisabled();

    /**
     * @param showHide : Flag to show/hide the tab
     * @brief Method to show/hide Vehicle tab
     */
    void hideViewPagerTab(boolean showHide);

    /**
     * @brief Interface to load Navigation show View.
     */
    void loadNavigationShowView();

    /**
     * @brief Interface to load Navigation Map View.
     */
    void loadNavigationMapView();

    /**
     * @brief Interface to load Navigation Routing View.
     */
    void loadNavigationRoutingView();

    /**
     * @brief Interface to load Navigation Sounds View.
     */
    void loadNavigationSoundsView();

    /**
     * @brief Interface to load Navigation General View.
     */
    void loadNavigationGeneralView();

    /**
     * @param settingsDetailList : ArrayList  List of settings detail.
     * @brief Interface to update changed list in the same view for trailer.
     */
    void updateListDetailsForTrailer(ArrayList<SettingsListItem> settingsDetailList);

    void notifyInfoStatus(int kind, int status);

    /*Method to show keyesense keypad*/
    void showKeySenseKeyPadValidationFragment();

    /*Method to close keyesense keypad*/
    void closeKeypad();

    /**
     * @brief : This method is used to update the trailer title.
     */
    void updateTrailerTitle();

    /**
     * @brief Interface to launch Trailer surround camera
       Interface provided by VehicleSettingsDetailsFragment class to update Trailer items
     */
    void loadTrailerSurroundCamera();

    /**
     * @brief Interface to load installed apps view.
     */
    void openInstalledApps();

}
