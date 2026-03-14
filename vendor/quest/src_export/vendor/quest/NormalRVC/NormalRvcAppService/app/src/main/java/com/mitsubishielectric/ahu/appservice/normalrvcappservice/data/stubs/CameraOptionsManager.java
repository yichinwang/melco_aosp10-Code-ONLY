/**
 * @file        CameraOptionsManager.java
 * @brief       Stub class for camera option interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen John
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.TRAILER_VIEW_RIGHT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ITrailerCameraLaunchViews.TRAILER_VIEW_SURROUND;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_OPTIONS_MANAGER_GET_CAMERA_LAUNCH_MODE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_OPTIONS_MANAGER_INORMAL_RVC_SRV_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_OPTIONS_MANAGER_SET_CAMERA_LAUNCH_MODE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_CAMERA_OPTIONS_MANAGER_START_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_CAMERA_OPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_CAMERA_OPTION_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_RUNTIME_EXCEPTION;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraAppOptionsStatusListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

import java.util.Arrays;

/**
 * @brief Stub class for Camera Options Manager interfaces.
 */
public class CameraOptionsManager extends ICameraAppOptionsManager.Stub {
    /**
     * variable to save camera launch mode.
     */
    private int mCameraLaunchMode = 0;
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
    public CameraOptionsManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        mNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
    }


    /**
     * @brief Api to start target camera.
     * @param targetCamera : camera options.
     * @param view : camera view.
     */
    @Override
    public void start(int targetCamera, int view) {
        try {
            if (mNormalRvcService != null) {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_OPTIONS_MANAGER_START_CAMERA,
                        new Integer[]{targetCamera, view});
                if (!checkCameraOptionsValidStatus(view)) {
                    view = TRAILER_VIEW_SURROUND;
                }
                boolean isVehicleModelSupported = mNormalRvcAppServiceManager.isVehicleModelSupported();
                if (isVehicleModelSupported) {
                    mNormalRvcService.getICameraOptionsManager().start(targetCamera, view);
                }
            } else {
                mLogUtility.warn(CAMERA_OPTIONS_MANAGER_INORMAL_RVC_SRV_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("start optional camera", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        } catch (RuntimeException e) {
            TraceLog.exceptionLog("Runtime Exception: start optional camera", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_RUNTIME_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief Api to get camera options.
     * @return byte[] : camera options.
     */
    @Override
    public byte[] getCameraOptions() throws RemoteException {
        byte [] cameraOptions = null;
        if (mNormalRvcService != null) {
            boolean isVehicleModelSupported = mNormalRvcAppServiceManager.isVehicleModelSupported();
            if (isVehicleModelSupported) {
                cameraOptions = mNormalRvcService.getICameraOptionsManager().getCameraOptions();
            }
            if (cameraOptions != null) {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_CAMERA_OPTION, Arrays.toString(cameraOptions));
            } else {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_CAMERA_OPTION_NULL);
            }
        } else {
            mLogUtility.warn(CAMERA_OPTIONS_MANAGER_INORMAL_RVC_SRV_NULL);
        }
        return cameraOptions;
    }

    /**
     * @brief Method to add CameraOptions listener.
     * @param listener : ICameraAppOptionsStatusListener
     */
    @Override
    public void addCameraOptionsStatusListener(ICameraAppOptionsStatusListener listener) throws RemoteException {
        mNormalRvcAppServiceManager.registerAsyncConnectionForCameraOption(listener);
    }

    /**
     * @brief Method to remove CameraOptions listener.
     * @param listener : ICameraAppOptionsStatusListener
     */
    @Override
    public void removeCameraOptionsStatusListener(ICameraAppOptionsStatusListener listener) throws RemoteException {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForCameraOption(listener);
    }

    /**
     * @brief Method to check that the optional camera view selected is valid or not
     * @param camView : camera view
     * @return boolean : camera view validity
     */
    private boolean checkCameraOptionsValidStatus(int camView) {
        TraceLog.entryLog();
        boolean isViewValid = false;
        if (camView >= TRAILER_VIEW_SURROUND && camView <= TRAILER_VIEW_RIGHT) {
            isViewValid = true;
        }
        TraceLog.exitLog();
        return isViewValid;
    }

    /**
     * @brief Api to get camera launch mode.
     * @return int : camera launch mode.
     */
    @Override
    public int getCameraLaunchMode() {
        mLogUtility.info(CAMERA_OPTIONS_MANAGER_GET_CAMERA_LAUNCH_MODE, mCameraLaunchMode);
        return mCameraLaunchMode;
    }

    /**
     * @brief Api to set camera launch mode.
     * @param launchMode : launch mode
     */
    @Override
    public void setLaunchMode(int launchMode) throws RemoteException {
        mCameraLaunchMode = launchMode;
        mLogUtility.info(CAMERA_OPTIONS_MANAGER_SET_CAMERA_LAUNCH_MODE, mCameraLaunchMode);
    }
}
