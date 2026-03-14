/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecurekeyservice;

import java.util.Map;
import java.util.HashMap;

public final class FcaSecureKeyServiceLog {

    public static final int FUNC_ID = 1154;

    public static final int LOG_ID_ON_CREATE = 1;
    public static final int LOG_ID_ON_DESTROY = 2;
    public static final int LOG_ID_ON_START_COMMAND = 3;
    public static final int LOG_ID_ON_BIND = 4;
    public static final int LOG_ID_BIND_FAILED = 5;
    public static final int LOG_ID_CONNECTED = 6;
    public static final int LOG_ID_CONNECTED_NULL = 7;
    public static final int LOG_ID_DISCONNECTED = 8;
    public static final int LOG_ID_GET_PROC_NAME = 9;
    public static final int LOG_ID_GET_UPDC_KEY_ALIAS = 10;
    public static final int LOG_ID_GET_GET_KEY_REM_EX = 11;
    public static final int LOG_ID_SAM_DISABLED = 12;
    public static final int LOG_ID_SAM_ENABLED = 13;
    public static final int LOG_ID_ON_BINDING_DIED = 14;
    public static final int LOG_ID_ON_NULL_BINDING = 15;
    public static final int LOG_ID_ECU_CERT_SERVICE_NOT_SET = 16;
    public static final int LOG_ID_CONNECTED_TO_ECU_CERT = 17;
    public static final int LOG_ID_INIT_MANAGER = 18;
    public static final int LOG_ID_UNINIT_MANAGER = 19;

    static final Map<Integer, String> logMessageFormats;
    static {
        logMessageFormats = new HashMap<Integer, String>();
        logMessageFormats.put(LOG_ID_ON_CREATE, "onCreate()\n");
        logMessageFormats.put(LOG_ID_ON_DESTROY, "onDestroy()\n");
        logMessageFormats.put(LOG_ID_ON_START_COMMAND, "onStartCommand(): flags: %x\n");
        logMessageFormats.put(LOG_ID_ON_BIND, "onBind()\n");
        logMessageFormats.put(LOG_ID_BIND_FAILED, "Bind failed\n");
        logMessageFormats.put(LOG_ID_CONNECTED, "Connected\n");
        logMessageFormats.put(LOG_ID_CONNECTED_NULL, "Connected binder=null\n");
        logMessageFormats.put(LOG_ID_DISCONNECTED, "Disconnected\n");
        logMessageFormats.put(LOG_ID_GET_PROC_NAME, "getCallingProcessName = %s\n");
        logMessageFormats.put(LOG_ID_GET_UPDC_KEY_ALIAS, "getUPDCKeyAlias = %s\n");
        logMessageFormats.put(LOG_ID_GET_GET_KEY_REM_EX, "getKeyAlias() throwed RemoteException\n");
        logMessageFormats.put(LOG_ID_SAM_DISABLED, "SAM status receied = false\n");
        logMessageFormats.put(LOG_ID_SAM_ENABLED, "SAM status receied = true\n");
        logMessageFormats.put(LOG_ID_ON_BINDING_DIED, "onBindingDied\n");
        logMessageFormats.put(LOG_ID_ON_NULL_BINDING, "onNullBinding\n");
        logMessageFormats.put(LOG_ID_ECU_CERT_SERVICE_NOT_SET, "EcuCertService is not set\n");
        logMessageFormats.put(LOG_ID_CONNECTED_TO_ECU_CERT, "EcuCertService connected\n");
        logMessageFormats.put(LOG_ID_INIT_MANAGER, "initManager: className: %s\n");
        logMessageFormats.put(LOG_ID_UNINIT_MANAGER, "uninitManager: className: %s\n");
    }
}
