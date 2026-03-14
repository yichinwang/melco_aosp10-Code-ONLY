/**
 * @file        NormalRvcAppServiceHandler.java
 * @brief       Handler class for sending aidl notification only through single thread.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IRvcAppServiceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;

/**
 * @brief Handler class for sending aidl notification only through single thread.
 */
public class NormalRvcAppServiceHandler extends Handler {

    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Member variable for keeping week reference of {@link NormalRvcAppServiceManager};
     */
    private final WeakReference<NormalRvcAppServiceManager> mNormalRvcAppServiceManagerWeakReference;

    /**
     * @brief Constructor for initialization.
     * @param normalRvcAppServiceManager : Static instance of normal rvc app service manager
     */
    public NormalRvcAppServiceHandler(NormalRvcAppServiceManager normalRvcAppServiceManager) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mNormalRvcAppServiceManagerWeakReference = new WeakReference<>(normalRvcAppServiceManager);
    }

    /**
     * @brief Function to be called on handle message
     * @param message :  Message message
     */
    @Override
    public void handleMessage(Message message) {
        TraceLog.entryLog();
        NormalRvcAppServiceManager normalRvcAppServiceManager
                = mNormalRvcAppServiceManagerWeakReference.get();
        if (normalRvcAppServiceManager != null && message != null) {
            RemoteCallbackList<IRvcAppServiceListener> rvcAppServiceListenerCallbackList =
                    normalRvcAppServiceManager.getRvcAppServiceListenerCallbackList();
            int broadcastCount = rvcAppServiceListenerCallbackList.beginBroadcast();
            TraceLog.log(Log.INFO, TAG, "handleMessage: broadcastCount" + broadcastCount);
            mLogUtility.info(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT, broadcastCount);
            try {
                /**
                 * This for loop iterates through number of application bind to service
                 */
                for (int i = 0; i < broadcastCount; i++) {

                    switch (message.what) {
                        case IAidlNotificationConstants.NOTIFY_SERVICE_READY:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: service ready");
                            mLogUtility.info(NormalRvcAppServiceInterfaceLoggerConstants
                                    .NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_SERVICE_READY);
                            rvcAppServiceListenerCallbackList.getBroadcastItem(i).onServiceReady();
                            break;
                        case IAidlNotificationConstants.NOTIFY_CAMERA_STATUS:
                            TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_CAMERA_STATUS");
                            mLogUtility.info(NormalRvcAppServiceInterfaceLoggerConstants
                                    .NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_CAMERA_STATUS);
                            TraceLog.log(Log.INFO, TAG, "handleMessage: message.obj : " + message.obj);
                            rvcAppServiceListenerCallbackList.getBroadcastItem(
                                    i).onCameraStatusSet((Integer) message.obj);
                            break;
                        default:
                            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                                    .NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_NOT_RECOGNISED);
                            break;
                    }
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException: ", e);
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            } catch (IllegalStateException e) {
                TraceLog.exceptionLog("IllegalStateException: ", e);
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_ILLEGAL_STATE_EXCEPTION, e.toString());
            } finally {
                rvcAppServiceListenerCallbackList.finishBroadcast();
            }
        }
        TraceLog.exitLog();
    }
}
