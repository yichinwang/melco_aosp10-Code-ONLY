/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.vehicleconfig;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class VCConstants {

    public static final String CAN_ARCHI = "CAN_ARCHI";

    public static final String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
    public static final String VEHICLE_MODEL = "VEHICLE_MODEL";
    public static final String VC_VEH_BRAND = "PROXI_BRAND_CONFIGURATION_2";
    public static final String VEHICLE_AUDIO_BRAND = "PROXI_AUDIO_BRAND";
    public static final String VEHICLE_SDARS_PRESENCE = "PROXI_SDARS_PRESENCE";
    public static final String PROXI_COMPASS_DISPLAY = "PROXI_COMPASS_DISPLAY";
    public static final String MARKET_AREA = "PROXI_MARKET_AREA";
    public static final String VC_SpecialPKG = "PROXI_SPECIAL_PACKAGE_VP";
    public static final String COUNTRY_CODE = "PROXI_COUNTRY_CODE";
    public static final String PROXI_TEMPERATURE_DISPLAY = "PROXI_TEMPERATURE_DISPLAY";

    public static final String PNET_VEHICLE_MODEL = "VEHICLE_MODEL";
    public static final String PNET_VEHICLE_LINE_CONFIGURATION = "PNET_PROXI_VEHICLE_LINE";
    public static final String PNET_VC_VEH_BRAND = "PNET_PROXI_VEHICLE_BRAND";
    public static final String PNET_VC_SpecialPKG = "PNET_PROXI_SPECIAL_PACKAGES";
    public static final String PNET_PROXI_DESTINATION = "PNET_PROXI_DESTINATION";
    public static final String PNET_PROXI_COMPASS_DISPLAY = "PROXI_COMPASS_DISPLAY";
    public static final String PNET_VEHICLE_SDARS_PRESENCE = "ME_SDARS_PRESENCE";
    public static final String PNET_VEHICLE_AUDIO_BRAND = "PNET_PROXI_SPLASH_SCREEN_TYPE";
    public static final String PNET_COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";
    public static final String PNET_PROXI_TEMPERATURE_DISPLAY = "PNET_PROXI_DISPLAY_OUTSIDE_TEMPERATURE_PRESENT";
    public static final String PNET_PROXI_SRT_VEHICLE = "PNET_PROXI_SRT_VEHICLE";
    public static final String PNET_PROXI_DRIVE_MODE_FEATURE_PRESENT = "PNET_PROXI_DRIVE_MODE_FEATURE_PRESENT";
    public static final String PNET_PROXI_IDENTIFY_THE_KIND_OF_HYBRID_VEHICLE = "PNET_PROXI_IDENTIFY_THE_KIND_OF_HYBRID_VEHICLE";

    private VCConstants() {
    }

    /**
     * HeatedSeat Level
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HeatedSeatLevel {
        int NOT_USED = 0;
        int LEVEL_1 = 1;
        int LEVEL_2 = 2;
        int LEVEL_3 = 3;
    }

    /**
     * Status for Compass feature
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CompassStatus {
        int ABSENT = 0;
        int PRESENT_ON_VP = 1;
        int PRESENT_ON_IPC = 2;
        int PRESENT_ON_IPC_VP = 3;
    }

    /**
     * Constants for Vehicle Line Configuration value.
     */
    @IntDef({VehicleLineConfiguration.TORO,
            VehicleLineConfiguration.STRADA,
            VehicleLineConfiguration.BEV500,
            VehicleLineConfiguration.WL,
            VehicleLineConfiguration.RENEGADE,
            VehicleLineConfiguration.MP,
            VehicleLineConfiguration.M1,
            VehicleLineConfiguration.M4,
            VehicleLineConfiguration.MV,
            VehicleLineConfiguration.M6,
            VehicleLineConfiguration.TIPO,
            VehicleLineConfiguration.DUCATO,
            VehicleLineConfiguration.UNKNOWN})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleLineConfiguration {
        int TORO = 53;
        int STRADA = 102;
        int BEV500 = 105;
        int WL = 101;
        int RENEGADE = 88;
        int MP = 93;
        int M1 = 86;
        int M4 = 98;
        int MV = 106;
        int M6 = 99;
        int TIPO = 90;
        int DUCATO = 113;
        int D_UV = 110;
        int B_UV = 103;
        int FASTBACK = 111;
        int UNKNOWN = -1;
    }


    /**
     * Constants for Vehicle Model configuration.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String F500BEV = "500BEV";
        String WL = "G.Cherokee";
        String TORO = "Toro";
        String STRADA = "Strada";
        String UNKNOWN = "Unknown";
        String TOROMCA = "Toro MCA";
        String COMPASS = "Compass";
        String RENEGADE = "Renegade";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String D_UV = "598";
        String B_UV = "363";
        String FASTBACK = "376";

        String DT = "DT";
        String DJ_D2 = "DJ/D2";
        String DS = "DS";
        String RU = "RU";
        String Promaster = "637MCA";
    }


    /**
     * Constants for Vehicle Theme Configuration value.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrandConfiguration {
        int UNBRANDED = 0;
        int FIAT = 1;
        int LANCIA = 2;
        int ALFA_REMEO = 3;
        int FIAT_PROFESSIONAL = 4;
        int ABARTH = 5;
        int MASERATI = 6;
        int FERRARI = 7;
        int CHRYSLER = 8;
        int DODGE = 9;
        int JEEP = 10;
        int RAM = 11;
        int SRT = 12;
        int PSA_CITROEN = 13;
        int PSA_PEUGEOT = 14;
        int FORD = 15;
    }

    /**
     * Constants for CAN arch.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface CANArch {
        int UNKNOWN = -1;
        int CAN_ARCH_ALT_LO = 0;
        int CAN_ARCH_ALT_MI = 1;
        int CAN_ARCH_ALT_HI = 2;
        int CAN_ARCH_PNET = 3;
        int CAN_ARCH_CUSW = 4;
    }

    /**
     * Constants for Vehicle Audio Configuration value.
     */
    @IntDef({VehicleAudioConfiguration.UNKNOWN, VehicleAudioConfiguration.NO_BRAND,
            VehicleAudioConfiguration.BEATS_BRAND_WHITE})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleAudioConfiguration {
        int UNKNOWN = -1;
        int NO_BRAND = 0;
        int BEATS_BRAND_WHITE = 1;
    }

    /**
     * Constants for Vehicle Sdars (Sirius MX) Configuration value.
     */
    @IntDef({VehicleSdarsConfiguration.UNKNOWN, VehicleSdarsConfiguration.ABSENT,
            VehicleSdarsConfiguration.PRESENT})
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleSdarsConfiguration {
        int UNKNOWN = -1;
        int ABSENT = 0;
        int PRESENT = 1;
        int PRESENT_X = 2;
    }

    /**
     * Constants for MarketAreaProxy.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketAreaProxy {
        int UNKNOWN = -1;
        int NAFTA = 0;
        int EMEA = 1;
        int LATAM = 2;
        int APAC = 3;
    }

    /**
     * Constants for PNet Vehicle Brand Configuration value.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface BrandConfigurationPNet {
        int PNET_UNBRANDED = 0;
        int PNET_CHRYSLER = 1;
        int PNET_DODGE = 2;
        int PNET_JEEP = 3;
        int PNET_MERCEDES_BENZ = 4;
        int PNET_MITSUBISHI = 5;
        int PNET_VOLKSWAGEN = 6;
        int PNET_FREIGHTLINER = 7;
        int PNET_ALPHA = 8;
        int PNET_FIAT = 9;
        int PNET_LANCIA = 10;
        int PNET_MASERATI = 11;
        int PNET_RAM = 12;
    }

    /**
     * Constants for PNet VC_SRT_PRSNT (SRT_VEHICLE) Configuration value.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface SrtVehiclePresent {
        int INVALID = -1;
        int NOT_SET = 0;
        int SET = 1;
    }

    /**
     * Constants for PNet VC_DRVMD_PRSNT (DRIVE_MODE_FEATURE_PRESENT) Configuration value.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DriveModePresent {
        int INVALID = -1;
        int NOT_SET = 0;
        int SET = 1;
    }

    /**
     * Constants for PNet Hybrid_Type (IDENTIFY_THE_KIND_OF_HYBRID_VEHICLE) Configuration value.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface HybridType {
        int INVALID = -1;
        int NONE = 0;
        int BEV = 1;
        int HEV = 2;
        int PHEV = 3;
        int BSG48 = 4;
    }

    public static final Set<Integer> DESTINATION_FOR_APAC = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    6, 9, 10, 11, 16, 31, 34, 36, 37, 69, 91, 94, 107, 110, 117, 121, 124, 130,
                    134, 138, 139, 143, 147, 152, 155, 170, 173, 176, 178, 190, 193, 195, 201, 209,
                    212, 214
            )));

    public static final Set<Integer> DESTINATION_FOR_EMEA = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    0, 1, 3, 5, 7, 8, 12, 17, 18, 20, 21, 23, 24, 26, 27, 28, 29, 30, 32, 33, 35,
                    38, 40, 41, 42, 43, 44, 46, 48, 49, 51, 53, 54, 55, 56, 63, 64, 65, 66, 67, 68,
                    70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 83, 86, 87, 92, 93, 95, 96, 97,
                    98, 99, 100, 101, 103, 104, 105, 106, 108, 109, 111, 112, 113, 114, 115, 116,
                    118, 119, 120, 122, 123, 125, 126, 127, 128, 129, 132, 133, 135, 136, 137, 140,
                    141, 142, 145, 146, 148, 149, 150, 156, 157, 158, 160, 161, 162, 163, 164, 165,
                    166, 167, 168, 169, 171, 172, 174, 175, 177, 181, 184, 186, 187, 188, 189, 191,
                    192, 194, 197, 198, 199, 200, 202, 203, 204, 205, 206, 208, 210, 213, 215, 217,
                    218, 219, 220, 221, 222, 223, 224, 226
            )));

    public static final Set<Integer> DESTINATION_FOR_LATAM = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(
                    13, 15, 25, 45, 47, 50, 52, 60, 62, 85, 88, 90, 144, 151, 153, 154, 185, 207, 211
            )));
}
