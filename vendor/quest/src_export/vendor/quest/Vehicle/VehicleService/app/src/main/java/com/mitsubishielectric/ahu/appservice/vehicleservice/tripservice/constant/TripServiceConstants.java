/**
 * @file       TripServiceConstants.java
 * @brief      TripServiceConstants class contains all the command related to TripService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.constant;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief TripServiceConstants class contains all the command related to TripService.
 */
public final class TripServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "TRIP_SERVICE";

    /**
     * Constant for Unit Kind Min Range
     */
    public static final int PROPERTY_UNIT_KIND_MIN_RANGE = 13;

    /**
     * Constant for Unit Kind Max Range
     */
    public static final int PROPERTY_UNIT_KIND_MAX_RANGE = 15;

    /**
     * Constant for Value Kind Min Range
     */
    public static final int PROPERTY_VALUE_KIND_MIN_RANGE = 0;

    /**
     * Constant for Value Kind Max Range
     */
    public static final int PROPERTY_VALUE_KIND_MAX_RANGE = 12;

    /**
     * Constant for Proxi Kind Min Range
     */
    public static final int PROPERTY_PROXI_KIND_MIN_RANGE = 900;

    /**
     * Constant for Proxi Kind Max Range
     */
    public static final int PROPERTY_PROXI_KIND_MAX_RANGE = 903;

    /**
     * Constant for Value Kind Min Range
     */
    public static final int PROPERTY_VALUE_TRAVEL_TIME_KIND_MIN_RANGE = 18;

    /**
     * Constant for Value Kind Max Range
     */
    public static final int PROPERTY_VALUE_TRAVEL_TIME_KIND_MAX_RANGE = 23;

    /**
     * Constant for active reset byte
     */
    public static final byte TRIP_ACTIVE_RESET_BYTE = 0x1;

    /**
     * Constant for notactive reset byte
     */
    public static final byte TRIP_NOT_ACTIVE_RESET_BYTE = 0x0;

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for maximum value of average fuel consumption.
     */
    public static final int MAXIMUM_AVERAGE_FUEL_CONSUMPTION_VALUE = 1023;

    /**
     * Constant for maximum value of average speed.
     */
    public static final int MAXIMUM_AVERAGE_SPEED_VALUE = 255;

    /**
     * Constant for maximum value of average fuel consumption.
     */
    public static final int MAXIMUM_PARTIAL_ODOMETER_VALUE = 1048575;

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for invalid int value.
     */
    public static final int INVALID_INT_VALUE = -1;

    /**
     * Constant for single position int value.
     */
    public static final int SINGLE_POSITION_INT_VALUE = 1;

    /**
     * Constant for decimal point value.
     */
    public static final String DECIMAL_STRING_VALUE = ".";

    /**
     * Constant for default byte value F.
     */
    public static final byte DEFAULT_BYTE_VALUE_F = (byte) 0xF;

    /**
     * Constant for default byte value three.
     */
    public static final byte DEFAULT_BYTE_VALUE_THREE = (byte) 0x03;

    /**
     * Constant for default byte value seven.
     */
    public static final byte DEFAULT_BYTE_VALUE_SEVEN = (byte) 0x07;

    /**
     * Constant for maximum value of autonomy distance.
     */
    public static final int MAXIMUM_AUTONOMY_DISTANCE_VALUE = 2047;

    /**
     * Constant for SNA value of fuel consumption range 1.
     */
    public static final int INST_FUEL_CONSUMPTION_SNA_RANGE_1 = 10;

    /**
     * Constant for SNA value of fuel consumption range 2.
     */
    public static final int INST_FUEL_CONSUMPTION_SNA_RANGE_2 = 15;

    /**
     * Constant for SNA value of Travel time hour and minute range 1.
     */
    public static final int TT_MIN_SEC_SNA_RANGE_1 = 60;

    /**
     * Constant for SNA value of Travel time hour and minute range 2.
     */
    public static final int TT_MIN_SEC_SNA_RANGE_2 = 63;

    /**
     * Constant for no information available state.
     */
    public static final String NO_INFORMATION_AVAILABLE_VALUE = "-999";

    /**
     * Constant for the position of Consumption unit in vehicle setup response
     */
    public static final int CONSUMPTION_UNIT_POSITION = 3;
    /**
     * Constant for the position of Telematic ACK postion in vehicle setup response
     */
    public static final int TELEMATIC_ACK_POSITION = 28;
    /**
     * Constant for the position of Distance unit in vehicle setup response
     */
    public static final int DISTANCE_UNIT_POSITION = 5;

    /**
     * Constant for Trip A or Trip B Data byte array length.
     */
    public static final int TRIP_DATA_LENGTH = 10;

    /**
     * Constant for Current Trip Data byte array length.
     */
    public static final int CURRENT_TRIP_DATA_LENGTH = 8;

    /**
     * Constant for MSB position of Average Fuel Consumption.
     */
    public static final int AVERAGE_FUEL_CONSUMPTION_MSB = 0;

    /**
     * Constant for LSB position of Average Fuel Consumption.
     */
    public static final int AVERAGE_FUEL_CONSUMPTION_LSB = 1;

    /**
     * Constant for position of Average Speed.
     */
    public static final int AVERAGE_SPEED = 2;

    /**
     * Constant for MSB position of Partial Odometer.
     */
    public static final int PARTIAL_ODOMETER_MSB = 3;

    /**
     * Constant for Byte 2 position of Partial Odometer.
     */
    public static final int PARTIAL_ODOMETER_BYTE_2 = 4;

    /**
     * Constant for LSB position of Partial Odometer.
     */
    public static final int PARTIAL_ODOMETER_LSB = 5;

    /**
     * Constant for MSB position of Travel Time Hour.
     */
    public static final int TRAVEL_TIME_HOUR_MSB = 6;

    /**
     * Constant for LSB position of Travel Time Hour.
     */
    public static final int TRAVEL_TIME_HOUR_LSB = 7;

    /**
     * Constant for position of Travel Time Minute.
     */
    public static final int TRAVEL_TIME_MINUTE = 8;

    /**
     * Constant for position of Travel Time Second.
     */
    public static final int TRAVEL_TIME_SECOND = 9;

    /**
     * Constant for MSB position of Autonomy Distance.
     */
    public static final int AUTONOMY_DISTANCE_MSB = 0;

    /**
     * Constant for LSB position of Autonomy Distance.
     */
    public static final int AUTONOMY_DISTANCE_LSB = 1;

    /**
     * Constant for position of Fuel Consumption 1.
     */
    public static final int FUEL_CONSUMPTION_1 = 2;

    /**
     * Constant for position of Fuel Consumption 2.
     */
    public static final int FUEL_CONSUMPTION_2 = 3;

    /**
     * Constant for position of Fuel Consumption 3.
     */
    public static final int FUEL_CONSUMPTION_3 = 4;

    /**
     * Constant for MSB position of Total Odometer.
     */
    public static final int TOTAL_ODOMETER_MSB = 5;

    /**
     * Constant for Byte 2 position of Total Odometer.
     */
    public static final int TOTAL_ODOMETER_BYTE_2 = 6;

    /**
     * Constant for LSB position of Total Odometer.
     */
    public static final int TOTAL_ODOMETER_LSB = 7;

    /**
     * Constant for property reset value
     */
    public static final String PROPERTY_RESET_VALUE = "0";

    /**
     * Constant for Expected Travel Time property reset value
     */
    public static final String EXPECTED_TRAVEL_TIME_RESET_VALUE = "0:0:0";

    /**
     * Constant for Travel Time property reset value
     */
    public static final String TRAVEL_TIME_RESET_VALUE = "0:00:00";

    /**
     * Constant for maximum fuel consumption value
     */
    public static final double FUEL_CONSUMPTION_MIN_VALUE = 0;

    /**
     * Constant for minimum fuel consumption value
     */
    public static final double FUEL_CONSUMPTION_MAX_VALUE = 99.9;

    /**
     * Constant for trip A ack
     */
    public static final int TRIP_A_ACK = 0;

    /**
     * Constant for trip B ack
     */
    public static final int TRIP_B_ACK = 0;

    /**
     * Constant for TimeOut 1
     */
    public static final int TIMEOUT_ONE = 5000;

    /**
     * Constant for TimeOut 2
     */
    public static final int TIMEOUT_TWO = 3000;

    /**
     * Constant for TimeOut 3
     */
    public static final int TIMEOUT_THREE = 3000;

    /**
     * Constant for TimeOut 4
     */
    public static final int TIMEOUT_FOUR = 2500;

    /**
     * Constant for default int value.
     */
    public static final int RETRY_COUNT = 3;

    /**
     * Constant for Trip A and Trip B String Array Length
     */
    public static final int TRIP_STRING_LENGTH = 6;

    /**
     * Constant for Trip A and Trip B String Array Length
     */
    public static final int CURRENT_TRIP_STRING_LENGTH = 5;

    /**
     * Constant for Trip Fuel String Array Length
     */
    public static final int FUEL_TRIP_STRING_LENGTH = 6;

    /**
     * Constant for the position of Trip A and Trip B String array
     */
    public static final int AVG_CONSUMPTION_STRING_POSITION = 0;
    public static final int AVG_SPEED_STRING_POSITION = 1;
    public static final int DISTANCE_STRING_POSITION = 2;
    public static final int TT_HOUR_STRING_POSITION = 3;
    public static final int TT_MINUTE_STRING_POSITION = 4;
    public static final int TT_SECOND_STRING_POSITION = 5;

    /**
     * Constant for the position of Current Trip String array
     */
    public static final int RANGE_STRING_POSITION = 0;
    public static final int FUEL_CONSUMPTION_1_STRING_POSITION = 1;
    public static final int FUEL_CONSUMPTION_2_STRING_POSITION = 2;
    public static final int FUEL_CONSUMPTION_3_STRING_POSITION = 3;
    public static final int TOTAL_ODOMETER_STRING_POSITION = 4;

    /**
     * Constant for the position of Fuel Trip String array
     */
    public static final int RANGE_FUEL_STRING_POSITION = 0;
    public static final int CURRENT_ECONOMY_1_STRING_POSITION = 1;
    public static final int CURRENT_ECONOMY_2_STRING_POSITION = 2;
    public static final int CURRENT_ECONOMY_3_STRING_POSITION = 3;
    public static final int AVG_ECONOMY_1_STRING_POSITION = 4;
    public static final int TOTAL_ODOMETER_FUEL_STRING_POSITION = 5;

    /**
     * Constants to hold the position of range in manager class
     */
    public static final int CURRENT_RANGE_STRING_POSITION = 0;

    /**
     * Constants to hold the position of current consumption in manager class
     */
    public static final int CURRENT_FUEL_CONSUMPTION_STRING_POSITION = 1;

    /**
     * Constants to hold the position of current consumption in manager class
     */
    public static final int CURRENT_TOTAL_ODOMETER_STRING_POSITION = 2;

    /**
     * Constants to hold the position of range in manager class
     */
    public static final int FUEL_RANGE_STRING_POSITION = 0;

    /**
     * Constants to hold the position of current consumption in manager class
     */
    public static final int FUEL_CURRENT_ECONOMY_STRING_POSITION = 1;

    /**
     * Constants to hold the position of current consumption in manager class
     */
    public static final int FUEL_AVERAGE_ECONOMY_STRING_POSITION = 2;

    /**
     * Constants to hold the position of current consumption in manager class
     */
    public static final int FUEL_TOTAL_ODOMETER_STRING_POSITION = 3;


    /**
     * Constant ti hold the value of Blank String.
     */
    public static final String BLANK_STRING = "";

    /**
     * Constant for Kind Type
     */
    @IntDef({
        KindType.INVALID,
        KindType.PROPERTY_VALUE,
        KindType.PROPERTY_UNIT,
        KindType.PROPERTY_PROXI
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface KindType {
        int INVALID = -1;
        int PROPERTY_VALUE = 0;
        int PROPERTY_UNIT = 1;
        int PROPERTY_PROXI = 2;
    }

    /**
     * Constant for Kind Type
     */
    @IntDef({
            DistanceUnit.INVALID,
            DistanceUnit.DISTANCE_KM,
            DistanceUnit.DISTANCE_MI
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DistanceUnit {
        int INVALID = -1;
        int DISTANCE_KM = 0;
        int DISTANCE_MI = 1;
    }

    /**
     * Constant for Kind Type
     */
    @IntDef({
            ConsumptionUnit.INVALID,
            ConsumptionUnit.CONSUMPTION_KM_PER_LITER,
            ConsumptionUnit.CONSUMPTION_LITER_PER_HUNDRED_KM,
            ConsumptionUnit.CONSUMPTION_MPG_UK,
            ConsumptionUnit.CONSUMPTION_MPG_US
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ConsumptionUnit {
        int INVALID = -1;
        int CONSUMPTION_KM_PER_LITER = 0;
        int CONSUMPTION_LITER_PER_HUNDRED_KM = 1;
        int CONSUMPTION_MPG_UK = 2;
        int CONSUMPTION_MPG_US = 3;
    }

    /**
     * Constant for CpuCom related Kind
     */
    @IntDef({
            TripCpuComKindConstants.WORKING_CONDITION,
            TripCpuComKindConstants.TRIP_A,
            TripCpuComKindConstants.TRIP_B,
            TripCpuComKindConstants.TRIP_A_B,
            TripCpuComKindConstants.RESET_TRIP_A_ACK,
            TripCpuComKindConstants.RESET_TRIP_B_ACK,
            TripCpuComKindConstants.IPC_ACK,
            TripCpuComKindConstants.DISTANCE_UNIT,
            TripCpuComKindConstants.CONSUMPTION_UNIT,
            TripCpuComKindConstants.FUEL_TRIP,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripCpuComKindConstants {
        //Should be unique with EtCpuComKindConstants, VehicleControlServiceConstants,
        // HvacCpuComKindConstants ,VsmCpuComKindConstants and ComfortSeatServiceConstants
        int WORKING_CONDITION = 7;
        int TRIP_A = 8;
        int TRIP_B = 9;
        int TRIP_A_B = 10;
        int RESET_TRIP_A_ACK = 11;
        int RESET_TRIP_B_ACK = 12;
        int IPC_ACK = 13;
        int DISTANCE_UNIT = 14;
        int CONSUMPTION_UNIT = 15;
        int  FUEL_TRIP = 27;
    }

    /**
     * Constant for CpuCom related Kind
     */
    @IntDef({
            TripKindType.TRIP_A,
            TripKindType.TRIP_B,
            TripKindType.TRIP_A_B,
            TripKindType.FUEL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripKindType {
        int INVALID = -1;
        int TRIP_A = 0;
        int TRIP_B = 1;
        int TRIP_A_B = 2;
        int FUEL = 3;
    }

    /**
     * Default constructor.
     */
    private TripServiceConstants() {
        /**
         * Default constructor.
         */
    }

}