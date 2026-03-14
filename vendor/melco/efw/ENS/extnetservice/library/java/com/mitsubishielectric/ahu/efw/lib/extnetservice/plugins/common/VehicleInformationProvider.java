/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import android.os.IBinder;
import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Error;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Provides normalized information from {@link VehicleConfigManager} related to the current carline
 * configuration and TCU existence. Used by plugins at initialization phase
 */
final class VehicleInformationProvider {

    private static final Logger mLogger =
            new Logger(
                    VehicleInformationProvider.class.getSimpleName(),
                    Constants.PumlTags.TAG_CLIENT);

    private static final String VEHICLE_MODEL = "VEHICLE_MODEL";
    private static final String CAN_NODE_35 = "PROXI_CAN_NODE_35";
    private static final String CAN_NODE_PNET_TBM = "PNET_PROXI_TBM_SECOND_GENERATION";
    private static final String TBM_PRESENCE_KEY_PNET_RU = "PNET_PROXI_TBM";
    private static final String TBM_GEN1_DEF = "TBM_Present";
    private static final String TBM_GEN2_DEF = "TBM_Second_Generation";
    private static final String TBM_GEN2_DEF_RU = "NetCfg_TBM";

    private static final String PRODUCT_ENABLED_PROPERTY = "ro.vendor.build.product";

    private static Map<String, List<CarlineInfo>> sTbmVersionToVehicleMap = new HashMap<>();
    private static Map<String, String> sTbmVersionToProxiMap = new HashMap<>();

    private static VehicleInformationProvider sVehicleInformationProvider;

    private final VehicleConfigManager mConfigManager;
    private final Map<String, Boolean> mTcuCache = new ConcurrentHashMap<>();
    private String mCarlineCache;

    static {
        sTbmVersionToVehicleMap.put(
                TBM_GEN1_DEF,
                Arrays.asList(CarlineInfo.R1L_MX, CarlineInfo.R1L_WL, CarlineInfo.R1L_DT));
        sTbmVersionToVehicleMap.put(
                TBM_GEN2_DEF,
                Arrays.asList(CarlineInfo.R1L_HDCC, CarlineInfo.R1L_DT, CarlineInfo.R1L_PACIFICA));
        sTbmVersionToVehicleMap.put(
                TBM_GEN2_DEF_RU, Collections.singletonList(CarlineInfo.R1L_PACIFICA));

        sTbmVersionToProxiMap.put(TBM_GEN1_DEF, CAN_NODE_35);
        sTbmVersionToProxiMap.put(TBM_GEN2_DEF, CAN_NODE_PNET_TBM);
        sTbmVersionToProxiMap.put(TBM_GEN2_DEF_RU, TBM_PRESENCE_KEY_PNET_RU);

        sTbmVersionToVehicleMap = Collections.unmodifiableMap(sTbmVersionToVehicleMap);
        sTbmVersionToProxiMap = Collections.unmodifiableMap(sTbmVersionToProxiMap);
    }

    private VehicleInformationProvider() {
        mConfigManager = getVehicleConfigService();
    }

    public static synchronized VehicleInformationProvider getInstance() {
        if (sVehicleInformationProvider == null) {
            sVehicleInformationProvider = new VehicleInformationProvider();
        }
        return sVehicleInformationProvider;
    }

    /**
     * Returns name of current carline which could be compared with relevant Network's attribute
     * from XML configuration of ENS plugins. Reads carline information from VehicleConfigService by
     * {@link VehicleInformationProvider#VEHICLE_MODEL} key.
     *
     * @return name of current carline if successfully reads VPS information, {@link
     *     CarlineInfo#INVALID} otherwise.
     */
    public String getCurrentCarline() {
        String carlineInfo = CarlineInfo.INVALID.name().toLowerCase(Locale.ENGLISH);
        if (mCarlineCache != null) {
            carlineInfo = mCarlineCache;
        } else if (mConfigManager != null) {
            VCString commandValue = new VCString();
            int result = mConfigManager.getString(VEHICLE_MODEL, commandValue);
            if (result == Error.ERR_SUCCESS) {
                carlineInfo = CarlineInfo.getNameFromCarlineId(commandValue.value);
                mCarlineCache = carlineInfo;
            } else {
                mLogger.e("Failed to getByte from VehicleConfig: result=" + result);
            }
        } else {
            mLogger.e("VehicleConfigManager is null");
        }
        mLogger.d("getCurrentCarline() result=" + carlineInfo);
        return carlineInfo;
    }

