package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.candatagetter;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.util.HashMap;
import java.util.Map;

public class ProxiDataGetter implements ICanDataGetter {

    private static final String TAG = ProxiDataGetter.class.getSimpleName();
    private VehicleConfigManager mVcm = null;
    public static final String PROXI_KEY_NAME_VEHICLE_LINE_CONFIG = "PROXI_VEHICLE_LINE_CONFIGURATION";
    public static final String DRIVER_POSITION = "PROXI_DRIVER_SIDE";
    public static final String FUEL_TYPE = "PROXI_FUEL_TYPE";
    public static final String GEAR_BOX_TYPE = "PROXI_GEAR_BOX_TYPE";
    public static final String PROXI_PROJECTION_MODE = "PROXI_PROJECTION_MODE";
    public static final String PROXI_PROJECTION_MODE_SELECTION = "PROXI_PROJECTION_MODE_SELECTION";
    public static final String PROXI_AUDIO_REPETITION = "PROXI_AUDIO_REPETITION";
    public static final String PROXI_COUNTRY_CODE = "PROXI_COUNTRY_CODE";
    public static final String PROXI_NAV_PRESENCE = "PROXI_NAV_PRESENCE";
    public static final String PROXI_PHONE_REPETITION = "PROXI_PHONE_REPETITION";
    public static final String PROXI_BROWSING_REPETITION = "PROXI_BROWSING_ENABLE";
    public static final String PROXI_MODEL_YEAR = "PROXI_MODEL_YEAR";
    public static final String PROXI_RRM_VPX_STEERING_WHEEL_COMMAND_TYPE
            = "PROXI_RRM_VPX_STEERING_WHEEL_COMMAND_TYPE";
    public static final String ME_VEHICLE_LINE_CONFIGURATION = "ME_VEHICLE_LINE_CONFIGURATION";
    // CACDF-109103 Get 637 brand
    public static final String PROXI_VEHILCE_BRAND = "PROXI_BRAND_CONFIGURATION_2";

    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_INVALID = 0;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_343 = 51;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_327FL = 52;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_226 = 53;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_PF = 80;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_KL_K4 = 81;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_UF = 82;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_UT = 83;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_334 = 84;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_520 = 85;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_551_M1 = 86;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_338 = 87;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_521 = 88;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_636VM = 89;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_356 = 90;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_952 = 91;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_341 = 92;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_552_MP = 93;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_949 = 94;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_523 = 95;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_358 = 96;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_359 = 97;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_553_M4 = 98;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_556_M6 = 99;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_K8 = 100;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_WL = 101;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_2810 = 102;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_363 = 103;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_WS = 104;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_332 = 105;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_560_MV = 106;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_M240 = 107;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_M182 = 108;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_M189 = 109;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_598 = 110;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_376 = 111;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_250 = 113;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_637 = 114;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_965 = 115;
    private static final int PROXI_KEY_VALUE_VEHICLE_LINE_DT25 = 124;

    private static final int PROXI_PROJECTION_MODE_SELECTION_DEFAULT = 0;
    private static final int PROXI_PROJECTION_MODE_SELECTION_CP = 1;
    private static final int PROXI_PROJECTION_MODE_SELECTION_AA = 2;
    private static final int PROXI_PROJECTION_MODE_SELECTION_CP_AA = 3;
    private static final int PROXI_PROJECTION_MODE_SELECTION_CL = 4;
    private static final int PROXI_PROJECTION_MODE_SELECTION_CL_CP = 5;
    private static final int PROXI_PROJECTION_MODE_SELECTION_CL_AA = 6;
    private static final int PROXI_PROJECTION_MODE_SELECTION_CL_AA_CP = 7;

    private static final int PROXI_FUEL_TYPE_OTHER = 0;
    private static final int PROXI_FUEL_TYPE_GASOLINE = 1;
    private static final int PROXI_FUEL_TYPE_DIESEL = 2;
    private static final int PROXI_FUEL_TYPE_CNG = 3;
    private static final int PROXI_FUEL_TYPE_GPL = 4;
    private static final int PROXI_FUEL_TYPE_ELECTRIC = 5;
    private static final int PROXI_FUEL_TYPE_HYBRID = 6;
    private static final int PROXI_FUEL_TYPE_FLEX = 7;

