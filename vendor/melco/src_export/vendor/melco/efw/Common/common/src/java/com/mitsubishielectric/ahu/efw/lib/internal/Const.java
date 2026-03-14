/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.internal;

/**
 * List of internal constants that could be shared internally between
 * Melco extended framework
 */
public final class Const {
    /**
     * Broadcast action for the AudioModManager to query specific beep sound. The broadcast intent
     * contains an extra int {@link #EXTRA_BEEP_TYPE_INT} with requested beep type.
     */
    public static final String ACTION_PLAY_BEEP = "com.mitsubishielectric.ahu.efw.audiomanagement.ACTION_PLAY_BEEP";

    /**
     * Extra used to indicate the beep type requested by {@link #ACTION_PLAY_BEEP}.
     * This is a int extra. Allowed beep types are {@link #BEEP1}, {@link #BEEP2}, {@link #BEEP3}.
     */
    public static final String EXTRA_BEEP_TYPE_INT = "beep_type_int";

    /**
     * Beep type to use with {@link #EXTRA_BEEP_TYPE_INT} extra. Should be used for
     * start sound and touch sound effects.
     */
     public static final int BEEP1 = 0;

    /**
     * Beep type to use with {@link #EXTRA_BEEP_TYPE_INT} extra. Should be used for
     * stop sound and normal end sound effects.
     */
     public static final int BEEP2 = 1;

    /**
     * Beep type to use with {@link #EXTRA_BEEP_TYPE_INT} extra. Should be used for
     * invalid sound and alarm sound effects.
     */
     public static final int BEEP3 = 2;

    /**
     * Broadcast action for the HMI to request to show the UI. The broadcast intent
     * contains an extra boolean {@link #SHOW_HMI_INTENT_PARAMETER_NAME} with requested UI type.
     */
    public static final String SHOW_HMI_INTENT_ACTION_NAME = "com.mitsubishielectric.ahu.hmi.support.SHOW_HMI";

    /**
     * Extra used to indicate the type of UI requested by {@link #SHOW_HMI_INTENT_ACTION_NAME}.
     * This is a boolean extra. If this value is true the HMI needs to show a disclaimer.
     */
    public static final String SHOW_HMI_INTENT_DISCLAIMER_PARAMETER_NAME = "show_disclaimer";

    /**
     * Extra used to indicate the type of UI requested by {@link #SHOW_HMI_INTENT_ACTION_NAME}.
     * This is a boolean extra. If this value is true the HMI needs to show a startup animation.
     */
    public static final String SHOW_HMI_INTENT_STARTUP_ANIMATION_PARAMETER_NAME = "show_startup_animation";

    /**
     * FunctionID for Extended Service Manager Service for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is using for binding Logdog output from ExtSrvMngService to ESM_SRV_INFO.LOG.
     */
    public static final int FUNC_ID_ESM_SRV_INFO = 2000;

    /**
     * FunctionID for Extended Service Manager Wrapper for
     * {@link com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FixedLogdogCyclic.getInstance}.
     * This FunctionID is used for binding Logdog output from ExtSrvManager to ESM_MGR_ERR.LOG.
     */
    public static final int FUNC_ID_ESM_MGR_ERR = 2001;

    /**
     * LogID for {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService.addService}.
     * Unique within FunctionID, used for binding data from ESM_SRV_INFO.LOG and LogViewer's output.
     * This number must be used in LogViewer's logformat ESM_SRV_INFO.csv.
     */
    public static final int LOG_ID_ESM_ADD_SERVICE = 1;

    /**
     * LogID for {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService.getService}.
     * Unique within FunctionID, used for binding data from ESM_SRV_INFO.LOG and LogViewer's output.
     * This number must be used in LogViewer's logformat ESM_SRV_INFO.csv.
     */
    public static final int LOG_ID_ESM_GET_SERVICE = 2;

    /**
     * LogID for {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService.addService}
     * in the case when service was not added due to illegal name.
     * Unique within FunctionID, used for binding data from ESM_SRV_INFO.LOG and LogViewer's output.
     * This number must be used in LogViewer's logformat ESM_SRV_INFO.csv.
     */
    public static final int LOG_ID_ESM_ADD_SERVICE_INVALID = 3;

    /**
     * LogID for {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService.getService}
     * in the case when requested service has not been registered before.
     * Unique within FunctionID, used for binding data from ESM_SRV_INFO.LOG and LogViewer's output.
     * This number must be used in LogViewer's logformat ESM_SRV_INFO.csv.
     */
    public static final int LOG_ID_ESM_GET_SERVICE_INVALID = 4;

    /**
     * LogID for {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService}
     * general information about service events.
     * Unique within FunctionID, used for binding data from ESM_SRV_INFO.LOG and LogViewer's output.
     * This number must be used in LogViewer's logformat ESM_SRV_INFO.csv.
     */
    public static final int LOG_ID_ESM_SERVICE_INFO = 5;

    /**
     * LogID for {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvMngService}
     * in the case of remote exception in ESM wrapper.
     * Unique within FunctionID, used for binding data from ESM_SRV_INFO.LOG and LogViewer's output.
     * This number must be used in LogViewer's logformat ESM_SRV_INFO.csv.
     */
    public static final int LOG_ID_ESM_REMOTE_EXCEPRION = 6;
}
