/**
 * @file      EngineeringModeManager.java
 * @brief     This is for handling methods.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Diag;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Implementation for EngineeringModeManager class.
 *        EngineeringModeManager class contains the implementations for the Engineering mode.
 */
public class EngineeringModeManager {

    /**
     * Member variable to store timer period.
     */
    private static final int TIMER_PERIOD = 500;

    /**
     * Constant for showing Diag instance null.
     */
    private static final String DIAG_NULL = "mDiag is null";

    /**
     * Member variable for keeping the instance of EngineeringModeManager.
     */
    private static EngineeringModeManager sEngModeManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of Diag class object.
     */
    private Diag mDiag;

    /**
     * Member variable to control timer in every 500ms.
     */
    private Timer mTimer;

    /**
     * @brief Default constructor for the class.
     */
    private EngineeringModeManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to initialise Diag class.
     * @param diag The instance of service manager.
     */
    public void initDiag(Diag diag) {
        mDiag = diag;
    }

    /**
     * @brief  This method is called for getting the EngineeringModeManager instance.
     * @return SiriusxmServiceManager : EngineeringModeManager instance.
     */
    public static synchronized EngineeringModeManager getInstance() {
        TraceLog.entryLog();
        if (sEngModeManager == null) {
            synchronized (EngineeringModeManager.class) {
                if (sEngModeManager == null) {
                    sEngModeManager = new EngineeringModeManager();
                }
            }
        }
        TraceLog.exitLog();
        return sEngModeManager;
    }

    /**
     * @brief This method is called to start and register the callback listener.
     */
    public void startEngMode() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_START_MODE, (mDiag != null));
        cancelTimer();
        mTimer = new Timer();
        mTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (mDiag != null) {
                    mLogUtility.info(SiriusServiceLogIds.DIAG_ENG_MODE_START_TIMER);
                    mDiag.getEngModeInformation();
                } else {
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, DIAG_NULL);
                    mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_DIAG_NULL);
                }
            }
        }, SxmConstants.DEFAULT_VALUE, TIMER_PERIOD);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop the callback listener.
     * @return int : The status of the api call.
     */
    public int stopEngModeCallback() {
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_STOP_MODE);
        int status = cancelTimer();
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_STOP_MODE_STATUS, status);
        return status;
    }

    /**
     * @brief  This method is called to get EMMA version.
     * @return String : Returns EMMA version.
     */
    public String getEmmaVersion() {
        String version = "";
        if (mDiag != null) {
            version = mDiag.getEmmaVersion();
        } else {
            mLogUtility.info(SiriusServiceLogIds.DIAG_IS_NULL, "getEmmaVersion()");
        }
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_EMMA_VERSION, version);
        return version;
    }

    /**
     * @brief  This method is called to get Radio Id.
     * @return String : Returns Radio Id.
     */
    public String getRadioId() {
        String radioId = "";
        if (mDiag != null) {
            radioId = mDiag.getRadioId();
        } else {
            mLogUtility.info(SiriusServiceLogIds.DIAG_IS_NULL, "getRadioId()");
        }
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_RADIO_ID, radioId);
        return radioId;
    }

    /**
     * @brief Method to cancel timer.
     * @return int : Returns timer cancel status.
     */
    private int cancelTimer() {
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (mTimer != null) {
            mTimer.cancel();
            mTimer.purge();
            mTimer = null;
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        }
        return status;
    }
}