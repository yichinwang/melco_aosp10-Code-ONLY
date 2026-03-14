/**
 * @file        DealerModeServiceConstants.java
 * @brief       DealerModeServiceConstants class contains all the constants related to DealerModeService.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.data.constant;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief DealerModeServiceConstants class contains all the constants related to DealerModeService.
 */
public final class DealerModeServiceConstants {

    /**
     * Constant for DealerModeService Binder.
     */
    public static final String TAG = "DealerModeService";


    /**
     * DealerMode service package name.
     */
    public static final String DEALER_MODE_SERVICE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.dealermode";

    /**
     * Dealer Mode service class name.
     */
    public static final String DEALER_MODE_SERVICE_CLASS_NAME = ".DealerModeService";


    /**
     * service Binder type.
     */
    public static final String DEALER_MODE_BINDER_TYPE = "binderType";


    /**
     * Constant for default bundle value.
     */
    public static final boolean DEFAULT_BUNDLE_INT_VALUE = false;


    /**
     * Constant to denote binder type.
     */
    public static final String VEHICLE_BINDER_TYPE = "binderType";

    /**
     * Constant for default int value.
     */
    public static final int DEFAULT_INT_VALUE = 0;



    /**
     * @brief Constant for Dealer Mode Id length
     */
    public static final int DEALER_MODE_ID_LENGTH = 2;


    /**
     * @brief Constant for position of Dealer Mode Id byte 1
     */
    public static final int DEALER_MODE_BYTE_1_POSITION = 0;

    /**
     * @brief Constant for position of Dealer Mode Id byte 2
     */
    public static final int DEALER_MODE_BYTE_2_POSITION = 1;

    /**
     * @brief Constant for length of data array to be removed to exclude Dealer mode and param length
     */
    public static final int DATA_LENGTH_TO_EXCLUDE = 3;

    /**
     * @brief Constant for sw version start byte
     */
    public static final int SW_VERSION_START_BYTE = 1;

    /**
     * @brief Constant for sw version end byte
     */
    public static final int SW_VERSION_END_BYTE = 5;

    /**
     * @brief Constant for EQ settings Initial data length
     */
    public static final int EQ_SETTINGS_INI_DATA_LENGTH = 246;

    /**
     * @brief Constant for EQ settings Next data length
     */
    public static final int EQ_SETTINGS_NEXT_DATA_LENGTH = 53;


    /**
     * @brief Constant for EQ Setting next Data Start Index
     */
    public static final int EQ_SETTING_NEXT_DATA_START_INDEX = 3;

    /**
     * @brief Constant for EQ Setting next Data end Index
     */
    public static final int EQ_SETTING_NEXT_DATA_END_INDEX = 4;

    /**
     * @brief Constant for EQ Setting data no start Index
     */
    public static final int EQ_SETTING_DATA_NO_START_INDEX = 4;

    /**
     * @brief Constant for EQ Setting data no  end Index
     */
    public static final int EQ_SETTING_DATA_NO_END_INDEX = 8;

    /**
     * @brief Constant for EQ Setting Data Start Index
     */
    public static final int EQ_SETTING_DATA_START_INDEX = 14;


    /**
     * Constant for Operation Mode Status position.
     */
    public static final int OPERATION_MODE_STATUS_POSITION = 0;

    /**
     * @brief Constant for ignition status position.
     */
    public static final int IGNITION_STATUS_POSITION = 1;

    /**
     * Constant for PROFILE_SERVICE_PACKAGE_NAME
     */
    public static final String PROFILE_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu.appservice."
            + "personalaccountservice";

    /**
     * Constant for PROFILE_SERVICE_CLASS_NAME
     */
    public static final String PROFILE_SERVICE_CLASS_NAME = ".PersonalAccountService";


    /**
     * Constant for keeping the InfotainmentStateService package name.
     */
    public static final String ISM_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for keeping the InfotainmentStateService service name.
     */
    public static final String ISM_SERVICE_NAME
            = "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.InfotainmentStateService";

    /**
     * Constant to hold list data kind
     */
    public static final int MY25_MODEL_YEAR = 25;



    /**
     * @brief Default constructor.
     */
    private DealerModeServiceConstants() {

    }

