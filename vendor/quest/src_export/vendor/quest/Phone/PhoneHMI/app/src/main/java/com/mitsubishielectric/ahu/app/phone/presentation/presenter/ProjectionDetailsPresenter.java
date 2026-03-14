/**
 * @file      ProjectionDetailsPresenter.java
 * @brief     Interface class to update projection status value to the model.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.IProjectionDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.ProjectionDetailsModel;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.NoProjectionDevicePopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IProjectionDetailsView;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief This is a presenter class used to update projection settings value to the model
 */
public class ProjectionDetailsPresenter implements IProjectionDetailsPresenter,
        IProjectionDetailsModel.IProjectionStatusChange {

    /**
     * Constants for handling log message
     */
    private static final String LOG_MSG_GET_DEVICE_ID = "deviceData.getDeviceId() : ";
    private static final String LOG_MSG_PROJECTION_DETAILS_VIEW_NULL = "projectionDetailsView is null";
    private static final String LOG_LAUNCH_ACTION = " launchAction=";
    private static final String LOG_DEVICE_DATA = " deviceData=";

    /**
     * Singleton instance of IProjectionDetailsPresenter
     */
    private static IProjectionDetailsPresenter sProjectionDetailsPresenter = null;

    /**
     * instance of projection Settings Model
     */
    private final IProjectionDetailsModel mProjectionDetailsModel;

    /**
     * List of IProjectionDetailsView
     */
    private final List<IProjectionDetailsView> mProjectionDetailsView;

    /**
     * Instance of Iterator.
     */
    private Iterator<IProjectionDetailsView> mIterator;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Variable used to denote CL screen show status.
     */
    private boolean mClScreenShowStatus = false;

    /**
     * @brief Constructor used to set projection setting details.
     */
    private ProjectionDetailsPresenter() {
        mProjectionDetailsView = new ArrayList<>();
        mProjectionDetailsModel = ProjectionDetailsModel.getInstance();
        setListener();
        mLogUtility =  LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method used to set Listener.
     */
    private void setListener() {
        TraceLog.entryLog();
        mProjectionDetailsModel.setStatusChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of ProjectionDetailsPresenter.
     * @return IProjectionDetailsPresenter : singleton instance of ProjectionDetailsPresenter
     */
    public static synchronized IProjectionDetailsPresenter getInstance() {
        if (sProjectionDetailsPresenter == null) {
            sProjectionDetailsPresenter = new ProjectionDetailsPresenter();
        }
        return sProjectionDetailsPresenter;
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        TraceLog.entryLog();
        mProjectionDetailsModel.addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        TraceLog.entryLog();
        mProjectionDetailsModel.removeListener();
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the view.
     * @param projectionDetailsView : View class reference
     */
    @Override
    public void addView(IProjectionDetailsView projectionDetailsView) {
        TraceLog.entryLog();
        if (projectionDetailsView != null) {
            mProjectionDetailsView.add(projectionDetailsView);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "projection details view is null");
            mLogUtility.warn(PhoneHmiLogIds.PDP_AV_PRJCTN_DTLS_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to remove the view.
     * @param projectionDetailsView : View class object to be removed
     */
    @Override
    public void removeView(IProjectionDetailsView projectionDetailsView) {
        TraceLog.entryLog();
        if (projectionDetailsView != null) {
            mProjectionDetailsView.remove(projectionDetailsView);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "projection details view is null");
            mLogUtility.warn(PhoneHmiLogIds.PDP_RV_PRJCTN_DTLS_VIEW_NULL);
        }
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
        mLogUtility.info(PhoneHmiLogIds.PDP_START_PROJECTION, projectionProfileType);
        //CACDF-160186: Fix added for disable click events when a projection request ongoing.
        if (deviceData != null) {
            mLogUtility.info(PhoneHmiLogIds.PDP_START_PROJECTION_DEVICEID, deviceData.getDeviceId());
            DeviceDetailsPresenter.getInstance().setConnectionRequestedDevice(deviceData.getDeviceId(),
                    projectionProfileType);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PDP_START_PROJECTION_DEVICEDATA_NULL);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "start projection devicedata null");
        }
        mProjectionDetailsModel.startProjection(deviceData, projectionProfileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the service to stop the active projection for the device.
     * @param deviceData : Contains the device details of projection declined device.
     * @param projectionProfileType : Contains the projection profile type
     */
    @Override
    public void stopProjection(DeviceData deviceData, int projectionProfileType) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PDP_STOP_PROJECTION, projectionProfileType);
        mProjectionDetailsModel.stopProjection(deviceData, projectionProfileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to notify the USB device inserted information.
     * @param deviceData : Hold the inserted USB device's information.
     */
    @Override
    public void onUsbDeviceAttached(@NonNull DeviceData deviceData) {
        TraceLog.entryLog();
        mIterator = mProjectionDetailsView.iterator();
        mLogUtility.info(PhoneHmiLogIds.PROJECTION_DETAILS_PRESENTER_ON_USB_DEVICE_ATTACHED_DEVICE_ID,
                deviceData.getDeviceId());
        while (mIterator.hasNext()) {
            IProjectionDetailsView projectionDetailsView = mIterator.next();
            if (projectionDetailsView != null) {
                projectionDetailsView.onUsbDeviceAttached(deviceData);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_GET_DEVICE_ID
                        + deviceData.getDeviceId());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PROJECTION_DETAILS_VIEW_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PDP_OUDA_PRJCTN_DTLS_VIEW_NULL);
            }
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
        mIterator = mProjectionDetailsView.iterator();
        mLogUtility.info(PhoneHmiLogIds.PROJECTION_DETAILS_PRESENTER_ON_USB_DEVICE_DETACHED_DEVICE_ID,
                deviceData.getDeviceId());
        while (mIterator.hasNext()) {
            IProjectionDetailsView projectionDetailsView = mIterator.next();
            if (projectionDetailsView != null) {
                projectionDetailsView.onUsbDeviceDetached(deviceData);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, LOG_MSG_GET_DEVICE_ID
                        + deviceData.getDeviceId());
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PROJECTION_DETAILS_VIEW_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PDP_OUDD_PRJCTN_DTLS_VIEW_NULL);
            }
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
        List<Integer> supportingProjectionList =
                mProjectionDetailsModel.getSupportingProjection(deviceData);
        TraceLog.exitLog();
        return supportingProjectionList;
    }

    /**
     * @brief Invoked when Call transfer popup yes is pressed
     * @param connectionManagerId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    @Override
    public void onCallTransferPopupWaitPressed(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        mProjectionDetailsModel.onCallTransferPopupWaitPressed(connectionManagerId, profileType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start projection with ConnectionManager Id
     * @param connectionManagerId : ConnectionManager Id
     * @param profileType : Profile type.
     */
    @Override
    public void startProjectionWithId(int connectionManagerId, int profileType) {
        TraceLog.entryLog();
        mProjectionDetailsModel.startProjectionWithId(connectionManagerId, profileType);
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
        mProjectionDetailsModel.onSwitchProjectionPopupClick(deviceId, profileType, clickType);
    }

    /**
     * @brief Method used to check if carlife projection active or not.
     * @return boolean : Status
     */
    @Override
    public boolean isCarlifeProjectionActive() {
        return getActiveProjectionProfile() == DeviceConstants.PROFILE_CAR_LIFE;
    }

    /**
     * @brief Method used to check if wireless CP active or not and CP have 2.4 ghz support only.
     * @return boolean : Status for the same.
     */
    @Override
    public boolean isWirelessCpWifeModeSupportedDeviceActive() {
        return mProjectionDetailsModel.isWirelessCpWifeModeSupportedDeviceActive();
    }

    /**
     * @brief Method to show projection.
     * @param mirrorPhone : screen in projection.
     */
    @Override
    public void showProjection(int mirrorPhone) {
        TraceLog.entryLog();
        mProjectionDetailsModel.showProjection(mirrorPhone);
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
        int profile = mProjectionDetailsModel.getActiveProjectionProfile();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile = [" + profile + "]");
        return profile;
    }

    /**
     * @brief Disconnects current active projection
     */
    public void stopActiveProjection() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "stopActiveProjection");
        mProjectionDetailsModel.stopActiveProjection();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get device id
     * @return String : Device id of the device
     */
    @Override
    public String getActiveProjectionDeviceId() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getActiveProjectionDeviceId");
        TraceLog.exitLog();
        return mProjectionDetailsModel.getActiveProjectionDeviceId();
    }

    /**
     * @brief Method used to set cl screen show status.
     * @param showStatus : true if CL selection screen showing otherwise false.
     */
    @Override
    public void setClScreenShowStatus(boolean showStatus) {
        TraceLog.entryLog();
        mClScreenShowStatus = showStatus;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get CL screen show status.
     * @return boolean : true if CL screen showing otherwise false.
     */
    @Override
    public boolean getClScreenShowStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "getClScreenShowStatus status:: " + mClScreenShowStatus);
        mLogUtility.info(PhoneHmiLogIds.PDP_CL_SCRN_SHW_STATUS, mClScreenShowStatus);
        return mClScreenShowStatus;
    }

    /**
     * @brief Method used to clos carlife activity.
     */
    @Override
    public void closeCarLifeActivity() {
        TraceLog.entryLog();
        mIterator = mProjectionDetailsView.iterator();
        while (mIterator.hasNext()) {
            IProjectionDetailsView projectionDetailsView = mIterator.next();
            if (projectionDetailsView != null) {
                projectionDetailsView.closeCarLifeActivity();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, LOG_MSG_PROJECTION_DETAILS_VIEW_NULL);
                mLogUtility.warn(PhoneHmiLogIds.PDP_CCLA_PRJCTN_DTLS_VIEW_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to notify carlife projection status.
     */
    @Override
    public void carLifeOnFinishStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "carLifeOnFinishStatus Projection DP");
        mLogUtility.info(PhoneHmiLogIds.PDP_CAR_LIFE_ON_FINISH_STATUS);
        mIterator = mProjectionDetailsView.iterator();
        while (mIterator.hasNext()) {
            IProjectionDetailsView projectionDetailsView = mIterator.next();
            if (projectionDetailsView != null) {
                projectionDetailsView.carLifeOnFinishStatus();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "carLifeOnFinishStatus Projection DP null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Process DVM Shortcut/AppDrawer click event notified from DMM
     * @param context : Context of Application
     * @param launchAction : Action performed when broadcast was sent
     * @param deviceData : Instance of DeviceData
     */
    @Override
    public void processAppDrawerClickEvent(Context context, String launchAction, DeviceData deviceData) {
        String logParams = LOG_LAUNCH_ACTION + launchAction + LOG_DEVICE_DATA + deviceData;
        mLogUtility.info(PhoneHmiLogIds.PDP_PROCESS_APP_DRAWER_CLICK_EVENT, logParams);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "appDrawerClickEvent");
        if (launchAction != null) {
            int profileType = PhoneHmiConstants.INVALID_TYPE;
            List<DeviceData> hfpConnectedDevices
                    = DeviceDetailsPresenter.getInstance().getConnectedDevices(DeviceConstants.PROFILE_HFP);
            if (launchAction.equals(PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT)
                    || launchAction.equals(PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER)) {
                profileType = DeviceConstants.PROFILE_ANDROID_AUTO;
            } else if (launchAction.equals(PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT)) {
                profileType = DeviceConstants.PROFILE_CAR_PLAY;
            } else {
                // Invalid launchAction value. Do not process.
            }
            // When AA shortcut or AA App Drawer or CP shortcut icon is tapped and if only one HFP device connected
            // and device has AA/CP capability, request to start projection else display PU1274.
            if (hfpConnectedDevices.size() == PhoneHmiConstants.DEFAULT_INDEX_ONE
                    && profileType != PhoneHmiConstants.INVALID_TYPE && deviceData != null
                    && deviceData.getSupportingProfiles().contains(profileType)) {
                DeviceSettingsPresenter.getInstance(context).changeProfileEnableStatus(
                        deviceData.getDeviceId(), profileType, true, false);
                // For notifying DMM to launch projection when connected
                if (profileType == DeviceConstants.PROFILE_ANDROID_AUTO) {
                    deviceData.setShouldLaunchProjection(true);
                }
                ProjectionDetailsPresenter.getInstance().startProjection(deviceData, profileType);
            } else {
                if (!NoProjectionDevicePopupHandler.isShowing()) {
                    NoProjectionDevicePopupHandler handler = new NoProjectionDevicePopupHandler(context, launchAction);
                    // pass null bundle since bundle values are not used
                    handler.showPopup(null);
                } else {
                    // If popup is already showing, ignore event
                    logParams = "NoProjectionDevicePopupHandler.isShowing = true";
                    mLogUtility.warn(PhoneHmiLogIds.PDP_PROCESS_APP_DRAWER_CLICK_EVENT, logParams);
                }
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PDP_PROCESS_APP_DRAWER_CLICK_EVENT, "null launchAction ");
        }
    }

    /**
     * @brief Method used to set if last active screen is Projection screen
     * @param isActive : true, if last active is projection screen
     */
    @Override
    public void setLastActiveProjectionScreen(Boolean isActive) {
        TraceLog.entryLog();
        mProjectionDetailsModel.setLastActiveProjectionScreen(isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get last active projection screen status
     * @return boolean : true,if last active is projection screen
     */
    @Override
    public boolean getLastActiveProjectionScreen() {
        TraceLog.entryLog();
        boolean isLastActiveProjectionScreen = mProjectionDetailsModel.getLastActiveProjectionScreen();
        TraceLog.exitLog();
        return isLastActiveProjectionScreen;
    }

    /**
     * @brief Method used to check AA auto connection
     * @param deviceData : Instance of DeviceData
     * @return boolean : true if AA auto connection
     */
    @Override
    public boolean isAaAutoConnection(DeviceData deviceData) {
        TraceLog.entryLog();
        boolean isAaAutoConnection = mProjectionDetailsModel.isAaAutoConnection(deviceData);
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
        boolean isCpAutoConnection = mProjectionDetailsModel.isCpAutoConnection(deviceData);
        TraceLog.exitLog();
        return isCpAutoConnection;
    }

}
