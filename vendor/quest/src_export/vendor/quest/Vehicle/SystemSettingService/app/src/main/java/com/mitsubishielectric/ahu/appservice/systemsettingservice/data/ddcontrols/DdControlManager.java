/**
 * @file        DdControlManager.java
 * @brief       This class interacts with DDService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols;

import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This class interacts with DDService.
 */
public class DdControlManager implements  IDdControlManager {

    /**
     * Member variable to store static instance of DdControlManager.
     */
    private static final DdControlManager DD_CONTROL_MANAGER = new DdControlManager();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Default constructor
     */
    private DdControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get instance of DDControlManager class.
     * @return DDControlManager: Instance of DDControlManager class.
     */
    public static DdControlManager getInstance() {
        return DD_CONTROL_MANAGER;
    }

    /**
     * @brief Method to subscribe to different judgementType listener.
     * @param judgementType : judgementType.
     * @param listener : listener.
     */
    @Override
    public void subscribe(EJudgmentType judgementType, IJudgmentListener listener) {
        TraceLog.entryLog();
        try {
            if (listener != null) {
                if (DdControlServiceManager.getInstance() != null) {
                    DdControlServiceManager.getInstance().subscribe(judgementType, listener);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "" + DdControlServiceManager.getInstance());
                    mLoggerInstance.warn(SystemSettingServiceLogId.DD_MANAGER_SUBSCRIBE_INSTANCE_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "" + listener);
                mLoggerInstance.warn(SystemSettingServiceLogId.DD_MANAGER_SUBSCRIBE_JUDGEMENT_LISTENER_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DD_SERVICE_SUBSCRIBE_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe to different judgementType listener.
     * @param judgementType : judgementType.
     * @param listener : listener.
     */
    @Override
    public void unsubscribe(EJudgmentType judgementType, IJudgmentListener listener) {
        TraceLog.entryLog();
        try {
            if (listener != null) {
                if (DdControlServiceManager.getInstance() != null) {
                    DdControlServiceManager.getInstance().unsubscribe(judgementType, listener);
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DD_MANAGER_UNSUBSCRIBE_INSTANCE_NULL);
                }

            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.DD_MANAGER_UNSUBSCRIBE_JUDGEMENT_LISTENER_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DD_SERVICE_UNSUBSCRIBE_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get judgement state using judgementType.
     * @param judgementType : judgementType.
     * @return ERestrictionState : Restriction state.
     */
    @Override
    public ERestrictionState getJudgementState(EJudgmentType judgementType) {
        TraceLog.entryLog();
        ERestrictionState restrictionState = ERestrictionState.NOT_RESTRICTED;
        try {
            if (DdControlServiceManager.getInstance() != null) {
                restrictionState = DdControlServiceManager.getInstance()
                        .getJudgmentState(judgementType);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.DD_SERVICE_JUDGEMENT_STATE_INSTANCE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DD_SERVICE_JUDGEMENT_STATE_EXCEPTION,
                    remoteException.getMessage());
        }
        TraceLog.exitLog();
        return restrictionState;
    }

    /**
     * @brief Method to set binder of DDService.
     * @param service : Binder instance of DDService.
     */
    @Override
    public void setDdBinder(IBinder service) {
        TraceLog.entryLog();
        if (service != null) {
            DdControlServiceManager.setBinder(service);
            final SystemSettingManager mSystemSettingManager = SystemSettingManager.getInstance();
            mSystemSettingManager.onDdServiceBinderReceived();
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.DD_SERVICE_SET_BINDER_NULL);
        }
        TraceLog.exitLog();
    }
}
