/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.VEHICLE_INFO_PROVIDER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehicleInfoProviderEnum.GET_BYTE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehicleInfoProviderEnum.GET_CAN_ARCHI;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehicleInfoProviderEnum.GET_VEHICLE_LINE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehicleInfoProviderEnum.GET_VEHICLE_MANUFACTURER;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.util.Objects;

public class VehicleInfoProvider implements IVehicleInfoProvider {

    private static final String CAN_ARCHI = "CAN_ARCHI";

    private static final int INVALID_VEHICLE_LINE = -1;
    private static final String INVALID_HU_MANUFACTURER = "UNKNOWN";
    private static final byte INVALID_VEHICLE_CONFIG = (byte) 0xFF;

    private static final LogdogCMS mLog = new LogdogCMSImpl(VEHICLE_INFO_PROVIDER);

    private VehicleConfigManager mVehicleConfigManager = null;

    private byte mVehicleLine = INVALID_VEHICLE_LINE;
    private String mVehicleModel = "";
    private String mHuManufacturer = INVALID_HU_MANUFACTURER;
    private byte mVehicleConfig = INVALID_VEHICLE_CONFIG;

    private static final int INVALID_CAN_ARCHI = -1;
    private int mCanArchi = INVALID_CAN_ARCHI;

    @Override
    @NonNull
    public VehicleLine getVehicleLine() {
        if (mVehicleLine == INVALID_VEHICLE_LINE) {
            if (mVehicleConfigManager != null) {
                VCByte vehicleLine = new VCByte();
                VCString vehicleModel = new VCString();
                VCByte vehicleConfig = new VCByte();

                int vehicleLineResult = getByte(ProxyParam.VEHICLE_LINE, vehicleLine);
                getString(ProxyParam.VEHICLE_MODEL, vehicleModel);
                int vehicleConfigResult = getByte(ProxyParam.VEHICLE_CONFIG, vehicleConfig);

                String model = vehicleModel.value;

                mVehicleLine =
                        vehicleLineResult == ERR_FAILED ? INVALID_VEHICLE_LINE : vehicleLine.value;

                mVehicleModel = TextUtils.isEmpty(model) ? "" : model;

                mVehicleConfig =
                        vehicleConfigResult == ERR_FAILED
                                ? INVALID_VEHICLE_CONFIG
                                : vehicleConfig.value;
            }
        }

        mLog.i(
                GET_VEHICLE_LINE,
                "findValueBy: vL:"
                        + mVehicleLine
                        + ", vM:"
                        + mVehicleModel
                        + ", vC:"
                        + mVehicleConfig);
        VehicleLine line = VehicleLine.findValueBy(mVehicleLine, mVehicleModel, mVehicleConfig);

        mLog.i(GET_VEHICLE_LINE, "line: " + line + ", model: " + mVehicleModel);
        return line;
    }

    @Override
    @NonNull
    public String getVehicleManufacturer() {
        if (INVALID_HU_MANUFACTURER.equals(mHuManufacturer)) {
            if (mVehicleConfigManager != null) {
                VCString huManufacturer = new VCString();
                int result = getString(ProxyParam.HU_MANUFACTURE, huManufacturer);

                mHuManufacturer =
                        result == ERR_FAILED || huManufacturer.value == null
                                ? INVALID_HU_MANUFACTURER
                                : huManufacturer.value;
            }
        }

        mLog.i(GET_VEHICLE_MANUFACTURER, mHuManufacturer);
        return mHuManufacturer;
    }

    @Override
    public byte getCountryCode() {
        byte result = 0;
        if (mVehicleConfigManager != null) {
            VCByte val = new VCByte();
            int readResult = getByte(ProxyParam.COUNTRY_CODE, val);
            if (readResult != ERR_FAILED) {
                result = val.value;
            }
        }
        return result;
    }

    @Nullable
    public VehicleConfigManager getVehicleConfigManager() {
        return mVehicleConfigManager;
    }

    public void setVehicleConfigManager(@NonNull VehicleConfigManager vehicleConfigManager) {
        mVehicleConfigManager = Objects.requireNonNull(vehicleConfigManager);
    }

    private int getString(@NonNull ProxyParam key, @NonNull VCString value) {
        int result = ERR_FAILED;
        if (mVehicleConfigManager != null) {
            result = mVehicleConfigManager.getString(key.getKey(getCanArchi()), value);
        }
        return result;
    }

    private int getByte(@NonNull ProxyParam key, @NonNull VCByte value) {
        int result = ERR_FAILED;
        if (mVehicleConfigManager != null) {
            result = mVehicleConfigManager.getByte(key.getKey(getCanArchi()), value);
        }
        return result;
    }

    private int getCanArchi() {
        if ((mCanArchi == INVALID_CAN_ARCHI) && (mVehicleConfigManager != null)) {
            VCByte vcByte = new VCByte();
            if (ERR_SUCCESS == mVehicleConfigManager.getByte(CAN_ARCHI, vcByte)) {
                mCanArchi = vcByte.value;
            }
        }
        mLog.i(GET_CAN_ARCHI, mCanArchi);
        return mCanArchi;
    }

    private enum ProxyParam {
        VEHICLE_LINE("PROXI_VEHICLE_LINE_CONFIGURATION", "PNET_PROXI_VEHICLE_LINE"),
        COUNTRY_CODE("PROXI_COUNTRY_CODE", "PNET_PROXI_DESTINATION"),
        VEHICLE_MODEL("VEHICLE_MODEL", "VEHICLE_MODEL"),
        HU_MANUFACTURE("HU_MANUFACTURE", "HU_MANUFACTURE"),
        VEHICLE_CONFIG("ME_VEHICLE_LINE_CONFIGURATION", "ME_VEHICLE_LINE_CONFIGURATION");

        private final String mAltMiKey;
        private final String mPNetKey;

        ProxyParam(@NonNull String altMiKey, @NonNull String pNetKey) {
            mAltMiKey = altMiKey;
            mPNetKey = pNetKey;
        }

        @NonNull
        public final String getKey(int proxyType) {
            final byte defaultCanArch = 0x05;
            final byte pNetCanArch = 0x03;

            String result = "";
            if (proxyType == defaultCanArch) {
                mLog.w(GET_BYTE, CAN_ARCHI + " value is default");
            } else if (proxyType == pNetCanArch) {
                result = mPNetKey;
            } else {
                result = mAltMiKey;
            }
            return result;
        }
    }
}
