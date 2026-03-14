/**
 * @file IVehicleSettingsDetailPresenter.java
 * @brief IVehicleSettingsDetailPresenter class contains the interface from
 * VehicleSettingsDetailPresenter to VehicleSettingsDetailPresenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Praveen Dewangan
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings;

import android.widget.RadioButton;

import java.util.ArrayList;


/**
 * @brief IVehicleSettingsDetailsPresenter class contains the interface from
 *        VehicleSettingsDetailsPresenter to VehicleSettingsDetailsModel.
 */

public interface IVehicleSettingsDetailPresenter {

    /**
     * @brief Interface to load Settings details list item.
     *        Interface provided by VehicleSettingsDetailsPresenter Class to load the Settings
     *        Details list item.
     */
    void loadSettingsDetailList();

    /**
     * @brief Interface to call when view is changed.
     */
    void loadSettingsListView();

    /**
     * @brief Interface to register observers.
     */
    void startObserver();

    /**
     * @brief Interface to unregister observers.
     */
    void stopObserver();

    /**
     * @brief Interface for Radio button Checked value.
     * @param position : mIndex of the List item.
     * @param radioButtonArrayList : list of radio Buttons.
     */
    void onSettingsViewChanged(int position, ArrayList<RadioButton> radioButtonArrayList);

    /**
     * @brief Interface for Number picker value.
     * @param position : int mIndex of the List item.
     * @param newValue : int new value for the number picker value.
     */
    void onSettingsViewChanged(int position, int newValue);

    /**
     * @brief Interface for Toggle Button value.
     * @param position : int mIndex of the List item.
     * @param ischecked : boolean new value for the number picker value.
     */
    void onSettingsViewChanged(int position, boolean ischecked);

    /**
     * @brief Interface for Toggle Button value.
     * @param position : int mIndex of the List item.
     */
    void onSettingsViewChanged(int position);

    /**
     * @brief Interface for Toggle Button value.
     * @param position : int mIndex of the List item.
     */
    void onSettingsViewChangedForSubListSelection(int position);

    /**
     * @brief Setting shortcut view is clicked
     * @param position : int mIndex of the List item.
     */
    void onSettingsViewChangedForShortcut(int position);

    /**
     * @brief Method to load the Sub detail list of Setting Items
     * @param position : position of the list item
     */
    void loadSettingsDetailSubList(int position);

    /**
     * @brief Method to set audio changes
     * @param id : settingId.
     * @param value : value to set.
     */
    void setAudioSettings(int id, int value);

    /**
     * @brief Method to update tire pressure value.
     * @param id : tire settingId.
     * @param value : settingValue.
     */
    void updateTirePressure(int id, int value);

    /**
     * @brief Method to get audio changes
     * @param id : settingId.
     * @return updated value to set.
     */
    int getAudioSettings(int id);

    /**
     * @brief Method to update view to load Second Fragment.
     */
    void updateView();

    /**
     * @brief Method to load clock and date details.
     */
    void loadClockAndDateDetails();

    /**
     * @brief Method to load Setting details My profile list.
     */
    void loadMyProfileDetails();

    /**
     * @brief Method to load Setting details Notification list.
     */
    void loadNotificationDetails();

    /**
     * @brief Interface to call when view is changed.
     */
    void loadSettingsListViewOnTimeout();

    /**
     * @brief Method to invoke onPause fragment.
     * @param id : property kind.
     * @param value : property value.
     */
    void updateSettingView(int id, String value);

    /**
     * @brief Method to load System Trusted Credentials.
     */
    void loadSystemTrustedCredentials();

    /**
     * @brief Method to update view to load Second Fragment.
     */
    void updateDetailView();

    /**
     * @brief Method to get Developer Option tap count.
     */
    void onDeveloperOptionTap(int count);

    /**
     * @brief Method to check Developer Option enabled.
     */
    void onDeveloperOptionEnabled();

    /**
     * @brief Method to check Developer Option is already enabled.
     */
    void onDeveloperOptionAlreadyEnabled();

    /**
     * @brief Method to check SAM disabled.
     */
    void onSamDisabled();

    /**
     * @brief Load Audio settings List
     */
    default void loadAudioSettingsListItem() {
    }

    /**
     * @brief Load No. of Axles Tires List
     */
    default void loadNumberOfAxlesTires() {
    }

    /**
     * @brief Set Property for Audio Settings
     */
    default void audioSettingsChanged(int parentId) {
    }

    /**
     * @brief Method to get Fade Status Value.
     */
    int getFadeStatusValue();

    /**
     * @brief Method to check SystemSettingServiceInterface Availability.
     * @return returns true if SystemSettingServiceInterface object is available.
     */
    boolean isSystemSettingServiceInterfaceAvailable();

    /**
     * @brief Method to get trailer length value.
     * @return trailer length value
     */
    int getTrailerLengthValue();

    /**
     * @brief Method to get trailer width value.
     * @return trailer width value
     */
    int getTrailerWidthValue();

    /**
     * @brief Method to get Camera height value.
     * @return camera height value
     */
    int getTrailerCameraHeightValue();

    /**
     * @brief Method to get Trailer type value.
     * @return trailer type value
     */
    int getTrailerTypeValue();

    /**
     * @brief Interface for Info Button value.
     * @param position : int index of the List item.
     */
    void onInfoSelection(int position, int buttontype);

    /**
     * @brief Interface for Vehicle Model.
     */
    int getVehicleModel();

    /**
     * @brief Load Current Trailer settings List
     * @param settingsId : settings Id.
     */
    void loadCurrentTrailerDetails(int settingsId);

    /**
     * @brief Method to check whether Settings opened from Delete Tire Pressure.
     * @return status : boolean type
     */
    boolean isOpenFromDeleteTireSettings();

    /**
     * @brief Method to load keysense popup
     */
    void checkKeysenseStatus(int kind);

    /**
     * method to show keysense pin entry is blocked popup
     *
     */
    void showKeysensePinEntryBlocked(int settingsId);

    /**
     * @brief Method for keysense lockout timer
     */
    void startTimer();

    /**
     * @brief Method is used to update trailer surround camera settings.
     * @param id : trailer surround camera settings id.
     * @param value : settingValue.
     */
    void updateTrailerSurroundCameraData(int id, int value);

    /**
     * @brief Mthod is used to notify the popup closed
     */
    void onNotifyPopupAutoClose();


    /**
     * @brief Method to check whether Settings opened from User Profile.
     * @return status : boolean type
     */
    boolean isOpenFromUserProfile();


    /**
     * @brief Interface for Auto On Driver Comfort status.
     */
    int getAutoOnDriverComfort();

    /**
     * @brief Interface to update show the popoup related to DDC
     * @param  kind : kind
     * @param value : value
     */
    void showDdcPopup(int kind, int value);

    /**
     * @brief Interface to get Settings ID.
     * @return int : Settings ID.
     */
    int getActiveSettingsDetailId();

    /**
     * @brief Interface to get Surround camera Settings.
     * @param settingId : trailer surround camera settings id.
     * @return int : Setting data.
     */
    int getTrailerSurroundCameraData(int settingId);


}