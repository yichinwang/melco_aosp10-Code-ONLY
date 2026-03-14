/**
 * @file        ICameraRvcModel.java
 * @brief       This file contains the camera rvc model methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.domain.model;

import android.content.Context;
import android.os.RemoteException;
import android.view.Surface;

import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;

import java.util.HashMap;

/**
 * @brief   This interface is for
 *          {@link com.mitsubishielectric.ahu.app.normalrvc.domain.model.CameraRvcModelImpl}
 */

public interface ICameraRvcModel {
    /**
     * Method to initialize context.
     * @param context : context
     */
    void initialize(Context context);

    /**
     * @brief Method for get camera status.
     * @return int : camera status
     */
    int getCameraStatus();

    /**
     * @brief Method for get camera type    .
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
     * @brief Method to stop camera.
     */
    void stopCamera();

    /**
     * @brief Method to get Hatch open status of vehicle
     * @return boolean : hatch open status
     */
    boolean getHatchOpenedStatus();

    /**
     * @brief Method to get vehicle configuration match status
     */
    boolean getVehicleConfigurationMatch();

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
     * Method to de-initialize normalrvc model
     */
    void deInitialize();

    /**
     * @brief Api to get vehicle model.
     * @return int : vehicle model
     */
    int getVehicleModel();

    /**
     * @brief Api to get pnet vehicle model.
     */
    int getPnetVehicleModel();

    /**
     * @brief Method to set onTouch Coordinates
     * @param isPressed : boolean value to denote if zoom button pressed
     * @param screenCoords : Screen Coordinate value
     */
    void setTouchEvent(boolean isPressed, PointValues screenCoords) throws RemoteException;

    /**
     * @brief Method to get touch icon status.
     * @return boolean : touch control status
     */
    boolean getTouchControlStatus();

    /**
     * @brief Method to get park info status
     */
    void updateParkInfoStatus();

    /**
     * @brief Method to get status pam
     */
    void updateStatusPam();

    /**
     * @brief Method to start Optional camera
     * @param targetCamera : optional camera type
     * @param view : camera view
     */
    void startOptionalCamera(int targetCamera, int view);

    /**
     * @brief Method to get OptionalCamera
     * @return byte[] : optional camera types
     */
    byte[] getOptionalCamera();

    /**
     * @brief Method to get aux camera availability
     * @return Hashmap : aux1, aux2 camera availability
     */
    HashMap getAuxCameraAvailability();

    /**
     * @brief Method to get trailer camera availability
     * @return boolean : trailer camera availability
     */
    boolean getTrailerSvcAvailability();

    /**
     * @brief Method to get backup camera availability
     * @return boolean : backup camera availability
     */
    boolean getBackupCamAvailability();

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
     * @brief Api to get trailer svc program status
     * @return boolean : get Trailer SvcSettings Program Status
     */
    boolean getTrailerSvcSettingsProgramStatus();

    /**
     * @brief Method to get trg availability
     * @return boolean : trg camera availability
     */
    boolean getTrgAvailability();

    /**
     * @brief Method to get fav camera items.
     * @return int[] : fav camera array.
     */
    int[] getFavCamType();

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
     * @brief Method for get optional camera values.
     * @return hashmap : optional camera values
     */
    HashMap getOptionalCameraValues();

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
     * @brief Method for get Auxilary camera activation status.
     * @return boolean : auxilary camera activation status
     */
    boolean getAuxCameraActivationStatus();

    /**
     * @brief Method to get camera icon status
     * @return hashmap : Camera icon status
     */
    HashMap getCameraIconStatus();

    /**
     * @brief Method to get system config change status.
     * @return boolean : system config change status.
     */
    boolean getSystemConfigChangedStatus();

    /**
     * @brief Method to get last started optional camera
     * @return int : last started camera.
     */
    int getLastStartedOptionalCamera();

    /**
     * @brief Method to get current view
     * @return int : current svc display view.
     */
    int getDisplayView();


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
     * @brief Method to get vehicle model  year
     * @return int : current vehicle model year
     */
    int getVehicleModelYear();

    /**
     * @brief Method to check is current vehicle model is supported or not
     * @return boolean : true/false
     */
    boolean isVehicleModelSupported();

    /**
     * @brief Method to get launch mode
     * @return int : current launch mode
     */
    int getCameraLaunchMode();

    /**
     * @brief Method to set launch mode
     * @param launchMode : launch mode
     */
    void setCameraLaunchMode(int launchMode);
}