    public static final int VEHICLE_BRAND_VALUE_UNBRANDED = 0;
    public static final int VEHICLE_BRAND_VALUE_FIAT = 1;
    public static final int VEHICLE_BRAND_VALUE_LANCIA = 2;
    public static final int VEHICLE_BRAND_VALUE_ALPHA_ROMEO = 3;
    public static final int VEHICLE_BRAND_VALUE_FIAT_PROFESSIONAL = 4;
    public static final int VEHICLE_BRAND_VALUE_ABARTH = 5;
    public static final int VEHICLE_BRAND_VALUE_MASERATI = 6;
    public static final int VEHICLE_BRAND_VALUE_FERRARI = 7;
    public static final int VEHICLE_BRAND_VALUE_CHRYSLER = 8;
    public static final int VEHICLE_BRAND_VALUE_DODGE = 9;
    public static final int VEHICLE_BRAND_VALUE_JEEP = 10;
    public static final int VEHICLE_BRAND_VALUE_RAM = 11;
    public static final int VEHICLE_BRAND_VALUE_SRT = 12;
    public static final int VEHICLE_BRAND_VALUE_PSA_CITROEN = 13;
    public static final int VEHICLE_BRAND_VALUE_PSA_PEUGEOT = 14;
    public static final int VEHICLE_BRAND_VALUE_FORD = 15;

    private static final int ME_VEHICLE_LINE_255 = 0xFF;
    private static final int ME_VEHICLE_LINE_111 = 0x6F;

    Map<Integer, String> mModelNameMap = new HashMap<Integer, String>();
    Map<Integer, String> mModelMap = new HashMap<Integer, String>();
    Map<Integer, String> mVehicleBrandMap = new HashMap<Integer, String>();
    Map<Integer, VehicleConst.VehicleFuelType> mFuelTypeMap
        = new HashMap<Integer, VehicleConst.VehicleFuelType>();
    Map<Integer, VehicleConst.ProjectionModeSelection> mProjectionModeSelectionMap
        = new HashMap<Integer, VehicleConst.ProjectionModeSelection>();

