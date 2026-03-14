package com.mitsubishielectric.ahu.efw.cms.logdog;
/** Enumeration of Logdog constants */
public final class LogdogCMSConstants {
    /** CMServ general File ID for Logdog Cyclic service */
    public static final int CON_CMS_FUNC_ID = 1013;
    /** CMServ event tracking File ID for Logdog Cyclic service */
    public static final int CON_CMS_EV_FUNC_ID = 1014;
    /** Call method with int valuer log ID */
    public static final int CALL_METHOD_INT_LOG_ID = 1;
    /** String parameter log ID */
    public static final int STRING_PARAMETER_LOG_ID = 201;
    /** Integer parameter log ID */
    public static final int INTEGER_PARAMETER_LOG_ID = 401;
    /** Float parameter log ID */
    public static final int FLOAT_PARAMETER_LOG_ID = 601;
    /** Float parameter log ID */
    public static final int BOOLEAN_PARAMETER_LOG_ID = 801;
    /** Method return value log ID */
    public static final int METHOD_RETURN_VALUE_LOG_ID = 1001;
    /** Log ID for error saving */
    public static final int ERROR_HEAD_LOG_ID = 1201;

    /** Callback handler log ID */
    public static final int CALLBACK_HANDLER_LOG_ID = 2000;
    /** Transition event log ID */
    public static final int TRANSITION_EVENT_LOG_ID = 2001;
    /** Transition state log ID */
    public static final int TRANSITION_STATE_LOG_ID = 2002;
    /** Transition action log ID */
    public static final int TRANSITION_ACTION_LOG_ID = 2003;
    /** Log ID for exception body saving */
    public static final int ERROR_BODY_LOG_ID = 2004;
}
