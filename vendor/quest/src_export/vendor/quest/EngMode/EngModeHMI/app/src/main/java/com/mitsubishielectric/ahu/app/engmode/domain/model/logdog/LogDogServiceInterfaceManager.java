package com.mitsubishielectric.ahu.app.engmode.domain.model.logdog;

import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.ILogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogDiagManager;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogDiagNotificationListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

public class LogDogServiceInterfaceManager implements ILogDogServiceManager {

    /**
     * Member variable to hold the static instance of LogDogServiceInterfaceManager.
     */
    private static final LogDogServiceInterfaceManager LOG_DOG_SERVICE_MANAGER =
            new LogDogServiceInterfaceManager();

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of EngModePropertyPool.
     */
    private EngModePropertyPool mEngModePropertyPool;

    /**
     * Instance of EngModeProperty.
     */
    private EngModeProperty mChangedEngModeId;

    /**
     * variable holder for external logging status.
     */
    private String mExternalLoggindStatus = "";

    /**
     * Instance of LogdogDiagNotificationListener.
     */
    private final ILogdogDiagNotificationListener mListener = new LogdogDiagNotificationListener() {
        @Override
        public void notifyExtLoggingEnabled(boolean enabled) throws RemoteException {
            mExternalLoggindStatus = enabled ? EngModeServiceConstants.CHECKED : "";
        }
    };

    /**
     * @brief Constructor of LogDogServiceInterfaceManager class.
     */
    public LogDogServiceInterfaceManager() {
        TraceLog.entryLog();
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
        mEngModePropertyPool = EngModePropertyPool.getInstance();

        //Get all observable properties for EngMode front
        if (mEngModePropertyPool != null) {
            mChangedEngModeId = mEngModePropertyPool.getObservable(EngModeHmiConstants
                    .EngModePropertyId.ENG_MODE_CHANGED_ID);
        } else {
            mLogerInstance.info(EngModeLogIds
                    .LOGDOGSERVICE_INTERFACE_MANAGER_PROPERTYPOOL_NOT_INITIALIZED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get static instance of LogDogServiceInterfaceManager.
     * @return LogDogServiceInterfaceManager : Instance of LogDogServiceInterfaceManager.
     */
    public static LogDogServiceInterfaceManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return LOG_DOG_SERVICE_MANAGER;
    }


    /**
     * @brief  Method to set LogDogBinder.
     * @param logDogServiceBinder : logdog service binder
     */
    @Override
    public void setLogDogBinder(IBinder logDogServiceBinder) {
        if (logDogServiceBinder != null) {
            LogdogDiagManager.setBinder(logDogServiceBinder);
            try {
                LogdogDiagManager.getInstance().registerListener(mListener);
                final Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        LogDogServiceInterfaceManager.getInstance().getExtLoggingEnabled();
                    }
                }, 300);
            } catch (RemoteException e) {
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_LOGDOGSERVICE_INTERFACE_MANAGER_ONSERVICE_CONNECTED_EXCEPTION, e.toString());
            }
            mLogerInstance.info(EngModeLogIds.LOGDOGSERVICE_INTERFACE_MANAGER_SET_LOGDOG_BINDER);
        } else {
            mLogerInstance.info(EngModeLogIds.LOGDOGSERVICE_INTERFACE_MANAGER_IBINDER_NULL);
        }
    }

    /**
     * @brief  Method to un RegisterListener.
     */
    @Override
    public void unRegisterListener() {
        try {
            LogdogDiagManager.getInstance().unregisterListener(mListener);
        } catch (RemoteException e) {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_LOGDOGSERVICE_INTERFACE_MANAGER_UN_REGISTER_LISTENER, e.getMessage());
        }
    }

    /**
     * @brief method to update Data to the property pool.
     */
    private void updateData(int propertyId, String propertyValue) {
        List<EngModeListItem> detailList = mEngModePropertyPool
                .getEngModeDetailList();
        for (int i = 0; i < detailList.size(); i++) {
            if (detailList.get(i).getPropertyId() == propertyId) {
                detailList.get(i).setPropertyValue(propertyValue);
                break;
            }
        }
        mEngModePropertyPool.setEngModeDetailList(detailList);
        mChangedEngModeId.setPropertyData(propertyId);
    }

    /**
     * @brief  This method is to set ExtLoggingEnabled state.
     * @param  value : checked state.
     */
    @Override
    public void setExtLoggingEnabled(boolean value) {
        try {
            LogdogDiagManager.getInstance().setExtLoggingEnabled(value);
            mLogerInstance.info(EngModeLogIds
                    .LOGDOGSERVICE_INTERFACE_MANAGER_SET_EXTLOGGING_ENABLED_VALUE, value);
        } catch (RemoteException e) {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_LOGDOGSERVICE_INTERFACE_MANAGER_SET_EXTLOGGING_ENABLED_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief  This method is to get ExtLoggingEnabled state.
     */
    @Override
    public void getExtLoggingEnabled() {
        try {
            LogdogDiagManager.getInstance().getExtLoggingEnabled();
            mLogerInstance.info(EngModeLogIds
                    .LOGDOGSERVICE_INTERFACE_MANAGER_GET_EXTLOGGING_ENABLED);
        } catch (RemoteException e) {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_LOGDOGSERVICE_INTERFACE_MANAGER_GET_EXTLOGGING_ENABLED_EXCEPTION, e.toString());
            TraceLog.exceptionLog(EngModeHmiConstants.TAG, e);
        }
    }

    /**
     * @brief Method to get External logging status.
     * @return mExternalLoggindStatus : Status
     */
    public String getExternalLoggindStatus() {
        return mExternalLoggindStatus;
    }
}