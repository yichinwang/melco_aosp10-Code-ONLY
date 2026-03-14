/**
 * @file       CompassServiceLogIds.java
 * @brief      CompassServiceLogIds class defines the Log Ids used in Compass Service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.constants;

/**
 * @brief CompassServiceLogIds class defines the Log Ids used in Compass Service.
 */
public class CompassServiceLogIds {

    /**
     * Log Id's starting from 1001 to 2000 is reserved for Compass Service
     */
    private static final int COMPASS_HMI_HEADER_ID_START = 2000;

    /**
     * CompassService bind extended servie success.
     */
    public static final int COMPASS_SRV_BIND_EXT_SRV_SUCCESS = COMPASS_HMI_HEADER_ID_START + 1;

    /**
     * CompassService bind extended servie fail.
     */
    public static final int COMPASS_SRV_BIND_EXT_SRV_FAIL = COMPASS_HMI_HEADER_ID_START + 2;

    /**
     * CompassManager Handler --> handleMessage date.
     */
    public static final int COMPASS_SRV_MANAGER_HANDLER_HANDLEMESSAGE_DATE =
            COMPASS_HMI_HEADER_ID_START + 3;

    /**
     * CompassManager Handler --> handleMessage direction.
     */
    public static final int COMPASS_SRV_MANAGER_HANDLER_HANDLEMESSAGE_DIRECTION =
            COMPASS_HMI_HEADER_ID_START + 4;

    /**
     * CompassManager Subscribe --> null data.
     */
    public static final int COMPASS_SRV_MANAGER_SUBSCRIBE_NULL_DATA =
            COMPASS_HMI_HEADER_ID_START + 5;

    /**
     * CompassManager Subscribe --> null data.
     */
    public static final int COMPASS_SRV_MANAGER_UNSUBSCRIBE_NULL_DATA =
            COMPASS_HMI_HEADER_ID_START + 6;

    /**
     * CompassManager Notify Status --> exception
     */
    public static final int COMPASS_SRV_MANAGER_NOTIFYSTATUS_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 7;

    /**
     * CompassManager bind IPC Service --> success
     */
    public static final int COMPASS_SRV_MANAGER_BINDIPCSRV_SUCCESS =
            COMPASS_HMI_HEADER_ID_START + 8;

    /**
     * CompassManager bind IPC Service --> fail
     */
    public static final int COMPASS_SRV_MANAGER_BINDIPCSRV_FAIL =
            COMPASS_HMI_HEADER_ID_START + 9;

    /**
     * CompassManager Notify Date --> exception.
     */
    public static final int COMPASS_SRV_MANAGER_NOTIFYDATE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 10;

    /**
     * CompassManager Notify Date --> exception.
     */
    public static final int COMPASS_SRV_MANAGER_GETLOCATION_IPCINTERFACE_NULL =
            COMPASS_HMI_HEADER_ID_START + 11;

    /**
     * CompassManager Notify Date --> exception.
     */
    public static final int COMPASS_SRV_MANAGER_GETLOCATION_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 12;