    /**
     * Constructor initializes mapping key value pairs.
     */
    public ProxiDataGetter() {
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_226, VehicleConst.VEHICLE_LINE_MODE_NAME_2261);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_551_M1, VehicleConst.VEHICLE_LINE_MODE_NAME_M1);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_521, VehicleConst.VEHICLE_LINE_MODE_NAME_521);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_356, VehicleConst.VEHICLE_LINE_MODE_NAME_356);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_341, VehicleConst.VEHICLE_LINE_MODE_NAME_3410);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_552_MP, VehicleConst.VEHICLE_LINE_MODE_NAME_MP);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_553_M4, VehicleConst.VEHICLE_LINE_MODE_NAME_M4);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_556_M6, VehicleConst.VEHICLE_LINE_MODE_NAME_M6);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_WL, VehicleConst.VEHICLE_LINE_MODE_NAME_WL);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_2810, VehicleConst.VEHICLE_LINE_MODE_NAME_2810);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_363, VehicleConst.VEHICLE_LINE_MODE_NAME_363);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_332, VehicleConst.VEHICLE_LINE_MODE_NAME_332);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_560_MV, VehicleConst.VEHICLE_LINE_MODE_NAME_MV);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_598, VehicleConst.VEHICLE_LINE_MODE_NAME_598);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_376, VehicleConst.VEHICLE_LINE_MODE_NAME_376);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_250, VehicleConst.VEHICLE_LINE_MODE_NAME_250);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_637, VehicleConst.VEHICLE_LINE_MODE_637);
        mModelNameMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_DT25, VehicleConst.VEHICLE_LINE_MODE_DT25);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_INVALID, VehicleConst.VEHICLE_LINE_MODE_INVALID);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_343, VehicleConst.VEHICLE_LINE_MODE_343);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_327FL, VehicleConst.VEHICLE_LINE_MODE_327FL);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_226, VehicleConst.VEHICLE_LINE_MODE_226);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_PF, VehicleConst.VEHICLE_LINE_MODE_PF);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_KL_K4, VehicleConst.VEHICLE_LINE_MODE_KL_K4);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_UF, VehicleConst.VEHICLE_LINE_MODE_UF);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_UT, VehicleConst.VEHICLE_LINE_MODE_UT);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_334, VehicleConst.VEHICLE_LINE_MODE_334);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_520, VehicleConst.VEHICLE_LINE_MODE_520);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_551_M1, VehicleConst.VEHICLE_LINE_MODE_551_M1);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_338, VehicleConst.VEHICLE_LINE_MODE_338);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_521,VehicleConst.VEHICLE_LINE_MODE_521);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_636VM, VehicleConst.VEHICLE_LINE_MODE_636VM);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_356, VehicleConst.VEHICLE_LINE_MODE_356);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_952, VehicleConst.VEHICLE_LINE_MODE_952);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_341, VehicleConst.VEHICLE_LINE_MODE_341);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_552_MP, VehicleConst.VEHICLE_LINE_MODE_552_MP);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_949, VehicleConst.VEHICLE_LINE_MODE_949);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_523, VehicleConst.VEHICLE_LINE_MODE_523);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_358, VehicleConst.VEHICLE_LINE_MODE_358);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_359, VehicleConst.VEHICLE_LINE_MODE_359);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_553_M4, VehicleConst.VEHICLE_LINE_MODE_553_M4);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_556_M6, VehicleConst.VEHICLE_LINE_MODE_556_M6);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_K8, VehicleConst.VEHICLE_LINE_MODE_K8);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_WL, VehicleConst.VEHICLE_LINE_MODE_WL);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_2810, VehicleConst.VEHICLE_LINE_MODE_2810);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_363, VehicleConst.VEHICLE_LINE_MODE_363);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_WS, VehicleConst.VEHICLE_LINE_MODE_WS);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_332, VehicleConst.VEHICLE_LINE_MODE_332);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_560_MV, VehicleConst.VEHICLE_LINE_MODE_560_MV);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_M240, VehicleConst.VEHICLE_LINE_MODE_M240);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_M182, VehicleConst.VEHICLE_LINE_MODE_M182);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_M189, VehicleConst.VEHICLE_LINE_MODE_M189);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_598, VehicleConst.VEHICLE_LINE_MODE_598);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_250, VehicleConst.VEHICLE_LINE_MODE_250);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_637, VehicleConst.VEHICLE_LINE_MODE_637);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_965, VehicleConst.VEHICLE_LINE_MODE_965);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_376, VehicleConst.VEHICLE_LINE_MODE_NAME_376);
        mModelMap.put(PROXI_KEY_VALUE_VEHICLE_LINE_DT25, VehicleConst.VEHICLE_LINE_MODE_DT25);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_OTHER, VehicleConst.VehicleFuelType.FUEL_TYPE_OTHER);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_GASOLINE, VehicleConst.VehicleFuelType.FUEL_TYPE_GASOLINE);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_DIESEL, VehicleConst.VehicleFuelType.FUEL_TYPE_DIESEL);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_CNG, VehicleConst.VehicleFuelType.FUEL_TYPE_CNG);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_GPL, VehicleConst.VehicleFuelType.FUEL_TYPE_GPL);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_ELECTRIC, VehicleConst.VehicleFuelType.FUEL_TYPE_ELECTRIC);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_HYBRID, VehicleConst.VehicleFuelType.FUEL_TYPE_HYBRID);
        mFuelTypeMap.put(PROXI_FUEL_TYPE_FLEX, VehicleConst.VehicleFuelType.FUEL_TYPE_FLEX);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_DEFAULT,
            VehicleConst.ProjectionModeSelection.CARPLAY_AA);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_CP,
            VehicleConst.ProjectionModeSelection.CARPLAY_ONLY);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_AA,
            VehicleConst.ProjectionModeSelection.AA_ONLY);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_CP_AA,
            VehicleConst.ProjectionModeSelection.CARPLAY_AA);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_CL,
            VehicleConst.ProjectionModeSelection.CARLIFE_ONLY);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_CL_CP,
            VehicleConst.ProjectionModeSelection.CARLIFE_CARPLAY);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_CL_AA,
            VehicleConst.ProjectionModeSelection.CARLIFE_AA);
        mProjectionModeSelectionMap.put(PROXI_PROJECTION_MODE_SELECTION_CL_AA_CP,
            VehicleConst.ProjectionModeSelection.CARLIFE_AA_CP);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_UNBRANDED, VehicleConst.VEHICLE_BRAND_UNBRANDED);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_FIAT, VehicleConst.VEHICLE_BRAND_FIAT);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_LANCIA, VehicleConst.VEHICLE_BRAND_LANCIA);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_ALPHA_ROMEO, VehicleConst.VEHICLE_BRAND_ALPHA_ROMEO);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_FIAT_PROFESSIONAL, VehicleConst.VEHICLE_BRAND_FIAT_PROFESSIONAL);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_ABARTH, VehicleConst.VEHICLE_BRAND_ABARTH);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_MASERATI, VehicleConst.VEHICLE_BRAND_MASERATI);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_FERRARI, VehicleConst.VEHICLE_BRAND_FERRARI);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_CHRYSLER, VehicleConst.VEHICLE_BRAND_CHRYSLER);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_DODGE, VehicleConst.VEHICLE_BRAND_DODGE);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_JEEP, VehicleConst.VEHICLE_BRAND_JEEP);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_RAM, VehicleConst.VEHICLE_BRAND_RAM);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_SRT, VehicleConst.VEHICLE_BRAND_SRT);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_PSA_CITROEN, VehicleConst.VEHICLE_BRAND_PSA_CITROEN);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_PSA_PEUGEOT, VehicleConst.VEHICLE_BRAND_PSA_PEUGEOT);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_FORD, VehicleConst.VEHICLE_BRAND_FORD);
    }

    @Override
    public String getVehicleLineModeName() {
        VCByte vehicleLineMode = new VCByte();
        mVcm.getByte(PROXI_KEY_NAME_VEHICLE_LINE_CONFIG, vehicleLineMode);
        int vehicleModeValue = (int)vehicleLineMode.value;
        if (mModelNameMap.containsKey(vehicleModeValue)) {
            if (vehicleModeValue == PROXI_KEY_VALUE_VEHICLE_LINE_363) {
                vehicleModeValue = getMeVehicleLineValue();
            }
            LogUtil.info(TAG, "getVehicleLineModeName " + "value: "
                + vehicleModeValue + " return: "
                + mModelNameMap.get(vehicleModeValue));
            return mModelNameMap.get(vehicleModeValue);
        } else {
            LogUtil.info(TAG, "getVehicleLineModeName " + "value: "
                + vehicleLineMode.value + " return: "
                + VehicleConst.VEHICLE_LINE_MODE_NAME_2261);
            return VehicleConst.VEHICLE_LINE_MODE_NAME_2261;
        }
    }

    @Override
    public String getVehicleLineModel() {
        VCByte vehicleLineMode = new VCByte();
        mVcm.getByte(PROXI_KEY_NAME_VEHICLE_LINE_CONFIG, vehicleLineMode);
        int vehicleModeValue = (int)vehicleLineMode.value;
        if (mModelMap.containsKey(vehicleModeValue)) {
            if (vehicleModeValue == PROXI_KEY_VALUE_VEHICLE_LINE_363) {
                vehicleModeValue = getMeVehicleLineValue();
            }
            LogUtil.info(TAG, "getVehicleLineModel " + "value: "
                + vehicleModeValue + " return: " + mModelMap.get(vehicleModeValue));
            return mModelMap.get(vehicleModeValue);
        } else {
            LogUtil.info(TAG, "getVehicleLineModel " + "value: "
                + vehicleLineMode.value + " return: " + VehicleConst.VEHICLE_LINE_MODE_INVALID);
            return VehicleConst.VEHICLE_LINE_MODE_INVALID;
        }
    }

    @Override
    public int getDriverSide() {
        VCByte driverSide = new VCByte();
        mVcm.getByte(DRIVER_POSITION, driverSide);
        LogUtil.info(TAG, "getDriverSide " + "value: "
            + driverSide.value + " return: " + driverSide.value);
        return driverSide.value;
    }

    @Override
    public VehicleConst.VehicleFuelType getFuelType() {
        VCByte fuelType = new VCByte();
        mVcm.getByte(FUEL_TYPE, fuelType);
        if (mFuelTypeMap.containsKey((int)fuelType.value)) {
            LogUtil.info(TAG, "getFuelType " + "value: "
                + fuelType.value + " return: " + mFuelTypeMap.get((int)fuelType.value));
            return mFuelTypeMap.get((int)fuelType.value);
        } else {
            LogUtil.info(TAG, "getFuelType " + "value: "
                + fuelType.value + " return: "
                + VehicleConst.VehicleFuelType.FUEL_TYPE_OTHER);
            return VehicleConst.VehicleFuelType.FUEL_TYPE_OTHER;
        }
    }

    @Override
    public int getGearBoxType() {
        VCByte gearBoxType = new VCByte();
        mVcm.getByte(GEAR_BOX_TYPE, gearBoxType);
        LogUtil.info(TAG, "getGearBoxType " + "value: "
            + gearBoxType.value + " return: " + gearBoxType.value);
        return gearBoxType.value;
    }

    @Override
    public int getProjectionMode() {
        VCByte proxiProjectionMode = new VCByte();
        mVcm.getByte(PROXI_PROJECTION_MODE, proxiProjectionMode);
        LogUtil.info(TAG, "getProjectionMode " + "value: "
            + proxiProjectionMode.value + " return: " + proxiProjectionMode.value);
        return proxiProjectionMode.value;
    }

    @Override
    public VehicleConst.ProjectionModeSelection getProjectionModeSelection() {
        VCByte projectionModeSelection = new VCByte();
        mVcm.getByte(PROXI_PROJECTION_MODE_SELECTION, projectionModeSelection);
        if (mProjectionModeSelectionMap.containsKey((int)projectionModeSelection.value)) {
            LogUtil.info(TAG, "getProjectionModeSelection " + "value: "
                + projectionModeSelection.value + " return: "
                + mProjectionModeSelectionMap.get((int)projectionModeSelection.value));
            return mProjectionModeSelectionMap.get((int)projectionModeSelection.value);
        } else {
            LogUtil.info(TAG, "getProjectionModeSelection " + "value: "
                + projectionModeSelection.value + " return: "
                + VehicleConst.ProjectionModeSelection.SUPPORT_NOTHING);
            return VehicleConst.ProjectionModeSelection.SUPPORT_NOTHING;
        }
    }

    @Override
    public int getAudioRepetiton() {
        VCByte audioRepetition = new VCByte();
        mVcm.getByte(PROXI_AUDIO_REPETITION, audioRepetition);
        LogUtil.info(TAG, "getAudioRepetiton " + "value: "
            + audioRepetition.value + " return: " + audioRepetition.value);
        return audioRepetition.value;
    }

    @Override
    public int getCountryCode() {
        VCByte countryCode = new VCByte();
        mVcm.getByte(PROXI_COUNTRY_CODE, countryCode);
        LogUtil.info(TAG, "getCountryCode " + "value: "
            + countryCode.value + " return: " + countryCode.value);
        return countryCode.value;
    }

    @Override
    public int getNaviPresence() {
        VCByte naviPresence = new VCByte();
        mVcm.getByte(PROXI_NAV_PRESENCE, naviPresence);
        LogUtil.info(TAG, "getNaviPresence " + "value: "
            + naviPresence.value + " return: " + naviPresence.value);
        return naviPresence.value;
    }

    // CACSS-11809 Get PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL is Present or Absent.
    @Override
    public int getUniqueCoreSteeringWheel() {
        final int uniqueCoreSteeringWheelDefault = 1;
        LogUtil.info(TAG, "getUniqueCoreSteeringWheel(unrealized)");
        return uniqueCoreSteeringWheelDefault;
    }

    @Override
    public byte getSteeringWheelCommandType() {
        VCByte steeringWheelCommandType = new VCByte();
        mVcm.getByte(PROXI_RRM_VPX_STEERING_WHEEL_COMMAND_TYPE, steeringWheelCommandType);
        LogUtil.info(TAG, "getSteeringWheelCommandType " + "value: "
            + steeringWheelCommandType.value
            + " return: " + steeringWheelCommandType.value);
        return steeringWheelCommandType.value;
    }

    @Override
    public int getPhoneRepetition() {
        VCByte proxiPhoneRepetetion = new VCByte();
        mVcm.getByte(PROXI_PHONE_REPETITION, proxiPhoneRepetetion);
        LogUtil.info(TAG, "getPhoneRepetition " + "value: "
            + proxiPhoneRepetetion.value + " return: "
            + proxiPhoneRepetetion.value);
        return proxiPhoneRepetetion.value;
    }

    @Override
    public int getBrowsingRepetiton() {
        VCByte proxiBrowsingRepetetion = new VCByte();
        mVcm.getByte(PROXI_BROWSING_REPETITION, proxiBrowsingRepetetion);
        LogUtil.info(TAG, "getBrowsingRepetiton " + "value: "
            + proxiBrowsingRepetetion.value + " return: "
            + proxiBrowsingRepetetion.value);
        return proxiBrowsingRepetetion.value;
    }

    @Override
    public Boolean getIsIgnoreSpeedFailStatus() {
        String vehicleLineModel = getVehicleLineModel();
        if (vehicleLineModel.matches("[\\d]+/M[\\w|\\d]") || vehicleLineModel.equals("WL")
            || vehicleLineModel.equals("363")
            || vehicleLineModel.equals("376")
            || vehicleLineModel.equals("598")) {
            LogUtil.info(TAG, "getIsIgnoreSpeedFailStatus " + "value: "
                + vehicleLineModel + " return: " + "true");
            return true;
        } else {
            LogUtil.info(TAG, "getIsIgnoreSpeedFailStatus " + "value: "
                + vehicleLineModel + " return: " + "false");
            return false;
        }
    }

    @Override
    public Boolean getIsIgnoreParkingBrakeStatus() {
        String vehicleLineModel = getVehicleLineModel();
        if (vehicleLineModel.equals("250") || vehicleLineModel.equals("363") || vehicleLineModel.equals("376")
            || vehicleLineModel.equals("598") || vehicleLineModel.equals("637")) {
            LogUtil.info(TAG, "getIsIgnoreParkingBrakeStatus " + "value: "
                + vehicleLineModel + " return: " + "true");
            return true;
        } else {
            LogUtil.info(TAG, "getIsIgnoreParkingBrakeStatus " + "value: "
                + vehicleLineModel + " return: " + "false");
            return false;
        }
    }

    @Override
    public int getModelYear() {
        VCByte modelYear = new VCByte();
        mVcm.getByte(PROXI_MODEL_YEAR, modelYear);
        final int defaultYear = 2021;
        final int baseYear = 2000;
        final int byteToInt = 0xff;
        if (modelYear.value == 0) {
            LogUtil.info(TAG, "getModelYear " + "value: "
                + modelYear.value + " return: " + defaultYear);
            return defaultYear;
        } else {
            int year = modelYear.value & byteToInt;
            LogUtil.info(TAG, "getModelYear " + "value: "
                + modelYear.value + " return: " + (year + baseYear));
            return year + baseYear;
        }
    }

    @Override
    public void setVehicleConfigManager(VehicleConfigManager vcm) {
        mVcm = vcm;
    }

    @Override
    public String getVehicleLineValue() {
        VCByte vehicleLineValue = new VCByte();
        String retVehicleLineValue;
        mVcm.getByte(PROXI_KEY_NAME_VEHICLE_LINE_CONFIG, vehicleLineValue);
        int vehicleModeValue = (int)vehicleLineValue.value;
        if (vehicleModeValue == PROXI_KEY_VALUE_VEHICLE_LINE_363) {
            vehicleModeValue = getMeVehicleLineValue();
            retVehicleLineValue = String.valueOf(vehicleModeValue);
        } else {
            retVehicleLineValue = Byte.toString(vehicleLineValue.value);
        }
        LogUtil.info(TAG, "getVehicleLineValue " + "value: "
                + vehicleModeValue + " return: " + retVehicleLineValue);
        return retVehicleLineValue;
    }

    @Override
    public String getVehicleBrand() {
        // CACDF-109103 Get 637 brand
        VCByte vehicleBrand = new VCByte();
        mVcm.getByte(PROXI_VEHILCE_BRAND, vehicleBrand);
        if (mVehicleBrandMap.containsKey((int)vehicleBrand.value)) {
            LogUtil.info(TAG, "getVehicleBrand " + "value: "
                + vehicleBrand.value + " return: " + mVehicleBrandMap.get((int)vehicleBrand.value));
            return mVehicleBrandMap.get((int)vehicleBrand.value);
        } else {
            LogUtil.info(TAG, "getVehicleBrand " + "value: "
                + vehicleBrand.value + " return: " + VehicleConst.VEHICLE_BRAND_SNA);
            return VehicleConst.VEHICLE_BRAND_SNA;
        }
    }

    /**
     * CACAQ-19503/19398.
     * According to ‘ME_VEHICLE_LINE_CONFIGYRATION’ to distinguish between 363 and 376 models.
     */
    public int getMeVehicleLineValue() {
        VCByte meVehicleLineMode = new VCByte();
        int vehicleModeValue = PROXI_KEY_VALUE_VEHICLE_LINE_363;
        mVcm.getByte(ME_VEHICLE_LINE_CONFIGURATION, meVehicleLineMode);
        int meVehicleLineValue = Byte.toUnsignedInt(meVehicleLineMode.value);
        LogUtil.info(TAG, "getMeVehicleLineValue " + "meVehicleLineMode: "
            + meVehicleLineMode.value + " Byte.toUnsignedInt: "
            + meVehicleLineValue);
        if (meVehicleLineValue == ME_VEHICLE_LINE_255) {
            vehicleModeValue = PROXI_KEY_VALUE_VEHICLE_LINE_363;
        } else if (meVehicleLineValue == ME_VEHICLE_LINE_111) {
            vehicleModeValue = PROXI_KEY_VALUE_VEHICLE_LINE_376;
        }
        return vehicleModeValue;
    }
}
