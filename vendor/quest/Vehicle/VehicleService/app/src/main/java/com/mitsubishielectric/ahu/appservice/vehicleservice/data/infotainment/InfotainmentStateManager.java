/**
 * @file       InfotainmentStateManager.java
 * @brief      This class helps to connect InfotainmentStateManagerService to get the System State.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceLogId;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @breif This class interacts with InfotainmentStateManagerService.
 */
public class InfotainmentStateManager implements ServiceConnection, IInfotainmentStateManager {

    /**
     * Member variable to store static instance of InfotainmentStateManager.
     */
    private static InfotainmentStateManager sInfotainmentStateManager;

    /**
     * Variable to store object of IInfotainmentStateManagerService.
     */
    private IInfotainmentStateManagerService mInfotainmentStateManagerService;

    /**
     * Variable to store the TLM status .
     */
    private boolean mTlmStatus;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of LogUtility.
     */
    private HvacFormatter.ITlmStatusNotify mTlmStatusNotify;

    /**
     * Variable to hold the application context
     */
    private Context mContext;

    /**
     * Member variable for ISystemStateListener.
     */
    private ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        /**
         * @brief Method will call then ever System state change happened.
         * @param eSystemState : ESystemState value.
         * @throws RemoteException : Exception.
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            entryLog();
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_TLM_STATUS_INFO, eSystemState.toString());
            if (eSystemState == ESystemState.STANDBY || eSystemState == ESystemState.TIMED
                    || eSystemState == ESystemState.FULL) {
                mTlmStatus = true;
            } else {
                mTlmStatus = false;
            }

            log(Log.WARN, HvacServiceConstants.TAG, "TLM status info : State : " + eSystemState
                    + " mTlmStatus " + mTlmStatus);

            if (mTlmStatusNotify != null) {
                mTlmStatusNotify.notifyTlmStatus(mTlmStatus);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "TLM status notify listener is null");
            }
            exitLog();
        }
    };

    /**
     * Default constructor
     */
    private InfotainmentStateManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        exitLog();
    }

    /**
     * @brief Method to set reference to the ITlmStatus notify to update tlm status.
     * @Param tlmStatusNotify : Instance of ITlmStatusNotify.
     */
    public void setTlmStatusNotifyInterface(HvacFormatter.ITlmStatusNotify tlmStatusNotify) {
        entryLog();
        mTlmStatusNotify = tlmStatusNotify;
        exitLog();
    }

    /**
     * @brief Method to get instance of InfotainmentStateManager class.
     * @return InfotainmentStateManager: Instance of InfotainmentStateManager class.
     */
    public static InfotainmentStateManager getInstance() {
        TraceLog.entryLog();
        if (sInfotainmentStateManager == null) {
            synchronized (InfotainmentStateManager.class) {
                sInfotainmentStateManager = new InfotainmentStateManager();
            }
        }
        TraceLog.exitLog();
        return sInfotainmentStateManager;
    }

    /**
     * @brief  Method to bind Infotainment State Manager Service.
     * @param  context : instance of Context
     */
    public void bindInfotainmentStateManagerService(Context context) {
        entryLog();
        mContext = context;
        if (mInfotainmentStateManagerService == null) {
            Intent featureSetServiceIntent = new Intent();
            featureSetServiceIntent.setClassName(
                    HvacServiceConstants.INFOTAINMENT_STATE_SERVICE_PACKAGE_NAME,
                    HvacServiceConstants.INFOTAINMENT_STATE_SERVICE_PACKAGE_NAME
                            + HvacServiceConstants.INFOTAINMENT_STATE_SERVICE_CLASS_NAME);
            if (context.bindService(featureSetServiceIntent, this, Context.BIND_AUTO_CREATE)) {
                log(Log.INFO, HvacServiceConstants.TAG, "Infotainment service bind success");
                mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_INFOTAINMENT_SERVICE_BIND_SUCCESS);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "Infotainment service bind failed");
                mLoggerInstance.warn(HvacServiceLogId.HVAC_SERVICE_INFOTAINMENT_SERVICE_BIND_FAILED);
            }
        } else {
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_INFO_STATE_SERVICE_ALREADY_CONNECTED);
        }
        exitLog();
    }

    /**
     * @brief This method is called when the the Infotainment State Manager service is connected.
     * @param componentName : component name.
     * @param iBinder : binder service.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        entryLog();
        try {
            mInfotainmentStateManagerService = IInfotainmentStateManagerService.Stub.asInterface(iBinder);
            mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
            ESystemState eSystemState = mInfotainmentStateManagerService.getSystemState();
            log(Log.WARN, HvacServiceConstants.TAG, "TLM status info : " + eSystemState);
            mLoggerInstance.info(HvacServiceLogId.HVAC_SERVICE_GET_TLM_STATUS_INFO, eSystemState.toString());
            if (eSystemState == ESystemState.STANDBY || eSystemState == ESystemState.TIMED
                    || eSystemState == ESystemState.FULL) {
                mTlmStatus = true;
            } else {
                mTlmStatus = false;
            }
            if (mTlmStatusNotify != null) {
                mTlmStatusNotify.notifyTlmStatus(mTlmStatus);
            } else {
                log(Log.WARN, HvacServiceConstants.TAG, "TLM status notify listener is null");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @brief This method is called when the Infotainment State Manager service is disconnected.
     * @param componentName : component name.
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        entryLog();
        try {
            mInfotainmentStateManagerService.unsubscribeSystemState(mSystemStateListener);
            mInfotainmentStateManagerService = null;
            if (mContext != null) {
                bindInfotainmentStateManagerService(mContext);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
    }

    /**
     * @brief Method to get the Current TLM status.
     * @return boolean : tlm  status.
     */
    @Override
    public boolean getTlmStatus() {
        return mTlmStatus;
    }

    /**
     * @brief Method to get the TLM status.
     */
    @Override
    public void subscribe() {
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.subscribeSystemState(mSystemStateListener);
                log(Log.WARN, HvacServiceConstants.TAG, "ISM subscribed system state");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
    }

    /**
     * @brief Method to get the TLM status.
     */
    @Override
    public void unsubscribe() {
        try {
            if (mInfotainmentStateManagerService != null) {
                mInfotainmentStateManagerService.unsubscribeSystemState(mSystemStateListener);
                log(Log.WARN, HvacServiceConstants.TAG, "ISM system state unsubscribed");
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
    }
}
