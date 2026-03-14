/*
* COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.fca.uconnectservice.log;

import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_128_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_24_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_256_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_32_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_512_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_64_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_8_CHARS;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeFloat;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class AppManagerInstallerLog {

    public static final int FUNC_ID = 2000039;

    /**
     * Size of a string with the following template:
     * <p> "packageName + :: + exceptionSource"
     */
    private static final int EXCEPTION_STRING_SIZE =
            TAG_SIZE_128_CHARS + DELIMITER_TWO_COLONS.length() + TAG_SIZE_256_CHARS;

    /**
     * Size of a string with the following template:
     * <p> "packageInstallerExtraStatusToString + :: + packageName"
     */
    private static final int UNINSTALL_FINISH_STRING_SIZE =
            TAG_SIZE_32_CHARS + DELIMITER_TWO_COLONS.length() + TAG_SIZE_128_CHARS;

    private static final List<DisplayType> EXCEPTION_DISPLAY_TYPES =
            Arrays.asList(
                    new DisplayTypeDecInt("sessionId"),
                    new DisplayTypeString(EXCEPTION_STRING_SIZE,
                            "package" + DELIMITER_TWO_COLONS + "source"));

    // Exceptions
    private static final String EXCEPTION_PREFIX = "Exception: ";
    private static final int EXCEPTION_OFFSET = 0;
    public static final int LOG_ID_EXCEPTION_IO = EXCEPTION_OFFSET + 1;
    public static final int LOG_ID_EXCEPTION_FILE_NOT_FOUND = EXCEPTION_OFFSET + 2;
    public static final int LOG_ID_EXCEPTION_SECURITY = EXCEPTION_OFFSET + 3;
    public static final int LOG_ID_EXCEPTION_ILLEGAL_ARGUMENT = EXCEPTION_OFFSET + 4;
    public static final int LOG_ID_EXCEPTION_NO_SUCH_ALGORITHM = EXCEPTION_OFFSET + 5;
    public static final int LOG_ID_EXCEPTION_INTERRUPTED = EXCEPTION_OFFSET + 6;
    public static final int LOG_ID_EXCEPTION_MALFORMED_MIME_TYPE = EXCEPTION_OFFSET + 7;
    public static final int LOG_ID_EXCEPTION_JSON = EXCEPTION_OFFSET + 8;
    public static final int LOG_ID_INSTALL_APP_EXCEPTION_INTERRUPTED = EXCEPTION_OFFSET + 9;

    // Install
    private static final String INSTALL_PREFIX = "Install: ";
    private static final int INSTALL_OFFSET = 50;
    public static final int LOG_ID_INSTALL_INTENT_CLIPDATA = INSTALL_OFFSET + 1;
    public static final int LOG_ID_INSTALL_INTENT_URI = INSTALL_OFFSET + 2;
    public static final int LOG_ID_INSTALL_INTENT_ERROR = INSTALL_OFFSET + 3;
    public static final int LOG_ID_INSTALL_URI = INSTALL_OFFSET + 4;
    public static final int LOG_ID_INSTALL_EMPTY_URI = INSTALL_OFFSET + 5;
    public static final int LOG_ID_INSTALL_TEMP_FILE_DELETED = INSTALL_OFFSET + 6;
    public static final int LOG_ID_INSTALL_TEMP_FILE_CREATED = INSTALL_OFFSET + 7;
    public static final int LOG_ID_INSTALL_TEMP_FILE_REWROTE = INSTALL_OFFSET + 8;
    public static final int LOG_ID_INSTALL_TEMP_FILE_NOT_DELETED = INSTALL_OFFSET + 9;
    public static final int LOG_ID_INSTALL_SESSION_CREATED = INSTALL_OFFSET + 10;
    public static final int LOG_ID_INSTALL_SESSION_CLOSED = INSTALL_OFFSET + 11;
    public static final int LOG_ID_INSTALL_SESSION_ABANDONED = INSTALL_OFFSET + 12;
    public static final int LOG_ID_INSTALL_SESSION_ABANDON_FAILED = INSTALL_OFFSET + 13;
    public static final int LOG_ID_INSTALL_COPING_COMPLETE = INSTALL_OFFSET + 14;
    public static final int LOG_ID_INSTALL_FSYNC_COMPLETE = INSTALL_OFFSET + 15;
    public static final int LOG_ID_INSTALL_COMMITED = INSTALL_OFFSET + 16;
    public static final int LOG_ID_INSTALL_FINISH = INSTALL_OFFSET + 17;
    public static final int LOG_ID_INSTALL_APK_NOT_FOUND = INSTALL_OFFSET + 18;
    public static final int LOG_ID_INSTALL_ADD_PERMISSION = INSTALL_OFFSET + 19;

    // Session (sessions of PackageManager in AnsweringMachine)
    private static final String SESSION_PREFIX = "Session: ";
    private static final int SESSION_OFFSET = 100;
    public static final int LOG_ID_SESSION_ADDED = SESSION_OFFSET + 1;
    public static final int LOG_ID_SESSION_SUCCESS = SESSION_OFFSET + 2;
    public static final int LOG_ID_SESSION_UNSUCCESS = SESSION_OFFSET + 3;
    public static final int LOG_ID_SESSION_PROGRESS = SESSION_OFFSET + 4;

    // Uninstall
    private static final String UNINSTALL_PREFIX = "Uninstall: ";
    private static final int UNINSTALL_OFFSET = 150;
    public static final int LOG_ID_UNINSTALL_INTENT = UNINSTALL_OFFSET + 1;
    public static final int LOG_ID_UNINSTALL_INTENT_CLIPDATA = UNINSTALL_OFFSET + 2;
    public static final int LOG_ID_UNINSTALL_INTENT_EXTRAS = UNINSTALL_OFFSET + 3;
    public static final int LOG_ID_UNINSTALL_INTENT_ERROR = UNINSTALL_OFFSET + 4;
    public static final int LOG_ID_UNINSTALL_START = UNINSTALL_OFFSET + 5;
    public static final int LOG_ID_UNINSTALL_FINISHED = UNINSTALL_OFFSET + 6;

    // IC (Install Conditions)
    private static final String FAILED_IC_FORMAT = "Failed: %s";
    private static final String FAILED_IC_ARGS_HINT = "[!:]condition:actual:expected";

    private static final String IC_PREFIX = "IC: ";
    private static final int IC_OFFSET = 200;
    public static final String IC_FAILED_DELIMITER = ":";
    public static final int LOG_ID_IC_CAN_ARCHITECTURE = IC_OFFSET + 1;
    public static final int LOG_ID_IC_CHECK_RESULT = IC_OFFSET + 2;
    public static final int LOG_ID_IC_ZERO_LENGTH_ATTRIBUTES = IC_OFFSET + 3;
    public static final int LOG_ID_IC_FAILED_LID_32 = IC_OFFSET + 4;
    public static final int LOG_ID_IC_FAILED_LID_64 = IC_OFFSET + 5;
    public static final int LOG_ID_IC_FAILED_LID_128 = IC_OFFSET + 6;
    public static final int LOG_ID_IC_FAILED_LID_256 = IC_OFFSET + 7;
    public static final int LOG_ID_IC_FAILED_LID_512 = IC_OFFSET + 8;
    public static final int LOG_ID_IC_FAILED_TBM = IC_OFFSET + 9;

    public final static List<LogFormat> logMessageFormats = Arrays.asList(
        // Exceptions
        new LogFormat(LOG_ID_EXCEPTION_IO, EXCEPTION_PREFIX +
                "IOException: %d, %s",
                EXCEPTION_DISPLAY_TYPES),
        new LogFormat(LOG_ID_EXCEPTION_FILE_NOT_FOUND, EXCEPTION_PREFIX +
                "FileNotFoundException occured in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "method"))),
        new LogFormat(LOG_ID_EXCEPTION_SECURITY, EXCEPTION_PREFIX +
                "SecurityException: %d, %s",
                EXCEPTION_DISPLAY_TYPES),
        new LogFormat(LOG_ID_EXCEPTION_ILLEGAL_ARGUMENT, EXCEPTION_PREFIX +
                "IllegalArgumentException: %d, %s",
                EXCEPTION_DISPLAY_TYPES),
        new LogFormat(LOG_ID_EXCEPTION_NO_SUCH_ALGORITHM, EXCEPTION_PREFIX +
                "NoSuchAlgorithmException: %d, %s",
                EXCEPTION_DISPLAY_TYPES),
        new LogFormat(LOG_ID_EXCEPTION_INTERRUPTED, EXCEPTION_PREFIX +
                "InterruptedException occured in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "method"))),
        new LogFormat(LOG_ID_EXCEPTION_MALFORMED_MIME_TYPE, EXCEPTION_PREFIX +
                "MalformedMimeTypeException occured in %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "method"))),
        new LogFormat(LOG_ID_EXCEPTION_JSON, EXCEPTION_PREFIX +
                "JSONException occured, message: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "message"))),
        new LogFormat(LOG_ID_INSTALL_APP_EXCEPTION_INTERRUPTED, EXCEPTION_PREFIX +
                "installApp: InterruptedException: %d, %s",
                EXCEPTION_DISPLAY_TYPES),

        // Install
        new LogFormat(LOG_ID_INSTALL_INTENT_CLIPDATA, INSTALL_PREFIX +
                "Intent with clipdata is received: %x",
                Arrays.asList(new DisplayTypeHexInt("AppManager.EXTRA_REQUEST_CODE"))),
        new LogFormat(LOG_ID_INSTALL_INTENT_URI, INSTALL_PREFIX +
                "Intent with uri is received: %x",
                Arrays.asList(new DisplayTypeHexInt("AppManager.EXTRA_REQUEST_CODE"))),
        new LogFormat(LOG_ID_INSTALL_INTENT_ERROR, INSTALL_PREFIX +
                "Intent is processed unsuccessfully - bad input"),
        new LogFormat(LOG_ID_INSTALL_EMPTY_URI, INSTALL_PREFIX +
                "Installing is unsuccessful - URI is empty or null"),
        new LogFormat(LOG_ID_INSTALL_URI, INSTALL_PREFIX +
                "Installing URI %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "uri"))),
        new LogFormat(LOG_ID_INSTALL_TEMP_FILE_CREATED, INSTALL_PREFIX +
                "Temporary file is created"),
        new LogFormat(LOG_ID_INSTALL_TEMP_FILE_REWROTE, INSTALL_PREFIX +
                "Temporary file is rewritten"),
        new LogFormat(LOG_ID_INSTALL_TEMP_FILE_DELETED, INSTALL_PREFIX +
                "Temporary file is deleted"),
        new LogFormat(LOG_ID_INSTALL_TEMP_FILE_NOT_DELETED, INSTALL_PREFIX +
                "Temporary file is not deleted"),
        new LogFormat(LOG_ID_INSTALL_SESSION_CREATED, INSTALL_PREFIX +
                "Session created: %d, %s",
                Arrays.asList(
                        new DisplayTypeDecInt("sessionId"),
                        new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_INSTALL_SESSION_CLOSED, INSTALL_PREFIX +
                "Session closed: %d",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_INSTALL_SESSION_ABANDONED, INSTALL_PREFIX +
                "Session abandoned: %d",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_INSTALL_SESSION_ABANDON_FAILED, INSTALL_PREFIX +
                "Session abandon failure: SecurityException: %d",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_INSTALL_COPING_COMPLETE, INSTALL_PREFIX +
                "Copying completed: %d",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_INSTALL_FSYNC_COMPLETE, INSTALL_PREFIX +
                "fsync completed: %d",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_INSTALL_COMMITED, INSTALL_PREFIX +
                "Commiting completed: %d",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_INSTALL_FINISH, INSTALL_PREFIX +
                "Installation finished: %d, %s",
                Arrays.asList(
                        new DisplayTypeDecInt("sessionId"),
                        new DisplayTypeString(TAG_SIZE_32_CHARS, "status"))),
        new LogFormat(LOG_ID_INSTALL_APK_NOT_FOUND, INSTALL_PREFIX +
                "APK of package %s is not found or permissions are not required",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_INSTALL_ADD_PERMISSION, INSTALL_PREFIX +
                "Permission is added: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "permission"))),

        // Session
        new LogFormat(LOG_ID_SESSION_ADDED, SESSION_PREFIX +
                "%d is added",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_SESSION_SUCCESS, SESSION_PREFIX +
                "%d is finished",
                Arrays.asList(new DisplayTypeDecInt("sessionId"))),
        new LogFormat(LOG_ID_SESSION_UNSUCCESS, SESSION_PREFIX +
                "%d is finished unsuccessfully with result %s",
                Arrays.asList(
                        new DisplayTypeDecInt("sessionId"),
                        new DisplayTypeString(TAG_SIZE_32_CHARS, "result"))),
        new LogFormat(LOG_ID_SESSION_PROGRESS, SESSION_PREFIX +
                "%d, progress %f, state %s",
                Arrays.asList(
                        new DisplayTypeDecInt("sessionId"),
                        new DisplayTypeFloat("progress"),
                        new DisplayTypeString(TAG_SIZE_24_CHARS, "AppManager.EXTRA_STATE"))),

        // Uninstaller
        new LogFormat(LOG_ID_UNINSTALL_INTENT, UNINSTALL_PREFIX +
                "Intent is received: %x",
                Arrays.asList(new DisplayTypeHexInt("requestCode"))),
        new LogFormat(LOG_ID_UNINSTALL_INTENT_CLIPDATA, UNINSTALL_PREFIX +
                "Uninstalling from clipdata"),
        new LogFormat(LOG_ID_UNINSTALL_INTENT_EXTRAS, UNINSTALL_PREFIX +
                "Uninstalling from extras"),
        new LogFormat(LOG_ID_UNINSTALL_INTENT_ERROR, UNINSTALL_PREFIX +
                "Intent is processed unsuccessfully - bad input"),
        new LogFormat(LOG_ID_UNINSTALL_START, UNINSTALL_PREFIX +
                "Uninstalling package %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "packageName"))),
        new LogFormat(LOG_ID_UNINSTALL_FINISHED, UNINSTALL_PREFIX +
                "Uninstallation finished: %s",
                Arrays.asList(new DisplayTypeString(UNINSTALL_FINISH_STRING_SIZE, "result"))),

        // IC
        new LogFormat(LOG_ID_IC_CAN_ARCHITECTURE, IC_PREFIX +
                "Detected CAN architecture: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_8_CHARS, "canArchi"))),
        new LogFormat(LOG_ID_IC_CHECK_RESULT, IC_PREFIX +
                "Check result: %d",
                Arrays.asList(new DisplayTypeDecInt("result"))),
        new LogFormat(LOG_ID_IC_ZERO_LENGTH_ATTRIBUTES, IC_PREFIX +
                "Failed. Attributes field is empty."),
        new LogFormat(LOG_ID_IC_FAILED_LID_32, IC_PREFIX +
                FAILED_IC_FORMAT,
                Arrays.asList(new DisplayTypeString(TAG_SIZE_32_CHARS, FAILED_IC_ARGS_HINT))),
        new LogFormat(LOG_ID_IC_FAILED_LID_64, IC_PREFIX +
                FAILED_IC_FORMAT,
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, FAILED_IC_ARGS_HINT))),
        new LogFormat(LOG_ID_IC_FAILED_LID_128, IC_PREFIX +
                FAILED_IC_FORMAT,
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, FAILED_IC_ARGS_HINT))),
        new LogFormat(LOG_ID_IC_FAILED_LID_256, IC_PREFIX +
                FAILED_IC_FORMAT,
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, FAILED_IC_ARGS_HINT))),
        new LogFormat(LOG_ID_IC_FAILED_LID_512, IC_PREFIX +
                FAILED_IC_FORMAT,
                Arrays.asList(new DisplayTypeString(TAG_SIZE_512_CHARS, FAILED_IC_ARGS_HINT))),
        new LogFormat(LOG_ID_IC_FAILED_TBM, IC_PREFIX +
                "Failed: TBM: actual %d != acceptable %d",
                Arrays.asList(
                        new DisplayTypeDecInt("actual"),
                        new DisplayTypeDecInt("acceptable")))
    );
}