    /**
     * LocationTracker get location -> enabled location msg
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_GETLOCATION_ENABLED_LOCATION =
            COMPASS_HMI_HEADER_ID_START + 13;

    /**
     * LocationTracker get tracker
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_GETTRACKER =
            COMPASS_HMI_HEADER_ID_START + 14;

    /**
     * LocationTracker get extra --> heading degree
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_GETEXTRA_DEGREE =
            COMPASS_HMI_HEADER_ID_START + 15;

    /**
     * LocationTracker on Location Changed
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_ONLOCATIONCHANGE =
            COMPASS_HMI_HEADER_ID_START + 16;

    /**
     * LocationTracker on status Changed --> Avalable
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_ONSTATUSCHANGE_AVAILABLE =
            COMPASS_HMI_HEADER_ID_START + 17;

    /**
     * LocationTracker on status Changed --> out of service
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_ONSTATUSCHANGE_OUTOFSRV =
            COMPASS_HMI_HEADER_ID_START + 18;

    /**
     * LocationTracker on status Changed --> temporarily unavailable
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_ONSTATUSCHANGE_TEMPUNAVAILABLE =
            COMPASS_HMI_HEADER_ID_START + 19;

    /**
     * VehiclePowerManager set vehicle power service binder
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_SETVEHICLEPWR_SERVICEBINDER =
            COMPASS_HMI_HEADER_ID_START + 20;

    /**
     * VehiclePowerManager subscribe service
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_SUBSCRIBE_SERVICE =
            COMPASS_HMI_HEADER_ID_START + 21;

    /**
     * VehiclePowerManager subscribe service --> exception
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_SUBSCRIBE_SERVICE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 22;

    /**
     * VehiclePowerManager subscribe service --> null listener
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_SUBSCRIBE_SERVICE_NULL_LISTENER =
            COMPASS_HMI_HEADER_ID_START + 23;

    /**
     * VehiclePowerManager stop processing complete --> null instance
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_STOPPROCESSINGCOMPLETE_NULL_INSTANCE =
            COMPASS_HMI_HEADER_ID_START + 24;

    /**
     * VehiclePowerManager subscribe service --> null listener
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_STOPPROCESSINGCOMPLETE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 25;

    /**
     * VehiclePowerManager notifyVehiclePwrBinderReceived
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_BINDER_RECEIVED =
            COMPASS_HMI_HEADER_ID_START + 26;

    /**
     * VehiclePowerManager notifyStartComplete
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_NOTIFYSTART_COMPLETE =
            COMPASS_HMI_HEADER_ID_START + 27;

    /**
     * VehiclePowerManager notifyStartComplete --> exception
     */
    public static final int COMPASS_SRV_VEHICLE_POWER_MANAGER_NOTIFYSTARTCOMPLETE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 28;

    /**
     * CompassService bind extended servie --> null instance.
     */
    public static final int COMPASS_SRV_BIND_EXT_SRV_INSTANCE_NULL =
            COMPASS_HMI_HEADER_ID_START + 29;

    /**
     * CompassService on service disconnect.
     */
    public static final int COMPASS_SRV_SERVICE_DISCONNECTED = COMPASS_HMI_HEADER_ID_START + 30;

    /**
     * CompassService on service connected.
     */
    public static final int COMPASS_SRV_SERVICE_CONNECTED = COMPASS_HMI_HEADER_ID_START + 31;

    /**
     * CompassService on service connected --> null instance.
     */
    public static final int COMPASS_SRV_SERVICE_CONNECTED_BINDER_NULL =
            COMPASS_HMI_HEADER_ID_START + 32;

    /**
     * Location Tracker --> unregister location listener --> null instance.
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_REMOVELISTENER_NULL =
            COMPASS_HMI_HEADER_ID_START + 33;

    /**
     * Compass manager --> unregister location listener --> null instance.
     */
    public static final int COMPASS_SRV_MANAGER_REMOVELISTENER_NULL =
            COMPASS_HMI_HEADER_ID_START + 34;

    /**
     * Compass Service --> unregister location listener --> null instance.
     */
    public static final int COMPASS_SRV_SERVICE_REMOVELISTENER_NULL =
            COMPASS_HMI_HEADER_ID_START + 35;


    /**
     * Compass manager --> onConfigurationChanged --> null instance.
     */
    public static final int COMPASS_SRV_MANAGER_ONCONFIGURATIONCHANGED_NULL =
            COMPASS_HMI_HEADER_ID_START + 36;


    /**
     * Compass manager --> onAppStart --> context null instance.
     */
    public static final int COMPASS_SRV_MANAGER_ONAPPSTART_CONTEXT_NULL =
            COMPASS_HMI_HEADER_ID_START + 37;

    /**
     * DirectionBitMaps.
     */
    public static final int COMPASS_DIRECTION_BITMAPS_VALUE_NULL =
            COMPASS_HMI_HEADER_ID_START + 38;



    /**
     * DirectionBitMaps.
     */
    public static final int COMPASS_DIRECTION_STRING_RESOURCE_RETURN_VALUE_NULL =
            COMPASS_HMI_HEADER_ID_START + 39;

    /**
     * compass service connection failed case
     */
    public static final int CONFIG_SERVICE_CONNECTION_FAILED = COMPASS_HMI_HEADER_ID_START + 40;

