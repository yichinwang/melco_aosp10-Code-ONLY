/*
 * @file       LogUtility.java
 * @brief      Class for handling the images and string from a common location
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shimly Ramesh
 */

package com.mitsubishielectric.ahu.lib.utilities.logutils;

import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogConstants;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclicData;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * @brief The Utility for logging to Log dog.
 */
public class LogUtility {

    public static boolean sIsProduction = false;
    /**
     * Media HMI App Function id 1078
     */
    public static final int MEDIA_HMI_FUNCTION_ID = 1078;
    /**
     * Media App Service Function id 1079
     */
    public static final int MEDIA_SRV_FUNCTION_ID = 1079;
    /**
     * Radio App Service Function id 1119
     */
    public static final int RADIO_SRV_FUNCTION_ID = 1119;

    /**
     * Phone HMI App Function id 1080
     */
    public static final int PONE_HMI_FUNCTION_ID = 1080;
    /**
     * Phone HMI App service Function id 1081
     */
    public static final int PHONE_SRV_FUNCTION_ID = 1081;
    /**
     * Device manager AppService Function id 1082
     */
    public static final int DEV_MGR_SRV_FUNCTION_ID = 1082;
    /**
     * Vehicle HMI App Function id
     */
    public static final int VF_HMI_FUNCTION_ID = 1083;
    /**
     * Vehicle AppService Function id
     */
    public static final int VF_SRV_FUNCTION_ID = 1084;
    /**
     * Personal Account HMI App Function id
     */
    public static final int PA_HMI_FUNCTION_ID = 1085;
    /**
     * Personal Account AppService Function id
     */
    public static final int PA_SRV_FUNCTION_ID = 1086;
    /**
     * RVC HMI App Function id 1087
     */
    public static final int RVC_HMI_FUNCTION_ID = 1087;
    /**
     * RVC AppService Function id 1088
     */
    public static final int RVC_SRV_FUNCTION_ID = 1088;
    /**
     * Compass  HMI App Function id
     */
    public static final int COMPASS_HMI_FUNCTION_ID = 1089;
    /**
     * Compass  AppService Function id
     */
    public static final int COMPASS_SRV_FUNCTION_ID = 1090;
    /**
     * IPC Managaer AppService Function id
     */
    public static final int IPC_MGR_SRV_FUNCTION_ID = 1091;
    /**
     * Software Updates HMI App Function id
     */
    public static final int FOTA_HMI_FUNCTION_ID = 1092;
    /**
    * Software Updates TBM HMI  Function id
    */
    public static final int FOTA_TBM_HMI_FUNCTION_ID = 1179;

    /**
     * Software Updates ROV Service  Function id
     */
    public static final int FOTA_ROV_SRV_FUNCTION_ID = 1177;

    /**
     * Software Updates ROV HMI Function id
     */
    public static final int FOTA_ROV_HMI_FUNCTION_ID = 1178;

    /**
     * Software Updates Service App Function id
     */
    public static final int FOTA_TBM_SRV_FUNCTION_ID = 1168;
    /**
     * Engineering Mode HMI App Function id
     */
    public static final int ENG_MODE_HMI_FUNCTION_ID = 1093;
    /**
     * Dealer Mode HMI App Function id
     */
    public static final int DEALER_MODE_HMI_FUNCTION_ID = 1094;
    /**
     * Anti-theft HMI App Function id
     */
    public static final int ANTI_THEFT_HMI_ID = 1095;

    /**
     * Wifi Client Settings Service Function id
     */
    public static final int WIFI_CLIENT_STNGS_SRV_FUNCTION_ID = 1109;

    /**
     * Feature Set Service Function id
     */
    public static final int FEATURE_SET_SRV_FUNCTION_ID = 1110;

    /**
     * Siriusxm Service Function id.
     */
    public static final int SIRIUSXM_SRV_FUNCTION_ID = 1126;

    /**
     * Function id for Testing purpose Function id
     */
    public static final int TEST_LOG_FUNCTION_ID = 1077;

    /**
     * Function id for Climate HMI
     */
    public static final int CLIMATE_HMI_LOG_FUNCTION_ID = 1183;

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
     * Constant String value to store tag name for INFO
     */
    private static final String LOGCAT = "LOGCAT";

