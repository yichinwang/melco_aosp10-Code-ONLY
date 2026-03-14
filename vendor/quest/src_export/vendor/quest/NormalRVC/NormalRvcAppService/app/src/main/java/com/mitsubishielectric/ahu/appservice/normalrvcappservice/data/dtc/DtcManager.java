/**
 * @file        DtcManager.java
 * @brief       This class will handle all Dtc related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.dtc;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_BINDER_NULL;

import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.secondpartyapp.FrontCameraMgr;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IDtcListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.IDTCListener;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;

/**
 * @brief This class will handle all Dtc related tasks.
 */
public class DtcManager {

    /**
     * Member variable to store {@link Handler} object
     */
    private final Handler mHandler;
    /**
     * Member variable for keeping Dtc callback listeners
     */
    private final RemoteCallbackList<IDtcListener>
            mIDtcListenerRemoteCallbackList = new RemoteCallbackList<>();
    /**
     * Member variable to store DTC listener.
     */
    private DtcListener mDtcListener;
    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Member variable to store {@link INormalRVCService} object.
     */
    private INormalRVCService mNormalRvcService;
    /**
     * Member variable to store NormalRvcAppServiceManager object.
     */
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Member variable to store FrontCameraMgr object.
     */
    private FrontCameraMgr mFrontCameraMgr;

    /**
     * @brief default constructor
     */
    public DtcManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mDtcListener = new DtcListener();
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        mHandler = new Handler();
        mFrontCameraMgr = new FrontCameraMgr();
    }

    /**
     * @brief Method to add DTC listener.
     */
    public void addDtcListener() {
        mNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
        try {
            if (mNormalRvcService != null) {
                mNormalRvcService.addDTCListener(mDtcListener);
            } else {
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_BINDER_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("addDTCListener", e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief Method to remove DTC listener.
     */
    public void removeDtcListener() {
        try {
            if (mNormalRvcService != null) {
                mNormalRvcService.removeDTCListener(mDtcListener);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("removeDtcListener", e);
            mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                    .NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief Api to register async connection
     * @param dtcListener : IDtcListener object
     */
    public void registerAsyncConnection(IDtcListener dtcListener) {
        TraceLog.entryLog();
        addDtcListener();
        mIDtcListenerRemoteCallbackList.register(dtcListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Api to unregister async connection
     * @param dtcListener : {@link IDtcListener} object
     */
    public void unregisterAsyncConnection(IDtcListener dtcListener) {
        TraceLog.entryLog();
        removeDtcListener();
        mIDtcListenerRemoteCallbackList.unregister(dtcListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Dtc listener class
     */
    public class DtcListener extends IDTCListener.Stub {

        /**
         * @brief This api will be invoked in video input missing
         * @param miss : true/ false value.
         */
        @Override
        public void onVideoInputStatusChanged(final boolean miss) {
            if (mFrontCameraMgr != null) {
                if (miss) {
                    mFrontCameraMgr.notifyFrontCameraService(false);
                } else {
                    mFrontCameraMgr.notifyFrontCameraService(true);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mFrontCameraMgr is null");
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_FFC_MGR_NULL);
            }
            mHandler.post(() -> onInputVideoStatusMissingRunThread(miss));
        }

        /**
         * @brief This api will be invoked in video input missing
         * @param miss : true/ false value.
         */
        private void onInputVideoStatusMissingRunThread(final boolean miss) {
            int broadcastCount = mIDtcListenerRemoteCallbackList.beginBroadcast();
            /**
             * This for loop iterates through number of application bind to service
             */
            try {
                for (int i = 0; i < broadcastCount; i++) {
                    mIDtcListenerRemoteCallbackList.getBroadcastItem(i)
                            .onVideoInputMissing(miss);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("onVideoInputMissing", e);
                mLogUtility.warn(NormalRvcAppServiceInterfaceLoggerConstants
                        .NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            } finally {
                mIDtcListenerRemoteCallbackList.finishBroadcast();
            }
        }
    }
}
