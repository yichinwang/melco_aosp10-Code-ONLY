/**
 * @file        ProjectionDetailsModel.java
 * @brief       Model class for updating Projection setting details
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This is the model class used to handle the projection setting details.
 */
public class ProjectionDetailsModel implements IProjectionDetailsModel,
        IProjectionStatusObserver {

    /**
     * Singleton instance for ProjectionDetailsModel
     */
    private static IProjectionDetailsModel sProjectionDetailsModel = null;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IProjectionStatusChange interface.
     */
    private IProjectionStatusChange mIProjectionStatusChangeListener;

    /**
     * Instance of PhoneCallbackManagerModel class.
     */
    private PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * variable to store object of DeviceServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Boolean Instance to store last active is projection screen
     */
    private boolean mLastActiveProjectionScreen = false;

    /**
     * @brief Constructor used to initialize service instance.
     */
    private ProjectionDetailsModel() {
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        setListener();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of ProjectionDetailsModel.
     * @return IProjectionDetailsModel : Instance of projection details Model
     */
    public static synchronized IProjectionDetailsModel getInstance() {
        if (sProjectionDetailsModel == null) {
            sProjectionDetailsModel = new ProjectionDetailsModel();
        }
        return sProjectionDetailsModel;
    }

    /**
     * @brief Method used to set projection status change listener object.
     * @param listener : Interface reference to update projection status changes from model to
     *                  presenter.
     */
    public void setStatusChangeListener(IProjectionStatusChange listener) {
        TraceLog.entryLog();
        mIProjectionStatusChangeListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_PROJECTION_STATUS_OBSERVER,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_PROJECTION_STATUS_OBSERVER,
                this);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to start the projection request to service.
     * @param deviceData : Contains the device details of projection requested device.
     * @param projectionProfileType : Contains the projection profile type
     */
    @Override
    public void startProjection(DeviceData deviceData, int projectionProfileType) {
        TraceLog.entryLog();
        mDeviceServiceInterface.startProjection(deviceData, projectionProfileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Disconnects current active projection
     */
    public void stopActiveProjection() {
        mDeviceServiceInterface.stopActiveProjection();
    }

    /**
     * @brief Function used to notify the service to stop the active projection for the device.
     * @param deviceData : Contains the device details of projection declined device.
     * @param projectionProfileType : Contains the projection profile type
     */
    @Override
    public void stopProjection(DeviceData deviceData, int projectionProfileType) {
        TraceLog.entryLog();
        mDeviceServiceInterface.stopProjection(deviceData, projectionProfileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the USB device inserted information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceAttached(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        if (mIProjectionStatusChangeListener != null) {
            mIProjectionStatusChangeListener.onUsbDeviceAttached(deviceData);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mIProjectionStatusChangeListener is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the USB device removed information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceDetached(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        if (mIProjectionStatusChangeListener != null) {
            mIProjectionStatusChangeListener.onUsbDeviceDetached(deviceData);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mIProjectionStatusChangeListener is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to get the supporting projection profiles.
     * @param deviceData : Contains the selected device details.
     * @return List&lt;Integer&gt; : Returns the List of supporting projection profiles.
     */
    @NonNull
    @Override
    public List<Integer> getSupportingProjection(@Nullable DeviceData deviceData) {
        TraceLog.entryLog();
        List<Integer> supportingProjectionList = new ArrayList<>();
        IDeviceDetailsModel deviceDetailsModel = DeviceDetailsModel.getInstance();

        boolean status = deviceDetailsModel.getProfileSupportingStatus(
                deviceData, PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        if (status) {
            supportingProjectionList.add(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE);
        }

        status = deviceDetailsModel.getProfileSupportingStatus(
                deviceData, PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        if (status) {
            supportingProjectionList.add(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE);
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "supportingProjectionList.size() : "
                + supportingProjectionList.size());
        mLogUtility.info(PhoneHmiLogIds.PROJECTION_DETAILS_MODEL_SUPPORTING_PROJECTION,
                supportingProjectionList.size(),
                "supportingProjectionList.size() : " + supportingProjectionList.size());
        TraceLog.exitLog();
        return supportingProjectionList;
    }

    /**
     * @brief Method to start projection with ConnectionManager Id
     * @param connectionManagerId : ConnectionManager Id
     * @param profile : Profile type
     */
    @Override
    public void startProjectionWithId(int connectionManagerId, int profile) {
        TraceLog.entryLog();
        mDeviceServiceInterface.startProjectionWithId(connectionManagerId, profile);
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when switch projection popup is clicked
     * @param deviceId : DeviceId of device
     * @param profileType : Profile type of device
     * @param clickType : Yes, No, Close(X), Outside touch
     */
    @Override
    public void onSwitchProjectionPopupClick(int deviceId, int profileType, int clickType) {
        mDeviceServiceInterface.onSwitchProjectionPopupClick(deviceId, profileType, clickType);
    }

    /**
     * @brief Method to show projection.
     * @param mirrorPhone : screen in projection.
     */
    @Override
    public void showProjection(int mirrorPhone) {
        TraceLog.entryLog();
        mDeviceServiceInterface.showProjection(mirrorPhone);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get active projection profile
     * @return int : Active projection profile.
     */
    @Override
    public int getActiveProjectionProfile() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceServiceInterface.getActiveProjectionProfile();
    }

    /**
     * @brief Method used to check if wireless CP active or not and CP have 2.4 ghz support only.
     * @return boolean : Status for the same.
     */
    @Override
    public boolean isWirelessCpWifeModeSupportedDeviceActive() {
        return mDeviceServiceInterface.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /**
     * @brief Method to get device id
     * @return String : Device id of the device
     */
    @Override
    public String getActiveProjectionDeviceId() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mDeviceServiceInterface.getActiveProjectionDeviceId();
    }

    /**
     * @brief Invoked when Call transfer popup yes is pressed
     * @param connectionManagerId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    @Override
    public void onCallTransferPopupWaitPressed(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        mDeviceServiceInterface.onCallTransferPopupWaitPressed(connectionManagerId, profileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set last active projection screen
     * @param isActive : true, if last active is projection screen
     */
    @Override
    public void setLastActiveProjectionScreen(boolean isActive) {
        mLogUtility.info(PhoneHmiLogIds.PDM_SET_LAST_ACTIVE_PROJECTION_SCREEN, isActive);
        mLastActiveProjectionScreen = isActive;
    }

    /**
     * @brief Method used to get last active projection screen status
     * @return boolean : true,if last active is projection screen
     */
    @Override
    public boolean getLastActiveProjectionScreen() {
        if (!DeviceDetailsPresenter.getInstance().isAnyAaCpActive()) {
            mLastActiveProjectionScreen = false;
        }
        mLogUtility.info(PhoneHmiLogIds.PDM_GET_LAST_ACTIVE_PROJECTION_SCREEN, mLastActiveProjectionScreen);
        return mLastActiveProjectionScreen;
    }

    /**
     * @brief Method used to check AA auto connection
     * @param deviceData : Instance of DeviceData
     * @return boolean : true if AA auto connection
     */
    @Override
    public boolean isAaAutoConnection(DeviceData deviceData) {
        TraceLog.entryLog();
        boolean isAaAutoConnection = false;
        //Checking AA auto connection by checking the value of getProfileConnectingTextShowStaus() in device data
        if (deviceData != null && deviceData.getProfileConnectingTextShowStaus() != null
                && (!deviceData.getProfileConnectingTextShowStaus().get(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE))) {
            isAaAutoConnection = true;
        }
        mLogUtility.info(PhoneHmiLogIds.PROJECTION_DETAILS_MODEL_IS_AA_AUTO_CONNECT, isAaAutoConnection);
        TraceLog.exitLog();
        return isAaAutoConnection;
    }

    /**
     * @brief Method used to check CP auto connection
     * @param deviceData : Instance of DeviceData
     * @return boolean : true if CP auto connection
     */
    @Override
    public boolean isCpAutoConnection(DeviceData deviceData) {
        TraceLog.entryLog();
        boolean isCpAutoConnection = false;
        //Checking CP auto connection by checking the value of getProfileConnectingTextShowStaus() in device data
        if (deviceData != null && deviceData.getProfileConnectingTextShowStaus() != null
                && (!deviceData.getProfileConnectingTextShowStaus().get(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE))) {
            isCpAutoConnection = true;
        }
        mLogUtility.info(PhoneHmiLogIds.PROJECTION_DETAILS_MODEL_IS_CP_AUTO_CONNECT, isCpAutoConnection);
        TraceLog.exitLog();
        return isCpAutoConnection;
    }

}
