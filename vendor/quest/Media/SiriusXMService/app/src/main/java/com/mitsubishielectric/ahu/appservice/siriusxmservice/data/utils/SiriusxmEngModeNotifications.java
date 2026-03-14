/*
 * @file      SiriusxmEngModeNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the diagnostics
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class SiriusxmEngModeNotifications implements ISxmEngModeNotifications {

    /**
     * Member variable for keeping the instances of Handler.
     */
    private final Handler mDiagnosticHandler;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief This is the default constructor for Siriusxm diagnostic notifications.
     * @param diagnosticHandler : Instance of SiriusxmDiagnosticHandler.
     */
    public SiriusxmEngModeNotifications(Handler diagnosticHandler) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mDiagnosticHandler = diagnosticHandler;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify Engineering mode details.
     * @param engModeInfo : Instance of engineering mode class.
     */
    @Override
    public void onNotifyEngModeParamsUpdate(EngModeInfo engModeInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SIRIUSXM_DIAGNOSTIC_NOTIFY_ENG_MODE_PARAMS);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_ENGINEERING_MODE,
                        engModeInfo));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify factory reset complete.
     * @param status : Baseline reset status.
     */
    @Override
    public void onNotifyBaselineResetComplete(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SIRIUSXM_DIAGNOSTIC_NOTIFY_FACTORY_RESET_COMPLETE_STATUS, status);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_BASELINE_RESET_COMPLETE, status));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify reset Ivsm.
     * @param status : Status of reset Ivsm.
     */
    @Override
    public void onNotifyResetIvsm(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SIRIUSXM_DIAGNOSTIC_NOTIFY_RESET_IVSM_STATUS, status);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_RESET_IVSM_STATUS, status));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify uart on/off.
     * @param state : State of uart on/off.
     */
    @Override
    public void onNotifyUartConnectionEnabled(boolean state) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SIRIUSXM_DIAGNOSTIC_NOTIFY_UART_CONNECTION, state);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_UART_CONNECTION, state));
        TraceLog.exitLog();
    }
}