/**
 * @file      Util.java
 * @brief     Util class provides general functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Mounika A
 */

package com.mitsubishielectric.ahu.app.engmode.common.components;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.R;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.engmodeserviceinterface.EngModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @brief Util class provides general functionality.
 */
public class Util implements IUtil {

    /**
     * Variable to get the String from the Checkbox value
     */
    private static final HashMap<Integer, String> CHECKBOX_TO_STRING = new LinkedHashMap<>();

    /**
     * Variable to get the String from the property value
     */
    private static final HashMap<Integer, Integer> PROPERTY_TO_STRING_MAP = new LinkedHashMap<>();

    /**
     * Variable to get the String from the property value
     */
    private static final HashMap<Integer, String> PROPERTY_TO_STRING_LANGUAGE_MAP = new LinkedHashMap<>();

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor for util class.
     */
    public Util() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method  to get buttonType.
     * @param propertyId : value of propertyId for which Button Type is needed.
     * @return int : returns the button type
     */
    @Override
    public int getButtonType(int propertyId) {
        TraceLog.entryLog();
        int buttonType = 0;
        switch (propertyId) {
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS:
            case EngModeHmiConstants.EngModeMainList.CAMERA_MODE:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_APPINFO:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ANDROID_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS_FLASH_MEMORY_STATUS:
            case EngModeHmiConstants.EngModeMainList.FLASH_MEMORY_STATUS_FLASH_STATUS_OF_MEMORY:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS_DISPLAY_SCREENTEST:
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_AMTUNER:
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_MWTUNER:
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_FMTUNER:
            case EngModeHmiConstants.EngModeMainList.USB_INFORMATION:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS:
            case EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS:
            case EngModeHmiConstants.EngModeMainList.MICROPHONE_STATUS:
            case EngModeHmiConstants.EngModeMainList.SPEAKER_STATUS:
            case EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS:
            case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION:
            case EngModeHmiConstants.EngModeMainList.SETTINGS_USERDATA:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_USB_CONTROLLER:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_PHONES:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_STREAMING_AUDIO_DEVICES:
            case EngModeHmiConstants.EngModeMainList
                    .BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES:
            case EngModeHmiConstants.EngModeMainList
                    .BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES:
            case EngModeHmiConstants.EngModeMainList.FOTA_STATUS:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_DEBUGPORT:
            case EngModeHmiConstants.EngModeMainList.SETTINGS_VEHICLE_DATA:
            case EngModeHmiConstants.EngModeMainList.SETTINGS_ENGMODE_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_THEMES:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE:
            case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION:
            case EngModeHmiConstants.EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS_DEBUG_PORT:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SYSTEM_RESET:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_PROXI_DETAILS:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION:
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_SDARTUNER:
            case EngModeHmiConstants.EngModeMainList.RADIO_STATUS_DABTUNER:
            case EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE:
            case EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE:
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH:
            case EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY:
            case EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS:
            case EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS:
            case EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS:
                buttonType = EngModeHmiConstants.ButtonType.ARROW;
                break;
            case EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT:
            case EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_LOG:
            case EngModeServiceInterfaceConstants.EngModeKindId.CYCLIC_LOG:
            case EngModeServiceInterfaceConstants.EngModeKindId.LOG_CAT:
            case EngModeServiceInterfaceConstants.EngModeKindId.KMSG:
            case EngModeServiceInterfaceConstants.EngModeKindId.EXTERNAL_LOGGING:
            case EngModeServiceInterfaceConstants.EngModeKindId.UART_CONNECTION:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.CAMERAMODE_ENABLE_ENGINEERINGMODE:
            case EngModeHmiConstants.EngModeMainList.SW_UPDATE_AUTO_LOG:
            case EngModeHmiConstants.EngModeMainList.SW_UPDATE_VCPU_UPDATE:
            case EngModeHmiConstants.EngModeMainList.SW_UPDATE_PACKAGE_FORMAT_VER_CHECK:
            case EngModeHmiConstants.EngModeMainList.FOTA_USE_DEV_SERVER:
            case EngModeHmiConstants.EngModeMainList.FOTA_CONDITION_CHECK:
                buttonType = EngModeHmiConstants.ButtonType.TOGGLE;
                break;
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_WHITE_RASTER:
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_BLACK_RASTER:
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP:
            case EngModeHmiConstants.EngModeMainList.DISPLAY_SCREENTEST_Y_RAMP:
            case EngModeHmiConstants.EngModeMainList
                    .DISPLAY_SCREENTEST_ONE_DOT_OBLIQUE_LINE_AND_SQUARE_LINE:
            case EngModeHmiConstants.EngModeMainList.SETTINGS_USERDATA_DOWNLOAD_DEVLOG:
            case EngModeHmiConstants.EngModeMainList.HWINFO_DOWNLOAD_USER_DATA:
            case EngModeHmiConstants.EngModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA:
            case EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA:
            case EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA:
            case EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY:
            case EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_DOWNLOAD_DEVLOG:
            case EngModeHmiConstants.EngModeMainList.DOWNLOAD_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.RESTORE_SETTINGS:
            case EngModeHmiConstants.EngModeMainList.VEHICLE_DATA_RESTORE_PROXY:
            case EngModeServiceInterfaceConstants.EngModeKindId.HU_RESET_START_REQUEST:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_IVSM_RESET:
            case EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_BASELINE_RESET:
                buttonType = EngModeHmiConstants.ButtonType.SELECTOR;
                break;
            case EngModeHmiConstants.EngModeMainList.THEMES_OPTION_LIST:
            case EngModeHmiConstants.LanguageId.ENGLISH:
            case EngModeHmiConstants.LanguageId.ITALIAN:
            case EngModeHmiConstants.LanguageId.DEUTSCH:
            case EngModeHmiConstants.LanguageId.ESPANOL:
            case EngModeHmiConstants.LanguageId.FRANCAIS:
            case EngModeHmiConstants.LanguageId.PORTUGUES:
            case EngModeHmiConstants.LanguageId.POLISH:
            case EngModeHmiConstants.LanguageId.DUTCH:
            case EngModeHmiConstants.LanguageId.BRAZILIAN:
            case EngModeHmiConstants.LanguageId.TURKISH:
            case EngModeHmiConstants.LanguageId.MEXICAN:
            case EngModeHmiConstants.LanguageId.ENGLISH_US:
            case EngModeHmiConstants.LanguageId.CANADIAN:
            case EngModeHmiConstants.LanguageId.RUSSIAN:
            case EngModeHmiConstants.LanguageId.CHINESE:
            case EngModeHmiConstants.LanguageId.JAPANESE:
            case EngModeHmiConstants.LanguageId.KOREAN:
            case EngModeHmiConstants.LanguageId.ARABIC:
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_NONE:
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_TBM:
            case EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_WIFI:
                buttonType = EngModeHmiConstants.ButtonType.SELECT;
                break;
            case EngModeHmiConstants.EngModeMainList.SYSTEM_INFO_FLASH_LOADER_VERSION:
            case EngModeHmiConstants.EngModeMainList.APPINFO_APP_XX:
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER:
            case EngModeServiceInterfaceConstants.EngModeKindId.EQ_VERSION:
            case EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_NUMBER:
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_PRODUCTION_DATE:
            case EngModeServiceInterfaceConstants.EngModeKindId.HW_RELEASE_NUMBER:
            case EngModeHmiConstants.EngModeMainList.FLASH_MEMORY_STATUS_FLASH_USED_MEMORY:
            case EngModeHmiConstants.EngModeMainList.FLASH_MEMORY_STATUS_FLASH_REMAINING_MEMORY:
            case EngModeServiceInterfaceConstants.EngModeKindId.ECU_VOLTAGE_BYTE:
            case EngModeHmiConstants.EngModeMainList.AMTUNER_CURRENT_CONFIGURED_REGION:
            case EngModeHmiConstants.EngModeMainList.AMTUNER_CURRENT_FREQUENCY:
            case EngModeHmiConstants.EngModeMainList.AMTUNER_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.AMTUNER_ANTENNA_CONNECTION_STATUS:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_CONFIGURED_REGION:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQUENCY:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_PS_CODE:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_TA_STATION:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_AF_STATUS:
            case EngModeHmiConstants.EngModeMainList.USB_INFORMATION_DEVICE_STATUS:
            case EngModeHmiConstants.EngModeMainList.USB_INFORMATION_CE_DEVICE_ID:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_MAC_ADDRESS:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_WIFI_SSID:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_IP_CONFIG:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_WIFI_MAC_ADDRESS:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_NETWORK_PASSWORD:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_NUMBER_OF_CONNECTED_DEVICES:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_BYTE_COUNT:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_RSSI_OF_EACH_CONNECTED_DEVICE:
            case EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS_WIFI_MODE:
            case EngModeServiceInterfaceConstants.EngModeKindId.WIFI_CONNECTION_STATUS:
            case EngModeServiceInterfaceConstants.EngModeKindId.MIC_1_STATUS_BYTE:
            case EngModeServiceInterfaceConstants.EngModeKindId.MIC_2_STATUS_BYTE:
            case EngModeServiceInterfaceConstants.EngModeKindId.FL_SPEAKER_STATUS:
            case EngModeServiceInterfaceConstants.EngModeKindId.FR_SPEAKER_STATUS:
            case EngModeServiceInterfaceConstants.EngModeKindId.RL_SPEAKER_STATUS:
            case EngModeServiceInterfaceConstants.EngModeKindId.RR_SPEAKER_STATUS:
            case EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS_SW_VERSION:
            case EngModeHmiConstants.EngModeMainList.PROJECTION_MODE_STATUS_STATUS:
            case EngModeServiceInterfaceConstants.EngModeKindId.GPS_CONNECTION_STATUS:
            case EngModeServiceInterfaceConstants.EngModeKindId.GPS_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.GPS_INFORMATION_NUMBER_OF_LOCKED_SATELLITES:
            case EngModeHmiConstants.EngModeMainList.GPS_INFORMATION_CURRENT_POSITION:
            case EngModeHmiConstants.EngModeMainList.GPS_INFORMATION_CURRENT_ELEVATION:
            case EngModeHmiConstants.EngModeMainList.GPS_INFORMATION_CURRENT_SPEED:
            case EngModeHmiConstants.EngModeMainList.WIFI_ANTENNA_STATUS_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.BT_DEVICES_BT_PHONE_DEVICES_LIST:
            case EngModeHmiConstants.EngModeMainList.BT_AUDIO_STREAMING_DEVICES_LIST:
            case EngModeHmiConstants.EngModeMainList
                    .FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_EACH_CONNECTED_DEVICE:
            case EngModeHmiConstants.EngModeMainList.FOTA_CLIENT_SW_VERSION:
            case EngModeHmiConstants.EngModeMainList.FOTA_SERVER_CONNECTION_STATUS:
            case EngModeHmiConstants.EngModeMainList.DOWNLOAD_HISTORY_INCLUDING_ERROR_HISTORY:
            case EngModeHmiConstants.EngModeMainList.SIGNAL_STRENGTH_FOR_EACH_CONNECTED_DEVICE:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_SIGNAL_STRENGTH_AM_FM:
            case EngModeHmiConstants.EngModeMainList.HWINFO_USBINFO_USB_DEVICES:

            case EngModeHmiConstants.EngModeMainList.RADIO_PART_INFO_DAB_TUNER_FIRMWARE_VERSION:
            case EngModeHmiConstants.EngModeMainList.SDARINFO_SDAR_HARDWARE_VERSION:
            case EngModeHmiConstants.EngModeMainList.SDARINFO_SDAR_FIRMWARE_VERSION:
            case EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS:
            case EngModeHmiConstants.EngModeMainList.SDAR_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS:
            case EngModeHmiConstants.EngModeMainList.SDAR_BERS1:
            case EngModeHmiConstants.EngModeMainList.SDAR_BERS2:
            case EngModeHmiConstants.EngModeMainList.SDAR_BERT:
            case EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A:
            case EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B:
            case EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A:
            case EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B:
            case EngModeHmiConstants.EngModeMainList.SDAR_OBERTA:
            case EngModeHmiConstants.EngModeMainList.SDAR_OBERTB:
            case EngModeHmiConstants.EngModeMainList.DAB_SERVICE_NUMBER:
            case EngModeHmiConstants.EngModeMainList.DAB_BAND_3_ANTENNAS_CONNECTED:
            case EngModeHmiConstants.EngModeMainList.DAB_BAND_3_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.DAB_MUTE_STATUS:
            case EngModeHmiConstants.EngModeMainList.DAB_BER_SIGNIFICANT:
            case EngModeHmiConstants.EngModeMainList.DAB_BER_EXPONENT:
            case EngModeHmiConstants.EngModeMainList.HW_SECURITY_SERIAL_NUMBER:

            case EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS:
            case EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE:

            case EngModeHmiConstants.EngModeMainList.FMTUNER_SIGNAL_STRENGTH_FM2:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQ_AM_FM:
            case EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQ_FM2:
            case EngModeHmiConstants.EngModeMainList.MWTUNER_CURRENT_FREQUENCY:
            case EngModeHmiConstants.EngModeMainList.MWTUNER_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.SDAR_SUSPEND_YEAR_MONTH_DAY:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IR:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE:
            case EngModeHmiConstants.EngModeMainList.SDAR_EMMA_VERSION:
            case EngModeHmiConstants.EngModeMainList.SDAR_INFO_AU_TR_DATA:
            case EngModeHmiConstants.EngModeMainList.CODEP_ECU_PN:
            case EngModeHmiConstants.EngModeMainList.CODEP_SW_PN:
            case EngModeHmiConstants.EngModeMainList.EBOM_ECU_PN:
            case EngModeHmiConstants.EngModeMainList.EBOM_SW_PN:
            case EngModeHmiConstants.EngModeMainList.MAP_DATA_BASE_VERSION:
            case EngModeHmiConstants.EngModeMainList.X40_BAR:
            case EngModeHmiConstants.EngModeMainList.X40_ANTENNA:
            case EngModeHmiConstants.EngModeMainList.X40_AIM_1:
            case EngModeHmiConstants.EngModeMainList.X40_AIM_2:
            case EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B:
            case EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B:
            case EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C:
            case EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C:
            case EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC:
            case EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC:
            case EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC:
            case EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC:
            case EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BARS:
            case EngModeHmiConstants.EngModeMainList.X28_HB_ANTENNA:
            case EngModeHmiConstants.EngModeMainList.X28_HB_AIM1:
            case EngModeHmiConstants.EngModeMainList.X28_HB_AIM2:
            case EngModeHmiConstants.EngModeMainList.X28_HB_AUDIO_PRESENCE:
            case EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL:
            case EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF:
            case EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET:
            case EngModeHmiConstants.EngModeMainList.X28_HB_RSSI:
            case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B:
            case EngModeHmiConstants.EngModeMainList.X28_LB_BARS:
            case EngModeHmiConstants.EngModeMainList.X28_LB_ANTENNA:
            case EngModeHmiConstants.EngModeMainList.X28_LB_AIM1:
            case EngModeHmiConstants.EngModeMainList.X28_LB_AIM2:
            case EngModeHmiConstants.EngModeMainList.X28_LB_AUDIO_PRESENCE:
            case EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL:
            case EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH:
            case EngModeHmiConstants.EngModeMainList.X28_LB_RFAGC_BACK_OFF:
            case EngModeHmiConstants.EngModeMainList.X28_LB_IFAGC_BACK_OFF:
            case EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5:
            case EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE:
            case EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3:
            case EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET:
            case EngModeHmiConstants.EngModeMainList.X28_LB_RSSI:
            case EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A:
            case EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A:
            case EngModeHmiConstants.EngModeMainList.X28_RADIO_STRING:
            case EngModeHmiConstants.EngModeMainList.X28_IVSM_ID:
            case EngModeHmiConstants.EngModeMainList.X28_MODULE_ID:
            case EngModeHmiConstants.EngModeMainList.X28_TUNER_ID:
            case EngModeHmiConstants.EngModeMainList.X28_MODULE_VER:
            case EngModeHmiConstants.EngModeMainList.X28_TUNER_VER:
            case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A:
            case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B:
            case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C:
            case EngModeHmiConstants.EngModeMainList.X28_COPFW_VER:
            case EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A:
            case EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B:
            case EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES:
            case EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA:
            case EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A:
            case EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B:
            case EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TA_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_TA_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM:
            case EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC:
            case EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC:
            case EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES:
            case EngModeHmiConstants.EngModeMainList.SDAR_SIRIUS_XM_RADIO_ID:
            case EngModeHmiConstants.EngModeMainList.SDAR_HARDWARE_VER_X40:
            case EngModeHmiConstants.EngModeMainList.SDAR_FIRMWARE_VER_X40:
            case EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28:
            case EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28:
            case EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF:
                buttonType = EngModeHmiConstants.ButtonType.DEFAULT;
                break;
            case EngModeHmiConstants.EngModeMainList.FLASH_STATUS_OF_MEMORY_MAJOR_PARTITION:
                buttonType = EngModeHmiConstants.ButtonType.DISPLAY;
                break;
            case EngModeHmiConstants.EngModeMainList.USB_CONTROLLER_OPTIONS:
                buttonType = EngModeHmiConstants.ButtonType.RADIO;
                break;
            default:
                mLogerInstance.debug(EngModeLogIds.ENG_MODE_UTIL_GET_BUTTONTYPE_NOT_FOUND);
                break;
        }
        TraceLog.exitLog();
        return buttonType;
    }

