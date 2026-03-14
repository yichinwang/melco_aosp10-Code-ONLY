/**
 * @file       FrontCameraMgr.java
 * @brief      This class will handle all front camera manager related tasks.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Revathy
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.secondpartyapp;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraLaunchModes.CAMERA_VIEW_FRONT_FACING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.FORWARD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_FRONT_CAM_START_CALLED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_MANAGER_SUBSCRIBE_CAMERA_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_MANAGER_UNSUBSCRIBE_CAMERA_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_NOTIFY_FFC_STATUS;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraListenerAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IFrontCameraManagerAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class will handle all front camera manager related tasks.
 */

public class FrontCameraMgr extends IFrontCameraManagerAidl.Stub {

    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager
            = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
    /**
     * Member variable for keeping front camera callback listeners.
     */
    private final RemoteCallbackList<IFrontCameraListenerAidl>
            mFrontCameraListenerCallbackList = new RemoteCallbackList<>();
    /**
     * Logger instance for logging logdog.
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
    /**
     * Boolean variable for keeping ffc started status.
     */
    private boolean mFfcStarted;
    /**
     * Member variable to store {@link Handler} object
     */
    private Handler mFfcHandler = new Handler();

    /**
     * @return boolean : boolean value to check if camera is activated.
     * @brief Method to activate front camera.
     */
    @Override
    public boolean activateFrontCamera() {
        TraceLog.entryLog();
        if (mNormalRvcAppServiceManager.getCameraType() == SURROUND_VIEW_CAMERA
                || mNormalRvcAppServiceManager.getCameraType() == FORWARD_FACING_CAMERA) {
            mNormalRvcAppServiceManager.startCamera(CAMERA_VIEW_FRONT_FACING);
            mFfcStarted = true;
            TraceLog.log(Log.INFO, "TAG", "Front camera started");
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_FRONT_CAM_START_CALLED);
        }
        TraceLog.exitLog();
        return mFfcStarted;
    }

    /**
     * @param listener : front camera listener object
     * @return boolean : register status
     * @brief Api to subscribe for camera status.
     */
    @Override
    public boolean subscribeCameraStatus(IFrontCameraListenerAidl listener) {
        TraceLog.entryLog();
        boolean register = mFrontCameraListenerCallbackList.register(listener);
        TraceLog.log(Log.INFO, TAG, "subscribeCameraStatus: " + register);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_MANAGER_SUBSCRIBE_CAMERA_STATUS, register);
        TraceLog.exitLog();
        return register;
    }

    /**
     * @param listener : front camera listener object
     * @return boolean : unregister status
     * @brief Api to unsubscribe for camera status.
     */
    @Override
    public boolean unsubscribeCameraStatus(IFrontCameraListenerAidl listener) {
        TraceLog.entryLog();
        boolean unregister = mFrontCameraListenerCallbackList.unregister(listener);
        TraceLog.log(Log.INFO, TAG, "unsubscribeCameraStatus: " + unregister);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_MANAGER_UNSUBSCRIBE_CAMERA_STATUS, unregister);
        TraceLog.exitLog();
        return unregister;
    }

    /**
     * @param activationStatus : activation failed value.
     * @brief Api to notify front camera status.
     */
    public void notifyFrontCameraService(boolean activationStatus) {
        TraceLog.entryLog();
        if (mFfcStarted) {
            mFfcHandler.post(new Runnable() {
                @Override
                public void run() {
                    TraceLog.log(Log.INFO, TAG, "Inside notifyFrontCameraService");
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_NOTIFY_FFC_STATUS);
                    int broadcastCount = mFrontCameraListenerCallbackList.beginBroadcast();
                    /**
                     * This for loop iterates through number of application bind to service
                     */
                    try {
                        for (int i = 0; i < broadcastCount; i++) {
                            mFrontCameraListenerCallbackList.getBroadcastItem(i)
                                    .onCameraStatusChanged(activationStatus);
                        }
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("notifyFrontCameraService", e);
                        mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                                .NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
                    } finally {
                        mFrontCameraListenerCallbackList.finishBroadcast();
                    }
                }
            });
        }
        TraceLog.exitLog();
    }
}
