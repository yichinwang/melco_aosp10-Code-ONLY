/**
 * @file        CameraIconStateManager.java
 * @brief       Stub class for zoom interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen John
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ICON_MANAGER_GET_ICON_MGR_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ICON_MANAGER_GET_ICON_STATUS_ICON_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_ICON_MANAGER_INORMAL_RVC_SRV_NULL;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.ICameraIconManager;
import com.mitsubishielectric.ahu.normalrvc.ICameraIconStatusListener;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

/**
 * @brief Stub class for camera icon manager interfaces.
 */
public class CameraIconStateManager extends ICameraIconManager.Stub {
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
    public CameraIconStateManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        mNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
    }

    /**
     * @brief Api to get camera icon status.
     * @return int : camera icon status.
     */
    @Override
    public int getCameraIconStatus() throws RemoteException {
        int cameraIconStatus = -1;
        if (mNormalRvcService != null) {
            if (mNormalRvcService.getCameraIconManager() != null) {
                cameraIconStatus = mNormalRvcService.getCameraIconManager().getCameraIconStatus();
                TraceLog.log(Log.INFO, TAG, "getCameraIconStatus" + cameraIconStatus);
                mLogUtility.info(CAMERA_ICON_MANAGER_GET_ICON_STATUS_ICON_STATUS, cameraIconStatus);
            } else {
                TraceLog.log(Log.INFO, TAG, "getCameraIconStatus is null");
                mLogUtility.info(CAMERA_ICON_MANAGER_GET_ICON_MGR_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getCameraIconStatus is null");
            mLogUtility.info(CAMERA_ICON_MANAGER_INORMAL_RVC_SRV_NULL);
        }
        return cameraIconStatus;
    }

    /**
     * @brief Method to add CameraIconStatus listener.
     */
    @Override
    public void addCameraIconStatusListener(ICameraIconStatusListener listener) throws RemoteException {
        mNormalRvcAppServiceManager.registerAsyncConnectionForIconState(listener);
    }

    /**
     * @brief Method to remove CameraIconStatus listener.
     */
    @Override
    public void removeCameraIconStatusListener(ICameraIconStatusListener listener) throws RemoteException {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForIconState(listener);
    }
}
