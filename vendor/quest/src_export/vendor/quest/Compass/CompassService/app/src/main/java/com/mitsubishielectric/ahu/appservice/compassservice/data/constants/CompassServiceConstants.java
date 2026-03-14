/**
 * @file       CompassServiceConstants.java
 * @brief      Contains constants values for Compass service.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarita
 */

package com.mitsubishielectric.ahu.appservice.compassservice.data.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief CompassServiceConstants.java: This class contains constants values for compass service.
 */
public final class CompassServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "COMPASS_SERVICE";

    /**
     * Constant for naming format for weekday name.
     */
    public static final String WEEKDAY_NAME_FORMAT = "EEEE";

    /**
     * Constant for naming format of day for date
     */
    public static final String DAY_NAME_FORMAT = "dd";

    /**
     * Constant for naming format of month for date
     */
    public static final String MONTH_NAME_FORMAT = "MMMM";

    /**
     * Constant for naming format of year for date
     */
    public static final String YEAR_NAME_FORMAT = "yyyy";

    /**
     * Compass notification data constants
     */
    public static final int COMPASSDATALENGTH = 5;
    public static final int COMPASSDIRECTIONINDEX = 0;
    public static final int COMPASSDIRECTIONRAWLOWINDEX = 1;
    public static final int COMPASSDIRECTIONRAWHIGHINDEX = 2;
    public static final int COMPASSCALIBRATIONMODEINDEX = 3;
    public static final int COMPASSVARVALUEINDEX = 4;

    /**
     * Constant to check the direction
     */
    public static final int DIRECTION = 1;

    /**
     * Constant to check the date
     */
    public static final int DATE = 2;

    /**
     * Constant to adjust the height for Direction
     */
    public static final float HEIGHT_ADJUST = 5;

    /**
     * Constant to set the key for direction
     */
    public static final String DIRECTION_ID = "direction";

    /**
     * Constant to set the key for date
     */
    public static final String DATE_ID = "date";

    /**
     * Constant to check the North direction
     */
    public static final String NORTH = "N";

    /**
     * Constant to check the North East direction
     */
    public static final String NORTH_EAST = "NE";

    /**
     * Constant to check the East direction
     */
    public static final String EAST = "E";

    /**
     * Constant to check the South East direction
     */
    public static final String SOUTH_EAST = "SE";

    /**
     * Constant to check the South direction
     */
    public static final String SOUTH = "S";

    /**
     * Constant to check the South west direction
     */
    public static final String SOUTH_WEST = "SW";

    /**
     * Constant to check the West direction
     */
    public static final String WEST = "W";

    /**
     * Constant to check the North East direction
     */
    public static final String NORTH_WEST = "NW";

    /**
     * Constant to denote binder type.
     */
    public static final String VEHICLE_BINDER_TYPE = "binderType";

    /**
     * Constant to denote remote exception.
     */
    public static final String REMOTE_EXCEPTION = "RemoteExcepetion occured";

    /**
     * Constant to denote remote exception.
     */
    public static final String INVALID_LISTENER = "Invalid CompassServiceListener";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant to indicate service class name
     */
    public static final String CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.compassservice.CompassService";

    /**
     * Constant to indicate service class name
     */
    public static final String DEFAULT_DIR_VAL = "--";

    /**
     * Constant for SNA value
     */
    public static final double SNA = -1.00;

    /**
     * Constant for invalid degree
     */
    public static final double NA = -2.00;

    /**
     * Constant for zero degree
     */
    public static final double ZERO_DEGREE = 0.00;

    /**
     * Constant to indicate service class namenotifying direction to hmi text
     */
    public static final String COMPASS_NOTIFY_DIRETION_TO_COMPASSHMI = "notifying direction to Compass HMI";

    /**
     * Constant to indicate extra value text
     */
    public static final String COMPASS_GET_EXTRA_VALUE = "getExtra value== ";

    /**
     * Constant for SNA
     */
    public static final String SNA_D = "SNA";

    /**
     * Constant for positive swift point deviation value
     */
    public static final double G_CHEROKEE_POSITIVE_DEVIATION = 2.5;

    /**
     * Constant for negative swift point deviation value
     */
    public static final double G_CHEROKEE_NEGETIVE_DEVIATION = -2.5;

    /**
     * Constant for WL initial degree
     */
    public static final double G_CHEROKEE_INITIAL_DEGREE = 0.00;

    /**
     * Constant to define IGN status index position
     */
    public static final int INDEX_POSITION = 1;

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = ".FeatureSetService";

    /**
     * Variable to denote package name of hmi common resources.
     */
    public static final String RES_MGR_PKG_NAME = "hmi.common.resources";

    public static final long TIME_OUT = 1500;

    public static final long TIMER_INTERVAL = 500;
    public static final String NAVI_PACKAGE_NAME = "com.tomtom.r1navapp";
    public static final int RUNNING_TASK_BASE_INDEX = 0;
    public static final String RESOURSE_TYPE_DRAWABLE = "drawable";

    /**
     * Constant for timer delay
     */
    public static final int TIMER_DELAY = 1500;

    /**
     * Constant for reset direction timer delay
     */
    public static final int TIMER_DELAY_RESET_DIRECTION = 500;


    /**
     * Constants to define the vehicle model
     */
    @StringDef({
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.BEV,
            VehicleModel.TORO_MCA,
            VehicleModel.CHEROKEE,
            VehicleModel.RENEGADE,
            VehicleModel.TIPO,
            VehicleModel.MX,
            VehicleModel.V_363,
            VehicleModel.V_376,
            VehicleModel.V_598,
            VehicleModel.DT,
            VehicleModel.DJD2,
            VehicleModel.DS,
            VehicleModel.RU,
            VehicleModel.V_637,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String TORO = "Toro";
        String STRADA = "Strada";
        String BEV = "500BEV";
        String TORO_MCA = "Toro MCA";
        String CHEROKEE = "G.Cherokee";
        String RENEGADE = "Renegade";
        String TIPO = "Tipo";
        String MX = "Compass";
        String V_363 = "363";
        String V_376 = "376";
        String V_598 = "598";
        String DT = "DT";
        String DT25 = "DT25";
        String DJD2 = "DJ/D2";
        String DS = "DS";
        String RU = "RU";
        String V_637 = "637MCA";
    }

    /**
     * Constants for Vehicle config.
     */
    @StringDef({
            VehicleProxy.COMPASS_DISPLAY,
            VehicleProxy.VEHICLE_MODEL,
            VehicleProxy.DISPLAY_COMPASS_HEADING
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String COMPASS_DISPLAY = "PROXI_COMPASS_DISPLAY";
        String DISPLAY_COMPASS_HEADING = "PNET_PROXI_DISPLAY_COMPASS_HEADING_PRESENT";
    }

    /**
     * @brief Compass Display status parameter.
     */
    @IntDef({
            CompassDisplay.ABSENT,
            CompassDisplay.PRESENT_ON_VP,
            CompassDisplay.PRESENT_ON_IPC,
            CompassDisplay.PRESENT_ON_IPC_AND_VP
    })


    @Retention(RetentionPolicy.SOURCE)
    public @interface CompassDisplay {
        int ABSENT = 0;
        int PRESENT_ON_VP = 1;
        int PRESENT_ON_IPC = 2;
        int PRESENT_ON_IPC_AND_VP = 3;
    }

    /**
     * @brief  Display Compass Heading status parameter.
     */
    @IntDef({
            DisplayCompassHeading.NOT_SET,
            DisplayCompassHeading.SET
    })


    @Retention(RetentionPolicy.SOURCE)
    public @interface DisplayCompassHeading {
        int NOT_SET = 0;
        int SET = 1;
    }

    @Retention(RetentionPolicy.SOURCE)
    public @interface MxDirection {
        int CMP_N = 0;
        int CMP_N_E = 1;
        int CMP_E = 2;
        int CMP_S_E = 3;
        int CMP_S = 4;
        int CMP_S_W = 5;
        int CMP_W = 6;
        int CMP_N_W = 7;
        int CMP_SNA = 15;

    }

    /**
     * Constants for Ignition status.
     */
    @IntDef({
            IgnitionStatus.INITIALIZATION,
            IgnitionStatus.IGNITION_OFF,
            IgnitionStatus.IGNITION_ON,
            IgnitionStatus.IGNITION_PRE_START,
            IgnitionStatus.IGNITION_START,
            IgnitionStatus.IGNITION_CRANKING,
            IgnitionStatus.IGNITION_ON_ENGINE_ON,
            IgnitionStatus.IGNITION_PRE_OFF,
            IgnitionStatus.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface IgnitionStatus {
        int INITIALIZATION = 0;
        int IGNITION_OFF = 2;
        int IGNITION_ON = 4;
        int IGNITION_PRE_START = 5;
        int IGNITION_START = 6;
        int IGNITION_CRANKING = 7;
        int IGNITION_ON_ENGINE_ON = 8;
        int IGNITION_PRE_OFF = 10;
        int SNA = 15;
    }

    /**
     * Constants for Resource Name of Direction.
     */
    @StringDef({
            DirectionResName.NORTH,
            DirectionResName.SOUTH,
            DirectionResName.EAST,
            DirectionResName.WEST,
            DirectionResName.NORTH_EAST,
            DirectionResName.NORTH_WEST,
            DirectionResName.SOUTH_EAST,
            DirectionResName.SOUTH_WEST,
            DirectionResName.SNA
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface DirectionResName {
        String NORTH = "item_selector_navigation_north";
        String SOUTH = "item_selector_navigation_south";
        String EAST = "item_selector_navigation_east";
        String WEST = "item_selector_navigation_west";
        String NORTH_EAST = "item_selector_navigation_north_east";
        String NORTH_WEST = "item_selector_navigation_north_west";
        String SOUTH_EAST = "item_selector_navigation_south_east";
        String SOUTH_WEST = "item_selector_navigation_south_west";
        String SNA = "item_selector_navi";
    }

    /**
     * Default constructor.
     */
    private CompassServiceConstants() {

    }

}
