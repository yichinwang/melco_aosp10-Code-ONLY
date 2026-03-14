/**
 * @file        CameraZoomManager.java
 * @brief       Stub class for zoom interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ZOOM_MANAGER_GET_ZOOM_MGR_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ZOOM_MANAGER_GET_ZOOM_STATUS_ZOOM_BUTTON_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ZOOM_MANAGER_INORMAL_RVC_SRV_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ZOOM_MANAGER_SET_ZOOM_PRESS_STATE;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomButtonStatusListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraZoomManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

/**
 * @brief Stub class for Zoom manager interfaces.
 */
class CameraZoomManager extends ICameraZoomManager.Stub {
    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Variable to keep the object of Normal rvc service Manager
     */
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Variable to keep the object of Normal rvc service
     */
    private INormalRVCService mNormalRvcService;

    /**
     * @brief default constructor.
     */
    public CameraZoomManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        mNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
    }

    /**
     * @brief Method to set zoom button press status
     * @param isButtonPress : boolean value to check if zoom button is pressed or not
     */
    @Override
    public void setZoomButtonPressState(boolean isButtonPress) throws RemoteException {
        if (mNormalRvcService != null) {
            if (mNormalRvcService.getZoomManager() != null) {
                mNormalRvcService.getZoomManager().setZoomButtonPressState(isButtonPress);
                TraceLog.log(Log.INFO, TAG, "CameraZoomManager setZoomButtonPressState: " + isButtonPress);
                mLogUtility.info(CAMERA_ZOOM_MANAGER_SET_ZOOM_PRESS_STATE, isButtonPress);
            } else {
                TraceLog.log(Log.INFO, TAG, "getZoomManager is null");
                mLogUtility.info(CAMERA_ZOOM_MANAGER_GET_ZOOM_MGR_NULL);
            }
        }
    }

    /**
     * @brief Method to set zoom button press status
     * @return int : int value to denote zoom button status
     */
    @Override
    public int getZoomButtonStatus() throws RemoteException {
        int zoomButtonStatus = -1;
        if (mNormalRvcService != null) {
            if (mNormalRvcService.getZoomManager() != null) {
                zoomButtonStatus = mNormalRvcService.getZoomManager().getZoomButtonStatus();
                TraceLog.log(Log.INFO, TAG, "getZoomButtonStatus" + zoomButtonStatus);
                mLogUtility.info(CAMERA_ZOOM_MANAGER_GET_ZOOM_STATUS_ZOOM_BUTTON_STATUS, zoomButtonStatus);
            } else {
                TraceLog.log(Log.INFO, TAG, "getZoomManager is null");
                mLogUtility.info(CAMERA_ZOOM_MANAGER_GET_ZOOM_MGR_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mNormalRvcService is null");
            mLogUtility.info(CAMERA_ZOOM_MANAGER_INORMAL_RVC_SRV_NULL);
        }
        return zoomButtonStatus;
    }

    /**
     * @brief Method to add zoom button status listener
     * @param listener : ICameraZoomButtonStatus Listener object
     */
    @Override
    public void addZoomButtonStatusListener(ICameraZoomButtonStatusListener listener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForZoom(listener);
    }

    /**
     * @brief Method to remove zoom button status listener
     * @param listener : ICameraZoomButtonStatus Listener object
     */
    @Override
    public void removeZoomButtonStatusListener(ICameraZoomButtonStatusListener listener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForZoom(listener);
    }
}
