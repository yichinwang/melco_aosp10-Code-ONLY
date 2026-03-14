/**
 * @file       CompassHmiConstant.java
 * @brief      CompassHmiConstant class defines the constant variables used in Compass HMI.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.compass.common.constant;

/**
 * @brief CompassHmiConstant class defines the constant variables used in Compass HMI.
 */
public final class CompassHmiConstant {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "COMPASS_HMI";

    /**
     * Compass service Binder type.
     */
    public static final String COMPASS_BINDER_TYPE = "binderType";

    /**
     * Compass service package name.
     */
    public static final String COMPASS_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice" + ".compassservice";

    /**
     * Compass service class name.
     */
    public static final String COMPASS_SERVICE_CLASS_NAME = ".CompassService";

    /**
     * Constant for default  value.
     */
    public static final int COMPASS_DEFAULT_INT_VALUE = 0;

    /**
     * Constant for default bundle value.
     */
    public static final int DEFAULT_BUNDLE_INT_VALUE = 0;

    /**
     * Constant for initial value of latitude and longitude
     */
    public static final String COMPASS_DEFAULT_VALUE = "--";

    /**
     * Constant to define duration to rotate 1 degree
     */
    public static final int ROTATION_DURATION = 210;

    /**
     * Constant to define pivot for rotation
     */
    public static final float ROTATION_PIVOT = 0.5F;

    /**
     * Constant to define pivot for rotation
     */
    public static final char DEGREE_CHAR = 0x00B0;

    /**
     * Constant to check the direction id
     */
    public static final int DIRECTION_ID = 1;

    /**
     * Constant to check the date id
     */
    public static final int DATE_ID = 2;

    /**
     * Constant to check the acquiring signal
     */
    public static final int DEGREE_ACQUIRING_SIGNAL = -1;

    /**
     * Constant to check the sna signal
     */
    public static final int DEGREE_SNA = -2;

    /**
     * String contant for context null
     */
    public static final String COMPASS_CONTEXT_IS_NULL = "context or property is null.";

    /**
     * Constant for naming format for weekday name.
     */
    public static final String WEEKDAY_NAME_FORMAT = "EEEE";

    /**
     * Constant for naming format of month for date
     */
    public static final String MONTH_NAME_FORMAT = "MMMM";

    /**
     * Constant for naming format of day for date
     */
    public static final String DAY_NAME_FORMAT = "dd";


    /**
     * Constant for naming format of year for date
     */
    public static final String YEAR_NAME_FORMAT = "yyyy";




    /**
     * Constructor of CompassHmiConstant.
     */
    private CompassHmiConstant(){

    }

}
