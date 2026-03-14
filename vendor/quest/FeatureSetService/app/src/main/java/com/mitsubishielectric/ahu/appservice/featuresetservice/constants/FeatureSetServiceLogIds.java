package com.mitsubishielectric.ahu.appservice.featuresetservice.constants;

public class FeatureSetServiceLogIds {

    /**
     * Log dog Id from 1001 to 3000 is reserved for FeatureSet Service
     */
    private static final int FEATURE_SET_SRV_HEADER_ID_START = 1000;
    /**
     * Log id for Feature Id
     */
    public static final int FSS_MANAGER_IS_AVAILABLE_FEATURE_ID = FEATURE_SET_SRV_HEADER_ID_START + 1;
    /**
     * Log id for feature id availability check
     */
    public static final int FSS_MANAGER_IS_AVAILABLE = FEATURE_SET_SRV_HEADER_ID_START + 2;
    /**
     * Log id for extended service connection
     */
    public static final int FSS_MANAGER_ON_EXTSERVICE_CONNECTED = FEATURE_SET_SRV_HEADER_ID_START + 3;
    /**
     * Log id for extended service dis connection
     */
    public static final int FSS_MANAGER_ON_EXTSERVICE_DIS_CONNECTED = FEATURE_SET_SRV_HEADER_ID_START + 4;
    /**
     * Log id for on app start
     */
    public static final int FSS_MANAGER_ON_APP_START = FEATURE_SET_SRV_HEADER_ID_START + 5;
    /**
     * Log id for on app restart
     */
    public static final int FSS_MANAGER_ON_APP_RESTART = FEATURE_SET_SRV_HEADER_ID_START + 6;
    /**
     * Log id for on app stop
     */
    public static final int FSS_MANAGER_ON_APP_STOP = FEATURE_SET_SRV_HEADER_ID_START + 7;
    /**
     * Log id for on app resume
     */
    public static final int FSS_MANAGER_ON_APP_RESUME = FEATURE_SET_SRV_HEADER_ID_START + 8;
    /**
     * Log id for initialization of vehicle config manager
     */
    public static final int FSS_CONFIG_MANAGER_VEHICLE_CONFIG_MANAGER_INITIALIZED =
            FEATURE_SET_SRV_HEADER_ID_START + 9;
    /**
     * Log id for feature Id in get status method
     */
    public static final int FSS_CONFIG_MANAGER_GET_STATUS_FEATURE_ID =
            FEATURE_SET_SRV_HEADER_ID_START + 10;
    /**
     * Log id for Proxi in get status method
     */
    public static final int FSS_CONFIG_MANAGER_GET_STATUS_PROXI = FEATURE_SET_SRV_HEADER_ID_START
            + 11;
    /**
     * Log id for byte value in get status method
     */
    public static final int FSS_CONFIG_MANAGER_GET_STATUS_VALUE = FEATURE_SET_SRV_HEADER_ID_START
            + 12;
    /**
     * Log id for status in get status method
     */
    public static final int FSS_CONFIG_MANAGER_GET_STATUS = FEATURE_SET_SRV_HEADER_ID_START + 13;
    /**
     * Log id for initialization of vehicle power manager
     */
    public static final int FSS_POW_MANAGER_INITIALIZED = FEATURE_SET_SRV_HEADER_ID_START + 14;
    /**
     * Log id for App subscription success
     */
    public static final int FSS_POW_MANAGER_SUBSCRIBE_APP_SUCCESS = FEATURE_SET_SRV_HEADER_ID_START + 15;
    /**
     * Log id for stop process complete
     */
    public static final int FSS_POW_MANAGER_STOP_PROCESSING_COMPLETE = FEATURE_SET_SRV_HEADER_ID_START + 16;
    /**
     * Log id for notify start complete
     */
    public static final int FSS_POW_MANAGER_NOTIFY_START_COMPLETE = FEATURE_SET_SRV_HEADER_ID_START + 17;
    /**
     * Log id for bind service success
     */
    public static final int FSS_EXT_SRV_MANAGER_BIND_SUCCESS = FEATURE_SET_SRV_HEADER_ID_START + 18;
    /**
     * Log id for bind service failed
     */
    public static final int FSS_EXT_SRV_MANAGER_BIND_FAILED = FEATURE_SET_SRV_HEADER_ID_START + 19;
    /**
     * Log id for extended service connection
     */
    public static final int FSS_EXT_SRV_MANAGER_SERVICE_CONNECTED = FEATURE_SET_SRV_HEADER_ID_START + 20;
    /**
     * Log id for extended service dis connection
     */
    public static final int FSS_EXT_SRV_MANAGER_SERVICE_DIS_CONNECTED = FEATURE_SET_SRV_HEADER_ID_START + 21;
    /**
     * Log id for initialization of CPU manager
     */
    public static final int FSS_CPU_MANAGER_INITIALIZED = FEATURE_SET_SRV_HEADER_ID_START + 22;
    /**
     * Log id for vehicle line
     */
    public static final int FSS_VEHICLE_LINE = FEATURE_SET_SRV_HEADER_ID_START + 23;
    /**
     * Log id for vehicle model
     */
    public static final int FSS_VEHICLE_MODEL = FEATURE_SET_SRV_HEADER_ID_START + 24;
    /**
     * Log id for ESm registered status
     */
    public static final int ESM_REGISTERED_STATUS = FEATURE_SET_SRV_HEADER_ID_START + 25;
    /**
     * Log id for ESm registered status
     */
    public static final int BINDER_STATUS = FEATURE_SET_SRV_HEADER_ID_START + 26;
    /**
     * Log id for invalid vehicle model for feature
     */
    public static final int INVALID_VEHICLE_MODEL_FOR_FEATURE = FEATURE_SET_SRV_HEADER_ID_START + 27;
    /**
     * Log id for invalid feature id
     */
    public static final int INVALID_FEATURE_DATA_FOR_FEATURE_ID = FEATURE_SET_SRV_HEADER_ID_START + 28;
    /**
     * Log id for invalid condition
     */
    public static final int INVALID_CONDITION_FOR_FEATURE = FEATURE_SET_SRV_HEADER_ID_START + 29;

    /**
     * Log id for invalid vehicle model
     */
    public static final int INVALID_VEHICLE_MODEL = FEATURE_SET_SRV_HEADER_ID_START + 30;

    /**
     * Private Constructor.
     */
    private FeatureSetServiceLogIds() {
    }
}
