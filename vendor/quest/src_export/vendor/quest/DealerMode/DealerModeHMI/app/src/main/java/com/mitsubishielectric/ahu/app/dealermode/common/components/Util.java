/**
 * @file      Util.java
 * @brief     Util class provides general functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.common.components;

import android.content.Context;

import com.mitsubishielectric.ahu.app.dealermode.R;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeHmiConstants;
import com.mitsubishielectric.ahu.app.dealermode.common.constants.DealerModeLogIds;
import com.mitsubishielectric.ahu.app.dealermode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.dealermode.data.constant.DealerModeServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * @brief Util class provides general functionality.
 */
public class Util implements IUtil {

    /**
     * Variable to get the String from the property value
     */
    private static final HashMap<Integer, Integer> PROPERTY_TO_STRING_MAP = new LinkedHashMap<>();

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor for util class.
     */
    public Util() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.DEALER_MODE_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method  to get buttonType.
     * @param propertyId : value of propertyId for which Button Type is needed.
     * @return int : returns the button type
     */
    @Override
    public int getButtonType(int propertyId) {
        TraceLog.entryLog();
        int buttonType;

        switch (propertyId) {
            case DealerModeHmiConstants.DealerModeMainList.SWINFO_SWVERSION:
            case DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION:
            case DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION:
            case DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION:
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING:
            case DealerModeHmiConstants.DealerModeMainList.ECU_ID_CERTIFICATE_MANAGEMENT:
                buttonType = DealerModeHmiConstants.ButtonType.ARROW_BUTTON;
                break;
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS:
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA:
            case DealerModeHmiConstants.DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA:
            case DealerModeHmiConstants.DealerModeMainList.EXPORT_ECU_ID_CER_TO_USB:
            case DealerModeHmiConstants.DealerModeMainList.IMPORT_ECU_ID_CER_FROM_USB:
            case DealerModeHmiConstants.DealerModeMainList.DOWNLOAD_ECU_ID_CER_FROM_SERVER:
                buttonType = DealerModeHmiConstants.ButtonType.DOWNLOAD_DATA;
                break;
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_DEFAULT:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_1:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_6:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_11:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_36:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_40:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_44:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_48:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_149:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_153:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_157:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_161:
            case DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_165:
                buttonType = DealerModeHmiConstants.ButtonType.TOGGLE_SELECTOR;
                break;
            case DealerModeHmiConstants.DealerModeMainList.SWINFO_SWVERSION_FLASH_LOADER:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_HARDWARE_PART_NUMBER:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_SOFTWARE_VERSION_NUMBER:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_SERIAL_NUMBER:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_EQ_VERSION:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_HU_ANDROID_VERSION:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_SDARINFO_SDAR_HARDWARE_VERSION:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_SDARINFO_SDAR_FIRMWARE_VERSION:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_SDARINFO_SDAR_AUDIO:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_SDARINFO_SDAR_TRAFFIC:
            case DealerModeHmiConstants.DealerModeMainList.HWINFO_SDARINFO_SDAR_DATA:
            case DealerModeHmiConstants.DealerModeMainList.HW_SECURITY_SERIAL_NUMBER:
            case DealerModeHmiConstants.DealerModeMainList.CODEP_ECU_PN:
            case DealerModeHmiConstants.DealerModeMainList.CODEP_SW_PN:
            case DealerModeHmiConstants.DealerModeMainList.EBOM_ECU_PN:
            case DealerModeHmiConstants.DealerModeMainList.EBOM_SW_PN:
            case DealerModeHmiConstants.DealerModeMainList.MAP_DATA_BASE_VERSION:
            case DealerModeHmiConstants.DealerModeMainList.ECU_ID_CER_STATUS:
            case DealerModeHmiConstants.DealerModeMainList.SDAR_HARDWARE_VER_X40:
            case DealerModeHmiConstants.DealerModeMainList.SDAR_FIRMWARE_VER_X40:
            case DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28:
            case DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28:
            case DealerModeHmiConstants.DealerModeMainList.SDAR_INFO_AU_TR_DATA:

            default:
                buttonType = DealerModeHmiConstants.ButtonType.DEFAULT_TEXT;
                break;
        }
        TraceLog.exitLog();
        return buttonType;
    }

