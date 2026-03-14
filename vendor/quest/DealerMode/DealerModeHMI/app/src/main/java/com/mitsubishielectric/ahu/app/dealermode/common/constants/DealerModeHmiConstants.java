/**
 * @file        DealerModeHmiConstants.java
 * @brief       DealerModeHmiConstants is the constant class for the DealerMode
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.common.constants;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;


/**
 * @brief DealerModeHmiConstants is the constant class for the DealerMode
 */
public final class DealerModeHmiConstants {

    public static final String TAG = "DealerModeHMI";

    /**
     * DealerMode service Binder type.
     */
    public static final int VIEW_ZERO_MARGIN = 0;

    /**
     * Constant for scroll displacement.
     */
    public static final int DISPLACEMENT = 0;

    /**
     * Constant for recycler view Index.
     */
    public static final int INITIAL_RECYCLERVIEW_INDEX = -1;

    /**
     * Constant for recycler view top position.
     */
    public static final int INITIAL_RECYCLERVIEW_TOP = -1;

    /**
     * Constant for recycler view index zero.
     */
    public static final int RECYCLERVIEW_ZERO_INDEX = 0;

    /**
     * default value for DealerMode Property Value
     */
    public static final String TOGGLE_STATUS_DISABLE = "0";

    /**
     * default value for DealerMode Property Value
     */
    public static final String TOGGLE_STATUS_ENABLE = "1";

    /**
     * Constant for DealerMode detail recycler view vertical span - visible items without scroll.
     */
    public static final int CURRENT_DEALER_MODE_LIST_VERTICAL_SPAN = 4;

    /**
     * default value for DealerMode Property Value
     */
    public static final String DEALER_MODE_DEFAULT_VALUE = "--";

    /**
     * default value for DealerMode Property Value
     */
    public static final String DEALER_MODE_VALUE_NOT_AVAILABLE = "Not Available";

    /**
     * default value for EQ Settings File name
     */
    public static final String FILE_EQ_SETTINGS = "EQ_Setting.txt";

    /**
     * default value for User profile file name
     */
    public static final String FILE_USER_PROFILE = "user_profile_data.txt";

    /**
     * default value for EQ Settings Time out in ms
     */
    public static final int EQ_SETTING_TIME_OUT = 5000;

    public static final String DEFAULT_CHANNEL = "-1";
    public static final String DEFAULT_KEY = "0";

    public static final String EXPORTING_ACCOUNT_DATA_FAILURE = "EXPORTING_ACCOUNT_DATA_FAILURE ";
    public static final String EXPORTING_ACCOUNT_DATA_SUCCESS = "EXPORTING_ACCOUNT_DATA_SUCCESS ";
    public static final String EXPORTING_SETTINGS_DATA_FAILURE = "EXPORTING_SETTINGS_DATA_FAILURE ";
    public static final String EXPORTING_SETTINGS_DATA_SUCCESS = "EXPORTING_SETTINGS_DATA_SUCCESS";

    public static final long USB_WRITING_WAIT_TIME = 20000;
    public static final long USB_FILE_WRITE_TIME = 5000;

    /**
     * default value for USB Interface subclass
     */
    public static final int USB_INTERFACE_SUBCLASS = 6;

    /**
     * default value for USB Interface protocol
     */
    public static final int USB_INTERFACE_PROTOCOL = 80;

    /**
     * Constant Message for write to file io exception.
     */
    public static final String WRITE_FILE_IO_EXCEPTION = "writeToFile: IO exception ";

    /**
     * Constant Message for user data copy failed.
     */
    public static final String USER_DATA_COPY_FAILED_MSG = "User Data Copy Failed";

    /**
     * Constant Message for user data download completed.
     */
    public static final String USER_DATA_DOWNLOAD_COMPLETE_MSG = "User Data Download completed";

    /**
     * Constant Message for EQ Settings download completed.
     */
    public static final String EQ_SETTING_DOWNLOAD_COMPLETE_MSG = "EQ Settings Download completed";

