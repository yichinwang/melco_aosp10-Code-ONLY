/**
 * @file        PhoneServiceUtilities.java
 * @brief       This is a class to handle common operations in phone service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Aysha C N
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.common;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Binder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemProperties;
import android.provider.CallLog;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.EmergencyConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceData;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

/**
 * @brief This is a class to handle common operations in phone service.
 */
public class PhoneServiceUtilities {

    /**
     * Korean unicode start value
     */
    private static final int KOREAN_HANGUL_UNICODE_START = 44032;

    /**
     * Korean unicode initial range
     */
    private static final int KOREAN_HANGUL_UNICODE_RANGE = 588;

    /**
     * String constant to represent empty
     */
    private static final String EMPTY_STRING = "";

    /**
     * Integer constant zero.
     */
    private static final int DEFAULT_VALUE = 0;

    /**
     * String constant for string.
     */
    private static final String DEFAULT_STRING = "string";

    /**
     * String constant hmi resources project.
     */
    private static final String STRING_HMI_COMMON_RESOURCE = "hmi.common.resources";

    /**
     * Constant String for Tracelog.
     */
    private static final String LOG_UNHANDLED_TYPE = "Unhandled type";

    /**
     * Variable to store exception text
     */
    private static final String EXCEPTION_TEXT = "Permission required ACCESS_MELCO_PHONE_SERVICE";

    /**
     * Constant String for Tracelog
     */
    private static final String LOG_TYPE = "type = ";

