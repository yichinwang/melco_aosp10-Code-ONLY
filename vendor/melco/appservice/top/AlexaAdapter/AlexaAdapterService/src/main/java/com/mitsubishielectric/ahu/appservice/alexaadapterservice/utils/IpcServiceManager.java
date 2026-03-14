/**
 * @file        IpcServiceManager.java
 * Class used to manage IPC manager service.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import static android.content.ContentValues.TAG;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;

/**
 * Class used to manage IPC manager service.
 */
public class IpcServiceManager {

    /**
     * Singleton instance of IpcServiceManager
     */
    private static IpcServiceManager sInstance;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable to store object of IpcManager.
     */
    private IpcManager mIpcManager;

    /**
     * Member variable for keeping the singleton instance of AlexaVehicleConfigManager
     */
    private final AlexaVehicleConfigManager mAlexaConfigManager = AlexaVehicleConfigManager.getInstance();

    /**
     * Variable to store object of IpcServiceListener.
     */
    private IpcServiceListener mIpcServiceListener;

    /**
     * Member variable to hold the instance on IipcManagerTelematicRequestInterface.
     */
    private IipcManagerTelematicRequestInterface mIipcManagerTelematicRequestInterface = null;

    /**
     * Variable to store value of VehicleSetupAudioRepetition.
     */
    private int mVehicleSetupAudioRepetition = Constants.INVALID_VALUE;

