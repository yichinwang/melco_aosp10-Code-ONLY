/**
 * @file TripServiceInterfaceConstants.java
 * @brief TripServiceInterfaceConstants class contains constants related to TripService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.lib.tripserviceinterface;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief TripServiceInterfaceConstants class contains constants related to TripService.
 */
public class TripServiceInterfaceConstants {

    /**
     * Constant to denote TripService package name.
     */
    public static final String TRIP_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.vehicleservice";

    /**
     * Constant to denote TripService class name.
     */
    public static final String TRIP_SERVICE_CLASS_NAME = ".tripservice.TripService";

    /**
     * Constant to denote VehicleService package name.
     */
    public static final String VEHICLE_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.vehicleservice";

    /**
     * Constant to denote VehicleService class name.
     */
    public static final String VEHICLE_SERVICE_CLASS_NAME = ".VehicleService";

    /**
     * Constant for Invalid value.
     */
    public static final String INVALID_VALUE = "-1";

    /**
     * Constant for no information available state.
     */
    public static final String NO_INFORMATION_AVAILABLE_VALUE = "-999";

    /**
     * Constant for Expected Travel Time property reset value
     */
    public static final String EXPECTED_TRAVEL_TIME_RESET_VALUE = "0:0:0";

    /**
     * Constant for Expected Travel Time empty value
     */
    public static final String EXPECTED_TRAVEL_TIME_EMPTY_VALUE = "--:--:--";

    /**
     * Constant to store dash character
     */
    public static final String DASH = "--";

    /**
     * Constant for Travel Time property reset value.
     */
    public static final String TRAVEL_TIME_RESET_VALUE = "0:00:00";


