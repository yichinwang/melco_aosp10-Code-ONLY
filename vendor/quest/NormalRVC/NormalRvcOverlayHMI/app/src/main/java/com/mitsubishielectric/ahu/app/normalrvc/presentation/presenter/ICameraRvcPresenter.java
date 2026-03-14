/**
 * @file        ICameraRvcPresenter.java
 * @brief       This file contains the camera rvc presenter methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter;

import android.content.Context;
import android.os.RemoteException;
import android.view.Surface;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;

import java.util.HashMap;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.normalrvc.presentation.presenter.CameraRvcPresenterImpl}
 */

public interface ICameraRvcPresenter {
    /**
     * @brief Method to initialize this class.
     * @param context : context
     */
    void initialize(Context context);

    /**
     * @brief Method for get bind status.
     * @param bindStatus : bind status
     */
    void updateBindStatus(int bindStatus);

    /**
     * @brief Method for get camera status.
     * @return int : camera status
     */
    int getCameraStatus();

    /**
     * @brief Method   get camera type.
     * @return int : camera type
     */
    int getCameraType();

    /**
     * @brief Method to get Aux Camera Button Status
     * @return int : Aux Camera Button Status
     */
    int getAuxCameraButtonStatus();

    /**
     * @brief Method to get THA Status
     * @return int : THA Status
     */
    int getThaStatus();

    /**
     * @brief Method to get GearEngaged Status
     * @return int : GearEngaged Status
     */
    int getGearEngagedStatus();

    /**
     * @brief Method to check trailer hitch assist function is available
     * @return boolean :  trailer hitch assist function available or not
     */
    boolean isTrailerHitchAssistFunctionAvailable();

    /**
     * @brief Method for get camera video input status.
     * @return int : camera video input status
     */
    int getVideoInputStatus();

    /**
     * @brief Method to start camera.
     * @param cameraView : Camera View Type
     */
    void startCamera(int cameraView);

    /**
     * @brief Method to get Surface for drawing icon and text.
     * @return Surface : surface to draw text and icon.
     */
    Surface getSurface();

    /**
     * @brief Method to notify camera status.
     * @param status : status of camera.
     */
    void notifyCameraStatus(int status);

    /**
     * @brief aux camera button status callback for normal rvc.
     * @param status : aux camera button status
     */
    void notifyAuxCameraButtonStatus(int status);

    /**
     * @brief THA status callback for normal rvc.
     * @param status : THA status
     */
    void notifyThaStatus(int status);

    /**
     * @brief GearEngaged status callback for normal rvc.
     * @param status : GearEngaged status
     */
    void notifyGearEngagedStatus(int status);

    /**
     * @brief Method to notify camera video input status.
     * @param miss : status of camera video input.
     */
    void notifyVideoInputMissing(boolean miss);

    /**
     * @brief Method to stop camera.
     */
    void stopCamera();

    /**
     * @brief Method to get Hatch open status of vehicle
     */
    boolean getHatchOpenedStatus();

    /**
     * @brief Method to get vehicle configuration match status
     */
    boolean getVehicleConfigurationMatch();

    /**
     * Method to de-initialize this class.
     */
    void deInitialize();

    /**
     * Method to notify hatch status change.
     * @param isHatchOpened : hatch open status
     */
    void notifyHatchStatusChanged(boolean isHatchOpened);

    /**
     * Method to notify zoom button status.
     * @param state : zoom button status
     */
    void notifyZoomButtonStatusUpdate(int state);

    /**
     * @brief Method to get zoom button status
     * @return int : zoom button status
     */
    int getZoomButtonStatus();

    /**
     * @brief Method to set zoom button press status
     * @param isButtonPress : boolean value to denote if zoom button pressed
     */
    void setZoomButtonPressState(boolean isButtonPress) throws RemoteException;

    /**
     * @brief Api to get vehicle model.
     */
    int getVehicleModel();

    /**
     * @brief Api to get pnet vehicle model.
     */
    int getPnetVehicleModel();

    /**
     * @brief Method to set onTouch Coordinates
     * @param isPressed : boolean value to denote if touch status is pressed
     * @param screenCoords : Screen coordinate value
     */
    void setTouchEvent(boolean isPressed, PointValues screenCoords) throws RemoteException;

    /**
     * @brief Api to notify on role changed.
     */
    void onRoleChanged();

    /**
     * @brief Method to get touch icon statusr.
     */
    boolean getTouchControlStatus();

    /**
     * @brief Api to notify park info.
     */
    void onParkInfo(byte[] parkInfo);

    /**
     * @brief Api to notify pam status.
     */
    void onStatusPam(byte[] statusPam);

    /**
     * @brief Method to get park info status
     */
    void updateParkInfoStatus();

    /**
     * @brief Method to get status pam
     */
    void updateStatusPam();

    /**
     * @brief Method to get optional camera
     * @return byte[] : optional camera types
     */
    byte[] getOptionalCamera();

    /**
     * Method to notify optional camera status.
     * @param status : camera status
     * @param camera : camera type
     */
    void notifyOptionalCamStatus(int status, int camera);

    /**
     * @brief Method to start optional camera.
     * @param targetCamera : optional camera type
     * @param view : camera view
     */
    void startOptionalCamera(int targetCamera, int view);

