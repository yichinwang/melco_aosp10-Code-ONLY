package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.candatagetter;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import java.util.HashMap;
import java.util.Map;

public class PNetDataGetter implements ICanDataGetter {

    private static final String TAG = PNetDataGetter.class.getSimpleName();
    private VehicleConfigManager mVcm = null;
    public static final String PNET_PROXI_KEY_NAME_VEHICLE_LINE = "PNET_PROXI_VEHICLE_LINE";
    public static final String ME_KEY_NAME_VEHICLE_LINE = "ME_VEHICLE_LINE_CONFIGURATION";
    public static final String PNET_PROXI_LEFT_RIGHT_HAND_DRIVE = "PNET_PROXI_LEFT_RIGHT_HAND_DRIVE";
    public static final String PNET_PROXI_COUNTRY_CODE = "PNET_PROXI_COUNTRY_CODE";
    public static final String PNET_PROXI_SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED
            = "PNET_PROXI_SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED";
    public static final String PNET_PROXI_PHONE_INFORMATION_IN_CLUSTER_ENABLED
            = "PNET_PROXI_PHONE_INFORMATION_IN_CLUSTER_ENABLED";
    public static final String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";
    public static final String PNET_PROXI_VEHILCE_BRAND = "PNET_PROXI_VEHICLE_BRAND";
    // CACSS-11809 Get PROXI is Present or Absent.
    public static final String PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL = "PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL";

    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_INVALID = 0x0;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WK = 0x1;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_LX = 0x2;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_JC = 0x16;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DS = 0x1D;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_D2 = 0x1F;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD = 0x20;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP = 0x21;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DJ = 0x22;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WD = 0x23;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DX = 0x27;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DZ = 0x28;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_LD = 0x29;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_M156 = 0x2A;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_ZD = 0x2B;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_LA = 0x2C;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_RU = 0x2D;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WM = 0x2E;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WS = 0x2F;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF = 0x30;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_M157 = 0x32;
    private static final int PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DT = 0x35;

    public static final int VEHICLE_BRAND_VALUE_UNBRANDED = 0;
    public static final int VEHICLE_BRAND_VALUE_CHRYSLER = 1;
    public static final int VEHICLE_BRAND_VALUE_DODGE = 2;
    public static final int VEHICLE_BRAND_VALUE_JEEP = 3;
    public static final int VEHICLE_BRAND_VALUE_MERCEDES_BENZ = 4;
    public static final int VEHICLE_BRAND_VALUE_MITSUBISHI = 5;
    public static final int VEHICLE_BRAND_VALUE_VOLKSWAGEN = 6;
    public static final int VEHICLE_BRAND_VALUE_FREIGHTLINER = 7;
    public static final int VEHICLE_BRAND_VALUE_ALPHA_ROMEO = 8;
    public static final int VEHICLE_BRAND_VALUE_FIAT = 9;
    public static final int VEHICLE_BRAND_VALUE_LANCIA = 10;
    public static final int VEHICLE_BRAND_VALUE_MASERATI = 11;
    public static final int VEHICLE_BRAND_VALUE_RAM_TRUNK = 12;
    public static final int VEHICLE_BRAND_VALUE_SNA = 15;

    private static final int BYTE_LEFT = 1;
    private static final int BYTE_RIGHT = 2;

