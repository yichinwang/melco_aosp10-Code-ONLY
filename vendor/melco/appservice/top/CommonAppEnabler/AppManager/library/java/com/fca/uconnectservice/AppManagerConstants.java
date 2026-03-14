/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

public class AppManagerConstants {

    /**
     * ACTION_CHECK_SAM - SAM status check action. Use with intent to request SAM status
     */
    public static final String ACTION_CHECK_SAM = "com.fca.Uconnect.CommonApp.CHECK_SAM";
    /**
     * ACTION_SEND_SAM - action which is used in intent filter for receiver registration for
     * requesting SAM status
     */
    public static final String ACTION_SEND_SAM = "com.fca.Uconnect.CommonApp.SAM_STATUS";
    /**
     * EXTRA_PACKAGE_NAME - use this extra tag in intent to obtain current SAM status. It
     * provides information about who need to receive SAM status
     */
    public static final String EXTRA_PACKAGE_NAME = "com.fca.Uconnect.CommonApp.extra.PACKAGE";
    /**
     * EXTRA_SAM - use this extra tag in intent to obtain current SAM status
     */
    public static final String EXTRA_SAM = "com.fca.Uconnect.CommonApp.extra.SAM";
    /**
     * PACKAGE_APP_MANAGER - use this package to perform request to AppManager
     */
    public static final String PACKAGE_APP_MANAGER = "com.fca.uconnectservice";
    /**
     * CLASS_APP_MANAGER - use this class to perform request to AppManager
     */
    public static final String CLASS_APP_MANAGER = "com.fca.uconnectservice.AppManagerService";
    /**
     * PERMISSION - A permission that a receiver must hold in order to be able to receive broadcasted information
     *
     * @deprecated set permission as {@link #PERMISSION_SAM_STATUS}
     */
    @Deprecated
    public static final String PERMISSION = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROTECT_MODE";

    /**
     * PERMISSION_SAM_STATUS - A permission that a receiver must hold in order to be able to receive broadcasted information
     */
    public static final String PERMISSION_SAM_STATUS = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROTECT_MODE";

    /**
     * ACTION_ALL_APP_SUSPENDED - An action from FCAPowerManager that notifies AppManager
     */
    public static final String ACTION_ALL_APP_SUSPENDED = "com.fca.Uconnect.CommonApp.ACTION_ALL_APP_SUSPENDED";

    /**
     * PERMISSION_ALL_APP_SUSPENDED - A permission that a receiver must hold in order to be able to receive broadcasted information
     * from FCAPowerManager
     */
    public static final String PERMISSION_ALL_APP_SUSPENDED = "com.fca.Uconnect.CommonApp.permission.PERMISSION_ALL_APP_SUSPENDED";

    /**
     * ACTION_HMI_RTN - An action from HMI to start RTN process without tbmReset from HMI
     */
    public static final String ACTION_HMI_RTN = "com.fca.Uconnect.CommonApp.ACTION_HMI_RTN";

    /**
     * PERMISSION_HMI_RTN - The permission for client to send RTN without tbmReset from HMI
     */
    public static final String PERMISSION_HMI_RTN = "com.fca.Uconnect.CommonApp.permission.PERMISSION_APPMANAGER_HMI_RTN";

    /**
     * This action is set to intents broadcasted to users on the completion of an RTN request.
     * Meanwhile, users must be granted the {@PERMISSION_RTN_EVENT} to receive this intent.
     */
    public static final String ACTION_RTN_EVENT = "com.fca.Uconnect.CommonApp.ACTION_RTN_EVENT";

    /**
     * This permission is required to be held by a user to be notified about the completion of RTN.
     */
    public static final String PERMISSION_RTN_EVENT = "com.fca.Uconnect.CommonApp.permission.PERMISSION_APPMANAGER_RTN_EVENT";

    /**
     * These constants are used to identify the type of RTN when intents with the are broadcasted.
     */
    public static final String EXTRA_RTN_TYPE = "com.fca.Uconnect.CommonApp.extra.RTN_TYPE";
    public static final int EXTRA_RTN_TYPE_VAL_APP = 1;
    public static final int EXTRA_RTN_TYPE_VAL_CPD = 2;
    public static final int EXTRA_RTN_TYPE_VAL_HMI = 3;

    /**
     * Constant defines WiFi Hotspot application package name.
     */
    public static final String WIFIHOTSPOT_APK = "com.fca.uconnect.wifihotspot";