    /**
     * Member variable for the instance of IPC service connection.
     */
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * This method is called when the the IPC service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_MGR_CONNECTED);
            IpcManager.setBinder(service);
            mIpcManager = IpcManager.getInstance();
            if (mIpcServiceListener != null) {
                mIpcServiceListener.notifyServiceConnected();
            }
            bindTelematicRequest(service);
        }

        /**
         * This method is called when the IPC service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_MGR_DISCONNECTED);
            unSubscribeTelematicListener();
            unBindService();
            mIpcManager = null;
        }

        /**
         * Function to unSubscribe telematic listener
         */
        private void unSubscribeTelematicListener() {
            try {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_UN_SUB_TELE_MATIC_LISTENER);
                if (mIipcManagerTelematicRequestInterface != null) {
                    mIipcManagerTelematicRequestInterface.unsubscribe(mIpcMangerServiceListener);
                    mIipcManagerTelematicRequestInterface = null;
                }
            } catch (RemoteException e) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_IPC_SRV_DISCONNECTED_EXCEPTION,
                        "mIipcManagerTelematicRequestInterface service interface not found");
            }
        }

        /**
         * Method to unbind IPC service.
         */
        private void unBindService() {
            mContext.unbindService(mServiceConnection);
        }

        /**
         * Function to bind telematic request
         * @param service : binder service.
         */
        private void bindTelematicRequest(IBinder service) {
            if (service != null) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_BIND_TELE_MATIC_REQUEST);
                Iipcmanagerserviceinterface iipcmanagerserviceinterface = Iipcmanagerserviceinterface.Stub
                        .asInterface(service);
                try {
                    if (iipcmanagerserviceinterface != null) {
                        mIipcManagerTelematicRequestInterface = iipcmanagerserviceinterface
                                .getBinderForTelematicRequest();
                        if (mIipcManagerTelematicRequestInterface != null) {
                            mLogUtility.info(AlexaAdapterServiceLogId
                                    .AAS_IPC_SRV_BIND_TELE_MATIC_REQUEST_INTERFACE_SUBS);
                            mIipcManagerTelematicRequestInterface.subscribe(mIpcMangerServiceListener);
                            mVehicleSetupAudioRepetition = mIipcManagerTelematicRequestInterface
                                    .getStatus(IpcManagerConstants.Kind.AUDIO_REPETITION);
                        }
                    } else {
                        mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                                "iipcmanagerserviceinterface is null");
                    }
                } catch (RemoteException remoteException) {
                    mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_IPC_SRV_CONNECTED_EXCEPTION,
                            "IBinder service interface not found");
                }
            }
        }
    };

    /**
     * Member variable to hold the instance on IipcMangerServiceListener.
     */
    private final IipcMangerServiceListener.Stub mIpcMangerServiceListener = new IipcMangerServiceListener.Stub() {

        /**
         * Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         */
        @Override
        public void notifyStatus(int kind, int value) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_MGR_NOTIFY_STATUS, new Integer[]{kind, value});
        }

        /**
         * Interface to notify data.
         * @param telematicSettingRequest : Telematic data
         */
        @Override
        public void notifyAllStatus(TelematicSettingRequest telematicSettingRequest) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_MGR_NOTIFY_ALL_STATUS);
        }

        /**
         * Interface to notify RequestResponse.
         * @param kind          : request kind
         * @param value         : request value
         * @param requestResult : request result status
         */
        @Override
        public void notifyStatusWithRequestRes(int kind, int value, int requestResult) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_MGR_NOTIFY_STATUS_WITH_REQUEST_RES,
                    "msg: kind:" + kind + "value:" + value + "requestResult:" + requestResult);
        }
    };

    /**
     * IpcServiceManager constructor
     */
    private IpcServiceManager() {
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * To get the instance of IpcServiceManager with parameter
     * @return IpcServiceManager : IpcServiceManager instance
     */
    public static synchronized IpcServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new IpcServiceManager();
        }
        return sInstance;
    }

    /**
     * Class initialisation logic will be handled here.
     * @param context : application context
     * @param mediaIpcServiceListener : IPC service callback listener
     */
    public void init(Context context, IpcServiceListener mediaIpcServiceListener) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_SRV_INIT);
        mIpcServiceListener = mediaIpcServiceListener;
        mContext = context;
        if (mIpcManager == null) {
            bindService();
        } else {
            if (mIpcServiceListener != null) {
                mIpcServiceListener.notifyServiceConnected();
            }
        }
    }

    /**
     * Method to notify audio status to IPC service when track change/seeking
     * @param sourceName : Source name
     * @param artistName : Artist name
     * @param trackName : Track name
     */
    public void notifyAudioStatus(String sourceName, String artistName, String trackName) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_MGR_SEEK_STATUS_NOTIFY_AUDIO_1);
        if (mAlexaConfigManager != null) {
            boolean isGen4Model = mAlexaConfigManager.validateVehicleModel(Constants.getGen4BaseModels());
            VehicleConfig vehicleConfig = mAlexaConfigManager.getVehicleConfiguration();
            int audioRepetition = Constants.INVALID_VALUE;
            int modelYear = Constants.INVALID_VALUE;
            String vehicleModel = "";
            if (vehicleConfig != null) {
                modelYear = vehicleConfig.getModelYear();
                vehicleModel = vehicleConfig.getVehicleModel();
                audioRepetition = vehicleConfig.getAudioRepetition();
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES,
                        modelYear);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES,
                        vehicleModel);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES,
                        audioRepetition);
            }
            if ((isGen4Model && modelYear == Constants.MODEL_YEAR_23)
                    || (modelYear == Constants.MODEL_YEAR_25
                    && Constants.VehicleModelString.DT.equals(vehicleModel)
                    && audioRepetition == Constants.AudioRepetition.PRESENT)) {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES,
                        new Integer[]{audioRepetition});
                handleAudioStatus(sourceName, artistName, trackName);
            } else {
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS_3_AUDIO_REPETITION_VALUES,
                        "condition not satisfied");
                AlexaAdapterLog.log(TAG, "notifyAudioStatus invalid condition isGen4Model "
                        + isGen4Model + " modelYear " + modelYear);
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "IpcServiceManager mAlexaConfigManager notifyAudioStatus is null");
        }
    }

    /**
     * Method to handle audio status to IPC service when track change/seeking
     * @param sourceName : Source name
     * @param artistName : Artist name
     * @param trackName : Track name
     */
    private void handleAudioStatus(String sourceName,
                                   String artistName, String trackName) {
        if (mIpcManager != null) {
            if (mAlexaConfigManager.validateVehicleModel(Constants.getGen4BaseModels())) {
                int infoCode = IpcManagerConstants.MediaInfoCode.AMAZON_ALEXA;
                mIpcManager.notifyAudioStatus(infoCode, sourceName, artistName, trackName);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS2_INFO_CODE,
                        infoCode);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1,
                        sourceName);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1,
                        artistName);
                mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_NOTIFY_AUDIO_STATUS2_UTF_TEXT1,
                        trackName);
                AlexaAdapterLog.log("IpcManager handleAudioStatus artistName",
                        artistName);
                AlexaAdapterLog.log("IpcManager handleAudioStatus trackName",
                        trackName);
            } else {
                AlexaAdapterLog.log(TAG, "IpcServiceManager notifyAudioStatus"
                        +  ":invalid model Not handled");
            }
        } else {
            AlexaAdapterLog.log(TAG, "IpcServiceManager notifyAudioStatus "
                    + "mIpcManager_3 is null");
        }
    }

    /**
     * Method for binding IPC service.
     */
    private void bindService() {
        Intent intentIpcService = new Intent(IpcManagerConstants.ServiceInfo.PACKAGE_NAME);
        intentIpcService.setClassName(IpcManagerConstants.ServiceInfo.PACKAGE_NAME,
                IpcManagerConstants.ServiceInfo.CLASS_NAME);
        if (mContext.bindService(intentIpcService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_IPC_SRV_BIND_SUCCESS);
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_IPC_SRV_BIND_FAILED);
        }
    }

    /**
     * Listener interface to be implemented for IPC service connection callbacks
     */
    public interface IpcServiceListener {
        /**
         * Function which will be invoked when service is connected
         */
        void notifyServiceConnected();
    }
}