    /**
     * @brief Constants for TripService kinds.
     */
    @IntDef({
            Kind.INVALID,

            Kind.AVG_FUEL_CONSUMPTION_A_VALUE,
            Kind.AVG_SPEED_A_VALUE,
            Kind.DISTANCE_A_VALUE,
            Kind.TRAVEL_TIME_A_VALUE,
            Kind.AVG_FUEL_CONSUMPTION_B_VALUE,
            Kind.AVG_SPEED_B_VALUE,
            Kind.DISTANCE_B_VALUE,
            Kind.TRAVEL_TIME_B_VALUE,
            Kind.RANGE_A_B_VALUE,
            Kind.INST_FUEL_CONSUMPTION_A_B,
            Kind.TOTAL_DISTANCE_A_B,
            Kind.DISTANCE_UNIT,
            Kind.FUEL_CONSUMPTION_UNIT,
            Kind.SPEED_UNIT,
            Kind.RESET_TRIP_A,
            Kind.RESET_TRIP_B,
            Kind.TRIP_AVAILABILITY,
            Kind.RANGE_FUEL_VALUE,
            Kind.CURRENT_ECONOMY_FUEL_VALUE,
            Kind.AVERAGE_ECONOMY_FUEL_VALUE,


            Kind.AVG_FUEL_CONSUMPTION_A_VALUE_ACK,
            Kind.AVG_SPEED_A_VALUE_ACK,
            Kind.DISTANCE_A_VALUE_ACK,
            Kind.TRAVEL_TIME_A_VALUE_ACK,
            Kind.AVG_FUEL_CONSUMPTION_B_VALUE_ACK,
            Kind.AVG_SPEED_B_VALUE_ACK,
            Kind.DISTANCE_B_VALUE_ACK,
            Kind.TRAVEL_TIME_B_VALUE_ACK,
            Kind.RANGE_A_B_VALUE_ACK,
            Kind.INST_FUEL_CONSUMPTION_A_B_ACK,
            Kind.TOTAL_DISTANCE_A_B_ACK,
            Kind.DISTANCE_UNIT_ACK,
            Kind.FUEL_CONSUMPTION_UNIT_ACK,
            Kind.SPEED_UNIT_ACK,
            Kind.RESET_TRIP_A_ACK,
            Kind.RESET_TRIP_B_ACK,
            Kind.TRIP_AVAILABILITY_ACK,

            Kind.AVG_FUEL_CONSUMPTION_A_VALUE_ERR,
            Kind.AVG_SPEED_A_VALUE_ERR,
            Kind.DISTANCE_A_VALUE_ERR,
            Kind.TRAVEL_TIME_A_VALUE_ERR,
            Kind.AVG_FUEL_CONSUMPTION_B_VALUE_ERR,
            Kind.AVG_SPEED_B_VALUE_ERR,
            Kind.DISTANCE_B_VALUE_ERR,
            Kind.TRAVEL_TIME_B_VALUE_ERR,
            Kind.RANGE_A_B_VALUE_ERR,
            Kind.INST_FUEL_CONSUMPTION_A_B_ERR,
            Kind.TOTAL_DISTANCE_A_B_ERR,
            Kind.DISTANCE_UNIT_ERR,
            Kind.FUEL_CONSUMPTION_UNIT_ERR,
            Kind.SPEED_UNIT_ERR,
            Kind.RESET_TRIP_A_ERR,
            Kind.RESET_TRIP_B_ERR,
            Kind.TRIP_AVAILABILITY_ERR,

            Kind.PROXI_CLUSTER_DISPLAY_TYPE,
            Kind.PROXI_BRAND_CONFIGURATION_2,
            Kind.PROXI_FUEL_TYPE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Kind {
        int INVALID = -1;

        int AVG_FUEL_CONSUMPTION_A_VALUE = 0;
        int AVG_SPEED_A_VALUE = 1;
        int DISTANCE_A_VALUE = 2;
        int TRAVEL_TIME_A_VALUE = 3;
        int AVG_FUEL_CONSUMPTION_B_VALUE = 4;
        int AVG_SPEED_B_VALUE = 5;
        int DISTANCE_B_VALUE = 6;
        int TRAVEL_TIME_B_VALUE = 7;
        int RANGE_A_B_VALUE = 8;
        int INST_FUEL_CONSUMPTION_A_B = 9;
        int TOTAL_DISTANCE_A_B = 12;
        int DISTANCE_UNIT = 13;
        int FUEL_CONSUMPTION_UNIT = 14;
        int SPEED_UNIT = 15;
        int RESET_TRIP_A = 16;
        int RESET_TRIP_B = 17;
        int TRAVEL_TIME_A_HOUR_VALUE = 18;
        int TRAVEL_TIME_B_HOUR_VALUE = 19;
        int TRAVEL_TIME_A_MINUTE_VALUE = 20;
        int TRAVEL_TIME_B_MINUTE_VALUE = 21;
        int TRAVEL_TIME_A_SECOND_VALUE = 22;
        int TRAVEL_TIME_B_SECOND_VALUE = 23;
        int TRIP_AVAILABILITY = 24;
        int RANGE_FUEL_VALUE = 50;
        int CURRENT_ECONOMY_FUEL_VALUE = 51;
        int AVERAGE_ECONOMY_FUEL_VALUE = 52;
        int TOTAL_DISTANCE_FUEL = 53;

        int AVG_FUEL_CONSUMPTION_A_VALUE_ACK = 300;
        int AVG_SPEED_A_VALUE_ACK = 301;
        int DISTANCE_A_VALUE_ACK = 302;
        int TRAVEL_TIME_A_VALUE_ACK = 303;
        int AVG_FUEL_CONSUMPTION_B_VALUE_ACK = 304;
        int AVG_SPEED_B_VALUE_ACK = 305;
        int DISTANCE_B_VALUE_ACK = 306;
        int TRAVEL_TIME_B_VALUE_ACK = 307;
        int RANGE_A_B_VALUE_ACK = 308;
        int INST_FUEL_CONSUMPTION_A_B_ACK = 309;
        int TOTAL_DISTANCE_A_B_ACK = 312;
        int DISTANCE_UNIT_ACK = 313;
        int FUEL_CONSUMPTION_UNIT_ACK = 314;
        int SPEED_UNIT_ACK = 315;
        int RESET_TRIP_A_ACK = 316;
        int RESET_TRIP_B_ACK = 317;
        int TRAVEL_TIME_A_HOUR_VALUE_ACK = 318;
        int TRAVEL_TIME_B_HOUR_VALUE_ACK = 319;
        int TRAVEL_TIME_A_MINUTE_VALUE_ACK = 320;
        int TRAVEL_TIME_B_MINUTE_VALUE_ACK = 321;
        int TRAVEL_TIME_A_SECOND_VALUE_ACK = 322;
        int TRAVEL_TIME_B_SECOND_VALUE_ACK = 323;
        int TRIP_AVAILABILITY_ACK = 324;

        int AVG_FUEL_CONSUMPTION_A_VALUE_ERR = 600;
        int AVG_SPEED_A_VALUE_ERR = 601;
        int DISTANCE_A_VALUE_ERR = 602;
        int TRAVEL_TIME_A_VALUE_ERR = 603;
        int AVG_FUEL_CONSUMPTION_B_VALUE_ERR = 604;
        int AVG_SPEED_B_VALUE_ERR = 605;
        int DISTANCE_B_VALUE_ERR = 606;
        int TRAVEL_TIME_B_VALUE_ERR = 607;
        int RANGE_A_B_VALUE_ERR = 608;
        int INST_FUEL_CONSUMPTION_A_B_ERR = 609;
        int TOTAL_DISTANCE_A_B_ERR = 612;
        int DISTANCE_UNIT_ERR = 613;
        int FUEL_CONSUMPTION_UNIT_ERR = 614;
        int SPEED_UNIT_ERR = 615;
        int RESET_TRIP_A_ERR = 616;
        int RESET_TRIP_B_ERR = 617;
        int TRAVEL_TIME_A_HOUR_VALUE_ERR = 618;
        int TRAVEL_TIME_B_HOUR_VALUE_ERR = 619;
        int TRAVEL_TIME_A_MINUTE_VALUE_ERR = 620;
        int TRAVEL_TIME_B_MINUTE_VALUE_ERR = 621;
        int TRAVEL_TIME_A_SECOND_VALUE_ERR = 622;
        int TRAVEL_TIME_B_SECOND_VALUE_ERR = 623;
        int TRIP_AVAILABILITY_ERR = 624;

        int PROXI_CLUSTER_DISPLAY_TYPE = 900;
        int PROXI_BRAND_CONFIGURATION_2 = 901;
        int PROXI_FUEL_TYPE = 902;
        int PROXI_VEHICLE_LINE_CONFIGURATION = 903;
    }

    /**
     * @brief Constants for Unit values.
     */
    @IntDef({
            Unit.INVALID,
            Unit.UNIT_DISTANCE_KM,
            Unit.UNIT_DISTANCE_MI,
            Unit.UNIT_CONSUMPTION_KM_PER_LITER,
            Unit.UNIT_CONSUMPTION_LITER_PER_HUNDRED_KM,
            Unit.UNIT_CONSUMPTION_MPG,
            Unit.UNIT_SPEED_KPH,
            Unit.UNIT_SPEED_MPH,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Unit {
        int INVALID = -1;
        int UNIT_DISTANCE_KM = 0;
        int UNIT_DISTANCE_MI = 1;
        int UNIT_CONSUMPTION_KM_PER_LITER = 2;
        int UNIT_CONSUMPTION_LITER_PER_HUNDRED_KM = 3;
        int UNIT_CONSUMPTION_MPG = 4;
        int UNIT_SPEED_KPH = 5;
        int UNIT_SPEED_MPH = 6;
    }

    /**
     * @brief Constants for EtService values.
     */
    @IntDef({
            ErrorStatus.INVALID,
            ErrorStatus.ERR_SEND_IN_UART,
            ErrorStatus.ERR_SEND_CMD_NOT_EXIST,
            ErrorStatus.ERR_SEND_PERMISSION_DENIED,
            ErrorStatus.ERR_SUBS_CMD_PERMISSION_DENIED
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ErrorStatus {
        int INVALID = -1;
        int ERR_SEND_IN_UART = 0;
        int ERR_SEND_CMD_NOT_EXIST = 1;
        int ERR_SEND_PERMISSION_DENIED = 2;
        int ERR_SUBS_CMD_PERMISSION_DENIED = 3;
    }

    /**
     * @brief Constants for EtService values.
     */
    @IntDef({
            Acknowledgement.INVALID,
            Acknowledgement.ACK_OK,
            Acknowledgement.ACK_KO,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Acknowledgement {
        int INVALID = -1;
        int ACK_KO = 0;
        int ACK_OK = 1;
    }

    /**
     * Constants values for Build Configuration proxy parameter.
     */
    @StringDef({
            BuildConfiguration2Type.INVALID,
            BuildConfiguration2Type.UNBRANDED,
            BuildConfiguration2Type.FIAT,
            BuildConfiguration2Type.LANCIA,
            BuildConfiguration2Type.ALFA_ROMEO,
            BuildConfiguration2Type.FIAT_PROFESSIONAL,
            BuildConfiguration2Type.ABARTH,
            BuildConfiguration2Type.MASERATI,
            BuildConfiguration2Type.FERRARI,
            BuildConfiguration2Type.CHRYSLER,
            BuildConfiguration2Type.DODGE,
            BuildConfiguration2Type.JEEP,
            BuildConfiguration2Type.RAM,
            BuildConfiguration2Type.SRT,
            BuildConfiguration2Type.PSA_CITROGEN,
            BuildConfiguration2Type.PSA_PEUGEOT,
            BuildConfiguration2Type.FORD,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BuildConfiguration2Type {
        String INVALID = "-1";
        String UNBRANDED = "0";
        String FIAT = "1";
        String LANCIA = "2";
        String ALFA_ROMEO = "3";
        String FIAT_PROFESSIONAL = "4";
        String ABARTH = "5";
        String MASERATI = "6";
        String FERRARI = "7";
        String CHRYSLER = "8";
        String DODGE = "9";
        String JEEP = "10";
        String RAM = "11";
        String SRT = "12";
        String PSA_CITROGEN = "13";
        String PSA_PEUGEOT = "14";
        String FORD = "15";
    }

    /**
     * Constant for Cluster Display Type
     */
    @StringDef({
            ClusterDisplayType.NO_DISPLAY_AVAILABLE,
            ClusterDisplayType.BASE_DISPLAY,
            ClusterDisplayType.MEDIUM_DISPLAY,
            ClusterDisplayType.HIGH_DISPALY,
            ClusterDisplayType.TFT_B_W_DISPLAY,
            ClusterDisplayType.TFT_COLOR_DISPLAY,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClusterDisplayType {
        String INVALID = "-1";
        String NO_DISPLAY_AVAILABLE = "0";
        String BASE_DISPLAY = "1";
        String MEDIUM_DISPLAY = "2";
        String HIGH_DISPALY = "3";
        String TFT_B_W_DISPLAY = "4";
        String TFT_COLOR_DISPLAY = "5";
    }

    /**
     * Constants for fuel type.
     */
    @StringDef({
            FuelType.INVALID,
            FuelType.GASOLINE,
            FuelType.DIESEL,
            FuelType.CNG,
            FuelType.GPL,
            FuelType.ELECTRIC,
            FuelType.HYBRID,
            FuelType.FLEX,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FuelType {
        String INVALID = "0";
        String GASOLINE = "1";
        String DIESEL = "2";
        String CNG = "3";
        String GPL = "4";
        String ELECTRIC = "5";
        String HYBRID = "6";
        String FLEX = "7";
    }

    /**
     * @brief Constants for Vehicle line configuration values.
     */
    @IntDef({
            VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA,
            VehicleLineConfiguration.WL,
            VehicleLineConfiguration.RENEGADE,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO = 53;
        int STRADA = 102;
        int WL = 101;
        int RENEGADE = 88;
    }

    /**
     * Id for Trip Availability.
     */

    @IntDef({
            TripAvailability.VALUE_LIST1,
            TripAvailability.VALUE_LIST2,
            TripAvailability.VALUE_LIST3,
            TripAvailability.VALUE_LIST4,
            TripAvailability.VALUE_LIST5,
            TripAvailability.VALUE_LIST6,
            TripAvailability.VALUE_LIST7
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface TripAvailability {
        int VALUE_LIST1 = 1;
        int VALUE_LIST2 = 2;
        int VALUE_LIST3 = 3;
        int VALUE_LIST4 = 4;
        int VALUE_LIST5 = 5;
        int VALUE_LIST6 = 6;
        int VALUE_LIST7 = 7;
    }

    /**
     * Constants for MarketAreaProxy.
     */
    @IntDef({

            MarketAreaProxy.NAFTA,
            MarketAreaProxy.LATAM,
            MarketAreaProxy.EMEA,
            MarketAreaProxy.APAC,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketAreaProxy {

        int NAFTA = 0;
        int EMEA = 1;
        int LATAM = 2;
        int APAC = 3;
    }

    /**
     * Default constructor.
     */
    private TripServiceInterfaceConstants() {
        /**
         * Default constructor.
         */
    }
}