/**
 * @file ComfortSeatInterfaceConstants.java
 * @brief ComfortSeatInterfaceConstants class holds the constants related to Comfort seat service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.lib.comfortseatserviceinterface;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief ComfortSeatInterfaceConstants contains ids to provide functionality in ComfortSeatService.
 */

public class ComfortSeatInterfaceConstants {

    /**
     * Constant to check default setting value.
     */
    public static final int DEFAULT_SETTING_VALUE = 0;

    /**
     * Constant to hold zero index value.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Constant to denote invalid int value.
     */
    public static final int INVALID_VALUE = -1;

    /**
     * Constant for Comfort seat shortcut fail status.
     */
    public static final int COMFORT_SHORTCUT_FAIL_STATUS = -99;

    /**
     * Constant for comfort seat package name.
     */
    public static final String COMFORT_SEAT_PACKAGE_NAME =
        "com.mitsubishielectric.ahu.appservice.vehicleservice";

    /**
     * Constant for comfort seat class name.
     */
    public static final String COMFORT_SEAT_CLASS_NAME =
        ".comfortseatservice.ComfortSeatService";

    /**
     * Initialize a string for short cut name.
     */
    public static final String SHORTCUT_NAME_KEY = "SHORTCUT_NAME_KEY";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_WIDGET_CLICKED = "ACTION_WIDGET_CLICKED";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String KEY_DELETE_SHORTCUT = "delete_shortcut";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_SHORTCUT_UPDATE = "com.mitsubishielectric.ahu.app.climate.SHORTCUT_UPDATE";

    /**
     * Constant for permission for sending BroadCast from HMI.
     */
    public static final String BROADCAST_PERMISSION_CLIMATE_HMI
            = "com.mitsubishielectric.ahu.app.climate.ACCESS_COMFORT_SERVICE_HMI_BROADCAST";

    /**
     * Initialize a string for short cut widget clicked.
     */
    //public static final String ACTION_SHORTCUT_CLICK = "com.mitsubishielectric.ahu.app.climate.SHORTCUT_CLICK";

    /**
     * Initialize a string for short cut widget clicked.
     */
    public static final String ACTION_SHORTCUT_UPDATE_VIEW =
        "com.mitsubishielectric.ahu.app.climate.SHORTCUT_UPDATE_VIEW";

    /**
     * Key for holding shortcut action.
     */
    public static final String KEY_SHORTCUT_ACTION = "ACTION_SHORTCUT";

    /**
     * Key for holding shortcut pressed status.
     */
    public static final String SHORTCUT_FEATURE_ID = "SHORTCUT_FEATURE_ID";

    /**
     * Key for holding shortcut pressed status.
     */
    public static final String SHORTCUT_WIDGET_ID = "SHORTCUT_WIDGET_ID";

    /**
     * Key for holding shortcut widget IDs.
     */
    public static final String KEY_WIDGET_IDS = "WIDGET_IDS";

    /**
     * Key for holding shortcut comfort ID.
     */
    public static final String KEY_COMFORT_ID = "COMFORT_ID";

    /**
     * Key for holding Comfort Shortcut list.
     */
    public static final String KEY_COMFORT_SHORTCUT_LIST = "COMFORT_SHORTCUT_LIST";

    /**
     * Key for holding updated Comfort Shortcut list.
     */
    public static final String KEY_COMFORT_SHORTCUT_LIST_ITEM = "COMFORT_SHORTCUT_LIST_ITEM";

    /**
     * Key for holding whether status is DD or not.
     */
    public static final String KEY_COMFORT_SHORTCUT_IS_DD_STATUS = "COMFORT_SHORTCUT_IS_DD_STATUS";

    /**
     * Key for holding Comfort Seat max level.
     */
    public static final String KEY_COMFORT_MAX_LEVEL = "COMFORT_SEAT_MAX_LEVEL";

    /**
     * Key for holding Vehicle Model.
     */
    public static final String KEY_VEHICLE_MODEL = "KEY_VEHICLE_MODEL";

    /**
     * Key for holding Comfort update action.
     */
    public static final String KEY_COMFORT_UPDATE_ACTION = "KEY_COMFORT_UPDATE_ACTION";

    /**
     * Key for holding Comfort update action list.
     */
    public static final String ACTION_COMFORT_UPDATE_LIST = "ACTION_COMFORT_UPDATE_LIST";

