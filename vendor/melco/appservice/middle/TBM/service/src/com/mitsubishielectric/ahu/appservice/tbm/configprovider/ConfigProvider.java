/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.configprovider;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_ACALL_BUTTON_CONFIG_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_ACALL_BUTTON_CONFIG_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_ARCH_CONFIG_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_ARCH_CONFIG_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_ECALL_BUTTON_VARIANT_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_ECALL_BUTTON_VARIANT_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_MARKET_AREA_CONFIG_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_MARKET_AREA_CONFIG_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_TBM_CONFIG_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_USB_CONFIG_EXEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_VEHICLE_MODEL_CONFIG_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_GET_VEHICLE_MODEL_CONFIG_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CP_TBM_CONFIG_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

public final class ConfigProvider implements IArchitectureProvider, ITBMConfigurationProvider,
        IMarketAreaProvider, IVehicleModelProvider, IECallButtonVariantProvider {

    private static final String ARCHITECTURE_KEY = "CAN_ARCHI";
    private static final String TBM_PRESENT_KEY = "PROXI_CAN_NODE_35";
    private static final String PNET_TBM_PRESENCE_KEY_DEFAULT = "PNET_PROXI_TBM_SECOND_GENERATION";
    private static final String PNET_TBM_PRESENCE_KEY_RU_VEHICLE = "PNET_PROXI_TBM";
    private static final String ACALL_BUTTON_CONFIG_KEY = "PROXI_ASSIST_CALL_BUTTON_CONFIG";
    private static final String PNET_ACALL_BUTTON_CONFIG_KEY
            = "PNET_PROXI_ASSIST_CALL_BUTTON_CONFIG";
    private static final String PNET_USB_CONNECTION_KEY = "PNET_PROXI_USB_CONNECTION_PRESENCE";
    private static final String MARKET_AREA_KEY = "PROXI_MARKET_AREA";
    private static final String VEHICLE_MODEL_KEY = "VEHICLE_MODEL";
    private static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";
    private static final String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";
    private static final String ECALL_BUTTON_VARIANT_KEY = "PROXI_ECALL_BUTTON_VARIANT";
    private static final String PNET_ECALL_BUTTON_VARIANT_KEY = "PNET_PROXI_ECALL_BUTTON_VARIANT";

    private static final byte TBM_IS_ABSENT = 0;
    private static final byte TBM_IS_PRESENT = 1;
    private static final byte USB_PRESENT = 1;

    private final IVehicleConfigReader mVehicleConfigReader;

    public ConfigProvider(IVehicleConfigReader vehicleConfigReader) {
        mVehicleConfigReader = Objects.requireNonNull(vehicleConfigReader,
                "ConfigProvider: vehicleConfigReader is null");
    }

    @Override
    public EArchitectureType getArchitecture() {
        EArchitectureType architectureType = EArchitectureType.UNKNOWN;
        try {
            byte architectureVal = mVehicleConfigReader.getByte(ARCHITECTURE_KEY);
            architectureType = EArchitectureType.fromByte(architectureVal);
            if (architectureType == EArchitectureType.UNKNOWN) {
                MLog.w(TBM_FUNCTION_ID, CP_ARCH_CONFIG_FAIL, (int)architectureVal);
            }
        }
        catch (VehicleConfigException e) {
            logException(CP_GET_ARCH_CONFIG_EXCEPTION, e);
        }
        return architectureType;
    }

    @Override
    public EACallButtonConfig getACallButtonConfig() {
        String assistButtonConfigKey = "";
        switch (getArchitecture()) {
            case ATL_MI:
            case ATL_HI:
                assistButtonConfigKey = ACALL_BUTTON_CONFIG_KEY;
                break;
            case PNET:
                assistButtonConfigKey = PNET_ACALL_BUTTON_CONFIG_KEY;
                break;
            default:
                break;
        }
        EACallButtonConfig buttonConfig = EACallButtonConfig.NOT_USED;
        try {
            byte buttonConfigVal = mVehicleConfigReader.getByte(assistButtonConfigKey);
            buttonConfig = EACallButtonConfig.fromByte(buttonConfigVal);
            if (buttonConfig == EACallButtonConfig.NOT_USED) {
                MLog.w(TBM_FUNCTION_ID, CP_ACALL_BUTTON_CONFIG_FAIL, (int)buttonConfigVal);
            }
        }
        catch (VehicleConfigException e) {
            logException(CP_ACALL_BUTTON_CONFIG_EXCEPTION, e);
        }
        return buttonConfig;
    }

    @Override
    public boolean isTBMPresent() {
        boolean tbmPresent;
        if (getArchitecture() == EArchitectureType.PNET) {
            tbmPresent = getTbmPresencePNet();
        } else {
            tbmPresent = getTbmPresenceAtlantis();
        }
        return tbmPresent;
    }

    @Override
    public boolean getUsbConnectionPresent() {
        boolean usbPresent = false;
        switch (getArchitecture()) {
            case PNET:
                usbPresent = getUsbConnectionPresenceFromVehicleConfig();
                break;
            case ATL_MI:
            case ATL_HI:
                usbPresent = true;
                break;
            default:
                break;
        }
        return usbPresent;
    }

    @Override
    public EMarketArea getMarketArea() {
        EMarketArea marketArea = EMarketArea.UNKNOWN;
        try {
            byte marketAreaValue = mVehicleConfigReader.getByte(MARKET_AREA_KEY);
            marketArea = EMarketArea.fromByte(marketAreaValue);
            if (marketArea == EMarketArea.UNKNOWN) {
                MLog.w(TBM_FUNCTION_ID, CP_GET_MARKET_AREA_CONFIG_FAIL,
                        Byte.toUnsignedInt(marketAreaValue));
            }
        } catch (VehicleConfigException e) {
            logException(CP_GET_MARKET_AREA_CONFIG_EXCEPTION, e);
        }
        return marketArea;
    }

    @Override
    public EVehicleModel getVehicleModel() {
        EVehicleModel vehicleModel = EVehicleModel.INVALID;
        try {
            String vehicleModelValue = mVehicleConfigReader.getString(VEHICLE_MODEL_KEY);
            byte modelYear;
            if (getArchitecture() == EArchitectureType.PNET) {
                modelYear = mVehicleConfigReader.getByte(PNET_PROXI_MODEL_YEAR);
            } else {
                modelYear = mVehicleConfigReader.getByte(PROXI_MODEL_YEAR);
            }
            vehicleModel = EVehicleModel.fromVehicleConfigData(vehicleModelValue, modelYear);
            if (vehicleModel == EVehicleModel.INVALID) {
                MLog.w(TBM_FUNCTION_ID, CP_GET_VEHICLE_MODEL_CONFIG_FAIL, vehicleModelValue);
            }
        } catch (VehicleConfigException e) {
            logException(CP_GET_VEHICLE_MODEL_CONFIG_EXCEPTION, e);
        }
        return vehicleModel;
    }

    @Override
    public EECallButtonVariant getECallButtonVariant() {
        String key = null;
        EECallButtonVariant buttonVariant = EECallButtonVariant.UNKNOWN;
        EArchitectureType archType = getArchitecture();
        switch (archType) {
            case PNET:
                key = PNET_ECALL_BUTTON_VARIANT_KEY;
                buttonVariant = EECallButtonVariant.HELP;
                break;
            case ATL_HI:
            case ATL_MI:
                key = ECALL_BUTTON_VARIANT_KEY;
                break;
            default:
                break;
        }

        if (key != null) {
            try {
                byte buttonVariantValue = mVehicleConfigReader.getByte(key);
                buttonVariant = EECallButtonVariant.fromByte(buttonVariantValue);
                if (buttonVariant == EECallButtonVariant.UNKNOWN) {
                    MLog.w(TBM_FUNCTION_ID,
                           CP_GET_ECALL_BUTTON_VARIANT_FAIL,
                           Byte.toUnsignedInt(buttonVariantValue));
                }
            } catch (VehicleConfigException e) {
                logException(CP_GET_ECALL_BUTTON_VARIANT_EXCEPTION, e);
            }
        }
        return buttonVariant;
    }

    private boolean getTbmPresencePNet() {
        boolean netCfgTbm = false;
        boolean tbmSecondGeneration = false;
        try {
            if (getVehicleModel() == EVehicleModel.R1L_PACIFICA) {
                netCfgTbm = tbmStatusFromByte(mVehicleConfigReader.getByte(
                        PNET_TBM_PRESENCE_KEY_RU_VEHICLE));
            }
            tbmSecondGeneration = tbmStatusFromByte(mVehicleConfigReader.getByte(
                    PNET_TBM_PRESENCE_KEY_DEFAULT));
        } catch (VehicleConfigException e) {
            logException(CP_GET_TBM_CONFIG_EXCEPTION, e);
        }
        return netCfgTbm || tbmSecondGeneration;
    }

    private boolean getTbmPresenceAtlantis() {
        boolean tbmPresent = false;
        try {
            tbmPresent = tbmStatusFromByte(mVehicleConfigReader.getByte(TBM_PRESENT_KEY));
        } catch (VehicleConfigException e) {
            logException(CP_GET_TBM_CONFIG_EXCEPTION, e);
        }
        return tbmPresent;
    }

    private boolean getUsbConnectionPresenceFromVehicleConfig() {
        boolean usbPresent = false;
        try {
            byte usbPresenceValue = mVehicleConfigReader.getByte(PNET_USB_CONNECTION_KEY);
            usbPresent = usbStatusFromByte(usbPresenceValue);
        } catch (VehicleConfigException e) {
            logException(CP_GET_USB_CONFIG_EXEPTION, e);
        }
        return usbPresent;
    }

    private boolean tbmStatusFromByte(byte tbmPresentVal) {
        boolean tbmStatus;
        switch (tbmPresentVal) {
            case TBM_IS_ABSENT:
                tbmStatus = false;
                break;
            case TBM_IS_PRESENT:
                tbmStatus = true;
                break;
            default:
                MLog.w(TBM_FUNCTION_ID, CP_TBM_CONFIG_FAIL, (int)tbmPresentVal);
                tbmStatus = false;
                break;
        }
        return tbmStatus;
    }

    private boolean usbStatusFromByte(byte usbPresentVal) {
        return usbPresentVal == USB_PRESENT;
    }
}
