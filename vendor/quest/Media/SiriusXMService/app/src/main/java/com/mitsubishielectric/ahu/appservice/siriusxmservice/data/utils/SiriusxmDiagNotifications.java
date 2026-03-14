/*
 * @file      SiriusxmDiagNotifications.java
 * @brief     This is the intermediate class between Handler and other classes which notifies
 *            callback to the diagnostics
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sandra
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

public class SiriusxmDiagNotifications implements ISxmDiagNotifications {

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
     * @param diagnosticHandler : Instance of SiriusxmEngModeHandler.
     */
    public SiriusxmDiagNotifications(Handler diagnosticHandler) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        mDiagnosticHandler = diagnosticHandler;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify the indication code - pellet[3].
     * @param indicationCode : Returns int pellet[3].
     */
    @Override
    public void onNotifyIndicationCode(int indicationCode) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SIRIUSXM_DIAGNOSTIC_NOTIFY_INDICATION_ENTRY);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_DIAG_INDICATION_CODE,
                        indicationCode));
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify the pellet array.
     * @param pellet : Returns 50 byte pellet array of integer type.
     */
    @Override
    public void onNotifyPellet(int[] pellet) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SIRIUSXM_DIAGNOSTIC_NOTIFY_PELLET_ENTRY);
        mDiagnosticHandler.sendMessage(
                mDiagnosticHandler.obtainMessage(SiriusxmConstants.AIDL_NOTIFY_DIAG_PELLET,
                        pellet));
        TraceLog.exitLog();
    }
}