/**
 * @file       AlexaAdapterLog.java
 *      Class used for logging information of the alexa adapter logdog.
 * @copyright  COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * The Utility for logging to Log dog.
 */
public class AlexaAdapterLog {

    /**
     * Function id for Testing purpose Function id
     */
    public static final int ALEXA_SRV_HEADER_ID = 2000050;

    /**
     * Log dog header for id for null reference
     */
    public static final int OBJECT_REFERENCE_IS_NULL = 1;

    /**
     * Constant String value to store system property
     */
    private static final String CLASS_SYSTEM_PROPERTY = "android.os.SystemProperties";

    /**
     * Constant String value to store name of the method
     */
    private static final String GET = "get";

    /**
     * Constant String value to store system property package name
     */
    private static final String PROPERTY_LOG_TYPE = "enable.quest.logs";

    /**
     * Constant String value to store system property package name
     */
    private static final String PROPERTY_PACKAGE = "persist.r1l.enable.quest.logs";

    /**
     * Constant integer value to store default of log
     */
    private static final int LOG_LEVEL_INVALID = 99;

    /**
     * Constant integer value to store log level of mandatory logs such as WARNING,ERROR and
     * EXCEPTION
     */
    private static final int LOG_LEVEL_WEE = 1;

    /**
     * Priority constant for the println method.
     */
    private static final int ASSERT = 7;

    /**
     * String value to store persistent property
     */
    private static int sLogPropertyValue = LOG_LEVEL_INVALID;

    /**
     * String value to store logdog persistent property
     */
    private static int sLogDogPropertyValue = LOG_LEVEL_INVALID;

    /**
     * Constant String value to store tag name for INFO
     */
    private static final String LOGCAT = "LOGCAT";

    /**
     * Log dog object for the functionId
     */
    private static AlexaAdapterLog sAlexaLogUtils;

    /**
     * fixed Log cyclic object
     */
    private   FixedLogdogCyclic mFixedLogCyclic;

    /**
     * Function Id of the LogDog object
     */
    private final int mFunctionId;

    /**
     * Constructor
     * @param functionId : functionId for Log dog.Should be unique for each module.
     */
    private AlexaAdapterLog(int functionId) {
        mFunctionId = functionId;
        initializeLogDogCyclic();
    }

    /**
     * Create a LogUtility object
     */
    public static synchronized AlexaAdapterLog getLogUtilityInstance(int functionId) {
        if (null == sAlexaLogUtils) {
            sAlexaLogUtils = new AlexaAdapterLog(functionId);
        }
        return sAlexaLogUtils;
    }

    /**
     * Termination log
     */
    public void terminate() {
        if (null != mFixedLogCyclic) {
            mFixedLogCyclic.terminate();
            mFixedLogCyclic = null;
        }
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     */
    public void info(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, false);
    }

