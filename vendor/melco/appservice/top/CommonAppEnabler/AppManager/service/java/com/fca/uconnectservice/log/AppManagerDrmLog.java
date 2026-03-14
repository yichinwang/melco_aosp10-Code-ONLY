/*
* COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
* ALL RIGHTS RESERVED
*/

package com.fca.uconnectservice.log;

import static com.fca.uconnectservice.log.Const.DELIMITER_NOT_EQUAL;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_128_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_16_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_256_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_512_CHARS;
import static com.fca.uconnectservice.log.Const.TAG_SIZE_64_CHARS;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeDecInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeHexInt;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.DisplayTypeString;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.LogFormat;

import java.util.Arrays;
import java.util.List;

public final class AppManagerDrmLog {

    public static final int FUNC_ID = 2000038;

    // Exceptions
    private static final String EXCEPTION_PREFIX = "Exception: ";
    private static final int EXCEPTION_OFFSET = 0;
    public static final int LOG_ID_EXCEPTION_JSON = EXCEPTION_OFFSET + 1;

    // DRMProperties
    private static final String DRMPROPS_PREFIX = "DRM Properties: ";
    private static final int DRMPROPS_OFFSET = 10;
    public static final int LOG_ID_DRMPROPS_INVALID_RAW_DATA = DRMPROPS_OFFSET + 1;
    public static final int LOG_ID_DRMPROPS_INVALID_APPTYPE = DRMPROPS_OFFSET + 2;
    public static final int LOG_ID_DRMPROPS_PARSED = DRMPROPS_OFFSET + 3;
    public static final int LOG_ID_DRMPROPS_GET_APPSDRM_GRANDINFO_NOT_FOUND = DRMPROPS_OFFSET + 4;
    public static final int LOG_ID_DRMPROPS_GET_APPSDRM_GRANDINFO_BAD_ARG = DRMPROPS_OFFSET + 5;
    public static final int LOG_ID_DRMPROPS_PARSE_PROPERTIES_ERROR = DRMPROPS_OFFSET + 6;
    public static final int LOG_ID_DRMPROPS_LOADING_ERROR = DRMPROPS_OFFSET + 7;

    // DRM
    private static final String DRM_PREFIX = "DRM: ";
    private static final int DRM_OFFSET = 40;
    public static final int LOG_ID_DRM_RESTORE_DRMPROPERTIES_JAR = DRM_OFFSET + 1;
    public static final int LOG_ID_DRM_PROPS_HASH_MISMATCH = DRM_OFFSET + 2;
    public static final int LOG_ID_DRM_RESTORE_DRMPROPERTIES = DRM_OFFSET + 3;
    public static final int LOG_ID_DRM_DELETE_DRMFILE = DRM_OFFSET + 4;
    public static final int LOG_ID_DRM_RECOVERY_DEFAULT_DRMFILE = DRM_OFFSET + 5;
    public static final int LOG_ID_DRM_PROCESS_NEW_DRMFILE_NOT_FOUND = DRM_OFFSET + 6;
    public static final int LOG_ID_DRM_PROCESS_NEW_DRMFILE_NULL = DRM_OFFSET + 7;
    public static final int LOG_ID_DRM_PROCESS_NEW_DRMFILE_NOT_SIGNED = DRM_OFFSET + 8;
    public static final int LOG_ID_DRM_PROCESS_NEW_DRMFILE_ERROR = DRM_OFFSET + 9;
    public static final int LOG_ID_DRM_PROPS_HASH_SAVED = DRM_OFFSET + 10;
    public static final int LOG_ID_DRM_BACKUP_CREATE_ERROR = DRM_OFFSET + 11;
    public static final int LOG_ID_DRM_NOT_SAVED = DRM_OFFSET + 12;
    public static final int LOG_ID_DRM_TEMP_FILE_NOT_DELETED = DRM_OFFSET + 13;
    public static final int LOG_ID_DRM_FILE_COPIED = DRM_OFFSET + 14;
    public static final int LOG_ID_DRM_FILE_COPY_PROCESS_FAILED = DRM_OFFSET + 15;
    public static final int LOG_ID_DRM_CHECK_EMPTY_PACKAGE_NAME = DRM_OFFSET + 16;
    public static final int LOG_ID_DRM_CHECK_DRM = DRM_OFFSET + 17;
    public static final int LOG_ID_DRM_CHECK_DRM_PKG_NOT_FOUND = DRM_OFFSET + 18;
    public static final int LOG_ID_DRM_CHECK_DRM_NOT_FOUND = DRM_OFFSET + 19;
    public static final int LOG_ID_DRM_CHECK_DRM_NOT_FOUND_IN_GRANDLIST = DRM_OFFSET + 20;
    public static final int LOG_ID_DRM_REGISTRATION_EXEMPT_NEED_VERIFICATION = DRM_OFFSET + 21;
    public static final int LOG_ID_DRM_REGISTRATION_STAGE_NOT_REGISTERED = DRM_OFFSET + 22;
    public static final int LOG_ID_DRM_REGISTRATION_STAGE_BASIC_STAGE_1 = DRM_OFFSET + 23;
    public static final int LOG_ID_DRM_REGISTRATION_STAGE_FULL_STAGE_2 = DRM_OFFSET + 24;
    public static final int LOG_ID_DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3 = DRM_OFFSET + 25;
    public static final int LOG_ID_DRM_REGISTRATION_STAGE_INVALID_VALUE = DRM_OFFSET + 26;
    public static final int LOG_ID_DRM_REGISTRATION_EXEMPT_SUCCESS = DRM_OFFSET + 27;
    public static final int LOG_ID_DRM_CHECK_DRM_EXPIRY = DRM_OFFSET + 28;
    public static final int LOG_ID_DRM_CHECK_DRM_RSTEXEMPT_NOT_FOUND = DRM_OFFSET + 29;
    public static final int LOG_ID_DRM_GET_RAW = DRM_OFFSET + 30;
    public static final int LOG_ID_DRM_LOG_RAW_PROPS = DRM_OFFSET + 31;