    /**
     * Instance of Log dog
     */
    private static LogUtility sLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);

    /**
     * Variable to store market type.
     */
    private static int sMarketType;

    /**
     * Variable to store Unique Core SWC.
     */
    private static boolean sUniqueSwc;

    /**
     * Variable to store country code.
     */
    private static int sCountryCode;

    /**
     * Variable to store Alexa App installed status.
     */
    private static boolean sIsAlexaInstalled = false;

    /**
     * Variable to store the product enabled status.
     */
    private static boolean sProductEnabledStatus = false;

    /**
     * the hashmap contain special characters such as Turkish İ which cannot be normalized with library
     */
    private static final HashMap<String, String> INTERNATIONAL_CHAR_HASHMAP = new HashMap<String, String>() {{
            put("Æ", "A");
            put("æ", "A");
            put("Ğ", "G");
            put("İ", "I");
            put("Ì", "I");
            put("Í", "I");
            put("Î", "I");
            put("Ï", "I");
            put("ı", "I");
            put("Ø", "O");
            put("ø", "O");
            put("Œ", "O");
            put("œ", "O");
            put("Ş", "S");
            put("ş", "S");
            put("ß", "S");
        }
    };

    /**
     * Application context instance
     */
    private final Context mContext;

    /**
     * Handler instance to handle broadcast messages
     */
    private PhoneServiceUtilitiesEventHandler mPhoneServiceUtilitiesEventHandler;

    /**
     * Constructor of PhoneServiceUtilities.
     */
    public PhoneServiceUtilities(Context context) {
        mPhoneServiceUtilitiesEventHandler = new PhoneServiceUtilitiesEventHandler(this);
        mContext = context;
    }

    /**
     * @brief To send broadcast intent to phone hmi.
     * @param implicitIntent : object of Intent
     * @param bundle : object of Bundle
     */
    public synchronized void sendIntentToHmi(Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();

        HashMap<String, PhoneServiceData> hashMap = new HashMap<>();
        PhoneServiceData phoneData = new PhoneServiceData();
        phoneData.setSendIntentToHmi(implicitIntent, bundle);
        hashMap.put(PhoneServiceConstants.KEY_SEND_INTENT_TO_HMI_DATA, phoneData);
        mPhoneServiceUtilitiesEventHandler.sendMessage(mPhoneServiceUtilitiesEventHandler
                .obtainMessage(PhoneServiceConstants.PhoneHmiNotificationHandlerIndices
                                .POPUP_SEND_INTENT_TO_HMI, hashMap));
        TraceLog.exitLog();
    }

    /**
     * @brief To send broadcast intent to phone hmi.
     * @param implicitIntent : object of Intent
     * @param bundle : object of Bundle
     */
    public void handleSendIntentToHmi(Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();

        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = mContext.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneConstants.PopupFlags.FLAG_ZERO);

        if (resolveInfoList == null || resolveInfoList.size() != PhoneConstants.PopupFlags
                .FLAG_ONE) {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "No Receivers found");
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_PH_SERVICE_UTILITIES_SENT_INTENT_TO_HMI);
        } else {
            sLoggerInstance.info(PhoneServiceLogIds
                    .PS_PHONE_SERVICE_UTL_HANDLE_SEND_INTENT_TO_HMI_ELSE_CASE_TRIGGERED);
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtras(bundle);
                explicitIntent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
                mContext.sendBroadcast(explicitIntent, PhoneServiceConstants
                        .BROADCAST_PERMISSION_PHONE_SERVICE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for protecting personal information
     * @param methodName : Contains method name
     */
    public final void enforcePersonalInfoPermission(String methodName) {
        TraceLog.entryLog();
        if (mContext != null) {
            try {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        " Called from : " + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                                + "; caller PID: "
                                + Binder.getCallingPid());
                sLoggerInstance.warn(PhoneServiceLogIds.PSU_CALL_INFO, " Called from : "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
                mContext.enforceCallingOrSelfPermission(PhoneServiceConstants.ACCESS_MELCO_PHONE_SERVICE,
                        EXCEPTION_TEXT + methodName);
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        " methodName after : " + methodName);
            } catch (SecurityException e) {
                TraceLog.exceptionLog("ACCESS_PHONE_APP PI permission denied", e);
                sLoggerInstance.warn(PhoneServiceLogIds.PSU_ENFORCE_PERMISSION_EXCEPTION,
                        e.getMessage());
                throw e;
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PSU_ENFORCE_PERSONAL_INFO_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to convert the VCByte into int type
     * @param countryCode : represents the VCByte Value;
     * @return int : returns the value as int.
     */
    public static int getByteConversion(VCByte countryCode) {
        TraceLog.entryLog();
        sCountryCode = PhoneServiceConstants.DEFAULT_VALUE;
        if (countryCode != null) {
            sCountryCode = countryCode.value & PhoneServiceConstants.UNSIGNED_CONVERTER_CONSTANT;
        }
        sLoggerInstance.info(PhoneServiceLogIds.PS_PH_SRV_UTILITIES_VC_BYTE_TO_INT,
                sCountryCode);
        TraceLog.exitLog();
        return sCountryCode;
    }

    /**
     * @brief Method to set market area.
     * @param marketArea : represents the market area;
     */
    public static void setMarketArea(int marketArea) {
        TraceLog.entryLog();
        sMarketType = marketArea;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set uniqueCore Steering Wheel.
     * @param uniqueCoreSwc : represents the uniqueCore Steering Wheel;
     */
    public static void setUniqueCoreSteeringWheel(boolean uniqueCoreSwc) {
        TraceLog.entryLog();
        sUniqueSwc = uniqueCoreSwc;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceUtilities uniqueSwc :"
                + sUniqueSwc);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UTILITIES_SET_UNIQUE_SWC,
                sUniqueSwc);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get market area.
     * @return int : market type
     */
    public static int getMarketArea() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceUtilities marketType :"
                + sMarketType);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UTILITIES_GET_MARKET_AREA,
                sMarketType);
        TraceLog.exitLog();
        return sMarketType;
    }

    /**
     * @brief Method to get  country code.
     * @return int : country code.
     */
    public static int getCountryCode() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneServiceUtilities countryCode :"
                + sCountryCode);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UTILITIES_GET_COUNTRY_CODE,
                sCountryCode);
        TraceLog.exitLog();
        return sCountryCode;
    }

    /**
     * @brief Method to check if alpha numeric characters present in the given string
     * @param characterSequences : represents the string data .
     * @return boolean : returns true if the special character present in the string.
     */
    public static boolean checkAlphaNumericCharacters(String characterSequences) {
        boolean isAlphaNumeric = false;
        if (characterSequences != null && !characterSequences.isEmpty()) {
            isAlphaNumeric = characterSequences.matches(PhoneServiceConstants.ALPHA_NUMERIC_CONSTANT);
        }
        return isAlphaNumeric;
    }

    /**
     * @brief Method to check if alpha numeric characters present in the given string for APAC market
     * @param characterSequences : represents the string data .
     * @return boolean : returns true if the special character present in the string.
     */
    public static boolean checkApacCharacters(String characterSequences) {
        TraceLog.entryLog();
        boolean isAlphaNumeric = false;
        if (characterSequences != null && !characterSequences.isEmpty()) {
            if (characterSequences.matches(PhoneServiceConstants.ALPHA_NUMERIC_CONSTANT)) {
                isAlphaNumeric = true;
            } else if (hasKoreanSubString(characterSequences) || hasJapaneseSubString(characterSequences)
                || hasChineseSubString(characterSequences)) {
                isAlphaNumeric = true;
            } else {
                //Do nothing.
            }
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "APAC CHARACTER FOUND ? = "
                + isAlphaNumeric);
        sLoggerInstance.info(PhoneServiceLogIds.PHONE_SRV_UTILITIES_IS_APAC_CHARACTERS, isAlphaNumeric);
        TraceLog.exitLog();
        return isAlphaNumeric;
    }

    /**
     * @brief Handler class to handle events from BroadcastReceiver
     */
    private static class PhoneServiceUtilitiesEventHandler extends Handler {

        /**
         * WeakReference for PhoneServiceUtilities instance
         */
        private final WeakReference<PhoneServiceUtilities> mPhoneServiceUtilities;

        /**
         * @brief Constructor
         * @param phoneServiceUtilities : PhoneServiceUtilities instance
         */
        public PhoneServiceUtilitiesEventHandler(PhoneServiceUtilities phoneServiceUtilities) {
            mPhoneServiceUtilities = new WeakReference<>(phoneServiceUtilities);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();

            PhoneServiceUtilities phoneServiceUtilitiesInstance = mPhoneServiceUtilities.get();

            if (phoneServiceUtilitiesInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "PhoneBroadcastReceiver instance is null");
                sLoggerInstance.warn(PhoneServiceLogIds
                        .PSU_HM_PHN_BRDCST_RCVR_HM_PHN_BRDCST_RCVR_INSTNCE_NULL);
                return;
            }

            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_TYPE + type);
            sLoggerInstance.info(PhoneServiceLogIds.PS_PHONE_SERVICE_UTL_HANDLE_MESSAGE_TYPE,
                    type, LOG_TYPE + type);
            HashMap hashMap = (HashMap) msg.obj;
            if (hashMap != null) {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_TYPE
                        + type + ", hashmap = " + hashMap.toString());
                if (type == PhoneServiceConstants.PhoneHmiNotificationHandlerIndices
                        .POPUP_SEND_INTENT_TO_HMI) {
                    PhoneServiceData phoneServiceData = (PhoneServiceData) hashMap.get(
                                PhoneServiceConstants.KEY_SEND_INTENT_TO_HMI_DATA);
                    if (phoneServiceData != null) {
                        phoneServiceUtilitiesInstance.handleSendIntentToHmi(
                                    phoneServiceData.getIntent(), phoneServiceData.getBundle());
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                                    "phoneServiceData is null");
                        sLoggerInstance.warn(PhoneServiceLogIds.PSU_HM_PHN_SRVC_DATA_NULL);
                    }

                } else {
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_UNHANDLED_TYPE);
                    sLoggerInstance.info(PhoneServiceLogIds
                                    .PS_PHONE_SERVICE_UTL_UNHANDLE_MESSAGE_TYPE,
                            LOG_UNHANDLED_TYPE, LOG_UNHANDLED_TYPE);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "hashMap value is null");
                sLoggerInstance.warn(PhoneServiceLogIds.PSU_HM_HASHMAP_VALUE_NULL);
            }

            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to convert call type into Ipc PhoneBrowsingCallList call type.
     * @param callType : represents the  call type.
     * @return int : returns a integer value.
     */
    public static int convertIntoIpcCallType(int callType) {
        TraceLog.entryLog();
        int ipcCallType = PhoneServiceConstants.COUNT_ZERO;
        switch (callType) {
            case CallLog.Calls.INCOMING_TYPE:
                ipcCallType = IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL;
                break;

            case CallLog.Calls.OUTGOING_TYPE:
                ipcCallType = IpcManagerConstants.PhoneBrowsingCallListType.OUT_GOING_CALL;
                break;

            case CallLog.Calls.MISSED_TYPE:
                ipcCallType = IpcManagerConstants.PhoneBrowsingCallListType.MISSED_CALL;
                break;

            default:
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Invalid call type!");
                sLoggerInstance.warn(PhoneServiceLogIds
                        .PHONE_SERVICE_PH_SERVICE_UTILITIES_IPC_CALL_TYPE_INVALID, "Invalid call type!");
                break;
        }
        sLoggerInstance.info(PhoneServiceLogIds
                .PHONE_SERVICE_PH_SERVICE_UTILITIES_IPC_CALL_TYPE, "call type:" + ipcCallType);
        TraceLog.exitLog();
        return ipcCallType;
    }

    /**
     * @brief Method which used to format the contact name according to the market area.
     * @param region : market type.
     * @param contactName : contact name to be formatted according to the market area.
     * @return String : contact name after formatting.
     */
    public static String formatContactNameForRegion(int region, String contactName) {
        TraceLog.entryLog();
        String name = PhoneServiceConstants.EMPTY_STRING;
        if (contactName != null) {
            if (region == PhoneServiceConstants.MARKET_TYPE_APAC) {
                name = contactName.replaceAll(PhoneServiceConstants.REGEX_FORMAT_FOR_WHITESPACE,
                        PhoneServiceConstants.REPLACEMENT_FORMAT_FOR_WHITESPACE);
            } else {
                name = contactName;
            }
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UTIL_FORMAT_CONTACT_NAME_FROM_REGION_NULL,
                    "contactName is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "contact name is null");
        }
        TraceLog.exitLog();
        return name;
    }

    /**
     * @brief Method which used to format the contact display name according to the market area.
     * @param region : Market area
     * @param firstName : First name of contact
     * @param lastName : Last name of contact
     * @return String : contact name after formatting.
     */
    public static String getContactNameForRegion(int region, String firstName, String lastName) {
        TraceLog.entryLog();
        String name = PhoneServiceConstants.EMPTY_CONTACT_NAME;
        if (firstName != null || lastName != null) {
            switch (region) {
                // CACAQ-8937 Confirmation for the Phonebook search result display order in EMEA market
                case PhoneServiceConstants.MARKET_TYPE_NAFTA:
                case PhoneServiceConstants.MARKET_TYPE_LATAM:
                case PhoneServiceConstants.MARKET_TYPE_EMEA:
                    name = ((firstName != null ? firstName : PhoneServiceConstants.STRING_EMPTY)
                            + PhoneServiceConstants.SPACE
                            + (lastName != null ? lastName : PhoneServiceConstants.STRING_EMPTY)).trim();
                    break;
                case PhoneServiceConstants.MARKET_TYPE_APAC:
                    name = ((lastName != null ? lastName : PhoneServiceConstants.STRING_EMPTY)
                            + PhoneServiceConstants.SPACE
                            + (firstName != null ? firstName : PhoneServiceConstants.STRING_EMPTY)).trim();
                    break;
                default:
                    name = ((firstName != null ? firstName : PhoneServiceConstants.STRING_EMPTY)
                            + PhoneServiceConstants.SPACE
                            + (lastName != null ? lastName : PhoneServiceConstants.STRING_EMPTY)).trim();
                    break;
            }
            name = formatContactNameForRegion(region, name);
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UTIL_GET_DISP_NAME_FROM_REGION_NULL,
                    "first name or last name is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "first name or last name is null");
        }
        TraceLog.exitLog();
        return name;
    }

    /**
     * @brief Method to determine confirm whether product enabled or not and write log info if false
     * @param logid : represents the id of log.
     * @param message : message
     * @param logLevel : log type
     */
    public static void logPrivateData(int logid, String message, int logLevel) {
        TraceLog.entryLog();
        //If product enabled status is TRUE, no need to write personal information related logs.
        if (!sProductEnabledStatus) {
            switch (logLevel) {
                case Log.INFO:
                    sLoggerInstance.info(logid, message);
                    break;
                case Log.WARN:
                    sLoggerInstance.warn(logid, message);
                    break;
                default:
                    sLoggerInstance.warn(PhoneServiceLogIds
                            .PS_PH_SERVICE_UTILITIES_LOGIN_PVT_DATA_LOG_NOT_FOUND, "Log not found");
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to determine whether the product build is enabled or not.
     */
    public static void isProductBuildEnabled() {
        TraceLog.entryLog();
        try {
            sProductEnabledStatus = Boolean.parseBoolean(SystemProperties.get("ro.vendor.build.product"));
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "IS_PRODUCT_ENABLED_try:" + sProductEnabledStatus);
            sLoggerInstance.info(PhoneServiceLogIds.IS_PRODUCT_ENABLED,
                    "IS_PRODUCT_ENABLED_try:" + sProductEnabledStatus);
        } catch (IllegalArgumentException exception) {
            TraceLog.exceptionLog(PhoneServiceConstants.TAG, exception);
            sLoggerInstance.error(PhoneServiceLogIds.PRODUCT_ENABLD_EXCEPTION,
                    exception.getMessage());
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "IS_PRODUCT_ENABLED:" + sProductEnabledStatus);
        sLoggerInstance.info(PhoneServiceLogIds.IS_PRODUCT_ENABLED,
                "IS_PRODUCT_ENABLED:" + sProductEnabledStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get current product enabled Status     *
     * @return boolean : Returns product enabled Status
     */
    public static boolean getProductEnabledStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sIsProductEnabled to PHONE-HMI: "
                + sProductEnabledStatus);
        sLoggerInstance.info(PhoneServiceLogIds.PS_GET_PRODUCT_ENABLED_CALLED_FROM_HMI, sProductEnabledStatus);
        TraceLog.exitLog();
        return sProductEnabledStatus;
    }

    /**
     * @brief Method which used to format the contact display name according to the market area.
     * @param firstName : First name of contact
     * @param lastName : Last name of contact
     * @return String : contact name after formatting.
     */
    public static String getContactNameForApacRegionWithSpace(String firstName, String lastName) {
        TraceLog.entryLog();
        String name = PhoneServiceConstants.EMPTY_CONTACT_NAME;
        if (firstName != null || lastName != null) {
            name = ((lastName != null ? lastName : PhoneServiceConstants.STRING_EMPTY)
                    + PhoneServiceConstants.SPACE
                    + (firstName != null ? firstName : PhoneServiceConstants.STRING_EMPTY)).trim();
        } else {
            sLoggerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_UTIL_GET_DISP_NAME_FROM_REGION_NULL,
                    "first name or last name is null");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "first name or last name is null");
        }
        TraceLog.exitLog();
        return name;
    }

    /**
     * @brief : Method to check the display is WL variant
     * @param context : object of context
     * @return true if display is Eight point four
     */
    public static boolean isWlVariant(Context context) {
        TraceLog.entryLog();
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(context);
        boolean isVarient = false;
        if (mScreenResolution != null) {
            int mScreenSize = mScreenResolution.getScreenSize();
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                isVarient = true;
            }
        } else {
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_UTIL_FORMAT_SCREEN_SIZE_NULL);
        }
        TraceLog.exitLog();
        return isVarient;
    }

    /**
     * @brief This method creates the instance for screen resolution
     * @param context : Instance of Context.
     * @return int: Returns the screen size
     */
    public static int getScreenSize(Context context) {
        TraceLog.entryLog();
        ScreenResolution screenResolution = ScreenResolution.getInstance(context);
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (screenResolution != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Screen Resolution is not null");
            screenSize = screenResolution.getScreenSize();
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Screen Resolution is null");
        }
        TraceLog.exitLog();
        return screenSize;
    }

    /**
     * @brief This method checks whether the given string contains Korean characters..
     * @param inputString : input string to parse
     * @return boolean: true if Korean character present else false.
     */
    public static boolean hasKoreanSubString(String inputString) {
        TraceLog.entryLog();
        boolean hasKorean = false;
        if (inputString != null && !inputString.isEmpty()) {
            hasKorean = Pattern.compile("\\p{InHANGUL_JAMO}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_COMPATIBILITY_JAMO}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_JAMO_EXTENDED_A}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_JAMO_EXTENDED_B}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHANGUL_SYLLABLES}").matcher(inputString).find();
        }
        TraceLog.exitLog();
        return hasKorean;
    }

    /**
     * @brief This method checks whether the given string contains Japanese characters.
     * @param inputString : input string to parse
     * @return boolean: true if Japanese character present else false.
     */
    public static boolean hasJapaneseSubString(String inputString) {
        TraceLog.entryLog();
        boolean hasJapanese = false;
        if (inputString != null && !inputString.isEmpty()) {
            hasJapanese = Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHIRAGANA}").matcher(inputString).find()
                    || Pattern.compile("\\p{InKATAKANA}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_A}").matcher(inputString).find()
                    || Pattern.compile("\\p{InHALFWIDTH_AND_FULLWIDTH_FORMS}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_SYMBOLS_AND_PUNCTUATION}").matcher(inputString).find();
        }
        TraceLog.exitLog();
        return hasJapanese;
    }

    /**
     * @brief This method checks whether the given string contains Chinese characters.
     * @param inputString : input string to parse
     * @return boolean: true if Chinese character present else false.
     */
    public static boolean hasChineseSubString(String inputString) {
        TraceLog.entryLog();
        boolean hasChinese = false;
        if (inputString != null && !inputString.isEmpty()) {
            hasChinese = Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_A}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_B}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_C}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_UNIFIED_IDEOGRAPHS_EXTENSION_D}").matcher(inputString).find()
                    || Pattern.compile("\\p{InCJK_SYMBOLS_AND_PUNCTUATION}").matcher(inputString).find();
        }
        TraceLog.exitLog();
        return hasChinese;
    }

    /**
     * @brief This method identifies the country code for APAC market based on input string.
     * @param inputString : input string to parse
     * @return int: Returns the country code.
     */
    public static int getApacCountryForSearchBasedOnText(String inputString) {
        TraceLog.entryLog();
        int countryCode = PhoneServiceConstants.INVALID_COUNTRY_CODE;
        if (inputString != null && !inputString.isEmpty()) {
            if (hasKoreanSubString(inputString)) {
                countryCode = EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA;
            } else if (hasChineseSubString(inputString)) {
                countryCode = EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND;
            } else if (hasJapaneseSubString(inputString)) {
                countryCode = EmergencyConstants.COUNTRY_CODE_JAPAN;
            } else {
                //Do nothing.
            }
        }
        TraceLog.exitLog();
        return countryCode;

    }

    /**
     * @brief This method splits given korean string to its initials.
     * @param koreanText : input korean string to parse
     * @return ArrayList: Returns the list of initials in text.
     */
    public static List<String> getKoreanKeywords(String koreanText) {
        TraceLog.entryLog();
        List<String> stringList = new ArrayList<>();
        if (hasKoreanSubString(koreanText)) {
            for (int i =  PhoneServiceConstants.DEFAULT_INDEX_ZERO; i < koreanText.length(); i++) {
                final String character = koreanText.substring(i, i
                        +  PhoneServiceConstants.DEFAULT_VALUE_ONE);
                final String decomposedCharacters = getInitials(character);
                stringList.add(decomposedCharacters);
            }
        }
        TraceLog.exitLog();
        return stringList;
    }

    /**
     * @brief This method to get Korean initial from a character.
     * @param character : input character to split
     * @return String: Returns Korean initial for character.
     */
    private static String getInitials(final String character) {
        TraceLog.entryLog();
        // the following characters are in the correct (i.e. Unicode) order
        String returnValue;
        final String initials = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"; // list of initials
        int characterValue = character.codePointAt(PhoneServiceConstants.DEFAULT_INDEX_ZERO); // Unicode value
        int hangulUnicodeStartValue = KOREAN_HANGUL_UNICODE_START;
        if (characterValue < hangulUnicodeStartValue) {
            returnValue = character;
        } else {

            int initialIndex = (characterValue - hangulUnicodeStartValue) / KOREAN_HANGUL_UNICODE_RANGE;
            returnValue = initials.substring(initialIndex, initialIndex
                    + PhoneServiceConstants.DEFAULT_VALUE_ONE);
        }
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief This method to get final normalized form of  a character.
     * @param character : input character to normalize
     * @return String: Returns Normalized character.
     */
    public static String getFinalNormalizedCharacter(final String character) {
        TraceLog.entryLog();
        String finalString = character;
        if (INTERNATIONAL_CHAR_HASHMAP.keySet().contains(character)) {
            finalString = INTERNATIONAL_CHAR_HASHMAP.get(character);
        }
        TraceLog.exitLog();
        return finalString;
    }

    /**
     * @brief This method to get log label from infocode.
     * @param infocode : input infocode
     * @return String: Returns Log label for infocode.
     */
    public static String getIpcLogLabelFromInfoCode(final int infocode) {
        String label = PhoneServiceConstants.EMPTY_STRING;
        switch (infocode) {
            case IpcManagerConstants.PhoneInfoCode.INCOMING_CALL:
                label = "Incoming call";
                break;
            case IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL:
                label = "Outgoing call";
                break;
            case IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL:
                label = "Active Call";
                break;
            case IpcManagerConstants.PhoneInfoCode.CALL_ENDED:
                label = "Call Ended";
                break;
            case IpcManagerConstants.PhoneInfoCode.CALL_HELD:
                label = "Call Held";
                break;
            case IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING:
                label = "Multicall 1st Active 2nd Incoming";
                break;
            case IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD:
                label = "Multicall 1st Active 2nd Held";
                break;
            case IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED:
                label = "Multicall 1st Active 2nd Ended";
                break;
            case IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING:
                label = "Multicall 1st Incoming 2nd Outgoing";
                break;
            case IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD:
                label = "Multicall 1st Incoming 2nd Held";
                break;
            case IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD:
                label = "Multicall 1st Outgoing 2nd Held";
                break;
            case IpcManagerConstants.PhoneInfoCode.PHONE_READY:
                label = "Phone Ready";
                break;
            case IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED:
                label = "Phone Disconnected";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE:
                label = " 16 Call Active or Calling WL";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING:
                label = " 16 Call Active or Calling WL Multicall outgoing";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT:
                label = " 15 NO TEXT WL";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL:
                label = " 19 Second Phone Incoming call";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE:
                label = " 15 NO TEXT WL Multicall ignore ";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE:
                label = " 15 NO TEXT WL MultiPhone ignore ";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL:
                label = " 3 Call Active or Calling WL";
                break;
            case PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING:
                label = " 16 Calling ";
                break;
            case IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE:
                label = " CLEAR PHONE ";
                break;

            default:
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                        "getIpcLogLabelFromInfoCode:Invalid Info code");
                break;
        }
        return label;
    }

    /**
     * @brief Function to get vehicle model
     * @return String : Vehicle model
     */
    public static String getVehicleInfo() {
        TraceLog.entryLog();
        String vehicleModel = EMPTY_STRING;
        VCString vehicleModelValue = new VCString();
        int status = VehicleConfigManager.getInstance().getString(PhoneServiceConstants.PROXY_VEHICLE_MODEL,
                vehicleModelValue);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "PhoneExternalInputKeyManager  Error Status" + status);
        sLoggerInstance.info(PhoneServiceLogIds.PS_VEHICLE_CONFIG_MANAGER_ERROR_STATUS, status);
        if (vehicleModelValue.value != null) {
            sLoggerInstance.info(PhoneServiceLogIds.PHONE_VEHICLE_MODEL, vehicleModelValue.value);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "@@Vehicle Model" + vehicleModelValue.value);
            vehicleModel = vehicleModelValue.value;
        } else {
            TraceLog.log(Log.WARN, PhoneServiceConstants.TAG,
                    "getVehicleInfo:vehicleModelValue is null");
        }
        TraceLog.exitLog();
        return vehicleModel;
    }

    /**
     * @brief Method which used to get the string values using HMICommonResources.
     * @param context : Instance of Context.
     * @param resourceName : String value to be obtain through the HMICommonResources.
     * @return String : Processed string if not null.
     */
    @NonNull
    public static String getResourceString(final Context context, final String resourceName) {
        TraceLog.entryLog();
        String output = EMPTY_STRING;
        if (resourceName != null && context != null) {
            int resourceId =  context.getResources().getIdentifier(resourceName, DEFAULT_STRING,
                    STRING_HMI_COMMON_RESOURCE);
            if (resourceId != DEFAULT_VALUE) {
                output = context.getString(resourceId);
            }
        }
        TraceLog.exitLog();
        return output;
    }

    /**
     * @brief Function is used to check vehicle model DT or HDCC.
     * @return Boolean : Returns true if HDCC or DT model.
     */
    public static boolean isDtOrHdccVariant(Context context) {
        TraceLog.entryLog();
        boolean isDtOrHdccModel = false;
        String vehicleModel = PhoneServiceManager.getInstance(context).notifyVehicleInfo();
        sLoggerInstance.info(PhoneServiceLogIds.PS_CSM_DT_HDCC_VARIANT, vehicleModel);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneService unique core value :"
                + sUniqueSwc);
        sLoggerInstance.info(PhoneServiceLogIds.PSU_UNIQUE_CORE_VALUE, sUniqueSwc);
        if (sUniqueSwc && (vehicleModel.equals(PhoneServiceConstants.VehicleModel.HDCC)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.DT))) {
            isDtOrHdccModel = true;
            sLoggerInstance.info(PhoneServiceLogIds.PS_CSM_DT_HDCC_TRUE);
        }
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Is DTorHDCC" + isDtOrHdccModel);
        sLoggerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DT_HDCC, isDtOrHdccModel);
        TraceLog.exitLog();
        return isDtOrHdccModel;
    }

    /**
     * @brief Function is used to check vehicle model DT or HDCC or RU.
     * @return boolean : Returns true if HDCC or DT or RU model.
     */
    public static boolean isDtOrHdccOrRuVariant(Context context) {
        TraceLog.entryLog();
        boolean isDtOrHdccOrRuVariant = false;
        String vehicleModel = PhoneServiceManager.getInstance(context).notifyVehicleInfo();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PhoneService unique core value :"
                + sUniqueSwc);
        if ((!sUniqueSwc && (vehicleModel.equals(PhoneServiceConstants.VehicleModel.HDCC)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.DT)))
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.RU)) {
            isDtOrHdccOrRuVariant = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " isDtOrHdccOrRuVariant" + isDtOrHdccOrRuVariant);
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_IS_DT_HDCC_RU, isDtOrHdccOrRuVariant);
        TraceLog.exitLog();
        return isDtOrHdccOrRuVariant;
    }

    /**
     * @brief Function is used to check vehicle model DT or HDCC or RU when alexa installed.
     * @return boolean : Returns true if HDCC or DT or RU model.
     */
    public static boolean isDtOrHdccOrRuAlexaVariant(Context context) {
        TraceLog.entryLog();
        boolean isDtOrHdccOrRuModel = false;
        //Alexa active in HDCC/DT(Unique_CoreSteeringWheel = zero)/RU model should be checked from here
        //So button will be separate Voice button, Key 8 should be subscribed if true
        //if carline is HDCC/DT it should include checking for Core value 0 also
        if (sIsAlexaInstalled && isDtOrHdccOrRuVariant(context)) {
            isDtOrHdccOrRuModel = true;
        }
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_IS_DT_HDCC_RU_ALEXA_VARIANT, isDtOrHdccOrRuModel);
        TraceLog.exitLog();
        return isDtOrHdccOrRuModel;
    }

    /**
     * @brief Function used to check vehicle model DT or HDCC ieth Core vale 1 and Alexa installed.
     * @return boolean : Returns true if HDCC or DT model.
     */
    public static boolean isDtOrHdccHybridAlexaVariant(Context context) {
        TraceLog.entryLog();
        boolean isDtOrHdccModel = false;
        //Alexa active in HDCC/DT model should be checked from here
        //Here button should act as Hybrid button, Key 5 should be subscribed if true
        if (sIsAlexaInstalled && isDtOrHdccVariant(context)) {
            isDtOrHdccModel = true;
        }
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_IS_DT_HDCC_RU_HYBRID_ALEXA_VARIANT, isDtOrHdccModel);
        TraceLog.exitLog();
        return isDtOrHdccModel;
    }

    /**
     * @brief Method used to set Alexa App installed status.
     * @param isAlexaInstalledStatus : True if Alexa installed.
     */
    public static void setAlexaInstalledStatus(boolean isAlexaInstalledStatus) {
        TraceLog.entryLog();
        sIsAlexaInstalled = isAlexaInstalledStatus;
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Is AlexaInstalled :" + sIsAlexaInstalled);
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_SET_ALEXA_INSTALLED_STATUS, sIsAlexaInstalled);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get Alexa App installed status.
     * @return boolean : Returns true if alexa installed.
     */
    public static boolean getAlexaInstalledStatus() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Get AlexaInstalled Status:" + sIsAlexaInstalled);
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_GET_ALEXA_INSTALLED_STATUS, sIsAlexaInstalled);
        TraceLog.exitLog();
        return sIsAlexaInstalled;
    }

    /**
     * @brief Function is used to check vehicle model DT or HDCC without considering sUniqueSwc value.
     * @return boolean : Returns true if HDCC or DT model.
     */
    public static boolean isDtOrHdccVehicleModel(Context context) {
        TraceLog.entryLog();
        boolean isDtOrHdccVehicleModel = false;
        String vehicleModel = PhoneServiceManager.getInstance(context).notifyVehicleInfo();
        if ((vehicleModel.equals(PhoneServiceConstants.VehicleModel.HDCC)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.DT))) {
            isDtOrHdccVehicleModel = true;
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "isDtOrHdccVehicleModel" + isDtOrHdccVehicleModel);
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_IS_DT_HDCC_MODEL, isDtOrHdccVehicleModel);
        TraceLog.exitLog();
        return isDtOrHdccVehicleModel;
    }

    /**
     * @brief Function is used to check vehicle model DT25.
     * @return Boolean : Returns true if DT25 model.
     */
    public static boolean isDt25Variant(Context context) {
        TraceLog.entryLog();
        boolean isDt25Model = false;
        String vehicleModel = PhoneServiceManager.getInstance(context).notifyVehicleInfo();
        if (vehicleModel.equals(PhoneServiceConstants.VehicleModel.DT25)) {
            isDt25Model = true;
            sLoggerInstance.info(PhoneServiceLogIds.PS_CSM_DT25_TRUE);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Is DT25" + isDt25Model);
        sLoggerInstance.info(PhoneServiceLogIds.PS_CSM_IS_DT25, isDt25Model);
        TraceLog.exitLog();
        return isDt25Model;
    }

    /**
     * @brief Function used to check vehicle model DT25 and Alexa installed.
     * @return boolean : Returns true if DT25 model.
     */
    public static boolean isDt25AlexaVariant(Context context) {
        TraceLog.entryLog();
        boolean isDt25Model = false;
        //Alexa active in DT25 model should be checked from here
        //Here button should act as Hybrid button, Key 5 should be subscribed if true
        if (sIsAlexaInstalled && isDt25Variant(context)) {
            isDt25Model = true;
        }
        sLoggerInstance.info(PhoneServiceLogIds.PS_PSU_IS_DT25_ALEXA_VARIANT, isDt25Model);
        TraceLog.exitLog();
        return isDt25Model;
    }
}
