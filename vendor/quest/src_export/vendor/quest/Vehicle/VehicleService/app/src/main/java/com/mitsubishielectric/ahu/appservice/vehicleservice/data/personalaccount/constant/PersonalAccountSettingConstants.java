/**
 * @file      PersonalAccountSettingConstants.java
 * @brief     Defining constants for PersonalAccountSetting.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.constant;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;

/**
 * @brief Defining constants for PersonalAccountSetting.
 */
public class PersonalAccountSettingConstants {

    /**
     * Constant defining for personal account db URI.
     */
    public static final String URI = "content://"
            + PersonalAccountListenerConstants.PA_PROVIDER_NAME
            + "/" + PersonalAccountListenerConstants.PATH_VEHICLE;

    /**
     * Constants for storing reponse data position.
     */
    public static final int DATA_POSITION_ZERO = 0;
    public static final int DATA_POSITION_ONE = 1;
    public static final int DATA_POSITION_TWO = 2;
    public static final int DATA_POSITION_THREE = 3;
    public static final int DATA_POSITION_FOUR = 4;
    public static final int DATA_POSITION_FIVE = 5;
    public static final int DATA_POSITION_SIX = 6;


    /**
     * Constant for notifying update status to PA service.
     */
    public static final int NO_CHANGE = 1;
    public static final int UPDATE_SUCCEED = 2;

    /**
     * Constants for the response commands of cloud settings.
     */
    public static final int UNIT_SPEED_RESPONSE_COMMAND = 0xb5bd;
    public static final int UNIT_DISTANCE_RESPONSE_COMMAND = 0xb5bd;
    public static final int UNIT_FUEL_CONSUMPTION_RESPONSE_COMMAND = 0xb5bd;
    public static final int UNIT_PRESSURE_RESPONSE_COMMAND = 0xb5bd;
    public static final int UNIT_TEMPERATURE_RESPONSE_COMMAND = 0xb5bd;
    public static final int UNIT_POWER_RESPONSE_COMMAND = 0xb5bd;
    public static final int UNIT_TORQUE_RESPONSE_COMMAND = 0xb5bd;
    public static final int AUTO_ON_COMFORT_RESPONSE_COMMAND = 0xb5b7;


    /**
     * Constant for storing module Id.
     */
    public static final int MODULE_ID = 30;

    /**
     * Constant for storing module Id.
     */
    public static  final int CLOUD_ACCOUNT_DATA_LOADED = 21;
}