    /**
     * Constant Message for EQ Settings download failed.
     */
    public static final String EQ_SETTING_DOWNLOAD_FAILED_MSG = "EQ Settings Download Failed";

    /**
     * Constant Message for Compatible file not found.
     */
    public static final String COMPATIBLE_FILE_NOT_FOUND_MSG = "Compatible file not found";

    /**
     * Constant Message for User data restore failed.
     */
    public static final String USER_DATA_RESTORE_FAILED_MSG = "User Data Restore Failed";

    /**
     * Constant Message for User data restore failed.
     */
    public static final String USER_DATA_RESTORE_COMPLETED_MEG = "User Data Restore completed";


    /**
     * Constant Message for No USB Device Connected.
     */
    public static final String NO_USB_DEVICE_CONNECTED_MEG = "No USB Device connected";

    /**
     * Constant for flash loader version text size.
     */
    public static final float FLASH_LOADER_VERSION_TEXT_SIZE = 18.0F;

    /**
     * Constant for Proxi presence .
     */
    public static final int PROXI_PRESENCE = 1;

    /**
     * Constant for Proxi presence for ME_SDARS_PRESENCE.
     */
    public static final int PROXI_PRESENCE_2 = 2;

    /**
     * Not present value for DealerMode Property Value
     */
    public static final String DEALER_MODE_NOT_PRESENT_VALUE = "Not Present";

    /**
     * Security Serial number file path
     */
    public static final String  SECURITY_SERIAL_FILE_PATH = "/sys/devices/soc0/serial_number";

    /**
     * Constant for default bundle value.
     */
    public static final int DEFAULT_INT_VALUE = 0;

    /**
     * Constant for ZERO value.
     */
    public static final int ZERO_VALUE = 0;

    /**
     * Constant for bck button press.
     */
    public static final int BACK_KEY_PRESS = 1000;


    /**
     * default value for DealerMode Property Value
     */
    public static final String DEALERMODE_UNIT_VALUE = "";


    /**
     * @brief Default Constructor for DealerModeHmiConstants class.
     */
    private DealerModeHmiConstants() {
    }

    /**
     * Id for DealerMode property.
     */
    public @interface DealerModePropertyId {
        int DEALER_MODE_VIEW = 0;
        int DEALER_MODE_ID = 1;
        int DEALER_MODE_CHANGED_ID = 2;
    }

    /**
     * Id for DealerMode Main View.
     */
    public @interface DealerModeViewId {
        int DEALER_MODE_LIST_VIEW = 0;
        int DEALER_MODE_DETAIL_LIST_VIEW = 1;
        int DEALER_MODE_DETAIL_SELECTION_LIST_VIEW = 2;
    }

    /**
     * Button Type for DealerMode Main View.
     */
    public @interface ButtonType {
        int ARROW_BUTTON = 1;
        int DEFAULT_TEXT = 2;
        int DOWNLOAD_DATA = 3;
        int TOGGLE_SELECTOR = 4;
    }

    @IntDef({
            DealerModeMainList.SW_INFORMATION,
            DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION,
            DealerModeMainList.SETTINGS,
    })