    /**
     * @brief Method to get the name of the property.
     * @param propertyId : propertyId
     * @return string : Name of the constant.
     */
    @Override
    public int propertyToString(int propertyId) {
        TraceLog.entryLog();
        if (PROPERTY_TO_STRING_MAP.isEmpty()) {
            propertyToStringForEngModeMainList();
        } else {
            TraceLog.log(EngModeHmiConstants.TAG, "property to string map is not empty");
        }

        int value;
        if (PROPERTY_TO_STRING_MAP.containsKey(propertyId)) {
            value = PROPERTY_TO_STRING_MAP.get(propertyId);
        } else {
            value = PROPERTY_TO_STRING_MAP.get(-1);
        }

        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method to get the name of the given seat position.
     * @param context : context of the class
     * @param value   : checkbox state
     * @return string : Name of the constant.
     */
    @Override
    public String checkBoxToString(Context context, int value) {
        TraceLog.entryLog();
        if (CHECKBOX_TO_STRING.isEmpty()) {
            CHECKBOX_TO_STRING.put(EngModeHmiConstants.UsbDeviceController.BUILT_IN_UDC,
                    EngModeHmiConstants.BUILT_IN_UDC);
            CHECKBOX_TO_STRING.put(EngModeHmiConstants.UsbDeviceController.MEDIAHUB_UDC,
                    EngModeHmiConstants.MEDIAHUB_UDC);
            TraceLog.log("Checkbox to string not found");
        }
        TraceLog.exitLog();
        return CHECKBOX_TO_STRING.get(value);
    }

    @Override
    public String propertyToStringHeader(Context context, int propertyId) {
        return null;
    }

    /**
     * @brief Method to get the name of the property.
     */
    private void propertyToStringForEngModeMainList() {
        TraceLog.entryLog();
        PROPERTY_TO_STRING_MAP.put(-1, R.string.default_string);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS,
                R.string.menu_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SUPPLIER_SPECIFIC_ANDROID_SETTINGS,
                R.string.menu_android_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_INFO_APPINFO,
                R.string.swinfo_appinfo);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.CAMERA_MODE,
                R.string.swinfo_camerainfo);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_INFO_FLASH_LOADER_VERSION,
                R.string.swinfo_swversion_flash_loader);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION,
                R.string.hwinfo_hu);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_STATUS_FLASH_MEMORY_STATUS,
                R.string.hwinfo_flash);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_SETTINGS_DISPLAY_SCREENTEST,
                R.string.hwinfo_screentest);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                R.string.hwinfo_sdarinfo);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.RADIO_STATUS_AMTUNER,
                R.string.hwinfo_amtuner);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.RADIO_STATUS_FMTUNER,
                R.string.hwinfo_fmtuner);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.RADIO_STATUS_SDARTUNER,
                R.string.hwinfo_sdartuner);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.RADIO_STATUS_DABTUNER,
                R.string.hwinfo_dabtuner);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.USB_INFORMATION,
                R.string.hwinfo_usbinfo);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES,
                R.string.hwinfo_btinfo);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES_BT_PHONES,
                R.string.hwinfo_btinfo_btphones);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES_BT_STREAMING_AUDIO_DEVICES,
                R.string.hwinfo_btinfo_audio_streaming_devices);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME,
                R.string.hwinfo_btinfo_friendly_name);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES_BT_MAC_ADDRESS,
                R.string.hwinfo_btinfo_mac_address);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES_BT_FRIENDLY_NAME_AND_MAC_ADDRESS_FOR_CONNECTED_DEVICES,
                R.string.hwinfo_btinfo_friendly_and_mac);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.BT_DEVICES_RECEIVED_SIGNAL_STRENGTH_FOR_CONNECTED_DEVICES,
                R.string.recieved_ss_for_each_connected_device);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FOTA_STATUS,
                R.string.hwinfo_fotastatusinfo);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FOTA_CLIENT_SW_VERSION,
                R.string.hwinfo_fotaclient_sw_version);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FOTA_SERVER_CONNECTION_STATUS,
                R.string.hwinfo_fotaserver_connection_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DOWNLOAD_HISTORY_INCLUDING_ERROR_HISTORY,
                R.string.hwinfo_download_history);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.MICROPHONE_STATUS,
                R.string.hwinfo_microphonestatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SPEAKER_STATUS,
                R.string.hwinfo_speakerstatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.PROJECTION_MODE_STATUS,
                R.string.hwinfo_projectionmodestatus);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                .EngModeMainList.NAVIGATION_GNSS_INFORMATION_GPS_INFORMATION, R.string.hwinfo_gpsinfo);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.VEHICLE_SPEED_LOCKOUT,
                R.string.settings_vehicle_speedlockout);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS_USERDATA,
                R.string.userdata);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SUPPLIER_SPECIFIC_USB_CONTROLLER,
                R.string.usb_controller);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SUPPLIER_SPECIFIC_DEBUGPORT,
                R.string.supplier_specific_debugport);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_LOG,
                R.string.loginfo_seriallog);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.CYCLIC_LOG,
                R.string.loginfo_cycliclog);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.LOG_CAT,
                R.string.loginfo_logcat);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.KMSG,
                R.string.loginfo_kmsg);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.HW_PART_NUMBER,
                R.string.hwinfo_hu_hwpartnumber);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.EQ_VERSION,
                R.string.hwinfo_hu_sw_versionnumber);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.SERIAL_NUMBER,
                R.string.hwinfo_hu_serial_number);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.HW_PRODUCTION_DATE,
                R.string.hwinfo_hu_hw_productiondate);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.HW_RELEASE_NUMBER,
                R.string.hwinfo_hu_hw_release_number);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_USED_MEMORY,
                R.string.hwinfo_flash_used_memory);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_REMAINING_MEMORY,
                R.string.hwinfo_flash_remaining_memory);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FLASH_MEMORY_STATUS_FLASH_STATUS_OF_MEMORY,
                R.string.hwinfo_flash_status_of_memory);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DISPLAY_SCREENTEST_WHITE_RASTER,
                R.string.hwinfo_screentest_white_raster);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DISPLAY_SCREENTEST_BLACK_RASTER,
                R.string.hwinfo_screentest_black_raster);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DISPLAY_SCREENTEST_TEN_STEP,
                R.string.hwinfo_screentest_ten_step);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DISPLAY_SCREENTEST_Y_RAMP,
                R.string.hwinfo_screentest_y_ramp);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DISPLAY_SCREENTEST_ONE_DOT_OBLIQUE_LINE_AND_SQUARE_LINE,
                R.string.hwinfo_screentest_one_dot);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.ECU_VOLTAGE_BYTE,
                R.string.hwinfo_supvoltage_level);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.AMTUNER_CURRENT_CONFIGURED_REGION,
                R.string.hwinfo_amtuner_current_configured_region);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.AMTUNER_CURRENT_FREQUENCY,
                R.string.hwinfo_amtuner_current_frequency);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.AMTUNER_SIGNAL_STRENGTH,
                R.string.hwinfo_amtuner_signal_strength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.AMTUNER_ANTENNA_CONNECTION_STATUS,
                R.string.hwinfo_amtuner_antenna_connection_status);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FMTUNER_CURRENT_CONFIGURED_REGION,
                R.string.hwinfo_amtuner_current_configured_region);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FMTUNER_CURRENT_FREQUENCY,
                R.string.hwinfo_amtuner_current_frequency);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FMTUNER_SIGNAL_STRENGTH_AM_FM,
                R.string.hwinfo_fmtuner_signal_strength_am_fm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FMTUNER_PS_CODE,
                R.string.hwinfo_fmtuner_ps_code);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FMTUNER_TA_STATION,
                R.string.hwinfo_fmtuner_ta_station);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.FMTUNER_AF_STATUS,
                R.string.hwinfo_fmtuner_af_station);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.USB_INFORMATION_DEVICE_STATUS,
                R.string.hwinfo_usbinfo_device_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.USB_INFORMATION_CE_DEVICE_ID,
                R.string.hwinfo_usbinfo_ce_device_id);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_WIFI_SSID,
                R.string.hwinfo_wifiinfo_ssid);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_IP_CONFIG,
                R.string.hwinfo_wifiinfo_ip_config);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_WIFI_MAC_ADDRESS,
                R.string.hwinfo_wifiinfo_wifi_mac_address);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_NETWORK_PASSWORD,
                R.string.hwinfo_wifiinfo_network_password);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_NUMBER_OF_CONNECTED_DEVICES,
                R.string.hwinfo_wifiinfo_number_of_connected_devices);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_BYTE_COUNT,
                R.string.hwinfo_wifiinfo_byte_count);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_RSSI_OF_EACH_CONNECTED_DEVICE,
                R.string.hwinfo_wifiinfo_rssi);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_PARAMETERS_WIFI_MODE,
                R.string.hwinfo_wifiinfo_wifi_mode);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.WIFI_CONNECTION_STATUS,
                R.string.hwinfo_wifiinfo_antenna_connected);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.WIFI_ANTENNA_STATUS_SIGNAL_STRENGTH,
                R.string.hwinfo_wifiinfo_signalstrength);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.MIC_1_STATUS_BYTE,
                R.string.hwinfo_microphonestatus_mic1_status);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.MIC_2_STATUS_BYTE,
                R.string.hwinfo_microphonestatus_mic2_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.HWINFO_DOWNLOAD_USER_DATA,
                R.string.hwinfo_microphonestatus_download_user_data);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.FL_SPEAKER_STATUS,
                R.string.hwinfo_speakerstatus_fl);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.FR_SPEAKER_STATUS,
                R.string.hwinfo_speakerstatus_fr);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.RL_SPEAKER_STATUS,
                R.string.hwinfo_speakerstatus_rl);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.RR_SPEAKER_STATUS,
                R.string.hwinfo_speakerstatus_rr);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.PROJECTION_MODE_STATUS_SW_VERSION,
                R.string.hwinfo_projectionmodestatus_sw_version);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.PROJECTION_MODE_STATUS_STATUS,
                R.string.hwinfo_projectionmodestatus_status);

        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.GPS_CONNECTION_STATUS,
                R.string.hwinfo_gpsinfo_antenna_connected);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.GPS_SIGNAL_STRENGTH,
                R.string.hwinfo_gpsinfo_signal_strength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.GPS_INFORMATION_NUMBER_OF_LOCKED_SATELLITES,
                R.string.hwinfo_gpsinfo_number_of_locked_satellites);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.GPS_INFORMATION_CURRENT_POSITION,
                R.string.hwinfo_gpsinfo_current_position);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.GPS_INFORMATION_CURRENT_SPEED,
                R.string.hwinfo_gpsinfo_current_speed);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.GPS_INFORMATION_CURRENT_ELEVATION,
                R.string.hwinfo_gpsinfo_current_elevation);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                R.string.settings_userdata_restore);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS_USERDATA_DOWNLOAD_DEVLOG,
                R.string.settings_userdata_download_devlog);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS_VEHICLE_DATA,
                R.string.settings_vehicle_data);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.SETTINGS_ENGMODE_SETTINGS,
                R.string.settings_engmode_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants
                        .EngModeKindId.VEHICLE_DATA_DOWNLOAD_PROXY,
                R.string.vehicle_data_download_proxy);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.VEHICLE_DATA_DOWNLOAD_DEVLOG,
                R.string.vehicle_data_download_devlog);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.DOWNLOAD_SETTINGS,
                R.string.download_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.RESTORE_SETTINGS,
                R.string.restore_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants
                        .EngModeMainList.VEHICLE_DATA_RESTORE_PROXY,
                R.string.vehicle_data_restore_proxy);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .SUPPLIER_SPECIFIC_ENGMODE_THEMES,
                R.string.settings_themes);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .SUPPLIER_SPECIFIC_ENGMODE_LANGUAGE,
                R.string.settings_launguage);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .SUPPLIER_SPECIFIC_PROXI_DETAILS,
                R.string.proxi_details);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_BRIGHTNESS,
                R.string.camera_info_brightness);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_HUE,
                R.string.camera_info_hue);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_SATURATION,
                R.string.camera_info_saturation);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_CONTRAST,
                R.string.camera_info_contrast);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_SCALE,
                R.string.camera_info_scale);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_ASPECT,
                R.string.camera_info_aspect);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_POSITION_SATRT_X,
                R.string.camera_info_positionX);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_POSITION_SATRT_Y,
                R.string.camera_info_positionY);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_TOP,
                R.string.camera_info_pixelcut_top);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_BOTTOM,
                R.string.camera_info_pixelcut_bottom);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_LEFT,
                R.string.camera_info_pixelcut_left);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_PIXEL_CUT_RIGHT,
                R.string.camera_info_pixelcut_right);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_CAMERA_RESOLUTION,
                R.string.camera_info_camera_resolution);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                        .CAMERAMODE_DISPLAY_RESOLUTION,
                R.string.camera_info_display_resolution);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                .WIFI_ANTENNA_STATUS, R.string.wifi_antenna_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                .NAVIGATION_GNSS_INFORMATION, R.string.navigation_gnsss_info);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList
                .NAVIGATION_GNSS_INFORMATION_GPS_ANTENNA, R.string.gps_antenna);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC,
                R.string.supplier_specific);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SYSTEM_INFORMATION,
                R.string.system_information);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SYSTEM_STATUS,
                R.string.system_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS,
                R.string.system_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.RADIO_STATUS,
                R.string.radio_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.RADIO_STATUS_MWTUNER,
                R.string.mw_tuner);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SYSTEM_SETTINGS_DEBUG_PORT,
                R.string.system_settings_debug_port);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.RESTORE_USER_DATA,
                R.string.restore_userdata);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DOWNLOAD_USER_DATA,
                R.string.store_userdata);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.WIFI_PARAMETERS,
                R.string.wifi_parameters);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.EXTERNAL_LOGGING,
                R.string.external_logging);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SYSTEM_RESET,
                R.string.system_reset);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_IVSM_RESET,
                R.string.ivsm_reset);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SYSTEM_RESET_BASELINE_RESET,
                R.string.baseline_reset);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.HU_RESET_START_REQUEST,
                R.string.hu_reset);
        PROPERTY_TO_STRING_MAP.put(EngModeServiceInterfaceConstants.EngModeKindId.UART_CONNECTION,
                R.string.uart_connection);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.RADIO_PART_INFO_DAB_TUNER_FIRMWARE_VERSION,
                R.string.dab_tuner_firmware_ver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDARINFO_SDAR_HARDWARE_VERSION,
                R.string.sdar_hardware_ver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDARINFO_SDAR_FIRMWARE_VERSION,
                R.string.sdar_firmware_ver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_ANTENNA_CONNECTED_STATUS,
                R.string.antenna_conn_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_SIGNAL_STRENGTH,
                R.string.signal_strength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_BIT_ERROR_RATE,
                R.string.bit_error_rate);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_MUTE_STATUS,
                R.string.mute_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_SERVICE_NUMBER,
                R.string.service_number);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_BAND_3_ANTENNAS_CONNECTED,
                R.string.band_3_antennas_Connected);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_BAND_3_SIGNAL_STRENGTH,
                R.string.band_3_signal_strength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_BIT_ERROR_RATE,
                R.string.bit_error_rate);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_MUTE_STATUS,
                R.string.mute_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_BERS1,
                R.string.ber_s1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_BERS2,
                R.string.ber_s2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_BERT,
                R.string.ber_t);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1A,
                R.string.obers1a);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS1B,
                R.string.obers1b);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2A,
                R.string.obers2a);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERS2B,
                R.string.obers2b);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERTA,
                R.string.oberta);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_OBERTB,
                R.string.obertb);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_BER_SIGNIFICANT,
                R.string.ber_significant);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.DAB_BER_EXPONENT,
                R.string.ber_exponent);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_SW_UPDATE_SETTINGS,
                R.string.supplier_specific_sw_update_settings);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SUPPLIER_SPECIFIC_FOTA_SETTINGS,
                R.string.supplier_specific_fota_settings);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SW_UPDATE_AUTO_LOG,
                R.string.sw_update_auto_log);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SW_UPDATE_VCPU_UPDATE,
                R.string.sw_update_vcpu_update);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SW_UPDATE_PACKAGE_FORMAT_VER_CHECK,
                R.string.sw_update_pkg_format_ver_check);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_PATH,
                R.string.fota_fix_nw_path);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FOTA_USE_DEV_SERVER,
                R.string.fota_use_dev_server);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FOTA_CONDITION_CHECK,
                R.string.fota_condition_check);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_NONE,
                R.string.fota_fix_nwk_none);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_TBM,
                R.string.fota_fix_nwk_tbm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FOTA_FIX_NWK_WIFI,
                R.string.fota_fix_nwk_wifi);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.HW_SECURITY_SERIAL_NUMBER,
                R.string.security_serial_no);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_SUBSCRIPTION_STATUS,
                R.string.subscription_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_REASON_CODE,
                R.string.reason_code);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.MWTUNER_CURRENT_FREQUENCY,
                R.string.hwinfo_amtuner_current_frequency);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.MWTUNER_SIGNAL_STRENGTH,
                R.string.hwinfo_amtuner_signal_strength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FMTUNER_SIGNAL_STRENGTH_FM2,
                R.string.fm_signal_strength_2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQ_AM_FM,
                R.string.fm_current_freq_am_fm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.FMTUNER_CURRENT_FREQ_FM2,
                R.string.fm_current_freq_fm_2);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_TYPE_ID_A_B_C,
                R.string.module_type_id_a_b_c);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_MODULE_HW_REV_A_B_C,
                R.string.module_hw_rev_a_b_c);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_MODE_SW_REV_MAJOR_MINOR_INC,
                R.string.mod_sw_rev_major_minor_inc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_SXI_REV_MAJOR_MINOR_INC,
                R.string.sxi_rev_major_minor_inc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_BB_REV_MAJOR_MINOR_INC,
                R.string.bb_rev_major_minor_inc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_H_DED_REV_MAJOR_MINOR_INC,
                R.string.h_dec_rev_major_minor_inc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_RF_REV_MAJOR_MINOR_INC,
                R.string.rf_rev_major_minor_inc);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_SUSPEND_YEAR_MONTH_DAY,
                R.string.suspend_year_mm_dd);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_ADV_IR,
                R.string.adv_ir);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXP_SMART_FAVS,
                R.string.exp_smart_favs);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_EXTENDED,
                R.string.extended);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IP_AUTH,
                R.string.ip_auth);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_IR,
                R.string.ir);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_RECORDING,
                R.string.recording);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAPABILITY_SLAVE,
                R.string.slave);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_EMMA_VERSION,
                R.string.emma_version);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_INFO_AU_TR_DATA,
                R.string.sdar_au_tr_data);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.CODEP_ECU_PN,
                R.string.codep_ecu_pn);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.CODEP_SW_PN,
                R.string.codep_sw_pn);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.EBOM_ECU_PN,
                R.string.ebom_ecu_pn);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.EBOM_SW_PN,
                R.string.ebom_sw_pn);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.MAP_DATA_BASE_VERSION,
                R.string.map_database_version);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_SIRIUS_XM_RADIO_ID,
                R.string.siriusxm_radio_id);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_X40_PARAMETERS,
                R.string.x_40_parameters);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_X28_PARAMETERS,
                R.string.x_28_parameters);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_BAR, R.string.bars);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_ANTENNA, R.string.antenna);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_AIM_1, R.string.aim1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_AIM_2, R.string.aim2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_AUDIO_PRESENCE,
                R.string.audio_presence);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_SIGNAL_STRENGTH,
                R.string.signal_qlty_signal_strengths);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TUNER_STATUS,
                R.string.signal_qlty_tunert_satus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_A_LOCK_STATUS,
                R.string.signal_qlty_ensa_lock_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_ENS_B_LOCK_STATUS,
                R.string.signal_qlty_ensb_lock_status);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS1,
                R.string.signal_qlty_ber_s1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERS2,
                R.string.signal_qlty_ber_s2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_BERT,
                R.string.signal_qlty_ber_T);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1A,
                R.string.signal_qlty_cn1a);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S1B,
                R.string.signal_qlty_cn1b);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2A,
                R.string.signal_qlty_cn2a);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_C_N_S2B,
                R.string.signal_qlty_cn2b);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSW,
                R.string.signal_qlty_rsw);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSS,
                R.string.signal_qlty_rss);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RST,
                R.string.signal_qlty_rst);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_RSSI,
                R.string.signal_qlty_rssi);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_RECEIVER_STATE,
                R.string.overlay_qtly_receiverState);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1A,
                R.string.overlay_qtly_oberS1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS1B,
                R.string.overlay_qtly_oberS1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2A,
                R.string.overlay_qtly_oberS2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERS2B,
                R.string.overlay_qtly_oberS2B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTA,
                R.string.overlay_qtly_oberTA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_OBERTB,
                R.string.overlay_qtly_oberTB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0A,
                R.string.overlay_qtly_turbo_word_error_rate_0A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1A,
                R.string.overlay_qtly_turbo_word_error_rate_1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2A,
                R.string.overlay_qtly_turbo_word_error_rate_2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_0B,
                R.string.overlay_qtly_turbo_word_error_rate_0B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_1B,
                R.string.overlay_qtly_turbo_word_error_rate_1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_OVR_QLTY_TURBO_WORD_ERR_RATE_2B,
                R.string.overlay_qtly_turbo_word_error_rate_2B);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_RADIO_CAPABILITY,
                R.string.RadioCapabilities);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BARS, R.string.hb_bars);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_ANTENNA, R.string.hb_antenna);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_AIM1, R.string.hb_aim1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_AIM2, R.string.hb_aim2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_AUDIO_PRESENCE,
                R.string.hb_audioPresence);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL,

                R.string.hb_Signal);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_SIGNAL_STRENTH,
                R.string.hb_SignalStrength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TUNER_STATUS, R.string.hb_TunerStatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RFAGC_BACK_OFF, R.string.hb_RFAGCBackoff);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_IFAGC_BACK_OFF, R.string.hb_IFAGCBackoff);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_A, R.string.hb_LockStatusA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LOCK_STATUS_B, R.string.hb_LockStatusB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_O_LOCK_STATUS, R.string.hb_OLockStatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1A, R.string.hb_BERSat1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2A, R.string.hb_BERSat2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_A, R.string.hb_BERTerrA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_1B, R.string.hb_BERSat1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_SAT_2B, R.string.hb_BERSat2B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_BER_TERR_B, R.string.hb_BERTerrB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1A, R.string.hb_OBERSat1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2A, R.string.hb_OBERSat2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_A, R.string.hb_OBERTerrA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_1B, R.string.hb_OBERSat1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_SAT_2B, R.string.hb_OBERSat2B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_OBER_TERR_B, R.string.hb_OBERTerrB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1A, R.string.hb_CNSat1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2A,
                R.string.hb_CNSat2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_A, R.string.hb_CNTerrA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_1B, R.string.hb_CNSat1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_SATL_2B, R.string.hb_CNSat2B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_CN_TERR_B, R.string.hb_CNTerrB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE,
                R.string.hb_RSWordErrorRate);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_A,
                R.string.hb_RSWordErrorRateA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_A,
                R.string.hb_RSWordErrorRateSatA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_A,
                R.string.hb_RSWordErrorRateTerrA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_A,
                R.string.hb_RSCorrWordRateSatA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_A,
                R.string.hb_RSCorrWordRateTerrA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_B,
                R.string.hb_RSWordErrorRateB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_SAT_B,
                R.string.hb_RSWordErrorRateSatB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_WORD_ERROR_RATE_TERR_B,
                R.string.hb_RSWordErrorRateTerrB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_SAT_B,
                R.string.hb_RSCorrWordRateSatB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RS_CORR_WORD_RATE_TERR_B,
                R.string.hb_RSCorrWordRateTerrB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0A,
                R.string.hb_TurboWordErrorRatePipe0A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1A,
                R.string.hb_TurboWordErrorRatePipe1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2A,
                R.string.hb_TurboWordErrorRatePipe2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3A,
                R.string.hb_TurboWordErrorRatePipe3A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_0B,
                R.string.hb_TurboWordErrorRatePipe0B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_1B,
                R.string.hb_TurboWordErrorRatePipe1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_2B,
                R.string.hb_turboWordErrorRatePipe2B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TURBO_WORD_ERROR_RATE_PIPE_3B,
                R.string.hb_turboWordErrorRatePipe3B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_REFERENCE_FREQ_OFFSET,
                R.string.hb_ReferenceFreqOffset);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_RSSI, R.string.hb_RSSI);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1A,
                R.string.hb_DemodFreqSat1A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2A,
                R.string.hb_DemodFreqSat2A);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_A,
                R.string.hb_DemodFreqTerrA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_1B,
                R.string.hb_DemodFreqSat1B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_SAT_2B,
                R.string.hb_DemodFreqSat2B);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_DEMOD_FREQ_TERR_B,
                R.string.hb_DemodFreqTerrB);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_BARS, R.string.lb_bars);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_ANTENNA, R.string.lb_antenna);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_AIM1, R.string.lb_aim1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_AIM2, R.string.lb_aim2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_AUDIO_PRESENCE,
                R.string.lb_audioPresence);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL, R.string.lb_Signal);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_SIGNAL_STRENTH,
                R.string.lb_SignalStrength);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TUNER_STATUS,
                R.string.lb_TunerStatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_RFAGC_BACK_OFF,
                R.string.lb_RFAGCBackoff);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_IFAGC_BACK_OFF,
                R.string.lb_IFAGCBackoff);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LOCK_STATUS,
                R.string.lb_LockStatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_O_LOCK_STATUS,
                R.string.lb_OLockStatus);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_1A, R.string.lb_BERSat1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_SAT_2A, R.string.lb_BERSat2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_BER_TERR_A, R.string.lb_BERTerr);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_OBER_PIPE_5,
                R.string.lb_OBERPipe_5);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_1A, R.string.lb_CNSat1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_SATL_2A, R.string.lb_CNSat2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_CN_TERR_A, R.string.lb_CNTerr);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_RS_WORD_ERROR_RATE,
                R.string.lb_RSWordErrorRate);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_RS_CORR_ERROR_RATE,
                R.string.lb_RSCorrWordRate);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_0,
                R.string.lb_TurboWordErrorRatePipe0);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_1,
                R.string.lb_TurboWordErrorRatePipe1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_2,
                R.string.lb_TurboWordErrorRatePipe2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TURBO_WORD_ERROR_RATE_PIPE_3,
                R.string.lb_TurboWordErrorRatePipe3);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_REFERENCE_FREQ_OFFSET,
                R.string.lb_ReferenceFreqOffset);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_RSSI, R.string.lb_RSSI);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_1A,
                R.string.lb_DemodFreqSat1);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_SAT_2A,
                R.string.lb_DemodFreqSat2);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_DEMOD_FREQ_TERR_A,
                R.string.lb_DemodFreqTerr);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_RADIO_STRING, R.string.RadioIdString);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_IVSM_ID, R.string.IvsmId);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_MODULE_ID, R.string.ModuleId);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_ID, R.string.TunerId);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_MODULE_VER,
                R.string.ModuleVersion);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_VER,
                R.string.TunerVersion);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_A,
                R.string.CopfwVersionA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_B,
                R.string.CopfwVersionB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER_C,
                R.string.CopfwVersionC);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_COPFW_VER,
                R.string.CapfwVersion);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_A,
                R.string.Sxi8VersionA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_SXI_8_VER_B,
                R.string.Sxi8VersionB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_CAPABILITIES,
                R.string.Capabilities);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_PRODUCTION_DATA,
                R.string.ProductionData);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_A,
                R.string.TunerFWVersionA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_B,
                R.string.TunerFWVersionB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_TUNER_FW_VERSION_C,
                R.string.TunerFWVersionC);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_A, R.string.PipeA);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_PIPE_B, R.string.PipeB);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_A_TDM, R.string.S1Atdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S1_B_TDM, R.string.S1Btdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_A_TDM, R.string.S2Atdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_S2_B_TDM, R.string.S2Btdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TA_TDM, R.string.TAtdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_TB_TDM, R.string.TBtdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_O_RAW_VALUE,
                R.string.RawValue);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_PIPE, R.string.Pipe);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S1_A_TDM, R.string.S1tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_S2_A_TDM, R.string.S2tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_TA_TDM, R.string.Ttdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_O_RAW_VALUE,
                R.string.RawValue);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_QPSK, R.string.S1Qpsk);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_QPSK, R.string.S2Qpsk);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S1_TDM, R.string.S1Tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_S2_TDM, R.string.S2Tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_MCM, R.string.TerrMcm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_TERR_TDM, R.string.TerrTdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_A_RAW_VALUE,
                R.string.RawValue);


        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_QPSK, R.string.S1Qpsk);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_QPSK, R.string.S2Qpsk);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S1_TDM, R.string.S1Tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_S2_TDM, R.string.S2Tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_MCM, R.string.TerrMcm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_TERR_TDM, R.string.TerrTdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_LK_STS_B_RAW_VALUE,
                R.string.RawValue);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_QPSK, R.string.S1Qpsk);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_QPSK, R.string.S2Qpsk);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S1_TDM, R.string.S1Tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_S2_TDM, R.string.S2Tdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_MCM, R.string.TerrMcm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_TERR_TDM, R.string.TerrTdm);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_LK_STS_RAW_VALUE,
                R.string.RawValue);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_DETECT, R.string.AntDetect);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_OVER, R.string.AntOver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_ANT_UNDER, R.string.AntUnder);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_IF_AGC, R.string.IfAgc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PL_LOCK, R.string.PlLock);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_PLUSE_BLOCKER, R.string.PulseBlocker);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RF_AGC, R.string.RfAgc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_HB_TNR_RAW_VALUES, R.string.RawValue);

        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_DETECT, R.string.AntDetect);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_OVER, R.string.AntOver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_ANT_UNDER, R.string.AntUnder);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_IF_AGC, R.string.IfAgc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PL_LOCK, R.string.PlLock);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_PLUSE_BLOCKER, R.string.PulseBlocker);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RF_AGC, R.string.RfAgc);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X28_LB_TNR_RAW_VALUES, R.string.RawValue);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_HARDWARE_VER_X40,
                R.string.sdar_hw_ver_x40);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_FIRMWARE_VER_X40,
                R.string.sdar_firm_ver_x40);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_COP_FIRMWARE_VER_X28,
                R.string.sdar_cop_firm_ver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.SDAR_CAP_FIRMWARE_VER_X28,
                R.string.sdar_cap_firm_ver);
        PROPERTY_TO_STRING_MAP.put(EngModeHmiConstants.EngModeMainList.X40_SIG_QLTY_TF,
                R.string.sign_qtly_tf);


        TraceLog.exitLog();
    }

    /**
     * @brief Property to string Units
     * @param unitId : unit ID
     */
    @Override
    public String getPropertyUnitName(Context context, int unitId) {
        TraceLog.entryLog();
        String unitName;
        switch (unitId) {
            case EngModeHmiConstants.Units.KHZ:
                unitName = context.getString(R.string.kHz);
                break;
            case EngModeHmiConstants.Units.DBUV:
                unitName = context.getString(R.string.dBuV);
                break;
            case EngModeHmiConstants.Units.MHZ:
                unitName = context.getString(R.string.mHz);
                break;
            case EngModeHmiConstants.Units.INVALID:
                unitName = EngModeHmiConstants.ENGMODE_UNIT_VALUE;
                break;
            default:
                unitName = EngModeHmiConstants.ENGMODE_UNIT_VALUE;
                break;
        }
        String unitname = "engmode unit name " + unitName;
        mLogerInstance.info(EngModeLogIds.ENG_MODE_UTIL_GET_PROPERTY_UNITNAME,
                unitname);
        TraceLog.exitLog();
        return unitName;
    }

    /**
     * @brief Property to string Language
     * @param context : context of the class
     * @param propertyId : language Id
     * @return String : Language name
     */
    @Override
    public String propertyToStringLanguage(Context context, int propertyId) {
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants.LanguageId.ENGLISH,
                context.getString(R.string.english));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants.LanguageId.ITALIAN,
                context.getString(R.string.italian));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants.LanguageId.DEUTSCH,
                context.getString(R.string.deutsch));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants.LanguageId.ESPANOL,
                context.getString(R.string.espanol));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.FRANCAIS,
                context.getString(R.string.francais));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.PORTUGUES,
                context.getString(R.string.portugues));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.POLISH,
                context.getString(R.string.polish));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.DUTCH,
                context.getString(R.string.dutch));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.BRAZILIAN,
                context.getString(R.string.brazilian));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.TURKISH,
                context.getString(R.string.turkish));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.MEXICAN,
                context.getString(R.string.mexican));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.ENGLISH_US,
                context.getString(R.string.english_us));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.CANADIAN,
                context.getString(R.string.canadian));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.RUSSIAN,
                context.getString(R.string.russian));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.CHINESE,
                context.getString(R.string.chinese));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.JAPANESE,
                context.getString(R.string.japanese));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.KOREAN,
                context.getString(R.string.korean));
        PROPERTY_TO_STRING_LANGUAGE_MAP.put(EngModeHmiConstants
                        .LanguageId.ARABIC,
                context.getString(R.string.arabic));

        return PROPERTY_TO_STRING_LANGUAGE_MAP.get(propertyId);
    }

    /**
     * @brief To check the vehicle model support PNet Architecture or not
     * @param vehicleModel : vehicle model name
     * @return boolean : boolean value
     */
    public boolean isPnetArchSupport(String vehicleModel) {
        boolean retValue;
        switch (vehicleModel) {
            case EngModeHmiConstants.VehicleModel.VEHICLE_DJD2:
            case EngModeHmiConstants.VehicleModel.VEHICLE_DS:
            case EngModeHmiConstants.VehicleModel.VEHICLE_DT:
            case EngModeHmiConstants.VehicleModel.VEHICLE_RU:
                retValue = true;
                break;
            default:
                retValue = false;
                break;

        }
        return retValue;
    }

}