    // DRM Get request
    private static final String DRM_GET_PREFIX = "DRM(Get): ";
    private static final int DRM_GET_OFFSET = 100;
    public static final int LOG_ID_DRM_GET_INTENT = DRM_GET_OFFSET + 1;
    public static final int LOG_ID_DRM_GET_MULTIPLE = DRM_GET_OFFSET + 2;
    public static final int LOG_ID_DRM_GET_RESTORING = DRM_GET_OFFSET + 3;
    public static final int LOG_ID_DRM_GET_NO_DRM = DRM_GET_OFFSET + 4;
    public static final int LOG_ID_DRM_GET_SINGLE = DRM_GET_OFFSET + 5;
    public static final int LOG_ID_DRM_GET_ANSWER = DRM_GET_OFFSET + 6;

    // DRM Verify request
    private static final String DRM_VERIFY_PREFIX = "DRM(Verify): ";
    private static final int DRM_VERIFY_OFFSET = 110;
    public static final int LOG_ID_DRM_VERIFY_INTENT = DRM_VERIFY_OFFSET + 1;
    public static final int LOG_ID_DRM_VERIFY_ANSWER = DRM_VERIFY_OFFSET + 2;

    // DRM New request
    private static final String DRM_NEW_PREFIX = "DRM(New): ";
    private static final int DRM_NEW_OFFSET = 120;
    public static final int LOG_ID_DRM_NEW_INTENT = DRM_NEW_OFFSET + 1;
    public static final int LOG_ID_DRM_NEW_BAD_ARG = DRM_NEW_OFFSET + 2;
    public static final int LOG_ID_DRM_NEW_COPY_FAILED = DRM_NEW_OFFSET + 3;
    public static final int LOG_ID_DRM_NEW_JAR_NOT_DELETED = DRM_NEW_OFFSET + 4;
    public static final int LOG_ID_DRM_NEW_ANSWER = DRM_NEW_OFFSET + 5;