    /**
     * Id for DealerMode Detail View.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface DealerModeMainList {
        int SYSTEM_INFORMATION = 25;
        int SW_INFORMATION = 1;
        int SYSTEM_INFO_RADIO_PART_INFORMATION = 2;
        int SETTINGS = 3;
        int SWINFO_SWVERSION = 4;
        int HWINFO_HU = 5;
        int SYSTEM_INFO_SDAR_INFORMATION = 6;
        int SETTINGS_USERDATA = 7;
        int SWINFO_SWVERSION_FLASH_LOADER = 8;
        int HWINFO_HU_HARDWARE_PART_NUMBER = 9;
        int HWINFO_HU_SOFTWARE_VERSION_NUMBER = 11;
        int HWINFO_HU_SERIAL_NUMBER = 12;
        int HWINFO_HU_EQ_VERSION = 14;
        int HWINFO_HU_ANDROID_VERSION = 15;
        int HWINFO_SDARINFO_SDAR_HARDWARE_VERSION = 16;
        int HWINFO_SDARINFO_SDAR_FIRMWARE_VERSION = 17;
        int HWINFO_SDARINFO_SDAR_AUDIO = 18;
        int HWINFO_SDARINFO_SDAR_TRAFFIC = 19;
        int HWINFO_SDARINFO_SDAR_DATA = 21;
        int SETTINGS_USERDATA_RESTORE_USER_DATA = 22;
        int SETTINGS_USERDATA_COPY_USER_DATA = 23;
        int SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS = 24;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING = 26;

        //WIFI CHANNEL SETTING
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_DEFAULT = 27;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_1 = 28;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_6 = 29;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_11 = 30;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_36 = 31;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_40 = 32;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_44 = 33;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_48 = 34;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_149 = 35;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_153 = 36;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_157 = 37;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_161 = 38;
        int SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_165 = 39;
        int SUPPLIER_SPECIFIC = 40;

        int HW_SECURITY_SERIAL_NUMBER = 41;
        int CODEP_ECU_PN = 42;
        int CODEP_SW_PN = 43;
        int EBOM_ECU_PN = 44;
        int EBOM_SW_PN = 45;
        int MAP_DATA_BASE_VERSION = 46;
        int ECU_ID_CERTIFICATE_MANAGEMENT = 47;
        int EXPORT_ECU_ID_CER_TO_USB = 48;
        int IMPORT_ECU_ID_CER_FROM_USB = 49;
        int DOWNLOAD_ECU_ID_CER_FROM_SERVER = 50;
        int ECU_ID_CER_STATUS = 51;

        int  SDAR_HARDWARE_VER_X40 = 52;
        int  SDAR_FIRMWARE_VER_X40 = 53;
        int  SDAR_COP_FIRMWARE_VER_X28 = 54;
        int  SDAR_CAP_FIRMWARE_VER_X28 = 55;

        int SDAR_INFO_AU_TR_DATA = 56;

    }

    /**
     * Id for DealerMode View Margins.
     */
    public @interface DealerModeDetailListParam {
        int MARGIN_TOP = 20;
        int MARGIN_LEFT = 48;
        int MARGIN_RIGHT = 10;
    }

    /**
     * Id for Write Status
     */
    public @interface WriteStatus {
        int WRITE_USER_PROFILE_DATA = 2;
        int WRITE_DOWNLOAD_EQ_SETTINGS = 3;
        int RESTORE_USER_SETTING_DATA = 4;
    }

    /**
     * Id for DealerMode List Item.
     */
    public @interface ToggleSelection {
        int CHECKED = 1;
        int NOT_CHECKED = 0;
    }

    /**
     * Id for Colors.
     */
    public @interface ColorConst {

        String COLOR_BASE = "color_base";
        String COLOR_DIVIDER = "color_divider";
        String COLOR_SELECTED = "color_selected";

    }

    /**
     * ECUCertStatus integer values
     */
    public @interface EcucIntValues {
        int INT_ZERO = 0;
        int INT_ONE = 1;
        int INT_TWO = 2;
        int INT_THREE = 3;
        int INT_FOUR = 4;
    }

    /**
     * ECUCertStatus String values
     */
    public @interface EcucStringValues {
        String ZERO_VALUE = "ECU Cert chain never downloaded";
        String ONE_VALUE = "ECU Cert chain downloaded and installed successfully";
        String TWO_VALUE = "Installation of cert chain finished with error";
        String THREE_VALUE = "Private key is invalid";
        String FOUR_VALUE = "Cert chain invalid";
    }

    /**
     * Constants for Vehicle proxy.
     */
    @StringDef({
            VehicleProxy.VEHICLE_MODEL,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String VEHICLE_MODEL = "VEHICLE_MODEL";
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
     * All  unit constants will be added here.
     */

    @IntDef({
            Units.INVALID,
            Units.KHZ,
            Units.DBUV,
            Units.MHZ,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface Units {
        int INVALID = -1;
        int KHZ = 1;
        int DBUV = 3;
        int MHZ = 4;
    }

}