    /**
     * compassmanager ----> vehicle config binder received.
     */
    public static final int COMPASS_VEHICLE_CONFIG_SERVICE_BINDER_RECEIVED =
            COMPASS_HMI_HEADER_ID_START + 41;

    /**
     * compassmanager ----> degree deviation is lesser than expected in G.Cherokee.
     */
    public static final int COMPASS_DEGREE_DEVIATION_IS_LESS = COMPASS_HMI_HEADER_ID_START + 42;


    /**
     * LocationTracker get extra --> heading degree invalid
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_GETEXTRA_DEGREE_INVALID =
            COMPASS_HMI_HEADER_ID_START + 43;

    /**
     * LocationTracker roundoffDoublevalue--> formatting latitude and longitude
     */
    public static final int COMPASS_ROUNDOFF_DOUBLE_VALUE_PARSE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 43;

    /**
     * LocationTracker ParseException
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_PAESE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 45;

    /**
     * LocationTracker ParseException
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_PARSE_EXCEPTION =
            COMPASS_HMI_HEADER_ID_START + 44;

    /**
     * CompassManager notifying direction to IPC
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_IPC =
            COMPASS_HMI_HEADER_ID_START + 45;

    /**
     * CompassManager Status Bar API call confirmation to set updated direction
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_HMI =
            COMPASS_HMI_HEADER_ID_START + 46;

    /**
     * CompassManager Status Bar API call confirmation to set updated direction
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_STATUS_BAR_API_CALL =
            COMPASS_HMI_HEADER_ID_START + 47;

    /**
     * CompassManager Status Bar API call confirmation to set default direction
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_ON_APP_START_STATUS_BAR_API_CALL =
            COMPASS_HMI_HEADER_ID_START + 48;

    /**
     * COMPASS DIRECTION DRAWABLE RESOURCE RETURN VALUE NULL
     */
    public static final int COMPASS_DIRECTION_DRAWABLE_RESOURCE_RETURN_VALUE_NULL =
            COMPASS_HMI_HEADER_ID_START + 49;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_HMI_SNA_CASE
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_NOTIFY_DIR_TO_HMI_SNA_CASE
            = COMPASS_HMI_HEADER_ID_START + 51;

    /**
     * COMPASS_SRV_LOCATION_TRACKER_GETEXTRA_DEGREE_NULL
     */
    public static final int COMPASS_SRV_LOCATION_TRACKER_GETEXTRA_DEGREE_NULL
            = COMPASS_HMI_HEADER_ID_START + 52;

    /**
     * COMPASS_DIRECTION_DRAWABLE_RESOURCE_RETURN_VALUE
     */
    public static final int COMPASS_DIRECTION_DRAWABLE_RESOURCE_RETURN_VALUE
            = COMPASS_HMI_HEADER_ID_START + 53;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_CALCULATE_DATE_NOTIFY_DATE_INFORMAITON
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_CALCULATE_DATE_NOTIFY_DATE_INFORMAITON
            =  COMPASS_HMI_HEADER_ID_START + 54;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_CALCULATE_DATE_NOTIFY_TIME_IN_MILLISECONDS
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_CALCULATE_DATE_NOTIFY_TIME_IN_MILLISECONDS
            = COMPASS_HMI_HEADER_ID_START + 55;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_DATE_EQUAL_CONDITION
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_DATE_EQUAL_CONDITION
            = COMPASS_HMI_HEADER_ID_START + 56;
    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_DATE_NOT_EQUAL_CONDITION
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_DATE_NOT_EQUAL_CONDITION
            = COMPASS_HMI_HEADER_ID_START + 57;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_DATE_CALCULATE_NEW_DATE
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_DATE_CALCULATE_NEW_DATE
            = COMPASS_HMI_HEADER_ID_START + 58;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_DATE_LOCATIONTRACKER_NULL_SET_DEFAULT_DATE
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_DATE_LOCATIONTRACKER_NULL_SET_DEFAULT_DATE
            = COMPASS_HMI_HEADER_ID_START + 59;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_UNSUBSCRIBE_SET_PREVIOUS_DATE_TO_NULL
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_UNSUBSCRIBE_SET_PREVIOUS_DATE_TO_NULL
            =  COMPASS_HMI_HEADER_ID_START + 60;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_DONT_NOTIFY
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_DONT_NOTIFY
            = COMPASS_HMI_HEADER_ID_START + 61;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_INI_CUR_DEGREES_ARE_NOT_EQUAL
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_GET_LOCATION_INI_CUR_DEGREES_ARE_NOT_EQUAL
            = COMPASS_HMI_HEADER_ID_START + 62;