    /**
     * Checks VehicleConfigService data for specific version of TCU hardware.
     *
     * @param tcuVersion - selected TCU version
     * @return true if selected TCU version existed in the Proxi configuration
     */
    public boolean hasTcu(String tcuVersion) {
        boolean result = false;
        if (mTcuCache.containsKey(tcuVersion)) {
            result = mTcuCache.get(tcuVersion);
        } else {
            String byteKey = getTbmKey(tcuVersion);
            if (byteKey != null && mConfigManager != null) {
                VCByte commandValue = new VCByte();
                int err = mConfigManager.getByte(byteKey, commandValue);
                if (err == Error.ERR_SUCCESS) {
                    result = commandValue.value != 0;
                    mTcuCache.put(tcuVersion, result);
                    String msg = "tbmVersion=" + tcuVersion + ", result=" + result;
                    mLogger.d(msg);
                } else {
                    String msg = "Failed to getByte from VehicleConfig";
                    mLogger.e(msg);
                }
            } else {
                String msg = "Wrong key: " + tcuVersion + " or ConfigManager equals null";
                mLogger.e("HasTbm() " + msg);
            }
        }
        return result;
    }

    public boolean isProductEnabled() {
        return Boolean.parseBoolean(SystemProperties.get(PRODUCT_ENABLED_PROPERTY));
    }

    /** Performs setup of VehicleConfigService and returns it */
    private static VehicleConfigManager getVehicleConfigService() {
        VehicleConfigManager manager = null;
        mLogger.d("setupVehicleConfigService()");
        IBinder binder =
                ExtSrvManager.getInstance().getService(Const.VEHICLE_CONFIG_READER_SERVICE);
        if (binder != null) {
            VehicleConfigManager.setReaderBinder(binder);
            manager = VehicleConfigManager.getInstance();
        } else {
            mLogger.e("Failed to get VehicleConfigManager");
        }
        return manager;
    }

    private String getTbmKey(String tbmVersion) {
        String result = null;
        List<CarlineInfo> allowedVehicles =
                sTbmVersionToVehicleMap.getOrDefault(tbmVersion, Collections.emptyList());
        boolean vehicleMatchesTbm =
                allowedVehicles.stream()
                        .anyMatch(vehicle -> vehicle.name().equalsIgnoreCase(getCurrentCarline()));
        if (vehicleMatchesTbm) {
            result = sTbmVersionToProxiMap.get(tbmVersion);
        } else {
            String msg =
                    "Wrong combination of TBM version and carline: "
                            + tbmVersion
                            + " - "
                            + getCurrentCarline();
            mLogger.e("getTbmKey() " + msg);
        }
        return result;
    }

    /** Enumeration of available carlines. Stores carline model name. */
    private enum CarlineInfo {
        INVALID("Invalid"),
        R1L_MX("Compass"),
        R1L_HDCC("DJ/D2"),
        R1L_DT("DT"),
        R1L_PACIFICA("RU"),
        R1L_WL("G.Cherokee");

        private final String mModelName;

        CarlineInfo(String modelName) {
            mModelName = modelName;
        }

        public String getModelName() {
            return mModelName;
        }

        /**
         * Retrieves carline name by model name received from VehicleConfigService.
         *
         * @param modelName carline identifier from VCS
         * @return carline name if model is valid, {@link CarlineInfo#INVALID} otherwise
         */
        public static String getNameFromCarlineId(String modelName) {
            CarlineInfo carline =
                    Arrays.stream(CarlineInfo.values())
                            .filter(car -> car.getModelName().equals(modelName))
                            .findFirst()
                            .orElse(INVALID);
            if (carline == CarlineInfo.INVALID) {
                mLogger.e("VehicleConfig carline is not correct: " + modelName);
            }
            return carline.name().toLowerCase(Locale.ENGLISH);
        }
    }
}
