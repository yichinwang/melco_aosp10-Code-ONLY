/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.List;

public class LogdogLogger implements ILogger {

    private static final String MLOG_ERROR_NULL_PASSED = "NULL passed to log function";
    private static final String MLOG_ERROR_INV_ARG = "Invalid argument to log function";

    @Override
    public void initialize(int functionID, List<MLog.LogFormat> logMessageFormats) {
        MLog.initialize(functionID, logMessageFormats);
    }

    @Override
    public void terminate(int functionID) {
        MLog.terminate(functionID);
    }

    @Override
    public void e(int functionID, int logID, Object... args) {
        try {
            MLog.e(functionID, logID, args);
        } catch (IllegalArgumentException e ) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_INV_ARG);
        } catch (NullPointerException e) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_NULL_PASSED);
        }
    }

    @Override
    public void w(int functionID, int logID, Object... args) {
        try {
            MLog.w(functionID, logID, args);
        } catch (IllegalArgumentException e ) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_INV_ARG);
        } catch (NullPointerException e) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_NULL_PASSED);
        }
    }

    @Override
    public void i(int functionID, int logID, Object... args) {
        try {
            MLog.i(functionID, logID, args);
        } catch (IllegalArgumentException e ) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_INV_ARG);
        } catch (NullPointerException e) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_NULL_PASSED);
        }
    }

    @Override
    public void d(int functionID, int logID, Object... args) {
        try {
            MLog.d(functionID, logID, args);
        } catch (IllegalArgumentException e ) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_INV_ARG);
        } catch (NullPointerException e) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_NULL_PASSED);
        }
    }

    @Override
    public void v(int functionID, int logID, Object... args) {
        try {
            MLog.v(functionID, logID, args);
        } catch (IllegalArgumentException e ) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_INV_ARG);
        } catch (NullPointerException e) {
            MLog.w(LoggerFactory.getCommonLogFunctionID(), LibOtaCommonLog.LogID.MLOG_ERROR, MLOG_ERROR_NULL_PASSED);
        }
    }
}
