/**
 * @file        CameraRvcPresenterImpl.java
 * @brief       This file contains the camera rvc presenter implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter;

import static com.mitsubishielectric.ahu.app.normalrvc.common.utilities.CameraHmiLogIds.CAMERA_RVC_PRESENTER_IMPL_DE_INITIALIZE;

import android.content.Context;
import android.os.RemoteException;
import android.view.Surface;

import com.mitsubishielectric.ahu.app.normalrvc.domain.model.CameraRvcModelImpl;
import com.mitsubishielectric.ahu.app.normalrvc.domain.model.ICameraRvcModel;
import com.mitsubishielectric.ahu.app.normalrvc.presentation.view.ICameraRvcView;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;

/**
 * @brief Implementation of CameraRvcPresenterImpl class.
 *        CameraRvcPresenterImpl class contain implementation for Camera rvc presenter class.
 */
public class CameraRvcPresenterImpl implements ICameraRvcPresenter {
    /**
     * variable store object of ICameraRvcView
     */
    private ICameraRvcView mCameraRvcView;

    /**
     * variable store object of ICameraRvcModel
     */
    private ICameraRvcModel mCameraRvcModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_HMI_FUNCTION_ID);

    /**
     * @brief CameraRvcPresenterImpl constructor
     * @param cameraRvcView : object of ICameraRvcView.
     */
    public CameraRvcPresenterImpl(ICameraRvcView cameraRvcView) {
        mCameraRvcModel = new CameraRvcModelImpl(this);
        if (cameraRvcView != null) {
            mCameraRvcView = cameraRvcView;
        }
    }

    /**
     * @brief Method to initialize Context
     * @param context : context
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mCameraRvcModel.initialize(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get bind status
     * @param bindStatus : bind status returned from service
     */
    @Override
    public void updateBindStatus(int bindStatus) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.updateBindStatus(bindStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get camera status.
     * @return int : camera status
     */
    @Override
    public int getCameraStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getCameraStatus();
    }

    /**
     * @brief Method for get camera type.
     * @return int : camera type
     */
    @Override
    public int getCameraType() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getCameraType();
    }

    /**
     * @brief Method to get Aux Camera Button Status
     * @return int : Aux Camera Button Status
     */
    @Override
    public int getAuxCameraButtonStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getAuxCameraButtonStatus();
    }

    /**
     * @brief Method to get THA Status
     * @return int : THA Status
     */
    @Override
    public int getThaStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getThaStatus();
    }

    /**
     * @brief Method to get GearEngaged Status
     * @return int : GearEngaged Status
     */
    @Override
    public int getGearEngagedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getGearEngagedStatus();
    }

    /**
     * @brief Method for get camera video input status.
     * @return int : camera video input status
     */
    @Override
    public int getVideoInputStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getVideoInputStatus();
    }

    /**
     * @brief Method to start camera
     * @param cameraView : Camera View Type
     */
    @Override
    public void startCamera(int cameraView) {
        TraceLog.entryLog();
        mCameraRvcModel.startCamera(cameraView);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get surface to draw text and close button
     * @return Surface: surface returned from service
     */
    @Override
    public Surface getSurface() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getSurface();
    }

    /**
     * @brief Method to notify camera status.
     * @param status : status of camera.
     */
    @Override
    public void notifyCameraStatus(int status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyCameraStatus(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief aux camera button status callback for normal rvc.
     * @param status : aux camera button status
     */
    @Override
    public void notifyAuxCameraButtonStatus(int status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyAuxCameraButtonStatus(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief THA status callback for normal rvc.
     * @param status : THA status
     */
    @Override
    public void notifyThaStatus(int status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyThaStatus(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief GearEngaged status callback for normal rvc.
     * @param status : GearEngaged status
     */
    @Override
    public void notifyGearEngagedStatus(int status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyGearEngagedStatus(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check trailer hitch assist function is available
     * @return boolean :  trailer hitch assist function available or not
     */
    @Override
    public boolean isTrailerHitchAssistFunctionAvailable() {
        return mCameraRvcModel.isTrailerHitchAssistFunctionAvailable();
    }

    /**
     * @brief Method to notify camera video input missing status.
     * @param miss : video input missing status of camera.
     */
    @Override
    public void notifyVideoInputMissing(boolean miss) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyVideoInputMissing(miss);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop camera
     */
    @Override
    public void stopCamera() {
        TraceLog.entryLog();
        mCameraRvcModel.stopCamera();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Hatch open status of vehicle
     * @return boolean : true/false open status value of hatch
     */
    @Override
    public boolean getHatchOpenedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getHatchOpenedStatus();
    }

    /**
     * @brief Method to get vehicle configuration match status
     * @return boolean : vehicle configuration match status
     */
    @Override
    public boolean getVehicleConfigurationMatch() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getVehicleConfigurationMatch();
    }

    /**
     * @brief Method to notify hatch open status.
     * @param isHatchOpened : hatch open status of vehicle.
     */
    public void notifyHatchStatusChanged(boolean isHatchOpened) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyHatchStatusChanged(isHatchOpened);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to notify zoom button status.
     * @param state : zoom button status
     */
    public void notifyZoomButtonStatusUpdate(int state) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyZoomButtonStatusUpdate(state);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to get zoom button status.
     * @return int : zoom button status
     */
    @Override
    public int getZoomButtonStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getZoomButtonStatus();
    }

    /**
     * Method to set zoom button press state.
     * @param isButtonPress : boolean value to check if zoom button pressed or not
     * @exception RemoteException : Handle remote exception
     */
    @Override
    public void setZoomButtonPressState(boolean isButtonPress) throws RemoteException {
        TraceLog.entryLog();
        mCameraRvcModel.setZoomButtonPressState(isButtonPress);
        TraceLog.exitLog();
    }

    /**
     * Method to notify touch button status.
     * @param isPressed : boolean value to check if touch status pressed or not
     * @param screenCoords : Screen Coordinate value
     * @exception RemoteException : Handle remote exception
     */
    @Override
    public void setTouchEvent(boolean isPressed, PointValues screenCoords) throws RemoteException {
        TraceLog.entryLog();
        mCameraRvcModel.setTouchEvent(isPressed, screenCoords);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to de-initialize Context
     */
    @Override
    public void deInitialize() {
        TraceLog.entryLog();
        mLogUtility.info(CAMERA_RVC_PRESENTER_IMPL_DE_INITIALIZE);
        mCameraRvcView = null;
        mCameraRvcModel.deInitialize();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get vehicle model.
     * @return int : vehicle model
     */
    @Override
    public int getVehicleModel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getVehicleModel();
    }

    /**
     * @brief Method to get pnete vehicle model.
     * @return int : pnet vehicle model
     */
    @Override
    public int getPnetVehicleModel() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getPnetVehicleModel();
    }

    /**
     * @brief Method to notify on role changed.
     */
    @Override
    public void onRoleChanged() {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.onRoleChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get role changed ststus.
     * @return boolean : role changed status
     */
    @Override
    public boolean getTouchControlStatus() {
        TraceLog.entryLog();
        boolean isRoleChanged = mCameraRvcModel.getTouchControlStatus();
        TraceLog.exitLog();
        return isRoleChanged;
    }

    /**
     * @brief Method for park info updatet
     * @param parkInfo : data value of parkinfo
     */
    @Override
    public void onParkInfo(byte[] parkInfo) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.onParkInfo(parkInfo);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method for psm status
     * @param statusPam : psm status
     */
    @Override
    public void onStatusPam(byte[] statusPam) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.onStatusPam(statusPam);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to get park info.
     */
    @Override
    public void updateParkInfoStatus() {
        TraceLog.entryLog();
        mCameraRvcModel.updateParkInfoStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get status pam.
     */
    @Override
    public void updateStatusPam() {
        TraceLog.entryLog();
        mCameraRvcModel.updateStatusPam();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get optional camera
     * @return byte[] : optional camera types
     */
    @Override
    public byte[] getOptionalCamera() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getOptionalCamera();
    }

    /**
     * Method to notify optional camera status.
     * @param status : optional camera status
     * @param camera : optional camera type
     */
    @Override
    public void notifyOptionalCamStatus(int status, int camera) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyOptionalCamStatus(status, camera);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to notify more cam popup activated or not.
     * @param status : more camera status
     * @param camera : camera type
     */
    public void notifyMoreCamPopupActivated(int status, int camera) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyMoreCamPopupActivated(status, camera);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to notify camera icon activated or not.
     * @param status : camera icon status
     * @param iconGroup : camera icon group
     */
    public void notifyCameraIconStatus(int iconGroup, boolean status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyCameraIconStatus(iconGroup, status);
        }
        TraceLog.exitLog();
    }

    /**
     * Method to notify trailer camera status.
     * @param info : optional camera status
     * @param view : optional camera type
     */
    @Override
    public void notifyTrailerCamStatus(int info, int view) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyTrailerCamStatus(info, view);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start optional camera
     * @param targetCamera : Optional Camera View Type
     * @param view : Camera View
     */
    @Override
    public void startOptionalCamera(int targetCamera, int view) {
        TraceLog.entryLog();
        mCameraRvcModel.startOptionalCamera(targetCamera, view);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get aux camera availability
     * @return Hashmap : aux1, aux2 camera availability
     */
    @Override
    public HashMap getAuxCameraAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getAuxCameraAvailability();
    }

    /**
     * @brief Method to get trailer camera availability
     * @return boolean : trailer camera availability
     */
    @Override
    public boolean getTrailerSvcAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getTrailerSvcAvailability();
    }

    /**
     * @brief Method to get backup camera availability
     * @return boolean : backup camera availability
     */
    @Override
    public boolean getBackupCamAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getBackupCamAvailability();
    }

    /**
     * @brief Method to get surround view camera availability
     * @return boolean : surround view camera availability
     */
    @Override
    public boolean getSurroundViewCamAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getSurroundViewCamAvailability();
    }

    /**
     * @brief Method to get cargo camera availability
     * @return boolean : cargo camera availability
     */
    @Override
    public boolean getCargoCamAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getCargoCamAvailability();
    }

    /**
     * @brief Api to get trailer svc program status
     * @return boolean : get Trailer SvcSettings Program Status
     */
    @Override
    public boolean getTrailerSvcSettingsProgramStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @brief Method to get trg availability
     * @return boolean : trg availability
     */
    @Override
    public boolean getTrgAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getTrgAvailability();
    }

    /**
     * @brief Method to get fav camera items.
     * @return int[] : fav camera array.
     */
    @Override
    public int[] getFavoriteCamList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getFavCamType();
    }

    /**
     * @brief Api to get trailer svc connection status
     * @return boolean : get Trailer Svc connection status
     */
    @Override
    public boolean getTrailerSvcConnectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getTrailerSvcConnectionStatus();
    }

    /**
     * @brief Method to send close button pressed status to NCD
     */
    @Override
    public void sendMoreCamsCloseButtonPressedStatusToDaemon() {
        TraceLog.entryLog();
        mCameraRvcModel.sendMoreCamsCloseButtonPressedStatusToDaemon();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get ffc availability
     * @return boolean : ffc availability
     */
    @Override
    public boolean getForwardCamAvailability() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getForwardCamAvailability();
    }


    /**
     * @brief Trailer camera connection status callback for normal rvc.
     * @param status : TrailerSVC connection status
     */
    @Override
    public void notifyTrailerSvcConnectionStatus(boolean status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyTrailerSvcConnectionStatus(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get optional camera values.
     * @return Hashmap : optional camera values
     */
    @Override
    public HashMap getOptionalCameraValues() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getOptionalCameraValues();
    }

    /**
     * Method to notify lock out activated or not.
     * @param status : lock out status
     */
    @Override
    public void notifyLockOutPopupStatusChange(boolean status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyLockOutPopupStatusChange(status);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method for get trg lock out status
     * @return boolean : trg lock out status.
     */
    @Override
    public boolean getTrgLockOutStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getTrgLockOutStatus();
    }

    /**
     * @brief Method for set more-cams selected category.
     * @param category : selected category
     */
    @Override
    public void setMoreCamsSelectedCategory(int category) {
        TraceLog.entryLog();
        mCameraRvcModel.setMoreCamsSelectedCategory(category);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get more-cams selected category.
     * @return int : more-cams selected category.
     */
    @Override
    public int getMoreCamsSelectedCategory() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getMoreCamsSelectedCategory();
    }

    /**
     * @brief Method for set more-cams popup status.
     * @param status : more-cams popup status
     */
    @Override
    public void setIsMoreCamsPopupActive(boolean status) {
        TraceLog.entryLog();
        mCameraRvcModel.setIsMoreCamsPopupActive(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the status of termination of camera hmi.
     * @param status : camera activity termination status
     */
    @Override
    public void setIsFinishHmiSequenceStarted(boolean status) {
        TraceLog.entryLog();
        mCameraRvcModel.setIsFinishHmiSequenceStarted(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for get AuxCameraActivation status.
     * @return boolean : aux camera activation status
     */
    @Override
    public boolean getAuxCameraActivationStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getAuxCameraActivationStatus();
    }

    /**
     * @brief Method to get camera icon status
     * @return hashmap : camera icon status
     */
    @Override
    public HashMap getCameraIconStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getCameraIconStatus();
    }

    /**
     * @brief Method to get system config change status.
     * @return boolean : system config change status.
     */
    @Override
    public boolean getSystemConfigChangedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getSystemConfigChangedStatus();
    }

    /**
     * @brief Method to get last started optional camera
     * @return int : last started camera.
     */
    @Override
    public int getLastStartedOptionalCamera() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getLastStartedOptionalCamera();
    }

    /**
     * @brief Method to get current display view
     * @return int: svc display view
     */
    @Override
    public int getDisplayView() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getDisplayView();
    }

    /**
     * @brief Method to get display change status
     * @param mSvcDisplayView : current view.
     */
    @Override
    public void onDisplayViewChanged(int mSvcDisplayView) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.onDisplayViewChanged(mSvcDisplayView);
        }

    }

    /**
     * @brief Method to get reverse gear insert status
     * @return boolean : reverse gear activation status.
     */
    @Override
    public boolean getReverseGearActivatedStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCameraRvcModel.getReverseGearActivatedStatus();
    }

    /**
     * @brief Method to check all cameras closed
     * @return boolean :  all cameras closed or not
     */
    @Override
    public boolean isAllCamerasAreClosed() {
        return mCameraRvcModel.isAllCamerasAreClosed();
    }

    /**
     * @brief Method to notify gear position status.
     * @param status : lever position status of vehicle.
     */
    public void notifyLeverPositionChanged(int status) {
        TraceLog.entryLog();
        if (mCameraRvcView != null) {
            mCameraRvcView.notifyLeverPositionChanged(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get vehicle model year
     * @return int :  vehicle model year
     */
    @Override
    public int getVehicleModelYear() {
        return mCameraRvcModel.getVehicleModelYear();
    }

    /**
     * @brief Method to check is current vehicle model is DT25 or not
     * @return boolean : true/false
     */
    @Override
    public boolean isVehicleModelSupported() {
        return mCameraRvcModel.isVehicleModelSupported();
    }

    /**
     * @brief Method to get launch mode
     * @return int : current launch mode
     */
    @Override
    public int getCameraLaunchMode() {
        return mCameraRvcModel.getCameraLaunchMode();
    }

    /**
     * @brief Method to set launch mode
     * @param launchMode : launch mode
     */
    @Override
    public void setCameraLaunchMode(int launchMode) {
        mCameraRvcModel.setCameraLaunchMode(launchMode);

    }

}