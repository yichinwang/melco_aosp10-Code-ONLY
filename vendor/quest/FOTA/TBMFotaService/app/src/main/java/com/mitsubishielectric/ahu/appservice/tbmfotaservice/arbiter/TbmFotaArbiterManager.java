/**
 * @file       TbmFotaArbiterManager.java
 * @brief      TbmFotaArbiterManager is used to decide which update should be taken place.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sreejith S
 */

package com.mitsubishielectric.ahu.appservice.tbmfotaservice.arbiter;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.IInstallationRequestApprovalListener;
import com.mitsubishielectric.ahu.appservice.ota.arbiter.UPDATE_TYPE;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceConstants;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.constants.TbmFotaServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief TbmFotaArbiterManager defines which services should be updated.
 */
public class TbmFotaArbiterManager {

    /**
     * Member variable to store static instance of TbmFotaArbiterManager.
     */
    private static TbmFotaArbiterManager sTbmFotaArbiterManager;

    /**
     * Member variable to store request installation status.
     */
    private boolean mIsRequestInstallationSucceed;

    /**
     * Member variable to get the request approval status.
     */
    private ERequestApproverState mERequestApproverState;

    /**
     * Member variable to store static instance of ArbiterServiceManager.
     */
    private ArbiterServiceManager mArbiterServiceManager;

    /**
     * Member variable to hold the instance of application context.
     */
    private boolean mIsArbiterServiceBindingSuccessfull;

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
            if (service != null) {
                mIsArbiterServiceBindingSuccessfull = true;
                mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_SERVICE_BINDING_CONNECTED);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mIsArbiterServiceBindingSuccessfull = false;
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_SERVICE_BINDING_DISCONNECTED);
        }
    };

    /**
     * @brief Member variable for the instance of IInstallationRequestApprovalListener.
     */
    private IInstallationRequestApprovalListener mIInstallationRequestApprovalListener =
            new IInstallationRequestApprovalListener.Stub() {


        /**
         * @brief Callback method for updating TBM granted.
         */
        @Override
        public void onRequestGranted() {
            mERequestApproverState = ERequestApproverState.ON_REQUEST_GRANTED;
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_SERVICE_REQUEST_GRANTED);
        }

        /**
         * @brief Callback method for updating TBM denied.
         */
        @Override
        public void onRequestDenied()  {
            mERequestApproverState = ERequestApproverState.ON_REQUEST_DENIED;
            mLoggerInstance.info(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_SERVICE_REQUEST_DENIED);
        }
    };


    /**
     * @brief constuctor used to set logger instance and tbm request approval listener
     * @params interfce object of mIInstallationRequestApprovalListener
     */
    private TbmFotaArbiterManager(Context mContext) {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID);
        mERequestApproverState = ERequestApproverState.ON_REQUEST_NONE;
        mIsArbiterServiceBindingSuccessfull = false;
        mArbiterServiceManager = ArbiterServiceManager.getInstance(mContext);
        mArbiterServiceManager.connect(mArbitaryServiceConnection);
        mLoggerInstance.info(TbmFotaServiceLogId.TBM_FOTA_ARBITER_MANAGER_INSTANCE_CREATED);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get instance of TbmFotaArbiterManager class.
     * @return TbmFotaArbiterManager: Instance of TbmFotaArbiterManager class.
     */
    public static TbmFotaArbiterManager getInstance(Context mContext) {
        TraceLog.entryLog();
        if (sTbmFotaArbiterManager == null) {
            synchronized (TbmFotaArbiterManager.class) {
                sTbmFotaArbiterManager = new TbmFotaArbiterManager(mContext);
            }
        } else {
            TraceLog.log(Log.INFO, TbmFotaServiceConstants.TAG_TBM_FOTA_SERVICE,
                    "TbmFotaArbiterManager instance is not null");
        }
        TraceLog.exitLog();
        return sTbmFotaArbiterManager;
    }

    /**
     * @brief Method for request installation to ArbiterServiceManager.
     */
    public void requestInstallation() {
        TraceLog.entryLog();
        try {
            if (mArbiterServiceManager != null) {
                mLoggerInstance.info(TbmFotaServiceLogId
                        .TBMFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NOT_NULL_IN_INSTALLATION_REQUEST);
                if (mIsArbiterServiceBindingSuccessfull) {
                    mLoggerInstance.info(TbmFotaServiceLogId
                                    .TBMFOTA_SERVICE_ARBITER_SERVICE_BINDING_SUCCESS_IN_INSTALLATION_REQUEST,
                            " Installation Request ");

                    if (mIInstallationRequestApprovalListener != null) {
                        mLoggerInstance.info(TbmFotaServiceLogId
                                 .TBMFOTA_SERVICE_ARBITER_SERVICE_INSTALLATION_REQUEST_APPROVER_LISTENER_NOT_NULL,
                                " mIInstallationRequestApprovalListener Not Null in Installation Request ");
                        mIsRequestInstallationSucceed = mArbiterServiceManager
                                .installationRequest(UPDATE_TYPE.OTA_TBM, mIInstallationRequestApprovalListener);
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBM_FOTA_ARBITER_MANAGER_INSTALLATION_REQUEST_RESULT,
                                " Installation Request Result " + mIsRequestInstallationSucceed);
                    } else {
                        mLoggerInstance.info(TbmFotaServiceLogId
                                        .TBMFOTA_SERVICE_ARBITER_SERVICE_INSTALLATION_REQUEST_APPROVER_LISTENER_NULL,
                                " mIInstallationRequestApprovalListener Null in Installation Request ");
                    }
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId
                                    .TBMFOTA_SERVICE_ARBITER_SERVICE_BINDING_UNSUCCESS_IN_INSTALLATION_REQUEST,
                            " Installation Request ");
                }
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId
                        .TBMFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NULL_IN_INSTALLATION_REQUEST);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.error(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_SERVICE_EXCEPTION_INSTALLATION_REQUEST,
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
                mLoggerInstance.info(TbmFotaServiceLogId
                        .TBMFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NOT_NULL_IN_INSTALLATION_FINISHED);
                if (mIsArbiterServiceBindingSuccessfull) {
                    mLoggerInstance.info(TbmFotaServiceLogId
                                    .TBMFOTA_SERVICE_ARBITER_SERVICE_BINDING_SUCCESS_IN_INSTALLATION_FINISHED,
                            " Installation Finished ");
                    mArbiterServiceManager.installationFinished(UPDATE_TYPE.OTA_TBM);
                } else {
                    mLoggerInstance.info(TbmFotaServiceLogId
                                    .TBMFOTA_SERVICE_ARBITER_SERVICE_BINDING_UNSUCCESS_IN_INSTALLATION_FINISHED,
                            " Installation Finished ");
                }
            } else {
                mLoggerInstance.info(TbmFotaServiceLogId
                        .TBMFOTA_SERVICE_ARBITER_SERVICE_MANAGER_IS_NULL_IN_INSTALLATION_FINISHED);
            }
        } catch (RemoteException exception) {
            mLoggerInstance.warn(TbmFotaServiceLogId.TBMFOTA_SERVICE_ARBITER_SERVICE_EXCEPTION_INSTALLATION_FINISHED,
                    "Exception " + exception.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get request installation status.
     * @return status of request installation.
     */
    public boolean getRequestInstallationStatus() {
        return mIsRequestInstallationSucceed;
    }

    /**
     * @brief Method to get status of ERequestApproverState.
     * @return ERequestApproverState : state of ERequestApproverState.
     */
    public ERequestApproverState getERequestApproverState() {
        return mERequestApproverState;
    }
}