    /**
     * COMPASSCPUCOMMANAGER_SENDCOMMAND
     */
    public static final int COMPASSCPUCOMMANAGER_SENDCOMMAND = COMPASS_HMI_HEADER_ID_START + 63;

    /**
     * COMPASSCPUCOMMANAGER_SENDCOMMAND_SUBCOMMAND
     */
    public static final int COMPASSCPUCOMMANAGER_SENDCOMMAND_SUBCOMMAND
            = COMPASS_HMI_HEADER_ID_START + 64;

    /**
     * COMPASSCPUCOMMANAGER_SENDCOMMAND_INVALID_CPUCOMMAND
     */
    public static final int COMPASSCPUCOMMANAGER_SENDCOMMAND_INVALID_CPUCOMMAND
            = COMPASS_HMI_HEADER_ID_START + 65;

    /**
     * COMPASSCPUCOMMANAGER_CPUCOMMANAGER_GETINSTANCE
     */
    public static final int COMPASSCPUCOMMANAGER_CPUCOMMANAGER_GETINSTANCE
            = COMPASS_HMI_HEADER_ID_START + 66;

    /**
     * COMPASSCPUCOMMANAGER_SUBSCRIBE_CPUCOMMANAGER
     */
    public static final int COMPASSCPUCOMMANAGER_SUBSCRIBE_CPUCOMMANAGER
            = COMPASS_HMI_HEADER_ID_START + 67;

    /**
     * COMPASSCPUCOMMANAGER_SUBSCRIBELIST_CPUCOMMANAGER
     */
    public static final int COMPASSCPUCOMMANAGER_SUBSCRIBELIST_CPUCOMMANAGER
            = COMPASS_HMI_HEADER_ID_START + 68;

    /**
     * COMPASSCPUCOMMANAGER_SUBSCRIBEERROR
     */
    public static final int COMPASSCPUCOMMANAGER_SUBSCRIBEERROR  = COMPASS_HMI_HEADER_ID_START + 69;

    /**
     * COMPASSCPUCOMMANAGER_UNSUBSCRIBE
     */
    public static final int COMPASSCPUCOMMANAGER_UNSUBSCRIBE = COMPASS_HMI_HEADER_ID_START + 70;

    /**
     * COMPASSCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER
     */
    public static final int COMPASSCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER
            = COMPASS_HMI_HEADER_ID_START + 71;

    /**
     * COMPASSCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER_NULL
     */
    public static final int COMPASSCPUCOMMANAGER_SETCPUCOMBINDER_CPUCOMSERVICEBINDER_NULL
            = COMPASS_HMI_HEADER_ID_START + 72;

    /**
     * COMPASS_COMPASSCPUMANAGER_ONRECEIVECOMMAND
     */
    public static final int COMPASS_COMPASSCPUMANAGER_ONRECEIVECOMMAND
            = COMPASS_HMI_HEADER_ID_START + 73;

    /**
     * COMPASS_COMPASSCPUMANAGER_ONRECEIVECOMMAND_STATUS
     */
    public static final int COMPASS_COMPASSCPUMANAGER_ONRECEIVECOMMAND_STATUS
            = COMPASS_HMI_HEADER_ID_START + 74;

    /**
     * COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_SUBCOMMAND
     */
    public static final int COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_SUBCOMMAND
            = COMPASS_HMI_HEADER_ID_START + 75;

    /**
     * COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_SUBCOMMAND
     */
    public static final int COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_COMMAND
            = COMPASS_HMI_HEADER_ID_START + 76;

