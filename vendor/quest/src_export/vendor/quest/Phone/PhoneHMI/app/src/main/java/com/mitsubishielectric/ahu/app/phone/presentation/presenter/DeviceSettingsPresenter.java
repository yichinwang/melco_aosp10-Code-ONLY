/**
 * @file      DeviceSettingsPresenter.java
 * @brief     Interface class to update device settings value to the model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.DeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IDeviceSettingsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBookModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DndFeatureNotSupportPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDeviceSettingsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * @brief This is a presenter class used to update device settings value to the model
 */
public class DeviceSettingsPresenter implements IDeviceSettingsPresenter,
        IDeviceSettingsModel.IDeviceDataStatusChange {

    /**
     * Constants for handling log message
     */
    private static final String LOG_MSG_DEVICE_ID = "Device id->";

    /**
     * Singleton instance of IDeviceSettingsPresenter
     */
    private static IDeviceSettingsPresenter sDeviceSettingsPresenter = null;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * instance of Device Settings Model
     */
    private final IDeviceSettingsModel mDeviceSettingsModel;

    /**
     * instance of PhoneBookModel Model
     */
    private final IPhoneBookModel mPhoneBookModel;

    /**
     * List of IDeviceSettingsView
     */
    private final CopyOnWriteArrayList<IDeviceSettingsView> mDeviceSettingsView;

    /**
     * Instance of Iterator.
     */
    private Iterator<IDeviceSettingsView> mIterator;

    /**
     * @brief Constructor used to set device setting details
     * @param context : Context of the using class.
     */
    private DeviceSettingsPresenter(Context context) {
        mDeviceSettingsView = new CopyOnWriteArrayList<>();
        mDeviceSettingsModel = DeviceSettingsModel.getInstance(context);
        mPhoneBookModel = PhoneBookModel.getInstance();
        setListener();
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mDeviceSettingsModel.setStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of DeviceSettingsPresenter.
     * @param context : Context of the using class.
     * @return IDeviceSettingsPresenter : singleton instance of DeviceSettingsPresenter
     */
    public static synchronized IDeviceSettingsPresenter getInstance(Context context) {
        if (sDeviceSettingsPresenter == null) {
            sDeviceSettingsPresenter = new DeviceSettingsPresenter(context);
        }
        return sDeviceSettingsPresenter;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mDeviceSettingsModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mDeviceSettingsModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get device setting list.
     * @param deviceData : Contains the selected device item details
     * @return List&lt;ListData&gt; : Returns the paired device list
     */
    @Override
    public List<ListData> getDeviceSettingsList(@Nullable DeviceData deviceData) {
        return mDeviceSettingsModel.getDeviceSettingsList(deviceData);
    }

    /**
     * @brief Overridden function used to get per device DND setting list.
     * @return List&lt;ListData&gt; : Returns the DND Items list
     */
    @Override
    public List<ListData> getPerDeviceDndSettingsList() {
        return mDeviceSettingsModel.getDeviceDndSettingsList();
    }

    /**
     * @brief The function is to add the view.
     * @param deviceSettingsView : View class reference
     */
    @Override
    public void addView(IDeviceSettingsView deviceSettingsView) {
        TraceLog.entryLog();
        if (deviceSettingsView != null) {
            mDeviceSettingsView.add(deviceSettingsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Setting view is null");
            sLogUtility.warn(PhoneHmiLogIds.DSP_AV_DVC_SETTINGS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param deviceSettingsView : View class object to be removed
     */
    @Override
    public void removeView(IDeviceSettingsView deviceSettingsView) {
        TraceLog.entryLog();
        if (deviceSettingsView != null) {
            mDeviceSettingsView.remove(deviceSettingsView);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device Setting view is null");
            sLogUtility.warn(PhoneHmiLogIds.DSP_RV_DVC_SETTINGS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set selected device item details.
     * @param listData : selected device item details
     */
    @Override
    public void setSelectedDevice(@NonNull ListData listData) {
        mDeviceSettingsModel.setSelectedDevice(listData);
    }

    /**
     * @brief Function used to close device info popup
     */
    public void closeInfoPopup() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "request to close device info popup");
        mIterator = mDeviceSettingsView.iterator();
        while (mIterator.hasNext()) {
            IDeviceSettingsView deviceSettingsView = mIterator.next();
            if (deviceSettingsView != null) {
                deviceSettingsView.closeInfoPopup();
            } else {
                sLogUtility.warn(PhoneHmiLogIds.DSP_DEVICE_SETTINGS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function to get selected device item details.
     * @return DeviceData : selected device item details
     */
    @NonNull
    @Override
    public ListData getSelectedDevice() {
        return mDeviceSettingsModel.getSelectedDevice();
    }

    /**
     * @brief Method used for notifying device connection status change to phone service.
     * @param deviceId : Represents the device id.
     * @param connectionStatus : Represents the connection status.
     */
    @Override
    public void changeDeviceConnectionStatus(String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_DEVICE_ID
                + deviceId + "__connectionStatus-> " + connectionStatus);
        mDeviceSettingsModel.changeDeviceConnectionStatus(deviceId, connectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the paired device.
     * @param deviceId : Represents the device id.
     */
    @Override
    public void unPairDevice(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId : " + deviceId);
        mDeviceSettingsModel.unPairDevice(deviceId);
        //CACDF-146863: Fix for resetting Emergency/Towing numbers on deleting device
        sLogUtility.info(PhoneHmiLogIds.DSP_RESET_EMERGENCY_TOWING_NUMBER, deviceId);
        mPhoneBookModel.resetEmergencyNumber(PhoneConstants.EMERGENCY_NUMBER_INDEX);
        mPhoneBookModel.resetEmergencyNumber(PhoneConstants.TOWING_NUMBER_INDEX);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the device data status change event from service.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        mIterator = mDeviceSettingsView.iterator();
        while (mIterator.hasNext()) {
            IDeviceSettingsView deviceSettingsView = mIterator.next();
            if (deviceSettingsView != null) {
                deviceSettingsView.onDeviceDataStatusChanged(deviceData);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "IDeviceSettingsView is null!");
                sLogUtility.warn(PhoneHmiLogIds.DSP_ODDSC_IDVC_SETTINGS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This Method is used to notify the global DND status changes.
     * @param status : Hold the global DND status value.
     */
    @Override
    public void onGlobalDndStatusChange(boolean status) {
        TraceLog.entryLog();
        mIterator = mDeviceSettingsView.iterator();
        while (mIterator.hasNext()) {
            IDeviceSettingsView deviceSettingsView = mIterator.next();
            if (deviceSettingsView != null) {
                deviceSettingsView.onGlobalDndStatusChange(status);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "IDeviceSettingsView is null!");
                sLogUtility.warn(PhoneHmiLogIds.DSP_OGDSC_IDVC_SETTINGS_VIEW_NULL);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set global DND status to model class.
     * @param status : Represents the global DND status.
     */
    @Override
    public void setGlobalDndStatus(boolean status) {
        mDeviceSettingsModel.setGlobalDndStatus(status);
    }

    /**
     * @brief This function is triggered when DND status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : DND status for a particular device.
     */
    @Override
    public void setDndStatus(String deviceId, boolean status) {
        mDeviceSettingsModel.setDndStatus(deviceId, status);
    }

    /**
     * @brief This function is triggered when auto reply status changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param status : Auto reply status for a particular device.
     */
    @Override
    public void setAutoReplyStatus(String deviceId, boolean status) {
        mDeviceSettingsModel.setAutoReplyStatus(deviceId, status);
    }

    /**
     * @brief This function is triggered when auto reply option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyOption : Auto reply option for a particular device.(Call/Text/Both)
     */
    @Override
    public void setAutoReplyOptionStatus(String deviceId, int autoReplyOption) {
        mDeviceSettingsModel.setAutoReplyOptionStatus(deviceId, autoReplyOption);
    }

    /**
     * @brief This function is triggered when auto reply message option changed in DND settings.
     * @param deviceId : Device Id of the particular device.
     * @param autoReplyMsgOption : Auto reply option for a particular device.(Default / Custom)
     */
    @Override
    public void setAutoReplyMsgOptionStatus(String deviceId, int autoReplyMsgOption) {
        mDeviceSettingsModel.setAutoReplyMsgOptionStatus(deviceId, autoReplyMsgOption);
    }

    /**
     * @brief This method is used to get global DND status.
     * @return boolean : Represents global DND status.
     */
    @Override
    public boolean getGlobalDndStatus() {
        return mDeviceSettingsModel.getGlobalDndStatus();
    }

    /**
     * @brief This method is used to update dnd message for a particular device.
     * @param deviceData : device data

     */
    @Override
    public void setAutoReplyMessage(DeviceData deviceData) {
        mDeviceSettingsModel.setAutoReplyMessage(deviceData);
    }

    /**
     * @brief Overridden function to get Global DND status.
     * @return boolean : Represents Global DND status
     */
    @Override
    public boolean getDndGlobalStatus() {
        return mDeviceSettingsModel.getDndGlobalStatus();
    }

    /**
     * @brief Overridden function used to set Global DND status.
     * @param status : Global DND status
     */
    @Override
    public void setDndGlobalStatus(boolean status) {
        mDeviceSettingsModel.setDndGlobalStatus(status);
    }

    /**
     * @brief Method used for notifying device enable status service.
     * @param deviceId : Represents the device id.
     * @param profileType : profile type of a device
     * @param status : Represents enable status.
     * @param isFromSettings : true is it is called from settings screen
     */
    @Override
    public void changeProfileEnableStatus(String deviceId, int profileType, boolean status,
                                          boolean isFromSettings) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.DSP_CHANGE_PROFILE_ENABLE_STATUS_DEVICE, deviceId);
        sLogUtility.info(PhoneHmiLogIds.DSP_CHANGE_PROFILE_ENABLE_STATUS,
                new Integer[]{ profileType, status ? 1 : 0, isFromSettings ? 1 : 0});
        mDeviceSettingsModel.changeProfileEnableStatus(deviceId, profileType, status, isFromSettings);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device charge only mode status service.
     * @param deviceId : Represents the device id.
     * @param status : Represents charge only mode status.
     * @param isComFrmSettings : Represents whether the changed entry of COM is from setting or not.
     */
    @Override
    public void changeChargeOnlyMode(String deviceId, boolean status, boolean isComFrmSettings) {
        TraceLog.entryLog();
        mDeviceSettingsModel.changeChargeOnlyMode(deviceId, status, isComFrmSettings);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "status : " + status);
        sLogUtility.info(PhoneHmiLogIds.DSP_CHANGE_COM_STATUS, status);
        //CACDF-151202 : Fix for display of PU0047 popup when Charge Only Mode enabled
        //set userconnected device only when COM disabled
        if (!status) {
            userConnectedDevices(deviceId, true);
        } else {
            sLogUtility.info(PhoneHmiLogIds.DSP_COM_ENABLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for deleting the phone data.
     * @param deviceId : Represents deviceid.
     */
    @Override
    public void deletePhoneData(String deviceId) {
        TraceLog.entryLog();
        mDeviceSettingsModel.deletePhoneData(deviceId);
        mPhoneBookModel.clearFavouriteList(deviceId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for add or remove user connected devices
     * @param deviceId : represents device id
     * @param status : represents status
     */
    @Override
    public void userConnectedDevices(String deviceId, boolean status) {
        TraceLog.entryLog();
        mDeviceSettingsModel.userConnectedDevices(deviceId, status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for requesting PBAP connection status change.
     * @param deviceId : Represents deviceid.
     * @param connectionStatus : Represents the connection status.
     */
    @Override
    public void requestPbapConnectionChange(String deviceId, boolean connectionStatus) {
        TraceLog.entryLog();
        mDeviceSettingsModel.requestPbapConnectionChange(deviceId, connectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set custom message screen active status.
     * @param status : True when custom message screen is active or else false.
     */
    @Override
    public void setIsCustomMessageScreenActive(boolean status) {
        TraceLog.entryLog();
        mDeviceSettingsModel.setIsCustomMessageScreenActive(status);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get custom message screen is active or not.
     * @return boolean : Returns true when custom message screen is active or else false.
     */
    @Override
    public boolean getIsCustomMessageScreenActive() {
        return mDeviceSettingsModel.getIsCustomMessageScreenActive();

    }

    /**
     * @brief This method is used for show popup For Dnd setting if feature not support MAP
     * @param context : Instance of Context.
     */
    @Override
    public void showPopupForDndSetting(Context context, DeviceData deviceData) {
        TraceLog.entryLog();
        DndFeatureNotSupportPopupHandler dndfeatureNotSupportPopupHandler
                = new DndFeatureNotSupportPopupHandler(context, deviceData);
        int receiptId = dndfeatureNotSupportPopupHandler.showPopup(null);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "Dnd setting popup: Receipt No - " + receiptId);
        sLogUtility.info(PhoneHmiLogIds.DEVICE_SETTINGS_PRESENTER_SHOW_POPUP_FOR_DND_SETTING_RECEIPT_ID,
                receiptId, "Dnd setting popup: Receipt No - " + receiptId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used set when projection start popup is shown.
     * @param showStatus : Status for the popup shown.
     * @param deviceId : deviceId for which the popup is shown.
     */
    @Override
    public void setProjectionStartPopupShowStatus(String deviceId, boolean showStatus) {
        mDeviceSettingsModel.setProjectionStartPopupShowStatus(deviceId, showStatus);
    }

    /**
     * @brief Method used to get projection popup show status.
     * @return boolean : Status for the boolean.
     */
    @Override
    public boolean getProjectionStartPopupShowStatus(String deviceId) {
        return mDeviceSettingsModel.getProjectionStartPopupShowStatus(deviceId);
    }

    /**
     * @brief This method is used to check any profile is connected or not
     * @param deviceData : Instance of device data
     * @return boolean : Connection status of device profile;
     *                   true, if any one profile of the device is connected.
     *                   false, no profile is connected.
     */
    public boolean checkDeviceProfileConnectionStatus(@NonNull DeviceData deviceData) {
        return mDeviceSettingsModel.checkDeviceProfileConnectionStatus(deviceData);
    }

    /**
     * @brief This method is used to check any profile is enabled or not.
     * @param deviceData : Instance of device data
     * @return boolean : Enabled status of device profile;
     *                  true, if any one profile of the device is enabled.
     *                  false, no profile is enabled.
     */
    public boolean checkDeviceProfileEnableStatus(@NonNull DeviceData deviceData) {
        return mDeviceSettingsModel.checkDeviceProfileEnableStatus(deviceData);
    }

    /**
     * @brief Overridden function to get DND popup status.
     * @return boolean : Represents DND popup status
     */
    @Override
    public boolean getDndPopupStatus() {
        return mDeviceSettingsModel.getDndPopupStatus();
    }

    /**
     * @brief Overridden function used to set DND popup status.
     * @param status : DND popup status
     */
    @Override
    public void setDndPopupStatus(boolean status) {
        mDeviceSettingsModel.setDndPopupStatus(status);
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isAnyProjectionActive() {
        return mDeviceSettingsModel.isAnyProjectionActive();
    }

    /**
     * @brief Method to check if projection screen is currently shown or not
     * @return boolean : returns Projection screen status.
     */
    @Override
    public boolean isProjectionScreenShown() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceSettingsModel.isProjectionScreenShown();
    }

    /**
     * @brief Method to show or hide projection screen
     * @param show : show or hide status.
     */
    @Override
    public void showOrHideProjectionScreen(boolean show) {
        TraceLog.entryLog();
        mDeviceSettingsModel.showOrHideProjectionScreen(show);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Projection status.
     * @return boolean : returns Projection status.
     */
    @Override
    public boolean isAnyProjectionActiveForMenuBarIconStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceSettingsModel.isAnyProjectionActiveForMenuBarIconStatus();
    }
}
