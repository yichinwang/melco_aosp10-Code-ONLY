/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.vehicleconfig;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.*;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class VehicleConfig {

    private static final String TAG = VehicleConfig.class.getSimpleName();

    private static int sCAN_ARCH = CANArch.UNKNOWN;

    private VehicleConfig() {
    }

    public static @VehicleLineConfiguration int getVehicleLine(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getVehicleLine " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return VehicleLineConfiguration.UNKNOWN;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_VEHICLE_LINE_CONFIGURATION, vcByte);
        } else {
            vehicleConfigManager.getByte(VEHICLE_LINE_CONFIGURATION, vcByte);
        }
        GLog.i(TAG, "getVehicleLine " + vcByte.value);
        return vcByte.value;
    }

    public static @VehicleModel String getVehicleModel(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getVehicleModel " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return VehicleModel.UNKNOWN;
        }
        final VCString vcStringLineConfig = new VCString();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getString(PNET_VEHICLE_MODEL, vcStringLineConfig);
        } else {
            vehicleConfigManager.getString(VEHICLE_MODEL, vcStringLineConfig);
        }
        GLog.i(TAG, "getVehicleModel " + vcStringLineConfig.value);
        return vcStringLineConfig.value;
    }

    public static @BrandConfiguration int getVehicleBrand(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getVehicleBrand " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return BrandConfiguration.UNBRANDED;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_VC_VEH_BRAND, vcByte);
        } else {
            vehicleConfigManager.getByte(VC_VEH_BRAND, vcByte);
        }
        GLog.i(TAG, "getVehicleBrand " + vcByte.value);
        return vcByte.value;
    }

    public static @MarketAreaProxy int getMarketArea(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getMarketArea " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return MarketAreaProxy.UNKNOWN;
        }

        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_PROXI_DESTINATION, vcByte);
            int market = MarketAreaProxy.NAFTA;
            if (DESTINATION_FOR_APAC.contains(Byte.toUnsignedInt(vcByte.value))) {
                market = MarketAreaProxy.APAC;
            } else if (DESTINATION_FOR_EMEA.contains(Byte.toUnsignedInt(vcByte.value))) {
                market = MarketAreaProxy.EMEA;
            } else if (DESTINATION_FOR_LATAM.contains(Byte.toUnsignedInt(vcByte.value))) {
                market = MarketAreaProxy.LATAM;
            }
            GLog.i(TAG, "getMarketArea vcByte:" + vcByte.value + " market:" + market);
            return market;
        } else {
            vehicleConfigManager.getByte(MARKET_AREA, vcByte);
        }
        GLog.i(TAG, "getMarketArea " + vcByte.value);
        return vcByte.value;
    }

    public static @VehicleAudioConfiguration int getAudioBrand(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getAudioBrand " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return VehicleAudioConfiguration.UNKNOWN;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_VEHICLE_AUDIO_BRAND, vcByte);
        } else {
            vehicleConfigManager.getByte(VEHICLE_AUDIO_BRAND, vcByte);
        }
        GLog.i(TAG, "getAudioBrand " + vcByte.value);
        return vcByte.value;
    }

    public static @VehicleSdarsConfiguration int getSDARSPresence(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getSDARSPresence " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return VehicleSdarsConfiguration.UNKNOWN;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_VEHICLE_SDARS_PRESENCE, vcByte);
        } else {
            vehicleConfigManager.getByte(VEHICLE_SDARS_PRESENCE, vcByte);
        }
        GLog.i(TAG, "getSDARSPresence " + vcByte.value);
        return vcByte.value;
    }

    public static int getSpecialPackages(
            final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getSpecialPackages " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return -1;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_VC_SpecialPKG, vcByte);
        } else {
            vehicleConfigManager.getByte(VC_SpecialPKG, vcByte);
        }
        GLog.i(TAG, "getSpecialPackages " + Byte.toUnsignedInt(vcByte.value));
        return Byte.toUnsignedInt(vcByte.value);
    }


    public static boolean isComfortAvailable(IFeatureSetService mFeatureSetService) {
        boolean available = false;
        GLog.d(TAG, "isAutoComfortAvailable " + mFeatureSetService);
        if (mFeatureSetService == null) {
            return false;
        }
        try {
            available = mFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_VEHICLE_COMFORT.getFeatureId());
        } catch (RemoteException ignored) {
            //ignore
        }
        GLog.d(TAG, "isAutoComfortAvailable available=" + available);
        return available;
    }

    public static boolean isHeatedSeatsAvailable(IFeatureSetService mFeatureSetService) {
        boolean available = false;
        GLog.d(TAG, "isHeatedSeatsAvailable " + mFeatureSetService);
        if (mFeatureSetService == null) {
            return false;
        }
        try {
            available = mFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId());
            GLog.d(TAG, "isHeatedSeatsAvailable driver=" + available);
            if (!available) {
                available = mFeatureSetService.isAvailable(
                        FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId());
                GLog.d(TAG, "isHeatedSeatsAvailable pass=" + available);
            }

        } catch (RemoteException ignored) {
            //ignore
        }
        return available;
    }

    public static boolean isHeatedSteeringWheelAvailable(IFeatureSetService mFeatureSetService) {
        boolean available = false;
        GLog.d(TAG, "isHeatedSteeringWheelAvailable " + mFeatureSetService);
        if (mFeatureSetService == null) {
            return false;
        }
        try {
            available = mFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId());
        } catch (RemoteException ignored) {
            //ignore
        }
        GLog.d(TAG, "isHeatedSteeringWheelAvailable " + available);
        return available;
    }

    public static boolean isNaviAvailable(IFeatureSetService mFeatureSetService) {
        boolean available = false;
        GLog.d(TAG, "isNaviAvailable " + mFeatureSetService);
        if (mFeatureSetService == null) {
            return false;
        }
        try {
            available = mFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_NAVI_NAV.getFeatureId());
        } catch (RemoteException ignored) {
            //ignore
        }
        GLog.d(TAG, "isNaviAvailable " + available);
        return available;
    }

    public static boolean isCameraAvailable(IFeatureSetService featureSetService) {
        GLog.i(TAG, "isCameraAvailable " + featureSetService);
        if (featureSetService == null) {
            return false;
        }
        boolean result = false;
        try {
            result = featureSetService.isAvailable(FeatureSet
                    .FEATURE_CAMERA_BACKUPCAM.getFeatureId());
            GLog.d(TAG, "FEATURE_CAMERA_BACKUPCAM, available=" + result);

            if (!result) {
                result = featureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId());
                GLog.d(TAG, "FEATURE_CAMERA_SURROUND_VIEW_CAMERA, available=" + result);
            }

            if (!result) {
                result = featureSetService.isAvailable(FeatureSet
                        .FEATURE_CAMERA_FORWARD_FACING.getFeatureId());
                GLog.d(TAG, "FEATURE_CAMERA_FORWARD_FACING, available=" + result);
            }
        } catch (RemoteException e) {
            GLog.w(TAG, "Can't use feature set service");
        }
        GLog.i(TAG, "isCameraAvailable, result= " + result);
        return result;
    }

    public static boolean isVehicleCameraAvailable(IFeatureSetService featureSetService) {
        GLog.i(TAG, "isVehicleCameraAvailable " + featureSetService);
        if (featureSetService == null) {
            return false;
        }
        boolean result = false;
        try {
            result = featureSetService.isAvailable(FeatureSet
                    .FEATURE_CAMERA_VEHICLE_CAMERAS.getFeatureId());
            GLog.d(TAG, "FEATURE_CAMERA_VEHICLE_CAMERAS, available=" + result);
        } catch (RemoteException e) {
            GLog.w(TAG, "Can't use feature set service");
        }
        GLog.i(TAG, "isVehicleCameraAvailable, result= " + result);
        return result;
    }

    public static boolean isControlsCategoryAvailable(IFeatureSetService featureSetService) {
        boolean available = false;
        GLog.d(TAG, "isControlsCategoryAvailable " + featureSetService);
        if (featureSetService == null) {
            return false;
        }
        try {
            available = featureSetService.isAvailable(
                    FeatureSet.FEATURE_VEHICLE_CONTROLS.getFeatureId());
        } catch (RemoteException ignored) {
            //ignore
        }
        GLog.d(TAG, "isControlsCategoryAvailable " + available);
        return available;
    }

    public static boolean isCompassAvailable(final IFeatureSetService featureSetService) {
        GLog.i(TAG, "isCompassAvailable");
        if (featureSetService == null) {
            return false;
        }
        boolean result = false;
        try {
            result = featureSetService.isAvailable(FeatureSet.FEATURE_COMPASS_ICON.getFeatureId());
            GLog.d(TAG, "isCompassAvailable, available=" + result);
        } catch (RemoteException e) {
            GLog.w(TAG, "Can't use feature set service");
        }
        return result;
    }

    public static boolean isVehicleTripAvailable(IFeatureSetService mFeatureSetService) {
        boolean available = false;
        GLog.d(TAG, "isVehicleTripAvailable " + mFeatureSetService);
        if (mFeatureSetService == null) {
            return false;
        }
        try {
            available = mFeatureSetService.isAvailable(
                    FeatureSet.FEATURE_VEHICLE_TRIP.getFeatureId());
        } catch (RemoteException ignored) {
            //ignore
        }
        GLog.d(TAG, "isVehicleTripAvailable " + available);
        return available;
    }

    public static @CANArch int getCANArchitecture(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getCANArchitecture " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return CANArch.UNKNOWN;
        }
        if (sCAN_ARCH != CANArch.UNKNOWN) {
            return sCAN_ARCH;
        }
        final VCByte vcByte = new VCByte();
        int status = vehicleConfigManager.getByte(CAN_ARCHI, vcByte);
        //status =-1, Error.ERR_FAILED
        GLog.i(TAG, "getCANArchitecture=" + vcByte.value + ",status="+status);
        if (status == -1) {
            return CANArch.UNKNOWN;
        }
        sCAN_ARCH = vcByte.value;
        return vcByte.value;
    }

    public static boolean isPnetCANArchitecture(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "isPnetCANArchitecture " + vehicleConfigManager);
        return getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET;
    }

    public static int getCountryCode(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getCountryCode " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return -1;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_COUNTRY_CODE, vcByte);
        } else {
            vehicleConfigManager.getByte(COUNTRY_CODE, vcByte);
        }
        GLog.i(TAG, "getCountryCode=" + Byte.toUnsignedInt(vcByte.value) + ",vcByte value=" + vcByte.value);
        return Byte.toUnsignedInt(vcByte.value);
    }

    public static boolean isExtTempAvailable(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "isExtTempAvailable " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return false;
        }
        String vehicleModel  = getVehicleModel(vehicleConfigManager);

        boolean result;
        final VCByte vcByte = new VCByte();
        final int canArch = getCANArchitecture(vehicleConfigManager);
        if (canArch == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_PROXI_TEMPERATURE_DISPLAY, vcByte);
            result = vcByte.value == 1;
        } else {
            if (VehicleModel.WL.equalsIgnoreCase(vehicleModel) || canArch == CANArch.CAN_ARCH_ALT_HI) {
                GLog.d(TAG, "isExtTempAvailable, vehicleModel=" + vehicleModel +
                        ", canArch=" + canArch);
                vehicleConfigManager.getByte(PROXI_TEMPERATURE_DISPLAY, vcByte);
                result = vcByte.value == 1;
            } else {
                GLog.d(TAG, "isExtTempAvailable, vehicleModel=" + vehicleModel + ", proxiConfiguration ignored, canArch= " + canArch);
                result = true;
            }
        }

        GLog.d(TAG, "isExtTempAvailable, vcByte=" + vcByte +
                ", canArch= " + canArch +
                ", sCAN_ARCH=" + sCAN_ARCH +
                ", value=" + vcByte.value + ", result=" + result);
        return result;
    }

    public static @SrtVehiclePresent int getSrtVehiclePresent(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getSrtVehiclePresent " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return SrtVehiclePresent.INVALID;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_PROXI_SRT_VEHICLE, vcByte);
        } else {
            return SrtVehiclePresent.INVALID;
        }
        GLog.i(TAG, "getSrtVehiclePresent=" + Byte.toUnsignedInt(vcByte.value) + ",vcByte value=" + vcByte.value);
        return Byte.toUnsignedInt(vcByte.value);
    }

    public static @DriveModePresent int getDriveModeFeaturePresent(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getDriveModeFeaturePresent " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return DriveModePresent.INVALID;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_PROXI_DRIVE_MODE_FEATURE_PRESENT, vcByte);
        } else {
            return DriveModePresent.INVALID;
        }
        GLog.i(TAG, "getDriveModeFeaturePresent=" + Byte.toUnsignedInt(vcByte.value) + ",vcByte value=" + vcByte.value);
        return Byte.toUnsignedInt(vcByte.value);
    }

    public static @HybridType int getHybridType(final VehicleConfigManager vehicleConfigManager) {
        GLog.i(TAG, "getHybridType " + vehicleConfigManager);
        if (vehicleConfigManager == null) {
            return HybridType.INVALID;
        }
        final VCByte vcByte = new VCByte();
        if (getCANArchitecture(vehicleConfigManager) == CANArch.CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PNET_PROXI_IDENTIFY_THE_KIND_OF_HYBRID_VEHICLE, vcByte);
        } else {
            return HybridType.INVALID;
        }
        GLog.i(TAG, "getHybridType=" + Byte.toUnsignedInt(vcByte.value) + ",vcByte value=" + vcByte.value);
        return Byte.toUnsignedInt(vcByte.value);
    }
}