    public final static List<LogFormat> logMessageFormats = Arrays.asList(
        // Exceptions
        new LogFormat(LOG_ID_EXCEPTION_JSON, EXCEPTION_PREFIX +
                "JSONException occured, message: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "message"))),

        // DRMProperties
        new LogFormat(LOG_ID_DRMPROPS_INVALID_RAW_DATA, DRMPROPS_PREFIX +
                "Cannot create DRMProperties. Raw data are null or invalid"),
        new LogFormat(LOG_ID_DRMPROPS_INVALID_APPTYPE, DRMPROPS_PREFIX +
                "Cannot parse DRMProperties. App type is invalid"),
        new LogFormat(LOG_ID_DRMPROPS_PARSED, DRMPROPS_PREFIX +
                "Parsed: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_512_CHARS, "drm"))),
        new LogFormat(LOG_ID_DRMPROPS_GET_APPSDRM_GRANDINFO_NOT_FOUND, DRMPROPS_PREFIX +
                "App's DRM GrandInfo for %s is not found",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "appName"))),
        new LogFormat(LOG_ID_DRMPROPS_GET_APPSDRM_GRANDINFO_BAD_ARG, DRMPROPS_PREFIX +
                "Cannot return DRM GrandInfo for an app. App identifier is null or empty"),
        new LogFormat(LOG_ID_DRMPROPS_PARSE_PROPERTIES_ERROR, DRMPROPS_PREFIX +
                "Error while parsing properties, message: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "message"))),
        new LogFormat(LOG_ID_DRMPROPS_LOADING_ERROR, DRMPROPS_PREFIX +
                "Error while loading properties, message: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_256_CHARS, "message"))),

        // DRM
        new LogFormat(LOG_ID_DRM_RESTORE_DRMPROPERTIES_JAR, DRM_PREFIX +
                "Restoring drm.properties from JAR..."),
        new LogFormat(LOG_ID_DRM_PROPS_HASH_MISMATCH, DRM_PREFIX +
                "drm.properties hash mismatch: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS,
                        "raw" + DELIMITER_NOT_EQUAL + "saved"))),
        new LogFormat(LOG_ID_DRM_RESTORE_DRMPROPERTIES, DRM_PREFIX +
                "Restored with result %d from file %s",
                Arrays.asList(
                        new DisplayTypeDecInt("result"),
                        new DisplayTypeString(TAG_SIZE_64_CHARS, "fileName"))),
        new LogFormat(LOG_ID_DRM_DELETE_DRMFILE, DRM_PREFIX +
                "drm files are deleted"),
        new LogFormat(LOG_ID_DRM_RECOVERY_DEFAULT_DRMFILE, DRM_PREFIX +
                "Recovering drm files..."),
        new LogFormat(LOG_ID_DRM_PROCESS_NEW_DRMFILE_NOT_FOUND, DRM_PREFIX +
                "New drm file is not found"),
        new LogFormat(LOG_ID_DRM_PROCESS_NEW_DRMFILE_NULL, DRM_PREFIX +
                "New drm file is null"),
        new LogFormat(LOG_ID_DRM_PROCESS_NEW_DRMFILE_NOT_SIGNED, DRM_PREFIX +
                "New drm file is not signed"),
        new LogFormat(LOG_ID_DRM_PROCESS_NEW_DRMFILE_ERROR, DRM_PREFIX +
                "Error while reading drm file"),
        new LogFormat(LOG_ID_DRM_PROPS_HASH_SAVED, DRM_PREFIX +
                "drm.properties hash is saved: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, "hash"))),
        new LogFormat(LOG_ID_DRM_BACKUP_CREATE_ERROR, DRM_PREFIX +
                "Backup file is not created"),
        new LogFormat(LOG_ID_DRM_NOT_SAVED, DRM_PREFIX +
                "Drm file is not saved"),
        new LogFormat(LOG_ID_DRM_TEMP_FILE_NOT_DELETED, DRM_PREFIX +
                "Temporary drm file is not deleted"),
        new LogFormat(LOG_ID_DRM_FILE_COPIED, DRM_PREFIX +
                "File is copied: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS * 2, "files"))),
        new LogFormat(LOG_ID_DRM_FILE_COPY_PROCESS_FAILED, DRM_PREFIX +
                "File is not copied: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS * 2, "files"))),
        new LogFormat(LOG_ID_DRM_CHECK_EMPTY_PACKAGE_NAME, DRM_PREFIX +
                "Check failed - applicationId is empty"),
        new LogFormat(LOG_ID_DRM_CHECK_DRM, DRM_PREFIX +
                "Checking applicationId %s...",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "applicationId"))),
        new LogFormat(LOG_ID_DRM_CHECK_DRM_PKG_NOT_FOUND, DRM_PREFIX +
                "Check failed - package %s is not installed",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "applicationId"))),
        new LogFormat(LOG_ID_DRM_CHECK_DRM_NOT_FOUND, DRM_PREFIX +
                "Check failed - drm are not found"),
        new LogFormat(LOG_ID_DRM_CHECK_DRM_NOT_FOUND_IN_GRANDLIST, DRM_PREFIX +
                "Check failed - package is not found in grandlist"),
        new LogFormat(LOG_ID_DRM_REGISTRATION_EXEMPT_NEED_VERIFICATION, DRM_PREFIX +
                "RegistrationExempt - application needs stage verification"),
        new LogFormat(LOG_ID_DRM_REGISTRATION_STAGE_NOT_REGISTERED, DRM_PREFIX +
                "Registration stage - application is not registered"),
        new LogFormat(LOG_ID_DRM_REGISTRATION_STAGE_BASIC_STAGE_1, DRM_PREFIX +
                "Registration stage - application has basic stage"),
        new LogFormat(LOG_ID_DRM_REGISTRATION_STAGE_FULL_STAGE_2, DRM_PREFIX +
                "Registration stage - application has full stage"),
        new LogFormat(LOG_ID_DRM_REGISTRATION_STAGE_COMPLETED_STAGE_3, DRM_PREFIX +
                "Registration stage - application has completed stage"),
        new LogFormat(LOG_ID_DRM_REGISTRATION_STAGE_INVALID_VALUE, DRM_PREFIX +
                "Registration stage - unsupported value %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_16_CHARS, "stage"))),
        new LogFormat(LOG_ID_DRM_REGISTRATION_EXEMPT_SUCCESS, DRM_PREFIX +
                "RegistrationExempt - application doesn't need stage verification"),
        new LogFormat(LOG_ID_DRM_CHECK_DRM_EXPIRY, DRM_PREFIX +
                "Drm expiry"),
        new LogFormat(LOG_ID_DRM_CHECK_DRM_RSTEXEMPT_NOT_FOUND, DRM_PREFIX +
                "No rstExempt in drm file"),
        new LogFormat(LOG_ID_DRM_GET_RAW, DRM_PREFIX +
                "Getting raw DRM from %s...",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_64_CHARS, "fileName"))),
        new LogFormat(LOG_ID_DRM_LOG_RAW_PROPS, DRM_PREFIX +
                "raw: %s",
                Arrays.asList(new DisplayTypeString(TAG_SIZE_128_CHARS, "raw"))),

        // DRM Get request
        new LogFormat(LOG_ID_DRM_GET_INTENT, DRM_GET_PREFIX +
                "Get request is received: %x",
                Arrays.asList(new DisplayTypeHexInt("requestCode"))),
        new LogFormat(LOG_ID_DRM_GET_MULTIPLE, DRM_GET_PREFIX +
                "Get all info"),
        new LogFormat(LOG_ID_DRM_GET_RESTORING, DRM_GET_PREFIX +
                "Hash are different. Restoring..."),
        new LogFormat(LOG_ID_DRM_GET_NO_DRM, DRM_GET_PREFIX +
                "Get request: No drm"),
        new LogFormat(LOG_ID_DRM_GET_SINGLE, DRM_GET_PREFIX +
                "Get single package info"),
        new LogFormat(LOG_ID_DRM_GET_ANSWER, DRM_GET_PREFIX +
                "Get request is answered"),

        // DRM Verify request
        new LogFormat(LOG_ID_DRM_VERIFY_INTENT, DRM_VERIFY_PREFIX +
                "Verify request is received: %x",
                Arrays.asList(new DisplayTypeHexInt("requestCode"))),
        new LogFormat(LOG_ID_DRM_VERIFY_ANSWER, DRM_VERIFY_PREFIX +
                "Verify request is answered"),

        // DRM New request
        new LogFormat(LOG_ID_DRM_NEW_INTENT, DRM_NEW_PREFIX +
                "New request is received: %x",
                Arrays.asList(new DisplayTypeHexInt("requestCode"))),
        new LogFormat(LOG_ID_DRM_NEW_BAD_ARG, DRM_NEW_PREFIX +
                "New request failed: bad arg: new drm URI"),
        new LogFormat(LOG_ID_DRM_NEW_COPY_FAILED, DRM_NEW_PREFIX +
                "New request failed: cannot copy jar"),
        new LogFormat(LOG_ID_DRM_NEW_JAR_NOT_DELETED, DRM_NEW_PREFIX +
                "New request: cannot delete jar"),
        new LogFormat(LOG_ID_DRM_NEW_ANSWER, DRM_NEW_PREFIX +
                "New request is answered")
        );
}
