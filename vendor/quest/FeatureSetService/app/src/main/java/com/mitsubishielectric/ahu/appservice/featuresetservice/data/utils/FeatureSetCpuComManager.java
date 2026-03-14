/**
 * @file       FeatureSetCpuComManager.java
 * @brief      MediaConfigManager class interacts with CpuComm Manager Service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
               ALL RIGHTS RESERVED
 * @author     Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



public class FeatureSetCpuComManager {

    /**
     * Member variable to hold the static instance of FeatureSetCpuComManager.
     */
    private static FeatureSetCpuComManager sInstance;

    /**
     * Member variable for keeping the instance of CpuComManager.
     */
    private CpuComManager mCpuComManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * @brief Default constructor
     */
    private FeatureSetCpuComManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to get static instance of FeatureSetCpuComManager.
     * @return MediaConfigManager : Instance of FeatureSetCpuComManager.
     */
    public static synchronized FeatureSetCpuComManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new FeatureSetCpuComManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Media Cpu Com Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder cpuComServiceBinder = extSrvManager.getService(Const.CPU_COM_SERVICE);
            TraceLog.log(Log.INFO, TAG, "CpuComService Binder" + cpuComServiceBinder);
            if (cpuComServiceBinder != null) {
                CpuComManager.setBinder(cpuComServiceBinder);
                mCpuComManager = CpuComManager.getInstance();
            } else {
                mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL, "cpuComServiceBinder");
            }
            mLogUtility.info(FeatureSetServiceLogIds
                    .FSS_CPU_MANAGER_INITIALIZED);
        } else {
            mLogUtility.error(LogUtility.OBJECT_REFERENCE_IS_NULL, "extSrvManagerInCPUManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe cpu com service events
     * @param cpuCommand : cpu Command
     * @param cpuComServiceListener : cpu com service listener
     */
    public void subscribe(CpuCommand cpuCommand, ICpuComServiceListener cpuComServiceListener) {
        TraceLog.entryLog();
        if (mCpuComManager != null && cpuComServiceListener != null) {
            mCpuComManager.subscribeCB(cpuCommand, cpuComServiceListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send cpu com service requests
     * @param cpuCommand : cpu Command
     */
    public void sendCmd(CpuCommand cpuCommand) {
        TraceLog.entryLog();
        if (mCpuComManager != null) {
            mCpuComManager.sendCmd(cpuCommand);
        }
        TraceLog.exitLog();
    }
}