    /**
     * Constant defines In-Vehicle Activation application package name.
     */
    public static final String IVA_APK = "com.fca.uconnect.iva";

    /**
     * Constant defines Assist application package name.
     */
    public static final String ASSIST_APK = "com.fca.uconnect.assist";

    /**
     * Constant defines SOS / eCall application package name.
     */
    public static final String SOS_APK = "com.fca.uconnect.sos";

    /**
     * Constant defines AOTA application package name.
     */
    public static final String AOTA_APK = "com.fca.uconnect.aota";

    /**
     * Constant defines AOTA UPDATER application package name.
     */
    public static final String AOTA_UPDATER_APK = "com.fca.uconnect.aotaupdater";

    /**
     * Constant defines TC application package name.
     */
    public static final String TC_APK = "com.fca.uconnect.tc";

    /**
     * Constant defines FcaCustomPermission application package name.
     */
    public static final String FCA_PERMISSION_APK = "com.fca.uconnect.fcacustompermissions";

    /**
     * Constant indicates the application is avalible.
     * The value of this constant is {@value}.
     */
    public static final int AVAILABLE = 0x0;

    /**
     * Constant indicates the application has hash error.
     * The value of this constant is {@value}.
     */
    public static final int APKHASH_ERR = 0x1;

    /**
     * Constant indicates the application has signature error.
     * The value of this constant is {@value}.
     */
    public static final int SIGNATURE_ERR = 0x2;

    /**
     * Constant indicates the application is updating.
     * The value of this constant is {@value}.
     */
    public static final int AOTA_UPDATE = 0x4;

    /**
     * Constant indicates the application is initializing.
     * The value of this constant is {@value}.
     */
    public static final int INITIALIZING = 0x8;

    /**
     * Constant indicates other error.
     * The value of this constant is {@value}.
     */
    public static final int OTHER_ERROR = 0x80;

    /**
     * Constant indicates the application can not be started because of tbm update.
     * The value of this constant is {@value}.
     */
    public static final int TBM_UPDATE = 0x100;

    /**
     * Constant indicates the application can not be started because of wifi error.
     * The value of this constant is {@value}.
     */
    public static final int WIFI_ERR = 0x10000;

    /**
     * Constant indicates the application can not be started because of system error.
     * The value of this constant is {@value}.
     */
    public static final int SYSTEM_ERR = 0x20000;

    /**
     * Constant indicates the application can not be started because of gps error.
     * The value of this constant is {@value}.
     */
    public static final int GPS_ERR = 0x40000;

    /**
     * Constant indicates the application can not be started because of BUB error.
     * The value of this constant is {@value}.
     */
    public static final int BUB_ERR = 0x80000;

    /**
     * Constant indicates the application can not be started because of ecall error.
     * The value of this constant is {@value}.
     */
    public static final int ECALL_ERR = 0x100000;

    /**
     * Constant indicates the application can not be started because ecall is active.
     * The value of this constant is {@value}.
     */
    public static final int ECALL_ACTIVE = 0x200000;

    /**
     * Constant indicates the "TBM_PRESENT" LID name for install conditions
     */
    public static final String TBM_PRESENT = "TBM_PRESENT";
    public static final int TBM_PRESENT_TRUE_VAL = 1;
    public static final int TBM_PRESENT_FALSE_VAL = 0;

    /**
     * Constant indicates the "CAN_ARCHI" name for ConfigurationSaver
     */
    public static final String CAN_ARCHI = "CAN_ARCHI";

    /**
     * Constant indicates the "Connected_Services_Presence" LID name for install conditions
     */
    public static final String CONNECTED_SERVICES_PRESENCE = "Connected_Services_Presence";

    /**
     * Constant is used as an indicator of the binding to the AppManager to get restore status
     */
    public static final String RESTORE_STATUS_ACTION = "com.fca.Uconnect.CommonApp.RESTORE_STATUS";

    /**
     * This string must be added to an intent which is further will be used to bind to the AppManager
     * for receiving notifications with the manifest receiver entries.
     * Addition must be done with setAction {@link android.content.Intent#setAction}
     */
    public static final String ACTION_MANIFEST_RECEIVER_DECLARATION = "com.fca.Uconnect.CommonApp.MANIFEST_RECEIVER_DECLARATION";

}