    /**
     * COMPASS_COMPASSRESPONSESTRUCTURE_DATALENGTH
     */
    public static final int COMPASS_COMPASSRESPONSESTRUCTURE_DATALENGTH
            = COMPASS_HMI_HEADER_ID_START + 77;


    /**
     * COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONSTATUS
     */
    public static final int COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONSTATUS
            = COMPASS_HMI_HEADER_ID_START + 78;

    /**
     * COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONRAWSTATUS
     */
    public static final int COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONRAWSTATUS
            = COMPASS_HMI_HEADER_ID_START + 79;

    /**
     * COMPASS_COMPASSRESPONSESTRUCTURE_GETCALIBRATIONMODE
     */
    public static final int COMPASS_COMPASSRESPONSESTRUCTURE_GETCALIBRATIONMODE
            = COMPASS_HMI_HEADER_ID_START + 80;

    /**
     * COMPASS_COMPASSRESPONSESTRUCTURE_GETVARIABLEVALUE
     */
    public static final int COMPASS_COMPASSRESPONSESTRUCTURE_GETVARIABLEVALUE
            = COMPASS_HMI_HEADER_ID_START + 81;

    /**
     * COMPASS_SERVICE_CPUCOMSERVICE_BINDED
     */
    public static final int COMPASS_SERVICE_CPUCOMSERVICE_BINDED
            = COMPASS_HMI_HEADER_ID_START + 82;

    /**
     * COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONRAWLOWSTATUS
     */
    public static final int COMPASS_COMPASSRESPONSESTRUCTURE_GETDIRECTIONRAWLOWSTATUS
            = COMPASS_HMI_HEADER_ID_START + 83;

    /**
     * COMPASS_SRV_MANAGER_VEHICLE_MODEL
     */
    public static final int COMPASS_SRV_MANAGER_VEHICLE_MODEL = COMPASS_HMI_HEADER_ID_START + 84;

    /**
     * COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICEERRORLISTENER
     */
    public static final int COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICEERRORLISTENER
            = COMPASS_HMI_HEADER_ID_START + 85;

    /**
     * FRAMEWORK_SRV_REBOOT_RECEIVED
     */
    public static final int FRAMEWORK_SRV_REBOOT_RECEIVED = COMPASS_HMI_HEADER_ID_START + 86;

    /**
     * EXTENDED_SERVICE_CONNECTED
     */
    public static final int EXTENDED_SERVICE_CONNECTED = COMPASS_HMI_HEADER_ID_START + 87;

    /**
     * COMPASS_SERVICE_VEHICLE_CONFIG_READER_BINDED
     */
    public static final int COMPASS_SERVICE_VEHICLE_CONFIG_READER_BINDED
            = COMPASS_HMI_HEADER_ID_START + 88;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_ONSERVICE_NOT_CONNECTED_IPC_BINDING_DONE
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_ONSERVICE_NOT_CONNECTED_IPC_BINDING_DONE
            = COMPASS_HMI_HEADER_ID_START + 89;

    /**
     * COMPASS_SERVICE_VEHICLE_POWER_SERVICE_BINDED
     */
    public static final int COMPASS_SERVICE_VEHICLE_POWER_SERVICE_BINDED
            = COMPASS_HMI_HEADER_ID_START + 90;

    /**
     * COMPASS_SERVICE_VEHICLE_POWER_SERVICE_BINDED
     */
    public static final int COMPASS_SERVICE_STATUS_BAR_CLICKABILITY
            = COMPASS_HMI_HEADER_ID_START + 91;

    /**
     *  Constant for COMPASS_SRV_COMPASS_MANAGER_BROADCAST_COUNT_INFORMAITON
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_BROADCAST_COUNT_INFORMAITON
            = COMPASS_HMI_HEADER_ID_START + 92;

    /**
     *  Constant for COMPASS_SRV_MANAGER_GET_VEHICLE_MODEL_NAME
     */
    public static final int COMPASS_SRV_MANAGER_GET_VEHICLE_MODEL_NAME
            = COMPASS_HMI_HEADER_ID_START + 93;

    /**
     *  Constant for COMPASS_SRV_MANAGER__NOTIFYDIRECTIONALDETAIL_DIRECTION
     */
    public static final int COMPASS_SRV_MANAGER_NOTIFYDIRECTIONALDETAIL_DIRECTION
            = COMPASS_HMI_HEADER_ID_START + 94;

