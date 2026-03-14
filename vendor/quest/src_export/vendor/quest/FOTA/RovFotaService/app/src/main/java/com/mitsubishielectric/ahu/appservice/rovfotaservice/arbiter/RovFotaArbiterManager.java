/**
 * @file RovFotaArbiterManager.java
 * @brief RovFotaArbiterManager is used to decide which update should be taken place.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Ebin Joy
 */

package com.mitsubishielectric.ahu.appservice.rovfotaservice.arbiter;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief RovFotaArbiterManager.java:
 *        RovFotaArbiterManager is used to decide which update should be taken place.
 */
public class RovFotaArbiterManager {
    /**
     * Member variable to store static instance of RovFotaArbiterManager.
     */
    private static RovFotaArbiterManager sRovFotaArbiterManager;
    /**
     * Member variable to store request installation status.
     */
    private boolean mIsRequestInstallationSucceed;
    /**
     * Member variable to get the request approval status.
     */
    private ERequestApproverState mERequestApproverState = ERequestApproverState.ON_REQUEST_NONE;
    /**
     * Member variable to store static instance of ArbiterServiceManager.
     */
    private ArbiterServiceManager mArbiterServiceManager;
    /**
     * Member variable to hold the instance of application context.
     */
    private boolean mIsArbiterServiceBindingSuccessfull = false;
    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;
    /**
     * @brief Member variable for the instance of arbitary service connection.
     */
    private ServiceConnection mArbitaryServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mIsArbiterServiceBindingSuccessfull = true;
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_SERVICE_BINDING_CONNECTED);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Arbiter Service Connected ");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mIsArbiterServiceBindingSuccessfull = false;
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_SERVICE_BINDING_DISCONNECTED);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Arbiter Service Disconnected ");
        }
    };
    /**
     * @brief Member variable for the instance of IInstallationRequestApprovalListener.
     */
    private IInstallationRequestApprovalListener mIInstallationRequestApprovalListener =
            new IInstallationRequestApprovalListener.Stub() {
        /**
         * @brief Callback method for updating ROV granted.
         */
        @Override
        public void onRequestGranted() {
            mERequestApproverState = ERequestApproverState.ON_REQUEST_GRANTED;
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_SERVICE_REQUEST_GRANTED);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Arbiter Service onRequestGranted ");
        }

        /**
         * @brief Callback method for updating ROV denied.
         */
        @Override
        public void onRequestDenied()  {
            mERequestApproverState = ERequestApproverState.ON_REQUEST_DENIED;
            mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_SERVICE_REQUEST_DENIED);
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Arbiter Service onRequestDenied ");
        }
    };

    /**
     * @brief constuctor used to set logger instance and tbm request approval listener
     * @params interfce object of mIInstallationRequestApprovalListener
     */
    private RovFotaArbiterManager(Context mContext) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "RovFotaArbiterManager");
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID);
        mArbiterServiceManager = ArbiterServiceManager.getInstance(mContext);
        mArbiterServiceManager.connect(mArbitaryServiceConnection);
        TraceLog.exitLog();
    }

    /**
     * @return RovFotaArbiterManager: Instance of RovFotaArbiterManager class.
     * @brief Method to get instance of RovFotaArbiterManager class.
     */
    public static RovFotaArbiterManager getInstance(Context mContext) {
        TraceLog.entryLog();
        TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE, "RovFotaArbiterManager getInstance");
        if (sRovFotaArbiterManager == null) {
            synchronized (RovFotaArbiterManager.class) {
                sRovFotaArbiterManager = new RovFotaArbiterManager(mContext);
            }
        } else {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    "RovFotaArbiterManager instance is not null");
        }
        TraceLog.exitLog();
        return sRovFotaArbiterManager;
    }

    /**
     * @brief Method for request installation to ArbiterServiceManager.
     */
    public void requestInstallation() {
        TraceLog.entryLog();
        try {
            if (mArbiterServiceManager != null) {
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_MANGER_NOT_NULL);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Arbiter Service Manager is not null ");
                if (mIsArbiterServiceBindingSuccessfull) {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " Arbiter Service Binding Success Installation Request ");
                    mIsRequestInstallationSucceed = mArbiterServiceManager
                            .installationRequest(UPDATE_TYPE.OTA_TBM, mIInstallationRequestApprovalListener);
                    mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_BINDING_SUCCESS,
                            " Installation Request ");
                } else {
                    mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_BINDING_UNSUCCESS,
                            " Installation Request ");
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " Arbiter Service Binding Unsuccess Installation Request ");
                }
            } else {
                mLoggerInstance.info(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_MANGER_NULL);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Arbiter Service Manager is null ");
            }
        } catch (RemoteException exception) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Exception in Installation Request ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_EXCEPTION,
                    "Exception " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for request installation to ArbiterServiceManager.
     */
    public void requestInstallationFinished() {
        TraceLog.entryLog();
        try {
            if (mArbiterServiceManager != null) {
                mLoggerInstance.info(RovFotaServiceLogId
                        .ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_FINISHED_MANGER_NOT_NULL);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " ArbiterAnagerService is not null ");
                if (mIsArbiterServiceBindingSuccessfull) {
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " Arbiter Service Binding Success Installation Finished ");
                    mArbiterServiceManager.installationFinished(UPDATE_TYPE.OTA_TBM);
                    mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_FINISHED_BINDING_SUCCESS,
                            " Installation Finished ");
                } else {
                    mLoggerInstance.info(RovFotaServiceLogId
                                    .ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_FINISHED_BINDING_UNSUCCESS,
                            " Installation Finished ");
                    TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                            " Arbiter Service Binding Unsuccess Installation Finished ");
                }
            } else {
                mLoggerInstance.info(RovFotaServiceLogId
                        .ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_FINISHED_MANGER_NULL);
                TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                        " Arbiter Service Manager is null ");
            }
        } catch (RemoteException exception) {
            TraceLog.log(Log.WARN, RovFotaServiceConstants.TAG_ROV_FOTA_SERVICE,
                    " Exception in Installation Finished ");
            mLoggerInstance.warn(RovFotaServiceLogId.ROVFOTA_SERVICE_ARBITER_REQUEST_INSTALLATION_FINISHED_EXCEPTION,
                    "Exception " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @return status of request installation.
     * @brief Method to get request installation status.
     */
    public boolean getRequestInstallationStatus() {
        return mIsRequestInstallationSucceed;
    }

    /**
     * @return ERequestApproverState : state of ERequestApproverState.
     * @brief Method to get status of ERequestApproverState.
     */
    public ERequestApproverState getERequestApproverState() {
        return mERequestApproverState;
    }
}
