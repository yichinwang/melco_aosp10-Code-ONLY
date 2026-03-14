/**
 * @file        ICameraRvcView.java
 * @brief       This file contains the camera rvc view interface methods
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.app.normalrvc.presentation.view;

/**
 * @brief  This interface is for
 *         {@link com.mitsubishielectric.ahu.app.normalrvc.presentation.view.CameraRvcFragment}
 */

public interface ICameraRvcView {
    /**
     * @brief method to get bind status from service.
     * @param bindStatus : bind status
     */
    void updateBindStatus(int bindStatus);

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
     * @brief Method to notify camera video input missing status.
     * @param miss : camera video input missing status of camera.
     */
    void notifyVideoInputMissing(boolean miss);

    /**
     * Method to notify hatch status change.
     * @param isHatchOpened : hatch open status of vehicle.
     */
    void notifyHatchStatusChanged(boolean isHatchOpened);

    /**
     * Method to notify zoom button status.
     * @param state : zoom button status
     */
    void notifyZoomButtonStatusUpdate(int state);

    /**
     * @brief Api to notify on role changed.
     */
    void onRoleChanged();

    /**
     * @brief Api to notify park info.
     */
    void onParkInfo(byte[] parkInfo);

    /**
     * @brief Api to notify pam status.
     */
    void onStatusPam(byte[] statusPam);

    /**
     * Method to notify optional camera status.
     * @param status : camera status
     * @param camera : camera type
     */
    void notifyOptionalCamStatus(int status, int camera);

    /**
     * Method to notify trailer camera status.
     * @param info : camera status
     * @param view : camera type
     */
    void notifyTrailerCamStatus(int info, int view);

    /**
     * Method to notify more cam activated or not.
     * @param status : camera status
     * @param camera : camera type
     */
    void notifyMoreCamPopupActivated(int status, int camera);

    /**
     * Method to notify trailer icon status change.
     * @param status : trailer icon status
     */
    void notifyTrailerSvcConnectionStatus(boolean status);

    /**
     * Method to notify camera icon status change.
     * @param iconGroup : camera icon group
     * @param status : camera icon status
     */
    void notifyCameraIconStatus(int iconGroup, boolean status);

    /**
     * Method to notify lock out status change.
     * @param status : lock out status
     */
    void notifyLockOutPopupStatusChange(boolean status);

    /**
     * @brief Method notify display view change
     * @param mSvcDisplayView : svc display view
     */
    void onDisplayViewChanged(int mSvcDisplayView);

    /**
     * Method to notify gear position status.
     * @param status : lever position status.
     */
    void notifyLeverPositionChanged(int status);
}