    /**
     * Key for holding Comfort update action item.
     */
    public static final String ACTION_COMFORT_UPDATE_ITEM = "ACTION_COMFORT_UPDATE_ITEM";

    /**
     * Key for holding Comfort action to notify HMI on initialisation complete event.
     */
    public static final String ACTION_COMFORT_INIT_COMPLETED = "ACTION_COMFORT_INIT_COMPLETED";

    /**
     * Key for holding shortcut.
     */
    public static final String SHORTCUT_FEATURE_KEY = "SHORTCUT_FEATURE_KEY";

    /**
     * Value for holding shortcut.
     */
    public static final String SHORTCUT_FEATURE_VALUE = "SHORTCUT_FEATURE_VALUE";

    /**
     * Value for holding shortcut driver side key
     */
    public static final String KEY_DRIVER_SIDE = "COMFORT_DRIVER_SIDE";

    /**
     * Value for holding screenoff.
     */
    public static final int SCREEN_OFF = 2005;


    /**
     * Constant for Comfort seats features..
     */
    @IntDef({ComfortSeatFeatureId.FRONT_LEFT_HEATED_SEAT,
        ComfortSeatFeatureId.FRONT_RIGHT_HEATED_SEAT,
        ComfortSeatFeatureId.FRONT_LEFT_VENTED_SEAT,
        ComfortSeatFeatureId.FRONT_RIGHT_VENTED_SEAT,
        ComfortSeatFeatureId.HEATED_STEERING_WHEEL})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortSeatFeatureId {
        int FRONT_LEFT_HEATED_SEAT = 100;
        int FRONT_LEFT_HEATED_SEAT_ERROR_STATUS = 101;
        int FRONT_RIGHT_HEATED_SEAT = 102;
        int FRONT_RIGHT_HEATED_SEAT_ERROR_STATUS = 103;
        int FRONT_LEFT_VENTED_SEAT = 104;
        int FRONT_LEFT_VENTED_SEAT_ERROR_STATUS = 105;
        int FRONT_RIGHT_VENTED_SEAT = 106;
        int FRONT_RIGHT_VENTED_SEAT_ERROR_STATUS = 107;
        int HEATED_STEERING_WHEEL = 108;
        int HEATED_STEERING_ERROR_STATUS = 109;
        int HEATED_SEAT_WORKING_STATUS = 110;
        int VENTED_SEAT_WORKING_STATUS = 111;
        int HEATED_STEERING_WHEEL_WORKING_STATUS = 112;
        int DRIVER_HEATED_SEAT_LEVELS = 113;
        int PASS_HEATED_SEAT_LEVELS = 114;
        int DRIVER_VENTED_SEAT_LEVELS = 115;
        int PASS_VENTED_SEAT_LEVELS = 116;
        int HEATED_STEERING_WHEEL_LEVELS = 117;
    }

