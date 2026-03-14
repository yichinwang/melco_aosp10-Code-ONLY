/*
 * @file      LogBase.java
 * @brief     Interface used for commonly having logUtility and log methods.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief Interface used for commonly having logUtility and log methods.
 */
public interface ILogBase {

    /**
     * @brief This method is called to log trace log and log dog.
     * @param message : Log message.
     * @param logId   : Log dog id.
     */
    default void log(String message, int logId) {
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.log(SiriusxmConstants.TAG, message);
        logUtility.info(logId, message);
    }

    /**
     * @brief This method is called to log trace log and log dog.
     * @param tag     : Logging tag.
     * @param message : Log message.
     * @param logId   : Log dog id.
     */
    default void log(String tag, String message, int logId) {
        TraceLog.log(tag, message);
        LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID).info(logId, message);
    }

    /**
     * @brief This method is called to log.
     * @param message : Log message.
     */
    default void log(String message) {
        TraceLog.log(SiriusxmConstants.TAG, message);
    }

    /**
     * @brief This method is called to log.
     * @param tag     : Logging tag.
     * @param message : Log message.
     */
    default void log(String tag, String message) {
        TraceLog.log(tag, message);
    }
}