    Map<Integer, String> mModelNameMap = new HashMap<Integer, String>();
    Map<Integer, String> mModelMap = new HashMap<Integer, String>();
    Map<Integer, String> mVehicleBrandMap = new HashMap<Integer, String>();
    /**
     * Constructor initializes mapping key value pairs.
     */
    public PNetDataGetter() {
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DT, VehicleConst.PNET_VEHICLE_LINE_MODE_DT);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DJ, VehicleConst.PNET_VEHICLE_LINE_MODE_DJ);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_D2, VehicleConst.PNET_VEHICLE_LINE_MODE_D2);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DS, VehicleConst.PNET_VEHICLE_LINE_MODE_DS);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_RU, VehicleConst.PNET_VEHICLE_LINE_MODE_RU);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD, VehicleConst.PNET_VEHICLE_LINE_MODE_DD);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP, VehicleConst.PNET_VEHICLE_LINE_MODE_DP);
        mModelNameMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF, VehicleConst.PNET_VEHICLE_LINE_MODE_DF);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WK, VehicleConst.PNET_VEHICLE_LINE_MODE_WK);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_LX, VehicleConst.PNET_VEHICLE_LINE_MODE_LX);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_JC, VehicleConst.PNET_VEHICLE_LINE_MODE_JC);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DS, VehicleConst.PNET_VEHICLE_LINE_MODE_DS);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_D2, VehicleConst.PNET_VEHICLE_LINE_MODE_D2);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD, VehicleConst.PNET_VEHICLE_LINE_MODE_DD);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP, VehicleConst.PNET_VEHICLE_LINE_MODE_DP);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DJ, VehicleConst.PNET_VEHICLE_LINE_MODE_DJ);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WD, VehicleConst.PNET_VEHICLE_LINE_MODE_WD);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DX, VehicleConst.PNET_VEHICLE_LINE_MODE_DX);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DZ, VehicleConst.PNET_VEHICLE_LINE_MODE_DZ);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_LD, VehicleConst.PNET_VEHICLE_LINE_MODE_LD);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_M156, VehicleConst.PNET_VEHICLE_LINE_MODE_M156);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_ZD, VehicleConst.PNET_VEHICLE_LINE_MODE_ZD);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_LA, VehicleConst.PNET_VEHICLE_LINE_MODE_LA);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_RU, VehicleConst.PNET_VEHICLE_LINE_MODE_RU);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WM, VehicleConst.PNET_VEHICLE_LINE_MODE_WM);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_WS, VehicleConst.PNET_VEHICLE_LINE_MODE_WS);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF, VehicleConst.PNET_VEHICLE_LINE_MODE_DF);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_M157, VehicleConst.PNET_VEHICLE_LINE_MODE_M157);
        mModelMap.put(PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DT, VehicleConst.PNET_VEHICLE_LINE_MODE_DT);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_UNBRANDED, VehicleConst.VEHICLE_BRAND_UNBRANDED);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_CHRYSLER, VehicleConst.VEHICLE_BRAND_CHRYSLER);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_DODGE, VehicleConst.VEHICLE_BRAND_DODGE);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_JEEP, VehicleConst.VEHICLE_BRAND_JEEP);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_MERCEDES_BENZ, VehicleConst.VEHICLE_BRAND_MERCEDES_BENZ);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_MITSUBISHI, VehicleConst.VEHICLE_BRAND_MITSUBISHI);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_VOLKSWAGEN, VehicleConst.VEHICLE_BRAND_VOLKSWAGEN);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_FREIGHTLINER, VehicleConst.VEHICLE_BRAND_FREIGHTLINER);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_ALPHA_ROMEO, VehicleConst.VEHICLE_BRAND_ALPHA_ROMEO);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_FIAT, VehicleConst.VEHICLE_BRAND_FIAT);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_LANCIA, VehicleConst.VEHICLE_BRAND_LANCIA);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_MASERATI, VehicleConst.VEHICLE_BRAND_MASERATI);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_RAM_TRUNK, VehicleConst.VEHICLE_BRAND_RAM_TRUNK);
        mVehicleBrandMap.put(VEHICLE_BRAND_VALUE_SNA, VehicleConst.VEHICLE_BRAND_SNA);
    }

    @Override
    public String getVehicleLineModeName() {
        VCByte vehicleLineMode = new VCByte();
        mVcm.getByte(PNET_PROXI_KEY_NAME_VEHICLE_LINE, vehicleLineMode);
        int vehicleModeValue = (int)vehicleLineMode.value;
        if (mModelNameMap.containsKey(vehicleModeValue)) {
            if (vehicleModeValue == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_D2) {
                VCByte meVehicleLineMode = new VCByte();
                mVcm.getByte(ME_KEY_NAME_VEHICLE_LINE, meVehicleLineMode);
                LogUtil.info(TAG, "getMeVehicleLineModeName " + "value: "
                        + meVehicleLineMode.value + " return: "
                        + mModelNameMap.get((int)meVehicleLineMode.value));
                if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD) {
                    vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD;
                } else if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP) {
                    vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP;
                } else if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF) {
                    vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF;
                }
            }
            LogUtil.info(TAG, "getVehicleLineModeName " + "value: "
                    + vehicleModeValue + " return: " + mModelNameMap.get(vehicleModeValue));
            return mModelNameMap.get(vehicleModeValue);
        } else {
            LogUtil.info(TAG, "getVehicleLineModeName " + "value: "
                    + vehicleLineMode.value + " return: " + VehicleConst.PNET_VEHICLE_LINE_MODE_2261);
            return VehicleConst.PNET_VEHICLE_LINE_MODE_2261;
        }
    }

    @Override
    public String getVehicleLineModel() {
        VCByte vehicleLineMode = new VCByte();
        mVcm.getByte(PNET_PROXI_KEY_NAME_VEHICLE_LINE, vehicleLineMode);
        int vehicleModeValue = (int)vehicleLineMode.value;
        if (mModelMap.containsKey(vehicleModeValue)) {
            if (vehicleModeValue == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_D2) {
                VCByte meVehicleLineMode = new VCByte();
                mVcm.getByte(ME_KEY_NAME_VEHICLE_LINE, meVehicleLineMode);
                LogUtil.info(TAG, "getMeVehicleLineModeName " + "value: "
                        + meVehicleLineMode.value + " return: "
                        + mModelMap.get((int)meVehicleLineMode.value));
                if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD) {
                    vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD;
                } else if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP) {
                    vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP;
                } else if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF) {
                    vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF;
                }
            }
            LogUtil.info(TAG, "getVehicleLineModel " + "value: "
                    + vehicleModeValue + " return: " + mModelMap.get(vehicleModeValue));
            return mModelMap.get(vehicleModeValue);
        } else {
            LogUtil.info(TAG, "getVehicleLineModel " + "value: "
                    + vehicleLineMode.value + " return: " + VehicleConst.PNET_VEHICLE_LINE_MODE_INVALID);
            return VehicleConst.PNET_VEHICLE_LINE_MODE_INVALID;
        }
    }

    @Override
    public int getDriverSide() {
        VCByte driverSide = new VCByte();
        final int leftSide = 0;
        final int rightSide = 1;
        mVcm.getByte(PNET_PROXI_LEFT_RIGHT_HAND_DRIVE, driverSide);
        if (driverSide.value == BYTE_LEFT) {
            LogUtil.info(TAG, "getDriverSide " + "value: "
                + driverSide.value + " return: " + leftSide);
            return leftSide;
        } else if (driverSide.value == BYTE_RIGHT) {
            LogUtil.info(TAG, "getDriverSide " + "value: "
                + driverSide.value + " return: " + rightSide);
            return rightSide;
        }
        return leftSide;
    }

    @Override
    public VehicleConst.VehicleFuelType getFuelType() {
        LogUtil.info(TAG, "getFuelType " + "return: " + "FUEL_TYPE_GASOLINE");
        return VehicleConst.VehicleFuelType.FUEL_TYPE_GASOLINE;
    }

    @Override
    public int getGearBoxType() {
        LogUtil.info(TAG, "getGearBoxType " + "return: "
            + VehicleConst.GEAR_BOX_TYPE_MTX);
        return VehicleConst.GEAR_BOX_TYPE_MTX;
    }

    @Override
    public int getProjectionMode() {
        final int projectionModeDefault = 1;
        LogUtil.info(TAG, "getProjectionMode " + "return: " + projectionModeDefault);
        return projectionModeDefault;
    }

    @Override
    public VehicleConst.ProjectionModeSelection getProjectionModeSelection() {
        LogUtil.info(TAG, "getProjectionModeSelection " + "return: " + "CARLIFE_AA_CP");
        return VehicleConst.ProjectionModeSelection.CARLIFE_AA_CP;
    }

    @Override
    public int getAudioRepetiton() {
        LogUtil.info(TAG, "getAudioRepetiton " + "return: "
            + VehicleConst.AUDIO_REPETITION_PRESENT);
        return VehicleConst.AUDIO_REPETITION_PRESENT;
    }

    @Override
    public int getCountryCode() {
        VCByte countryCode = new VCByte();
        mVcm.getByte(PNET_PROXI_COUNTRY_CODE, countryCode);
        LogUtil.info(TAG, "getCountryCode " + "value: "
            + countryCode.value + " return: " + countryCode.value);
        return countryCode.value;
    }

    @Override
    public int getNaviPresence() {
        final int naviPresenceDefault = 0;
        LogUtil.info(TAG, "getNaviPresence " + "return: " + naviPresenceDefault);
        return naviPresenceDefault;
    }

    /**
     * CACSS-11809. Get PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL is Present or Absent.
     *
     * @retval Absent : 0x00, Present : 0x01.
     *
     * @calledBy VehicleDataProvider.isUniqueCoreSteeringWheel().
     */
    @Override
    public int getUniqueCoreSteeringWheel() {
        LogUtil.info(TAG, "getUniqueCoreSteeringWheel called");
        VCByte uniqueCoreSteeringWheel = new VCByte();
        mVcm.getByte(PNET_PROXI_UNIQUE_CORE_STEERING_WHEEL, uniqueCoreSteeringWheel);
        LogUtil.info(TAG, "getUniqueCoreSteeringWheel " + "value: " + uniqueCoreSteeringWheel.value);
        return uniqueCoreSteeringWheel.value;
    }

    @Override
    public byte getSteeringWheelCommandType() {
        final int steeringWheelCommandTypeDefault = 5;
        LogUtil.info(TAG, "getSteeringWheelCommandType " + "return: " + steeringWheelCommandTypeDefault);
        return steeringWheelCommandTypeDefault;
    }

    @Override
    public int getPhoneRepetition() {
        String vehicleLineModel = getVehicleLineModel();
        VCByte phoneRepetition = new VCByte();
        if (vehicleLineModel.equals("D2") || vehicleLineModel.equals("DJ")
                || vehicleLineModel.equals("DS") || vehicleLineModel.equals("DD")
                || vehicleLineModel.equals("DP") || vehicleLineModel.equals("DF")) {
            mVcm.getByte(PNET_PROXI_SHOW_PHONE_INFORMATION_IN_CLUSTER_ENABLED, phoneRepetition);
            LogUtil.info(TAG, "getPhoneRepetition " + "vehicleLineModel: " + vehicleLineModel + " value: "
                + phoneRepetition.value + " return: " + phoneRepetition.value);
            return phoneRepetition.value;
        } else if (vehicleLineModel.equals("DT") ||  vehicleLineModel.equals("RU")) {
            mVcm.getByte(PNET_PROXI_PHONE_INFORMATION_IN_CLUSTER_ENABLED, phoneRepetition);
            LogUtil.info(TAG, "getPhoneRepetition " + "vehicleLineModel: " + vehicleLineModel + " value: "
                + phoneRepetition.value + " return: " + phoneRepetition.value);
            return phoneRepetition.value;
        }
        return phoneRepetition.value;
    }

    @Override
    public int getBrowsingRepetiton() {
        LogUtil.info(TAG, "getBrowsingRepetiton " + "return: "
            + VehicleConst.BROWSING_REPETITION_ABSENT);
        return VehicleConst.BROWSING_REPETITION_ABSENT;
    }

    @Override
    public Boolean getIsIgnoreSpeedFailStatus() {
        LogUtil.info(TAG, "getIsIgnoreSpeedFailStatus " + "return: " + "false");
        return false;
    }

    @Override
    public Boolean getIsIgnoreParkingBrakeStatus() {
        LogUtil.info(TAG, "getIsIgnoreSpeedFailStatus " + "return: " + "false");
        return false;
    }

    @Override
    public int getModelYear() {
        VCByte modelYear = new VCByte();
        mVcm.getByte(PNET_PROXI_MODEL_YEAR, modelYear);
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
                + modelYear.value + " return: " + defaultYear);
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
        VCByte meVehicleLineMode = new VCByte();
        String retVehicleLineValue;
        mVcm.getByte(PNET_PROXI_KEY_NAME_VEHICLE_LINE, vehicleLineValue);
        int vehicleModeValue = (int)vehicleLineValue.value;
        if (vehicleModeValue == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_D2) {
            mVcm.getByte(ME_KEY_NAME_VEHICLE_LINE, meVehicleLineMode);
            LogUtil.info(TAG, "getMeVehicleLineModeName " + "value: " + meVehicleLineMode.value);
            if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD) {
                vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD;
            } else if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP) {
                vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP;
            } else if ((int)meVehicleLineMode.value == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF) {
                vehicleModeValue = PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF;
            }
        }
        if (vehicleModeValue == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DD
                || vehicleModeValue == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DP
                || vehicleModeValue == PNET_PROXI_KEY_VALUE_VEHICLE_LINE_DF) {
            retVehicleLineValue = Byte.toString(meVehicleLineMode.value);
        } else {
            retVehicleLineValue = Byte.toString(vehicleLineValue.value);
        }
        LogUtil.info(TAG, "getVehicleLineValue " + "value: "
                + vehicleModeValue + " return: " + retVehicleLineValue);
        return retVehicleLineValue;
    }


    /**
     * Mapping for Vehicle Make.
     * CACAQ-15751 Change spec for SR22 about CFTS085-939.
     */
    @Override
    public String getVehicleBrand() {
        VCByte vehicleBrand = new VCByte();
        mVcm.getByte(PNET_PROXI_VEHILCE_BRAND, vehicleBrand);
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

}