    /**
     * Constant for Comfort shortCuts.
     * Must be different from VSM Feature Ids for proper DB handling
     */
    @IntDef({ComfortShortCutFeatureId.DRIVER_HEATED_SEAT,
        ComfortShortCutFeatureId.DRIVER_VENTED_SEAT,
        ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT,
        ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT,
        ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
        ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
        ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
        ComfortShortCutFeatureId.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortShortCutFeatureId {
        int DRIVER_HEATED_SEAT = 2000;
        int DRIVER_VENTED_SEAT = 2001;
        int PASSENGER_HEATED_SEAT = 2002;
        int PASSENGER_VENTED_SEAT = 2003;
        int HEATED_STEERING_WHEEL = 2004;
        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_1 = 2006;
        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_3 = 2007;
        int DRIVER_DISTRACTION_JUDGEMENT_TYPE_4 = 2008;
    }

    /**
     * Constant for Error status.
     */
    @IntDef({ErrorStatus.ABSENT,
        ErrorStatus.PRESENT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ErrorStatus {
        int ABSENT = 0;
        int PRESENT = 1;
    }

    /**
     * Constant for Seat zone.
     */
    @IntDef({SeatZone.LEFT,
        SeatZone.RIGHT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatZone {
        int LEFT = 0;
        int RIGHT = 1;
    }

    /**
     * Constant for Seat Position.
     */
    @IntDef({SeatPosition.DRIVER,
        SeatPosition.PASS})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatPosition {
        int DRIVER = 0;
        int PASS = 1;
    }

    /**
     * Driver Distraction Judgment State constants will be added here.
     */
    @IntDef({JudgmentState.RESTRICTED,
        JudgmentState.NOT_RESTRICTED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface JudgmentState {
        int NOT_RESTRICTED = 0;
        int RESTRICTED = 1;
    }

    /**
     * Constant for Seat Level.
     */
    @IntDef({SeatLevel.ABSENT,
        SeatLevel.LEVEL_ONE,
        SeatLevel.LEVEL_TWO,
        SeatLevel.LEVEL_THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface SeatLevel {
        int ABSENT = 0;
        int LEVEL_ONE = 1;
        int LEVEL_TWO = 2;
        int LEVEL_THREE = 3;
    }

    /**
     * Constant for Heated seat status.
     */
    @IntDef({HeatedSeatStatus.OFF,
        HeatedSeatStatus.LEVEL_ONE,
        HeatedSeatStatus.LEVEL_TWO,
        HeatedSeatStatus.LEVEL_THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSeatStatus {
        int OFF = 0;
        int LEVEL_ONE = 1;
        int LEVEL_TWO = 2;
        int LEVEL_THREE = 3;
    }

    /**
     * Constant for Vented seat status.
     */
    @IntDef({VentedSeatStatus.OFF,
        VentedSeatStatus.LEVEL_ONE,
        VentedSeatStatus.LEVEL_TWO,
        VentedSeatStatus.LEVEL_THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VentedSeatStatus {
        int OFF = 0;
        int LEVEL_ONE = 1;
        int LEVEL_TWO = 2;
        int LEVEL_THREE = 3;
    }

    /**
     * Constant for Heated steering status.
     */
    @IntDef({HeatedSteeringStatus.OFF,
        HeatedSteeringStatus.LEVEL_ONE,
        HeatedSteeringStatus.LEVEL_TWO,
        HeatedSteeringStatus.LEVEL_THREE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSteeringStatus {
        int OFF = 0;
        int LEVEL_ONE = 1;
        int LEVEL_TWO = 2;
        int LEVEL_THREE = 3;
    }

    /**
     * Constant for Working condition.
     */
    @IntDef({WorkingConditionStatus.VALID,
        WorkingConditionStatus.INVALID})
    @Retention(RetentionPolicy.SOURCE)
    public @interface WorkingConditionStatus {
        int INVALID = 0;
        int VALID = 1;
    }

    /**
     * Constant for Press Status.
     */
    @IntDef({PressStatus.NOT_PRESSED,
        PressStatus.PRESSED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PressStatus {
        int NOT_PRESSED = 0x00;
        int PRESSED = 0x01;
    }

    /**
     * Constants for Vehicle MOdel.
     */
    @IntDef({
        VehicleModel.TORO,
        VehicleModel.STRADA,
        VehicleModel.BEV,
        VehicleModel.G_CHEROKEE,
        VehicleModel.COMPASS,
        VehicleModel.TORO_MCA,
        VehicleModel.RENEGADE,
        VehicleModel.DUCATO,
        VehicleModel.TIPO,
        VehicleModel.B_UV,
        VehicleModel.FASTBACK,
        VehicleModel.D_UV,
        VehicleModel.HDCC,
        VehicleModel.DT,
        VehicleModel.DS,
        VehicleModel.RU,
        VehicleModel.PROMASTER
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        int TORO = 0;
        int STRADA = 1;
        int BEV = 2;
        int G_CHEROKEE = 3;
        int COMPASS = 4;
        int TORO_MCA = 5;
        int RENEGADE = 6;
        int DUCATO = 7;
        int TIPO = 8;
        int B_UV = 9;
        int FASTBACK = 10;
        int D_UV = 11;
        int HDCC = 12;
        int DT = 13;
        int DS = 14;
        int RU = 15;
        int PROMASTER = 16;
    }

    /**
     * Shortcut update actions defined for receiver registered in Service.
     */

    @IntDef({
        ShortcutAction.DELETE,
        ShortcutAction.UPDATE,
        ShortcutAction.CLICK,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShortcutAction {
        int DELETE = 0;
        int UPDATE = 1;
        int CLICK = 2;
        int LIST_REQUEST = 3;
    }

    /**
     * Constant fpr Command ScreenOffStatus
     */
    @IntDef({
        ScreenOffStatus.ON,
        ScreenOffStatus.OFF
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenOffStatus {
        int OFF = 0;
        int ON = 1;
    }
}