    /**
     * String value to store persistent property
     */
    private static int sLogPropertyValue;

    /**
     * Function Id of the LogDog object
     */
    private static int sFunctionId;
    /**
     * Log dog object for the functionId
     */
    private static LogUtility sLogUtility;

    /**
     * fixed Log cyclic object
     */
    private FixedLogdogCyclic mFixedLogCyclic;

    /**
     * @brief Constructor
     * @param functionId : functionId for Log dog.Should be unique for each module.
     */
    private LogUtility(int functionId) {
        this.sFunctionId = functionId;
        initializeLogDogCyclic();
    }

    /**
     * @brief Create a LogUtility object
     * @param functionId :  functionId for Log dog.Should be unique for each module.
     */
    public static synchronized LogUtility getLogUtilityInstance(final int functionId) {
        if (null == sLogUtility) {
            sLogUtility = new LogUtility(functionId);
        }
        return sLogUtility;
    }

    /**
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, String params) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params boolean
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, boolean params) {
        if (isUnitTest()) {
            return;
        }
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        logData.put(params);
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params boolean
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, boolean[] params) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write log into log dog
     * @param logHeaderId  : log idENG_MODE_HMI_FUNCTION_ID
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params int[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Integer[] params) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write log into file
     * @param logHeaderId : log Id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : Params double[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Double[] params) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write log int logdog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params Float[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Float[] params) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, int params) {
        if (isUnitTest()) {
            return;
        }
        LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
        logData.put(params);
        logData.make();
        if (null == mFixedLogCyclic) {
            initializeLogDogCyclic();
        }
        mFixedLogCyclic.write(logData, logLevel);
    }

    /**
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, String params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params boolean
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, boolean params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Write log into log dog
     * @param logHeaderId  : log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params int[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Integer[] params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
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
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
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
        } else {
            /**
             * invalid logType
             * */
        }

    }

    /**
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params boolean
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, boolean[] params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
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
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
            LogdogCyclicData logData = new LogdogCyclicData(logHeaderId);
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
     * @brief Write log into file
     * @param logHeaderId : log Id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : Params double[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Double[] params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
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
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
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
        } else {
            /**
             * invalid logType
             * */
        }

    }

    /**
     * @brief Write log int logdog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params Float[]
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, Float[] params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
        int logType = getPropertyValue();
        if (logType == LogType.LOGDOG) {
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
        } else if (logType == LogType.LOGCAT) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
        } else if (logType == LogType.BOTH) {
            logParams(logHeaderId, Arrays.toString(params), logCatMessage);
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
        } else {
            /**
             * invalid logType
             * */
        }

    }

    /**
     * @brief Write logTo log dog
     * @param logHeaderId : Log id
     * @param logLevel : Log Type such as debug, error etc
     * @param params : params String
     */
    private void writeLogDogMessage(int logHeaderId, int logLevel, int params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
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
     * @brief Termination log
     */
    public void terminate() {
        if (isUnitTest()) {
            return;
        }
        if (null != mFixedLogCyclic) {
            mFixedLogCyclic.terminate();
            mFixedLogCyclic = null;
        }
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     */
    public void info(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, false);
    }

    /**
     * @brief Info log
     * @param logHeaderId : Log Id
     * @param params : String param
     */
    public void info(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     */
    public void info(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : Float[] params to be write into log
     */
    public void info(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public void info(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     */
    public void info(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     */
    public void info(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * @brief Info Log
     * @param logHeaderId : Log Id
     * @param params : boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void info(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_INFO, params, logCatMessage);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log id
     */
    public void debug(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, false);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log id
     * @param params : Float[] String params to be write into log
     */
    public void debug(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log Id
     * @param params : String params to be write into log
     */
    public void debug(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : log id
     * @param params : Int[] params to be write into log
     */
    public void debug(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public void debug(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void debug(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void debug(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log id
     * @param params : Float[] String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log Id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : log id
     * @param params : Int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * @brief Debug Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void debug(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_DEBUG, params, logCatMessage);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     */
    public void error(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, false);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public void error(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * @brief Error log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     */
    public void error(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void error(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     * @param params : int[[] params to be write into log
     */
    public void error(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * @brief Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void error(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * @brief Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void error(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * @brief Error log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * @brief Error Log
     * @param logHeaderId : Log Id
     * @param params : int[[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * @brief Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * @brief Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void error(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_ERROR, params, logCatMessage);
    }

    /**
     * @brief Warn Log without parameters
     * @param logHeaderId : Log Id
     */
    public void warn(int logHeaderId) {

        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, false);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     */
    public void warn(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     */
    public void warn(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void warn(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     */
    public void warn(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * @brief Write Warn log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void warn(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * @brief Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void warn(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * @brief Warn Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * @brief Write Warn log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * @brief Write Error log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void warn(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_WARN, params, logCatMessage);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log id
     * @param params : Double[] params to be write into log
     */
    public void verbose(int logHeaderId, Double[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     */
    public void verbose(int logHeaderId, Float[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     */
    public void verbose(int logHeaderId, boolean params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     */
    public void verbose(int logHeaderId, Integer[] params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void verbose(int logHeaderId, String params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     */
    public void verbose(int logHeaderId, int params) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, int params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * @brief Verbose Log without parameters
     * @param logHeaderId : Log Id
     */
    public void verbose(int logHeaderId) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, false);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log Id
     * @param params : Double[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, Double[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log id
     * @param params : Float[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, Float[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log Id
     * @param params : Boolean params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, boolean params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : Log Id
     * @param params : int[] params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, Integer[] params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * @brief Verbose Log
     * @param logHeaderId : log id
     * @param params : String params to be write into log
     * @param logCatMessage : String params string to be write into logcat
     */
    public void verbose(int logHeaderId, String params, String logCatMessage) {
        writeLogDogMessage(logHeaderId, LogdogConstants.LOG_LEVEL_VERBOSE, params, logCatMessage);
    }

    /**
     * @brief Get log dog utility instance.
     *        Ensure that LogUtility instance is created with function id by calling
     *        getLogUtilityInstance method
     * @return : LogUtility
     */
    public static LogUtility getLogInstance() {
        //Temporary implementation to avoid null issue. This will be removed after LogDog
        // integration in all modules
        if (null == sLogUtility) {
            sLogUtility = getLogUtilityInstance(TEST_LOG_FUNCTION_ID);
        }
        return sLogUtility;
    }

    /**
     * @brief Create and initialize fixed logdog cyclic object
     */
    private void initializeLogDogCyclic() {
        if (!isUnitTest()) {
            mFixedLogCyclic = FixedLogdogCyclic.getInstance(sFunctionId);
            mFixedLogCyclic.initialize();
        }
    }

    /**
     * @brief Function to get the system property value
     * @return int: System property value
     */
    public static int getPropertyValue() {
        int sLogPropertyValue;
        try {
            Class property = Class.forName(CLASS_SYSTEM_PROPERTY);
            Method method = property.getDeclaredMethod(GET, String.class);
            sLogPropertyValue = Integer.parseInt((String) method.invoke(null,
                    PROPERTY_LOG_TYPE));
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException
                | InvocationTargetException | NumberFormatException e) {
            sLogPropertyValue = LogType.LOGDOG;
            TraceLog.log(Log.INFO, "Exception", "" + e);
        }

        return sLogPropertyValue;
    }

    /**
     * @brief Function to log the message
     * @param logHeaderId : log id
     * @param params : To display the message content in log
     * @param logCatMessage : To display the message content in logcat
     */
    public static void logParams(int logHeaderId, String params, String logCatMessage) {
        if (isUnitTest()) {
            return;
        }
        Log.i(LOGCAT, "Log Id:" + logHeaderId + " ,[" + logCatMessage + "] Params: " + params);
    }

    /**
     * LogType Id.
     */
    public @interface LogType {
        int LOGDOG = 0;
        int LOGCAT = 1;
        int BOTH = 2;
    }

    /**
     * @brief Function to check unit test
     * @return boolean : unit test
     */
    public static boolean isUnitTest() {
        if (sIsProduction == false) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            List<StackTraceElement> list = Arrays.asList(stackTrace);
            for (StackTraceElement element : list) {
                if (element.getClassName().startsWith("org.junit.")) {
                    sIsProduction = false;
                    break;
                } else {
                    sIsProduction = true;
                }
            }
        }
        return !sIsProduction;
    }
}