    /**
     *  Constant for COMPASS_SRV_COMPASS_MANAGER_NOTIFY_DIR_DEATAIL_LONG_LAT
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_NOTIFY_DIR_DEATAIL_LONG_LAT
            = COMPASS_HMI_HEADER_ID_START + 95;

    /**
     *  Constant for COMPASS_SRV_MANAGER_STATUSBARSUPPORT_INSTANCE
     */
    public static final int COMPASS_SRV_MANAGER_STATUSBARSUPPORT_INSTANCE
            = COMPASS_HMI_HEADER_ID_START + 96;

    /**
     *  Constant for COMPASS_SRV_COMPASS_MANAGER_NOTIFY_DIR_DEATAIL_LONG_LAT
     */
    public static final int COMPASS_SRV_MANAGER_GET_VEHICLE_COMPASS_DISPLAY
            = COMPASS_HMI_HEADER_ID_START + 97;


    /**
     *  Constant for COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_NOT_HAPPEN
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_NOT_HAPPEN
            = COMPASS_HMI_HEADER_ID_START + 98;


    /**
     *  COMPASS_SRV_COMPASS_MANAGER_NOTIFY_DIR_TO_IPC_598
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_NOTIFY_DIR_TO_IPC_598
            = COMPASS_HMI_HEADER_ID_START + 99;

    /**
     * COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_IGNITION_STATUS
     */
    public static final int COMPASS_COMPASSCPUMANAGER_ICPUCOMSERVICELISTENER_IGNITION_STATUS
            = COMPASS_HMI_HEADER_ID_START + 100;

    /**
     * COMPASS_SRV_MANAGER_GET_VEHICLE_COMPASS_DISPLAY_HEADING
     */
    public static final int COMPASS_SRV_MANAGER_GET_VEHICLE_COMPASS_DISPLAY_HEADING
            = COMPASS_HMI_HEADER_ID_START + 101;
    /**
     * COMPASS_SRV_FEATURE_SET_SERVICE_CONNECTED_WITH_LOFC_STATUS
     */
    public static final int COMPASS_SRV_FEATURE_SET_SERVICE_CONNECTED_WITH_LOFC_STATUS
            = COMPASS_HMI_HEADER_ID_START + 102;

    /**
     * COMPASS_SRV_FEATURE_SET_SERVICE_DISCONNECTED
     */
    public static final int COMPASS_SRV_FEATURE_SET_SERVICE_DISCONNECTED
            = COMPASS_HMI_HEADER_ID_START + 103;

    /**
     * COMPASS_SRV_GNSS_MEASUREMENT_EVENT_RECEIVED
     */
    public static final int COMPASS_SRV_GNSS_MEASUREMENT_EVENT_RECEIVED
            = COMPASS_HMI_HEADER_ID_START + 104;

    /**
     * LOCATION_TRACKER_GNSS_CALLBACK_REGISTERED
     */
    public static final int LOCATION_TRACKER_GNSS_CALLBACK_REGISTERED
            = COMPASS_HMI_HEADER_ID_START + 105;

    /**
     * LOCATION_TRACKER_GNSS_CALLBACK_UNREGISTERED
     */
    public static final int LOCATION_TRACKER_GNSS_CALLBACK_UNREGISTERED
            = COMPASS_HMI_HEADER_ID_START + 106;

    /**
     * LOCATION_MANAGER_IS_NULL
     */
    public static final int LOCATION_MANAGER_IS_NULL = COMPASS_HMI_HEADER_ID_START + 107;

    /**
     * GPS_ENABLE_STATUS
     */
    public static final int GPS_ENABLE_STATUS = COMPASS_HMI_HEADER_ID_START + 108;

    /**
     * GPS_IS_DISABLE
     */
    public static final int GPS_IS_DISABLE = COMPASS_HMI_HEADER_ID_START + 109;

    /**
     * LOCATION_TRACKER_ALREADY_REQUESTED
     */
    public static final int LOCATION_TRACKER_ALREADY_REQUESTED = COMPASS_HMI_HEADER_ID_START + 110;

