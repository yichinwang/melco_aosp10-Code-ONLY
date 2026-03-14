/**
 * @file      IDeviceSettingsPresenter.java
 * @brief     Interface class to update Device Settings details to the model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import java.util.List;

/**
 * @brief This is an Interface presenter class used to update Device Settings details to the model.
 */

public interface IDeviceSettingsPresenter {
    /**
     * @brief Function used to add listener of CallbackManager.
     */
    void addListener();

    /**
     * @brief Function used to remove listener of CallbackManager.
     */
    void removeListener();

    /**
     * @brief Get function for device settings list
     * @param deviceData : Contains the selected device item details
     * @return List&lt;ListData&gt; : Returns the device settings list
     */
    List<ListData> getDeviceSettingsList(@Nullable DeviceData deviceData);

    /**
     * @brief get function for per device DND settings list
     * @return List&lt;ListData&gt; : Used to store for device settings list
     */
    List<ListData> getPerDeviceDndSettingsList();

    /**
     * @brief The function is to add the view.
     * @param deviceSettingsView : View class reference
     */
    void addView(IDeviceSettingsView deviceSettingsView);

    /**
     * @brief The function is to remove the view.
     * @param deviceSettingsView : View class object to be removed
     */
    void removeView(IDeviceSettingsView deviceSettingsView);

    /**
     * @brief Overridden function used to set selected device details to model class.
     *        It contains deviceId,device name etc.
     * @param listData : selected device item details
     */
    void setSelectedDevice(ListData listData);

    /**
     * @brief Overridden function to used to get selected device details from model class.
     *        It contains deviceId,device name etc.
     * @return ListData : selected device item details
     */
    ListData getSelectedDevice();

    /**
     * @brief Method used for notifying device connection status change to phone service.
     * @param deviceId : Represents the device id.
     * @param connectionStatus : Represents the connection status.
     */
    void changeDeviceConnectionStatus(String deviceId, boolean connectionStatus);

    /**
     * @brief Method used to set global DND status to model class.
     * @param status : Represents the global DND status.
     */
    void setGlobalDndStatus(boolean status);

    /**
     * @brief This method is used to get global DND status.
     * @return boolean : Represents global DND status.
     */
    boolean getGlobalDndStatus();

    /**
     * @brief This function is triggered when DND status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : DND status for a particular device.
     */
    void setDndStatus(String deviceId, boolean status);

    /**
     * @brief This function is triggered when auto reply status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : Auto reply status for a particular device.
     */
    void setAutoReplyStatus(String deviceId, boolean status);

    /**
     * @brief This function is triggered when auto reply option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyOption : Auto reply option for a particular device.(Call/Text/Both)
     */
    void setAutoReplyOptionStatus(String deviceId, int autoReplyOption);

    /**
     * @brief This function is triggered when auto reply message option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyMsgOption : Auto reply option for a particular device.(Default / Custom)
     */
    void setAutoReplyMsgOptionStatus(String deviceId, int autoReplyMsgOption);

    /**
     * @brief This method is used to update custom message for a particular device.
     * @param deviceData : device data
     */
    void setAutoReplyMessage(DeviceData deviceData);

    /**
     * @brief This function is used to set the global DND status.
     * @param status : DND status for a particular device.
     */
    void setDndGlobalStatus(boolean status);

    /**
     * @brief This method is used to get the global DND status.
     * @return boolean : Represents global DND status.
     */
    boolean getDndGlobalStatus();

    /**
     * @brief Method used for deleting the paired device.
     * @param deviceId : Represents deviceid
     */
    void unPairDevice(String deviceId);

    /**
     * @brief Method used for notifying device enable status service.
     * @param deviceId : Represents the device id.
     * @param profileType : profile type of a device
     * @param status : Represents enable status.
     * @param isFromSettings : true is it is called from settings screen
     */
    void changeProfileEnableStatus(String deviceId, int profileType, boolean status, boolean isFromSettings);

    /**
     * @brief Method used for notifying device charge only mode status service.
     * @param deviceId : Represents the device id.
     * @param status : Represents charge only mode status.
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    void changeChargeOnlyMode(String deviceId, boolean status, boolean isComFrmSettings);

    /**
     * @brief Method used for deleting the phone data.
     * @param deviceId : Represents device id.
     */
    void deletePhoneData(String deviceId);

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    void userConnectedDevices(String deviceId, boolean status);

    /**
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Represents device id.
     * @param connectionStatus : Represents the connection status.
     */
    void requestPbapConnectionChange(String deviceId, boolean connectionStatus);

    /**
     * @brief This method is used to get custom message screen is active or not.
     * @return boolean : Returns true when custom message screen is active or else false.
     */
    boolean getIsCustomMessageScreenActive();

    /**
     * @brief This method is used to set custom message screen active status.
     * @param status : True when custom message screen is active or else false.
     */
    void setIsCustomMessageScreenActive(boolean status);

    /**
     * @brief This method is used to show popup for dnd setting if feature not supported the MAP.
     * @param context : Context instance
     * @param deviceData : Instance of device data
     */
    void showPopupForDndSetting(Context context, DeviceData deviceData);

    /**
     * @brief This method is used to check any profile is connected or not
     * @param deviceData : Instance of device data
     * @return boolean : Connection status of device profile;
     *                  true, if any one profile of the device is connected.
     *                  false, no profile is connected.
     */
    boolean checkDeviceProfileConnectionStatus(DeviceData deviceData);

    /**
     * @brief This method is used to check any profile is enabled or not
     * @param deviceData : Instance of device data
     * @return boolean : Enabled status of device profile;
     *                  true, if any one profile of the device is enabled.
     *                  false, no profile is enabled.
     */
    boolean checkDeviceProfileEnableStatus(DeviceData deviceData);

    /**
     * @brief Method used set when projection start popup is shown.
     * @param showStatus : Status for the popup shown.
     * @param deviceId : deviceId for which the popup is shown.
     */
    void setProjectionStartPopupShowStatus(String deviceId, boolean showStatus);

    /**
     * @brief Method used to get projection popup show status.
     * @return boolean : Status for the boolean.
     */
    boolean getProjectionStartPopupShowStatus(String deviceId);

    /**
     * @brief This method is used to get DND popup status.
     * @return boolean : Represents DND popup status.
     */
    boolean getDndPopupStatus();

    /**
     * @brief This function is triggered when DND popup changes.
     * @param status : DND popup status.
     */
    void setDndPopupStatus(boolean status);

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    boolean isAnyProjectionActive();

    /**
     * @brief Method to check if projection screen is currently shown or not
     * @return boolean : returns Projection screen status.
     */
    boolean isProjectionScreenShown();

    /**
     * @brief Method to show or hide projection screen
     * @param show : show or hide status.
     */
    void showOrHideProjectionScreen(boolean show);

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    boolean isAnyProjectionActiveForMenuBarIconStatus();

    /**
     * @brief Function used to close device info popup
     */
    default void closeInfoPopup() {
    }
}
