/**
 * @file        CameraSettingsInterface.java
 * @brief       Stub class for Camera settings interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings.CameraSettingsManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsAidl;

/**
 * @brief Stub class for Camera settings interfaces.
 */
public class CameraSettingsInterface extends ICameraSettingsAidl.Stub {

    /**
     * Member variable to keep {@link CameraSettingsManager} object
     */
    private CameraSettingsManager mCameraSettingsManager =
            NormalRvcAppServiceManager.getNormalRvcAppServiceManager().getCameraSettingsManager();

    /**
     * @brief Method to get delay status
     * @return boolean: delay status
     */
    @Override
    public boolean getDelayStatus() {
        return mCameraSettingsManager.getDelayStatus();
    }

    /**
     * @brief Method to set delay status
     * @param status : delay status
     */
    @Override
    public void setDelayStatus(boolean status) {
        mCameraSettingsManager.setDelayStatus(status);
    }

    /**
     * @brief Method to get guideline status
     * @return boolean : delay status
     */
    @Override
    public boolean getGuidelineStatus() {
        return mCameraSettingsManager.getGuidelineStatus();
    }

    /**
     * @brief Method to set guideline status
     * @param status : delay status
     */
    @Override
    public void setGuidelineStatus(boolean status) {
        mCameraSettingsManager.setGuidelineStatus(status);
    }

    /**
     * @brief Method to get static guideline status
     * @return boolean : static guideline status
     */
    @Override
    public boolean getStaticGuidelineStatus() {
        return mCameraSettingsManager.getStaticGuidelineStatus();
    }

    /**
     * @brief Method to set static guideline status
     * @param status : static guideline status
     */
    @Override
    public void setStaticGuidelineStatus(boolean status) {
        mCameraSettingsManager.setStaticGuidelineStatus(status);
    }


    /**
     * @brief Api to get surround view delay status
     * @return boolean : surround view delay status
     */
    @Override
    public boolean getSurroundViewDelayStatus() throws RemoteException {
        return mCameraSettingsManager.getSurroundViewDelayStatus();
    }

    /**
     * @brief Api to set surround view delay status
     * @param status : surround view delay status
     */
    @Override
    public void setSurroundViewDelayStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setSurroundViewDelayStatus(status);
    }

    /**
     * @brief Api to get surround view guideline status
     * @return boolean : surround view guideline status
     */
    @Override
    public boolean getSurroundViewGuidelineStatus() throws RemoteException {
        return mCameraSettingsManager.getSurroundViewGuidelineStatus();
    }

    /**
     * @brief Api to set surround view guideline status
     * @param status : surround view guideline status
     */
    @Override
    public void setSurroundViewGuidelineStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setSurroundViewGuidelineStatus(status);
    }

    /**
     * @brief Api to get virtual wall status
     * @return boolean : virtual wall status
     */
    @Override
    public boolean getVirtualWallStatus() throws RemoteException {
        return mCameraSettingsManager.getVirtualWallStatus();
    }

    /**
     * @brief Api to set virtual wall status
     * @param status : virtual wall status
     */
    @Override
    public void setVirtualWallStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setVirtualWallStatus(status);
    }

    /**
     * @brief Api to get front facing guideline status
     * @return boolean : front facing guideline status
     */
    @Override
    public boolean getFrontFacingGuidelineStatus() throws RemoteException {
        return mCameraSettingsManager.getFrontFacingGuidelineStatus();
    }

    /**
     * @brief Api to set front facing guideline status
     * @param status : front facing guideline status
     */
    @Override
    public void setFrontFacingGuidelineStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setFrontFacingGuidelineStatus(status);
    }

    /**
     * @brief Api to get swing door status
     * @return boolean : swing door status
     */
    @Override
    public boolean getSwingDoorStatus() throws RemoteException {
        return mCameraSettingsManager.getSwingDoorStatus();
    }

    /**
     * @brief Api to set swing door status
     * @param status : swing door status
     */
    @Override
    public void setSwingDoorStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setSwingDoorStatus(status);
    }

    @Override
    public int[] getSettings() throws RemoteException {
        return mCameraSettingsManager.getSettings();
    }

    /**
     * @brief Api to set trailer settings parameters
     * @param settingsData : Trailer settings values
     */
    @Override
    public void setTrailerSettings(int[] settingsData) throws RemoteException {
        mCameraSettingsManager.setTrailerSettings(settingsData);
    }

    /**
     * @brief Api to get Trailer Svc Program status
     * @return boolean : Trailer Svc Program status
     */
    @Override
    public boolean getTrailerSvcSettingsProgramStatus() throws RemoteException {
        return mCameraSettingsManager.getTrailerSvcSettingsProgramStatus();
    }

    /**
     * @brief Api to get Trailer Svc connection status
     * @return boolean : Trailer Svc connection status
     */
    @Override
    public boolean getTrailerSvcConnectionStatus() throws RemoteException {
        return mCameraSettingsManager.getTrailerSvcConnectionStatus();
    }

    /**
     * @brief Api to get Trailer Svc settings data
     * @return boolean : Trailer Svc settings data
     */
    @Override
    public int[] getTrailerSettingsValues() throws RemoteException {
        return mCameraSettingsManager.getTrailerSettingsValues();
    }

    @Override
    public void setChmslGuidelineStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setChmslGuidelineStatus(status);
    }

    /**
     * @brief Api to get chmsl guideline status
     * @return boolean : chmsl guideline status
     */
    @Override
    public boolean getChmslGuidelineStatus() throws RemoteException {
        return mCameraSettingsManager.getChmslGuidelineStatus();
    }

    @Override
    public void setDynamicChmslCenterlineStatus(boolean status) throws RemoteException {
        mCameraSettingsManager.setDynamicChmslCenterlineStatus(status);
    }

    /**
     * @brief Api to get dynamic chmsl centerline status
     * @return boolean : dynamic chmsl centerline status
     */
    @Override
    public boolean getDynamicChmslCenterlineStatus() throws RemoteException {
        return mCameraSettingsManager.getDynamicChmslCenterlineStatus();
    }

}