    /**
     * @brief Method to get aux camera availability
     * @return Hashmap : aux1, aux2 camera availability
     */
    HashMap getAuxCameraAvailability();

    /**
     * Method to notify trailer camera status.
     * @param info : camera status
     * @param view : camera type
     */
    void notifyTrailerCamStatus(int info, int view);

    /**
     * @brief Method to get surround view camera availability
     * @return boolean : surround view camera availability
     */
    boolean getSurroundViewCamAvailability();

    /**
     * @brief Method to get cargo camera availability
     * @return boolean : cargo camera camera availability
     */
    boolean getCargoCamAvailability();

    /**
     * @brief Method to get backup camera availability
     * @return boolean : backup camera availability
     */
    boolean getBackupCamAvailability();

    /**
     * @brief Method to get trg availability
     * @return boolean : trg camera availability
     */
    boolean getTrgAvailability();

    /**
     * @brief Method to get trailer camera availability
     * @return boolean : trailer camera availability
     */
    boolean getTrailerSvcAvailability();

    /**
     * Method to notify more cam activated or not.
     * @param status : camera status
     * @param camera : camera type
     */
    void notifyMoreCamPopupActivated(int status, int camera);

    /**
     * Method to notify Camera Icon activated or not.
     * @param iconGroup : icon group
     * @param status : camera status
     */
    void notifyCameraIconStatus(int iconGroup, boolean status);

    /**
     * @brief Method to get fav camera items.
     * @return int[] : fav camera array.
     */
    int[] getFavoriteCamList();

    /**
     * @brief Api to get trailer svc program status
     * @return boolean : get Trailer SvcSettings ProgramS tatus
     */
    boolean getTrailerSvcSettingsProgramStatus();

    /**
     * @brief Api to get trailer svc connection status
     * @return boolean : get Trailer Svc connection status
     */
    boolean getTrailerSvcConnectionStatus();

    /**
     * @brief Method to send close button pressed status to NCD
     */
    void sendMoreCamsCloseButtonPressedStatusToDaemon();

    /**
     * @brief Method to get ffc availability
     * @return boolean : ffc camera availability
     */
    boolean getForwardCamAvailability();

    /**
     * Method to notify TrailerSVC connection status change.
     * @param status : TrailerSVC connection status
     */
    void notifyTrailerSvcConnectionStatus(boolean status);

    /**
     * @brief Method for get optional camera values.
     * @return Hashmap : optional camera values
     */
    HashMap getOptionalCameraValues();

    /**
     * Method to notify lock out status change.
     * @param status : lockout status
     */
    void notifyLockOutPopupStatusChange(boolean status);

    /**
     * @brief Method for get trg lock out status
     * @return boolean : trg lock out status.
     */
    boolean getTrgLockOutStatus();

    /**
     * @brief Method to set more-cams selected category
     * @param category : selected category
     */
    void setMoreCamsSelectedCategory(int category);

    /**
     * @brief Method to get more-cams selected category.
     * @return int : more-cams selected category.
     */
    int getMoreCamsSelectedCategory();

    /**
     * @brief Method to get system config change status.
     * @return boolean : system config change status.
     */
    boolean getSystemConfigChangedStatus();

    /**
     * @brief Method for set more-cams popup status.
     * @param status : more-cams popup status
     */
    void setIsMoreCamsPopupActive(boolean status);

    /**
     * @brief Method to set the status of termination of camera hmi.
     * @param status : camera activity termination status
     */
    void setIsFinishHmiSequenceStarted(boolean status);

    /**
     * @brief Method for get aux camera activation status.
     * @return boolean : camera activation status
     */
    boolean getAuxCameraActivationStatus();

    /**
     * @brief Method to get camera icon status
     * @return hashmap : camera icon status
     */
    HashMap getCameraIconStatus();

    /**
     * @brief Method to get last started optional camera
     * @return int : last started camera.
     */
    int getLastStartedOptionalCamera();

    /**
     * @brief Method to get current view
     * @return int : current view.
     */
    int getDisplayView();

    /**
     * @brief Method to get display view change status
     * @param mSvcDisplayView : current view.
     */
    void onDisplayViewChanged(int mSvcDisplayView);

    /**
     * @brief Method to get reverse gear insert status
     * @return boolean : reverse gear activation status.
     */
    boolean getReverseGearActivatedStatus();

    /**
     * @brief Method to check all cameras closed
     * @return boolean :  all cameras closed or not
     */
    boolean isAllCamerasAreClosed();

    /**
     * @brief Method to notify gear position status.
     * @param status  : lever position status.
     */
    void notifyLeverPositionChanged(int status);

    /**
     * @brief Api to get vehicle model year.
     * @return int : vehicle model year
     */
    int getVehicleModelYear();

    /**
     * @brief Method to check is current vehicle model is supported or not
     * @return boolean : true/false
     */
    boolean isVehicleModelSupported();

    /**
     * @brief Method to get last camera launch mode
     * @return int  : launch mode.
     */
    int  getCameraLaunchMode();

    /**
     * @brief Method to set last camera launch mode
     * @param launchMode : launch mode
     */
    void setCameraLaunchMode(int launchMode);
}