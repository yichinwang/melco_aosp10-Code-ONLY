/**
 * @file       NormalRvcInfotainmentStateManager.java
 * @brief      NormalRvcInfotainmentStateManager class interacts with InfotainmentStateManager.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Revathy
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ism;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState.REAR_CAMERA_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ACTIVATE_RVC_LSTNR;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_GET_RVC_DISPLAY_STATE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_GET_RVC_DISPLAY_STATE_BOOLEAN;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_INIT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ON_ISM_SRV_AVAILABILTY_CHNGD;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ON_RVC_STATUS_STS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_REAR_CAM_DISPLAY_STATE_CHNGD_RVC_DISPLAYD;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_REAR_CAM_DISPLAY_STATE_CHNGD_RVC_NOT_DISPLAYD;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IIsmServiceAvailabilityListener;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.IRVCStatusListener;

/**
 * @brief This class helps to connect with infotainment state manager.
 */
public class NormalRvcInfotainmentStateManager {
    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Singleton instance of NormalRvcInfotainmentStateManager
     */
    private static NormalRvcInfotainmentStateManager sInstance;

    /**
     * Member variable for storing context.
     */
    private Context mContext;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store object of NormalRvcAppServiceManager.
     */
    private NormalRvcAppServiceManager mNormalRvcServiceManager;

    /**
     * Variable to store object of INormalRVCService.
     */
    private INormalRVCService mNormalRvcService;

    /**
     * Variable to store RVC status.
     */
    private boolean mRvcStatus;

    /**
     * Variable to store object of IRVCStatusListener.
     */
    private IRVCStatusListener mRvcStatusListener = new RvcStatusListener();
    /**
     * Variable to store object of ism service availability callback listener.
     */
    private IIsmServiceAvailabilityListener mIsmServiceAvailabilityListener = new
            IIsmServiceAvailabilityListener.Stub() {
        /**
         * @brief This api will be invoked on ism service availability changed.
         * @param isAvailable : true/ false value.
         */
        @Override
        public void onIsmServiceAvailabilityChanged(boolean isAvailable) {
            TraceLog.log(Log.INFO, TAG, "onIsmServiceAvailabilityChanged: " + isAvailable);
            mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ON_ISM_SRV_AVAILABILTY_CHNGD, isAvailable);
            if (isAvailable) {
                setCameraDisplayStatus();
            } else {
                TraceLog.log(Log.INFO, TAG, "Ism Service not available");
            }
        }
    };

    /**
     * @brief Member variable for the instance of ISM service connection.
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief This method is called when the the infotainment state service is connected.
         * @param name : component name.
         * @param service : binder service.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "ISM service connected");
            mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_CONNECTD);
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(service);
            try {
                mInfotainmentStateManagerService.subscribeIsmServiceAvailability(mIsmServiceAvailabilityListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Remote exception", e);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
            setCameraDisplayStatus();
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called when the ISM service is disconnected.
         * @param name : component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.log(Log.INFO, TAG, "Infotainment state service disconnected");
            if (mInfotainmentStateManagerService != null) {
                try {
                    mInfotainmentStateManagerService.unsubscribeIsmServiceAvailability(mIsmServiceAvailabilityListener);
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("Remote exception", e);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mInfotainmentStateManagerService is null");
            }
            unBindService();
            mInfotainmentStateManagerService = null;
        }
    };

    /**
     * @brief NormalRvcInfotainmentStateManager constructor
     */
    private NormalRvcInfotainmentStateManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mNormalRvcServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
    }

    /**
     * @brief To get the instance of NormalRvcInfotainmentStateManager
     * @return NormalRvcInfotainmentStateManager : NormalRvcInfotainmentStateManager instance
     */
    public static synchronized NormalRvcInfotainmentStateManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new NormalRvcInfotainmentStateManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Class initialisation logic will be handled here.
     * @param context : application context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "ISM service binding init");
        mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_INIT);
        mContext = context;
        if (mInfotainmentStateManagerService == null) {
            bindService();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for binding ISM service.
     */
    private void bindService() {
        TraceLog.entryLog();
        Intent intentIsmService = new Intent(ISM_PACKAGE_NAME);
        intentIsmService.setClassName(ISM_PACKAGE_NAME, ISM_CLASS_NAME);
        if (mContext.bindService(intentIsmService, mServiceConnection, Context.BIND_AUTO_CREATE)) {
            TraceLog.log(Log.INFO, TAG, "ISM service binding success");
            mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_SUCCESS);

        } else {
            TraceLog.log(Log.INFO, TAG, "ISM service binding failed");
            mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ISM_SRV_BINDING_FAILED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind ISM service.
     */
    private void unBindService() {
        TraceLog.entryLog();
        mContext.unbindService(mServiceConnection);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to activate rvc status listener.
     */
    public void activateRvcStatusListener() {
        mNormalRvcService = mNormalRvcServiceManager.getNormalRvcService();
        try {
            if (mNormalRvcService != null) {
                mNormalRvcService.activate(mRvcStatusListener);
                mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ACTIVATE_RVC_LSTNR);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Remote exception", e);
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief Method to set camera display status.
     */
    private void setCameraDisplayStatus() {
        if (mInfotainmentStateManagerService != null) {
            try {
                setRearCamDisplayStsToIsm();
                ERearCameraDisplayState rvcDisplayState = mInfotainmentStateManagerService.getRearCameraDisplayState();
                mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_GET_RVC_DISPLAY_STATE, rvcDisplayState.toString());
                TraceLog.log(Log.INFO, TAG, "getRearCameraDisplayState: " + rvcDisplayState.toString());
                boolean rvcDisplayStateToBoolean = (rvcDisplayState.equals(REAR_CAMERA_DISPLAYED)) ? true : false;
                mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_GET_RVC_DISPLAY_STATE_BOOLEAN,
                        rvcDisplayStateToBoolean);
                TraceLog.log(Log.INFO, TAG, "rvcDisplayStateToBoolean: " + rvcDisplayStateToBoolean);
                if (rvcDisplayStateToBoolean != mRvcStatus) {
                    setRearCamDisplayStsToIsm();
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("Remote exception", e);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mInfotainmentStateManagerService is null");
        }
    }

    /**
     * @brief Method to set rvc display status to ISM service.
     */
    private void setRearCamDisplayStsToIsm() {
        try {
            if (mRvcStatus) {
                mInfotainmentStateManagerService.rearCameraDisplayStateChanged(REAR_CAMERA_DISPLAYED);
                mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_REAR_CAM_DISPLAY_STATE_CHNGD_RVC_DISPLAYD);
            } else {
                mInfotainmentStateManagerService.rearCameraDisplayStateChanged(REAR_CAMERA_NOT_DISPLAYED);
                mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_REAR_CAM_DISPLAY_STATE_CHNGD_RVC_NOT_DISPLAYD);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("Remote exception", e);
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief Rvc Status listener class
     */
    private class RvcStatusListener extends IRVCStatusListener.Stub {
        /**
         * @brief This api will be invoked in on activating rvc
         * @param status : true/ false value.
         */
        @Override
        public void onRVCStatus(boolean status) throws RemoteException {
            mRvcStatus = status;
            mLogUtility.info(NORMAL_RVC_SRV_INFOTNMNT_STATE_MGR_ON_RVC_STATUS_STS, status);
            setCameraDisplayStatus();
        }
    }
}