    /**
     * COMPASS_SRV_MANAGER_NAV_ICON_INSTANCE_IS_NULL
     */
    public static final int COMPASS_SRV_MANAGER_NAV_ICON_INSTANCE_IS_NULL = COMPASS_HMI_HEADER_ID_START + 111;

    /**
     * COMPASS_SRV_MANAGER_TIMER_IS_ALREADY_RUNNING
     */
    public static final int COMPASS_SRV_MANAGER_TIMER_IS_ALREADY_RUNNING = COMPASS_HMI_HEADER_ID_START + 112;

    /**
     * COMPASS_SRV_MANAGER_TIMER_GET_CANCLE_AFTER_GETTING_INSTANCE
     */
    public static final int COMPASS_SRV_MANAGER_TIMER_GET_CANCLE_AFTER_GETTING_INSTANCE
            = COMPASS_HMI_HEADER_ID_START + 113;

    /**
     * COMPASS_SRV_MANAGER_TIMER_ONTICK_CALLED
     */
    public static final int COMPASS_SRV_MANAGER_TIMER_ONTICK_CALLED = COMPASS_HMI_HEADER_ID_START + 114;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_REQUESTED
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_STATUS_BAR_API_CALL_REQUESTED
            = COMPASS_HMI_HEADER_ID_START + 115;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_SEND_COMPASS_CPU_COMMAND
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_SEND_COMPASS_CPU_COMMAND
            = COMPASS_HMI_HEADER_ID_START + 116;

    /**
     * COMPASS_SRV_MANAGER_ONCONFIGURATIONCHANGED
     */
    public static final int COMPASS_SRV_MANAGER_ONCONFIGURATIONCHANGED
            = COMPASS_HMI_HEADER_ID_START + 117;
    /**
     * COMPASS_SRV_MANAGER_MENU_BAR_SUPPORT_STATUS
     */
    public static final int COMPASS_SRV_MANAGER_MENU_BAR_SUPPORT_STATUS
            = COMPASS_HMI_HEADER_ID_START + 118;

    /**
     * COMPASS_SRV_COMPASS_MANAGER_MENU_BAR_API_CALL_REQUESTED
     */
    public static final int COMPASS_SRV_COMPASS_MANAGER_MENU_BAR_API_CALL_REQUESTED
            = COMPASS_HMI_HEADER_ID_START + 119;

    /**
     * COMPASS_SRV_MANAGER_MENUBAR_INSTANCE_IS_NULL
     */
    public static final int COMPASS_SRV_MANAGER_MENUBAR_INSTANCE_IS_NULL
            = COMPASS_HMI_HEADER_ID_START + 120;

    /**
     * COMPASS_SRV_MANAGER_RESOURCE_VALUE_OF_DIR
     */
    public static final int COMPASS_SRV_MANAGER_RESOURCE_VALUE_OF_DIR
            = COMPASS_HMI_HEADER_ID_START + 121;

    public static final int COMPASS_SERVICE_ONSTACKCHANGE = COMPASS_HMI_HEADER_ID_START + 122;

    public static final int COMPASS_SERVICE_ONCREATE = COMPASS_HMI_HEADER_ID_START + 123;


    public static final int COMPASS_MANAGER_UPDATEMENUBAR = COMPASS_HMI_HEADER_ID_START + 124;
    public static final int COMPASS_DIRECTION_BITMAPS_OF_TEXT = COMPASS_HMI_HEADER_ID_START + 125;

    /**
     * COMPASS_DIRECTION_DRAWABLE_RESOURCE_RUNTIME_EXCEPTION
     */
    public static final int COMPASS_DIRECTION_DRAWABLE_RESOURCE_RUNTIME_EXCEPTION = COMPASS_HMI_HEADER_ID_START + 126;

    /**
     * COMPASS_DIRECTION_DRAWABLE_RESOURCE_EXCEPTION
     */
    public static final int COMPASS_DIRECTION_DRAWABLE_RESOURCE_EXCEPTION = COMPASS_HMI_HEADER_ID_START + 127;



    /**
     * Default constructor.
     */
    private CompassServiceLogIds() {

    }


}