    /**
     * Info log
     * @param logHeaderId : Log Id
     * @param params : String param
     */
    public void info(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     */
    public void info(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : Float[] params to be write into log
     */
    public void info(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public  void info(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     */
    public  void info(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     */
    public  void info(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void info(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void info(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void info(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log id
     */
    public void debug(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, false);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log id
     * @param params : Float[] String params to be write into log
     */
    public void debug(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log Id
     * @param params : String params to be write into log
     */
    public void debug(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * Debug Log
     * @param logHeaderId : log id
     * @param params : Int[] params to be write into log
     */
    public void debug(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public  void debug(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public  void debug(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * Debug Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void debug(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log id
     * @param params : Float[] String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log Id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * Debug Log
     * @param logHeaderId : log id
     * @param params : Int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void debug(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * Debug Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void debug(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * Debug Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void debug(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     */
    public void error(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, false);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public void error(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * Error log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     */
    public void error(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void error(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     * @param params : int[[] params to be write into log
     */
    public void error(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void error(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void error(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * Error log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * Error Log
     * @param logHeaderId : Log Id
     * @param params : int[[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void error(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void error(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * Warn Log without parameters
     * @param logHeaderId : Log Id
     */
    public void warn(int logHeaderId) {

        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, false);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public void warn(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     */
    public void warn(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void warn(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     */
    public void warn(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * Write Warn log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void warn(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param throwable : String params to be write into log
     */
    public  void warn(int logHeaderId, String message, Throwable throwable) {
        StringWriter stringWriter = new StringWriter();
        stringWriter.append(message).append(" : ");
        throwable.printStackTrace(new PrintWriter(stringWriter));
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, stringWriter.toString());
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void warn(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * Warn Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * Write Warn log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void warn(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void warn(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log id
     * @param params : Double[] params to be write into log
     */
    public void verbose(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     */
    public void verbose(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void verbose(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     */
    public void verbose(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void verbose(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public  void verbose(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void verbose(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * Verbose Log without parameters
     * @param logHeaderId : Log Id
     */
    public void verbose(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, false);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * Verbose Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public  void verbose(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * Get log dog utility instance.
     *        Ensure that LogUtility instance is created with function id by calling
     *        getLogUtilityInstance method
     * @return : LogUtility
     */
    public static AlexaAdapterLog getLogInstance() {
        //Temporary implementation to avoid null issue. This will be removed after LogDog
        // integration in all modules
        if (null == sAlexaLogUtils) {
            sAlexaLogUtils = getLogUtilityInstance(ALEXA_SRV_HEADER_ID);
        }
        return sAlexaLogUtils;
    }

    /**
     * Function to log the message
     * @param logHeaderId : log id
     * @param params : To display the message content in log
     * @param logCatMessage : To display the message content in logcat
     */
    public static void logParams(int logHeaderId, String params, String logCatMessage) {
        // log message
    }

    /**
     * Method to set the log for the log message.
     * @param tag : tag.
     * @param message : message.
     */
    public static void log(String tag, String message) {
        int logType = getPermissiveLogLevel();
        if (logType != LOG_LEVEL_WEE) {
            message = tag + " : " + message;
            AlexaAdapterLog instance = AlexaAdapterLog.getLogInstance();
            instance.writeLogDogMessage(AlexaAdapterManagerLogId.AAM_DEBUG_LOG,
                            LogdogConstants.LOG_LEVEL_INFO, message);
        }
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, String params) {
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        if (null != params) {
            logData.put(params.length(), params);
        }
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params boolean
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, boolean params) {
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        logData.put(params);
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * Write log into log dog
     * @param logHeaderId  : log idENG_MODE_HMI_FUNCTION_ID
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params int[]
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, Integer[] params) {
        writeLogLogDogMessage(logHeaderId, logLevel, params);
    }

    /**
     * Write log into file
     * @param logHeaderId : log Id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : Params double[]
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, Double[] params) {
        writeLogDogMessageDouble(logHeaderId, logLevel, params);
    }

    /**
     * Write log int logdog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params Float[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Float[] params) {
        writeLogDogMessageFloatValues(logHeaderId, logLevel, params);
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, int params) {
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        logData.put(params);
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, String params, String logCatMessage) {
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
            if (null != params) {
                logData.put(params.length(), params);
            }
            logData.make();
            if (null == mFixedLogCyclic) {
                initializeLogDogCyclic();
            }
            mFixedLogCyclic.write(logData, logLevel);
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, params, logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, params, logCatMessage);
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
            if (null != params) {
                logData.put(params.length(), params);
            }
            logData.make();
            if (null == mFixedLogCyclic) {
                initializeLogDogCyclic();
            }
            mFixedLogCyclic.write(logData, logLevel);
        } else {
            /**
             * invalid logType
             * */
        }
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param status : status boolean
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, boolean status, String logCatMessage) {
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
            logData.put(status);
            logData.make();
            if (null == mFixedLogCyclic) {
                initializeLogDogCyclic();
            }
            mFixedLogCyclic.write(logData, logLevel);
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, "" + status, logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, "" + status, logCatMessage);
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
            logData.put(status);
            logData.make();
            if (null == mFixedLogCyclic) {
                initializeLogDogCyclic();
            }
            mFixedLogCyclic.write(logData, logLevel);
        } else {
            /**
             * invalid logType
             * */
        }
    }

    /**
     * Write log into log dog
     * @param logHeaderId  : log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params int[]
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, Integer[] params, String logCatMessage) {
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
            writeLogLogDogMessage(logHeaderId, logLevel, params);
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
            writeLogLogDogMessage(logHeaderId, logLevel, params);
        } else {
            /**
             * invalid logType
             * */
        }
    }

    /**
     * Write log into file
     * @param logHeaderId : log Id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : Params double[]
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, Double[] params, String logCatMessage) {
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
            writeLogDogMessageDouble(logHeaderId, logLevel, params);
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
            writeLogDogMessageDouble(logHeaderId, logLevel, params);
        } else {
            /**
             * invalid logType
             * */
        }
    }

    /**
     * Write log int logdog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params Float[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Float[] params, String logCatMessage) {
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
            writeLogDogMessageFloatValues(logHeaderId, logLevel, params);
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
            writeLogDogMessageFloatValues(logHeaderId, logLevel, params);
        } else {
            /**
             * invalid logType
             * */
        }
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private  void writeLogDogMessage(int logHeaderId, int logLevel, int params,
                                     String logCatMessage) {
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
            logData.put(params);
            logData.make();
            if (null == mFixedLogCyclic) {
                initializeLogDogCyclic();
            }
            mFixedLogCyclic.write(logData, logLevel);
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, "" + params, logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, "" + params, logCatMessage);
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
            logData.put(params);
            logData.make();
            if (null == mFixedLogCyclic) {
                initializeLogDogCyclic();
            }
            mFixedLogCyclic.write(logData, logLevel);
        } else {
            /**
             * invalid logType
             * */
        }
    }

    /**
     * Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private void writeLogLogDogMessage(int logHeaderId, int logLevel, Integer[] params) {
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        if (null != params) {
            for (int index = 0; index < params.length; index++) {
                logData.put(params[index]);
            }
        }
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * Method to print the log message to logDogWriter.
     * @param logHeaderId : logHeaderId.
     * @param logLevel : logLevel.
     * @param params : params.
     */
    private void writeLogDogMessageFloatValues(int logHeaderId, int logLevel, Float[] params) {
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        if (null != params) {
            for (int index = 0; index < params.length; index++) {
                logData.put(params[index]);
            }
        }
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * Method to print the log message to logDogWriter.
     * @param logHeaderId : logHeaderId.
     * @param logLevel : logLevel.
     * @param params : params.
     */
    private void writeLogDogMessageDouble(int logHeaderId, int logLevel, Double[] params) {
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);

        if (null != params) {
            for (int index = 0; index < params.length; index++) {
                logData.put(params[index]);
            }
        }
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * Function to get the system property value for log permission.
     * @return int: System property value
     */
    private static int getPermissiveLogLevel() {
        if (sLogPropertyValue == LOG_LEVEL_INVALID) {
            try {
                Class property = Class.forName(CLASS_SYSTEM_PROPERTY);
                Method method = property.getDeclaredMethod(GET, String.class);
                sLogPropertyValue = Integer.parseInt((String) method.invoke(null,
                        PROPERTY_PACKAGE));
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                    | InvocationTargetException | NumberFormatException e) {
                sLogPropertyValue = LOG_LEVEL_WEE;
            }
            if (sLogPropertyValue < LOG_LEVEL_WEE || sLogPropertyValue > ASSERT) {
                sLogPropertyValue = LOG_LEVEL_WEE;
            }
        }
        return sLogPropertyValue;
    }

    /**
     * Create and initialize fixed logdog cyclic object
     */
    private void initializeLogDogCyclic() {
        mFixedLogCyclic = FixedLogdogCyclic.getInstance(mFunctionId);
        mFixedLogCyclic.initialize();
    }

    /**
     * Function to get the system property value
     * @return int: System property value
     */
    private static int getPropertyValue() {
        if (sLogDogPropertyValue == LOG_LEVEL_INVALID) {
            try {
                Class property = Class.forName(CLASS_SYSTEM_PROPERTY);
                Method method = property.getDeclaredMethod(GET, String.class);
                sLogDogPropertyValue = Integer.parseInt((String) method.invoke(null,
                        PROPERTY_LOG_TYPE));
            } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                    | InvocationTargetException | NumberFormatException e) {
                sLogDogPropertyValue = LogType.LOGDOG;
            }
        }
        return sLogDogPropertyValue;
    }

    /**
     * LogType Id.
     */
    public @interface LogType {
        int LOGDOG = 0;
        int LOGCAT = 1;
        int BOTH = 2;
    }
}