    /**
     * @brief Method to get the name of the property.
     * @param propertyId : Property Id
     * @return string : Name of the constant.
     */
    @Override
    public int propertyToString(int propertyId) {
        TraceLog.entryLog();
        if (PROPERTY_TO_STRING_MAP.isEmpty()) {
            propertyToStringForDealerModeMainList();
        } else {
            TraceLog.log(DealerModeHmiConstants.TAG, "property to string is not found");
        }
        TraceLog.exitLog();
        int value = 0;
        if (PROPERTY_TO_STRING_MAP.containsKey(propertyId)) {
            value = PROPERTY_TO_STRING_MAP.get(propertyId);
        } else {
            value = PROPERTY_TO_STRING_MAP.get(-1);
        }
        TraceLog.exitLog();
        return value;
    }


    /**
     * @brief Method to get the name of the property.
     */
    private void propertyToStringForDealerModeMainList() {
        TraceLog.entryLog();
        PROPERTY_TO_STRING_MAP.put(-1, R.string.default_string);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SW_INFORMATION,
                R.string.menu_swinfo);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION,
                R.string.menu_hwinfo);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SETTINGS,
                R.string.menu_settings);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SWINFO_SWVERSION,
              R.string.swinfo_swversion);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SYSTEM_INFO_RADIO_PART_INFORMATION,
                R.string.systeminfo_radio_part_info);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SYSTEM_INFO_SDAR_INFORMATION,
                R.string.hwinfo_SDARinfo);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SETTINGS_USERDATA,
                R.string.settings_userdata);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SWINFO_SWVERSION_FLASH_LOADER,
                R.string.flash_loader);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_HU_HARDWARE_PART_NUMBER,
                R.string.hwinfo_hu_hwpartnumber);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_HU_SOFTWARE_VERSION_NUMBER,
                R.string.hwinfo_software_ver_number);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_HU_SERIAL_NUMBER,
                R.string.hwinfo_serial_number);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_HU_EQ_VERSION,
                R.string.hwinfo_eq_version);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_HU_ANDROID_VERSION,
                R.string.hwinfo_android_version);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_SDARINFO_SDAR_HARDWARE_VERSION,
                R.string.SDAR_hardware_version);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_SDARINFO_SDAR_FIRMWARE_VERSION,
                R.string.SDAR_firmware_version);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_SDARINFO_SDAR_AUDIO,
                R.string.SDAR_audio);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_SDARINFO_SDAR_TRAFFIC,
                R.string.SDAR_traffic);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.HWINFO_SDARINFO_SDAR_DATA,
                R.string.SDAR_data);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SETTINGS_USERDATA_RESTORE_USER_DATA,
                R.string.Restore_user_data);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SETTINGS_USERDATA_COPY_USER_DATA,
                R.string.Copy_user_data);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants
                        .DealerModeMainList.SETTINGS_USERDATA_DOWNLOAD_EQ_SETTINGS,
                R.string.Download_eq_settings);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SYSTEM_INFORMATION,
                R.string.system_information);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SUPPLIER_SPECIFIC,
                R.string.supplier_specific);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING,
                R.string.wifi_channel_settings);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_DEFAULT,
                R.string.wifi_channel_settings_default);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_1,
                R.string.wifi_channel_settings_1);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_6,
                R.string.wifi_channel_settings_6);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_11,
                R.string.wifi_channel_settings_11);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_36,
                R.string.wifi_channel_settings_36);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_40,
                R.string.wifi_channel_settings_40);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_44,
                R.string.wifi_channel_settings_44);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_48,
                R.string.wifi_channel_settings_48);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_149,
                R.string.wifi_channel_settings_149);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_153,
                R.string.wifi_channel_settings_153);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_157,
                R.string.wifi_channel_settings_157);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_161,
                R.string.wifi_channel_settings_161);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .SUPPLIER_SPECIFIC_WIFI_CHANNEL_SETTING_165,
                R.string.wifi_channel_settings_165);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList
                        .HW_SECURITY_SERIAL_NUMBER,
                R.string.security_serial_no);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.CODEP_ECU_PN,
                R.string.codep_ecu_pn);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.CODEP_SW_PN,
                R.string.codep_sw_pn);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.EBOM_ECU_PN,
                R.string.ebom_ecu_pn);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.EBOM_SW_PN,
                R.string.ebom_sw_pn);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.MAP_DATA_BASE_VERSION,
                R.string.map_database_version);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.ECU_ID_CERTIFICATE_MANAGEMENT,
                R.string.ecu_ic_cer_mag);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.EXPORT_ECU_ID_CER_TO_USB,
                R.string.export_ecu_ic_cer_to_usb);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.IMPORT_ECU_ID_CER_FROM_USB,
                R.string.import_ecu_ic_cer_from_usb);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.DOWNLOAD_ECU_ID_CER_FROM_SERVER,
                R.string.download_ecu_ic_cer_from_server);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.ECU_ID_CER_STATUS,
                R.string.ecu_ic_cer_status);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SDAR_HARDWARE_VER_X40,
                R.string.sdar_hw_ver_x40);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SDAR_FIRMWARE_VER_X40,
                R.string.sdar_firm_ver_x40);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SDAR_COP_FIRMWARE_VER_X28,
                R.string.sdar_cop_firm_ver);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SDAR_CAP_FIRMWARE_VER_X28,
                R.string.sdar_cap_firm_ver);
        PROPERTY_TO_STRING_MAP.put(DealerModeHmiConstants.DealerModeMainList.SDAR_INFO_AU_TR_DATA,
                R.string.sdar_au_tr_data);
        TraceLog.exitLog();
    }

    /**
     * @brief To check the vehicle model support PNet Architecture or not
     * @param vehicleModel : vehicle model name
     * @return boolean : boolean value
     */
    public boolean isPnetArchSupport(String vehicleModel) {
        boolean retValue;
        switch (vehicleModel) {
            case DealerModeServiceConstants.VehicleModel.VEHICLE_DJD2:
            case DealerModeServiceConstants.VehicleModel.VEHICLE_DS:
            case DealerModeServiceConstants.VehicleModel.VEHICLE_DT:
            case DealerModeServiceConstants.VehicleModel.VEHICLE_RU:
                retValue = true;
                break;
            default:
                retValue = false;
                break;

        }
        return retValue;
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
            case DealerModeHmiConstants.Units.KHZ:
                unitName = context.getString(R.string.kHz);
                break;
            case DealerModeHmiConstants.Units.DBUV:
                unitName = context.getString(R.string.dBuV);
                break;
            case DealerModeHmiConstants.Units.MHZ:
                unitName = context.getString(R.string.mHz);
                break;
            case DealerModeHmiConstants.Units.INVALID:
                unitName = DealerModeHmiConstants.DEALERMODE_UNIT_VALUE;
                break;
            default:
                unitName = DealerModeHmiConstants.DEALERMODE_UNIT_VALUE;
                break;
        }
        String unitname = "engmode unit name " + unitName;
        mLogerInstance.info(DealerModeLogIds.DEALER_MODE_UTIL_GET_PROPERTY_UNITNAME,
                unitname);
        TraceLog.exitLog();
        return unitName;
    }

    /**
     * @brief Method to get vehicle model name
     * @return model name
     */
    public String getVehicleModelName() {
        VCString vehicleModelName = new VCString();
        VehicleCfgManager.getInstance().getString(
                DealerModeServiceConstants.VehicleProxy.VEHICLE_MODEL, vehicleModelName);
        return vehicleModelName.value;
    }

    /**
     * @brief Method to get vehicle model year
     * @return model year
     */
    public int getModelYear(){
        VCByte mModelYear = new VCByte();
        VehicleCfgManager.getInstance().getByte(DealerModeServiceConstants.VehicleProxy.MODEL_YEAR,
                mModelYear);
        return mModelYear.value;
    }

    /**
     * @brief Method to check if vehicle is DT25 model
     * @return boolean
     */
    public boolean isVehicleDt25() {
        boolean isDT25 = false;
        String modelName = getVehicleModelName();
        int modelYear = getModelYear();
        if (modelName.equals(DealerModeServiceConstants.VehicleModel.VEHICLE_DT)
                && modelYear >= DealerModeServiceConstants.MY25_MODEL_YEAR) {
            isDT25 = true;
        }
        return isDT25;
    }



}
