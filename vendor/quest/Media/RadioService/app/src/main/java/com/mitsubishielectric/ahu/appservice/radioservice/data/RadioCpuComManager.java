/**
 * @file       RadioCpuComManage.java
 * @brief      MediaConfigManager class interacts with VehicleConfigManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Althaf Ahammed
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



public class RadioCpuComManager {

    /**
     * String constant to denote "RadioKeySenseManager"
     */
    public static final String TAG = "RadioKeySenseManager";

    /**
     * Member variable to hold the static instance of RadioKeySenseManager.
     */
    private static RadioCpuComManager sInstance;

    /**
     * Member variable for keeping the instance of CpuComManager.
     */
    private CpuComManager mCpuComManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Instance of Handler
     */
    private Handler mHandler;

    /**
     * Variable to store cpu com manager binder runnable.
     */
    private final Runnable mCheckCpuComManagerBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder cpuComServiceBinder = extSrvManager.getService(Const.CPU_COM_SERVICE);
            setBinder(cpuComServiceBinder);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "CPU extSrvManager object is null");

        }
    };


    /**
     * @brief Default constructor
     */
    private RadioCpuComManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);
        mHandler = new Handler();
    }


    /**
     * @brief Method to get static instance of RadioKeySenseManager.
     * @return MediaConfigManager : Instance of RadioKeySenseManager.
     */
    public static synchronized RadioCpuComManager getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new RadioCpuComManager();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to initialize Radio Cpu Com Manager
     */
    public void init() {
        TraceLog.entryLog();
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder cpuComServiceBinder = extSrvManager.getService(Const.CPU_COM_SERVICE);
            setBinder(cpuComServiceBinder);
        } else {
            mLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "mExtSrvManager is null");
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

    /**
     * @brief Method to unsubscribe cpu com service events
     * @param cpuCommand : cpu Command
     * @param cpuComServiceListener : cpu com service listener
     */
    public void unSubscribe(CpuCommand cpuCommand, ICpuComServiceListener cpuComServiceListener) {
        TraceLog.entryLog();
        //unregistering from inter-CPU communication which is responsible for AUX detection.
        if (mCpuComManager != null && cpuComServiceListener != null) {
            mCpuComManager.unsubscribeCB(cpuCommand, cpuComServiceListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to setBinder after fw reboot broadcast is received.
     * @param binder : binder object
     */
    public void setBinder(IBinder binder) {
        TraceLog.entryLog();
        if (binder == null) {

            TraceLog.log(Log.INFO, TAG,
                    "CHECK Cpu com manager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckCpuComManagerBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                TraceLog.log(Log.INFO, TAG, "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckCpuComManagerBinderAction);
            TraceLog.log(Log.INFO, TAG,
                    "CHECK Cpu com manager service binder is not null");
            CpuComManager.setBinder(binder);
            mCpuComManager = CpuComManager.getInstance();
        }
        TraceLog.exitLog();
    }
}