    /**
     * @brief Id for DealerMode.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DealerMode {
        byte HW_PART_NUMBER_BYTE_1 = 0x00;
        byte HW_PART_NUMBER_BYTE_2 = 0x01;
        byte SERIAL_NUMBER_BYTE_1 = 0x00;
        byte SERIAL_NUMBER_BYTE_2 = 0x02;
        byte EQ_VERSION_BYTE_1 = 0x20;
        byte EQ_VERSION_BYTE_2 = 0x01;
        byte DOWNLOAD_EQ_SETTINGS_BYTE_1 = 0x20;
        byte DOWNLOAD_EQ_SETTINGS_BYTE_2 = 0x02;
        byte DOWNLOAD_EQ_SETTINGS_BYTE_3 = 0x00;
        byte DOWNLOAD_EQ_SETTINGS_NEXT_DATA = 0x01;
    }

    /**
     * @brief Constant for Dealer mode based on first byte value
     */
    @IntDef({
            DealerModeGroup.GROUP1,
            DealerModeGroup.GROUP2,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DealerModeGroup {
        byte GROUP1 = 0x00;
        byte GROUP2 = 0x20;
    }

    /**
     * @brief Constant for Dealer mode request Id
     */
    @IntDef({
            DealerModeReqId.HW_PART_NUMBER_REQ,
            DealerModeReqId.SW_VER_NUM,
            DealerModeReqId.SERIAL_NUMBER_REQ,
            DealerModeReqId.EQ_VERSION_REQ,
            DealerModeReqId.DOWNLOAD_EQ_SETTINGS,
            DealerModeReqId.DOWNLOAD_EQ_SETTINGS_NEXT_DATA,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DealerModeReqId {
        int HW_PART_NUMBER_REQ = 0;
        int SW_VER_NUM = 1;
        int SERIAL_NUMBER_REQ = 2;
        int EQ_VERSION_REQ = 3;
        int DOWNLOAD_EQ_SETTINGS = 4;
        int DOWNLOAD_EQ_SETTINGS_NEXT_DATA = 5;
    }

    /**
     * Constants for Operation mode status
     */
    @IntDef({
            OperationModeStatus.IGNITION_OFF,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatus {
        int IGNITION_OFF = 2;
    }

    /**
     * Constants for Vehicle proxy.
     */
    @StringDef({
            VehicleProxy.VEHICLE_MODEL,
            VehicleProxy.MODEL_YEAR,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
    }

    /**
     * Constants for vehicle model.
     */
    @StringDef({
            VehicleModel.TORO,
            VehicleModel.STRADA,
            VehicleModel.BEV,
            VehicleModel.TORO_MCA,
            VehicleModel.CHEROKEE,
            VehicleModel.RENEGADE,
            VehicleModel.MX,
            VehicleModel.DUCATO,
            VehicleModel.TIPO,
            VehicleModel.VEHICLE_363,
            VehicleModel.VEHICLE_376,
            VehicleModel.DUV598,
            VehicleModel.VEHICLE_DS,
            VehicleModel.VEHICLE_RU,
            VehicleModel.PROMASTER,
            VehicleModel.INVALID
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String TORO = "Toro";
        String STRADA = "Strada";
        String BEV = "500BEV";
        String TORO_MCA = "Toro MCA";
        String CHEROKEE = "G.Cherokee";
        String RENEGADE = "Renegade";
        String MX = "Compass";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String VEHICLE_363 = "363";
        String VEHICLE_376 = "376";
        String DUV598 = "598";
        String VEHICLE_DT = "DT";
        String VEHICLE_DJD2 = "DJ/D2";
        String VEHICLE_DS = "DS";
        String VEHICLE_RU = "RU";
        String PROMASTER = "637MCA";
        String INVALID = "Invalid";
    }

    /**
     * Constants for Power mode status
     */
    @IntDef({
            PowerMode.IGN_LK,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface PowerMode {
        int IGN_LK = 0;
    }


    /**
     * @brief Constant for VehicleConfigProxy
     */
    public @interface VehicleConfigProxy {

        String LOGDOG_SERIAL_ADB_OUTPUT = "LOGDOG_SERIAL_ADB_OUTPUT";
        String LOGDOG_LOGCAT_RAM_SAVE = "LOGDOG_LOGCAT_RAM_SAVE";
        String LOGDOG_KMSG_RAM_SAVE = "LOGDOG_KMSG_RAM_SAVE";
        String LOGDOG_CYCLIC_RAM_SAVE = "LOGDOG_CYCLIC_RAM_SAVE";
        String PROXI_SOFTWARE_VER = "UPDATE_PKG_VERSION";
        String PROXI_ALL_DATA = "PROXI_ALL_DATA";
        String VEHICLE_LINE_CONFIGURATION = "PROXI_VEHICLE_LINE_CONFIGURATION";
        String PROXI_SDARS_PRESENCE = "PROXI_SDARS_PRESENCE";
        String PROXI_DAB_PRESENCE = "PROXI_DAB_PRESENCE";
        String CODEP_ECU_PN = "CODEP_ECU_PN";
        String CODEP_SW_PN = "CODEP_SW_PN";
        String EBOM_ECU_PN = "EBOM_ECU_PN";
        String EBOM_SW_PN = "EBOM_SW_PN";
        String PROXI_NAV_PRESENCE = "PROXI_NAV_PRESENCE";
        String PROXI_ME_SDARS_PRESENCE = "ME_SDARS_PRESENCE";
    }
}
