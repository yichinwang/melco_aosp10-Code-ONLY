/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.lib.commonappdrawer.utils;

import android.content.Context;
import android.util.Pair;

import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.CANArch.CAN_ARCH_ALT_HI;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.CANArch.CAN_ARCH_ALT_MI;
import static com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants.CANArch.CAN_ARCH_PNET;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_AUX_CAMERA_1_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_AUX_CAMERA_1_SHORT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_DRIVER_HEATED_SEAT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_DRIVER_HEATED_SEAT_SHORT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_DRIVER_VENTED_SEAT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_DRIVER_VENTED_SEAT_SHORT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_PSGR_HEAT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_PSGR_HEAT_SHORT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_PSGR_VENT_NAME;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.APP_DRAWER_CONTENT_PSGR_VENT_SHORT_NAME;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_CAMERA_AUX_CAMERA_2;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS;

/**
 * Created by stepan.tarasenko@globallogic.com on 10.12.20.
 */
public class AppLabelsResolver {

    private static final String TAG = AppLabelsResolver.class.getSimpleName();

    private static final Map<Integer, Pair<String, String>> sLabelResIdsRhd = new HashMap<>();

    private static final String PROXI_DRIVER_SIDE_PNET = "PNET_PROXI_LEFT_RIGHT_HAND_DRIVE";
    private static final String PROXI_DRIVER_SIDE_ATL = "PROXI_DRIVER_SIDE";
    private static final byte DRIVER_SIDE_RIGHT_CODE_PNET = 2;
    private static final byte PROXI_DRIVER_SIDE_RIGHT_CODE_ATL = 1;

    private final Context mContext;

    static {
        sLabelResIdsRhd.put(FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId(),
                new Pair<>(APP_DRAWER_CONTENT_PSGR_HEAT_NAME,
                        APP_DRAWER_CONTENT_PSGR_HEAT_SHORT_NAME));

        sLabelResIdsRhd.put(FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId(),
                new Pair<>(APP_DRAWER_CONTENT_PSGR_VENT_NAME,
                        APP_DRAWER_CONTENT_PSGR_VENT_SHORT_NAME));

        sLabelResIdsRhd.put(FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId(),
                new Pair<>(APP_DRAWER_CONTENT_DRIVER_HEATED_SEAT_NAME,
                        APP_DRAWER_CONTENT_DRIVER_HEATED_SEAT_SHORT_NAME));

        sLabelResIdsRhd.put(FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId(),
                new Pair<>(APP_DRAWER_CONTENT_DRIVER_VENTED_SEAT_NAME,
                        APP_DRAWER_CONTENT_DRIVER_VENTED_SEAT_SHORT_NAME));
    }

    public AppLabelsResolver(Context context) {
        mContext = context;
    }

    public void resolveAppLabels(List<R1LApplication> apps, int[] featureIds) {
        resolveOverriddenAppNamesInternal(apps, featureIds);
    }

    private void resolveOverriddenAppNamesInternal(List<R1LApplication> applications, int[] featureIds) {
        boolean isRightHandDrive = isRightHandDrive();
        applications.forEach(app -> {
            if (app.getFeatureId() == FEATURE_CAMERA_AUX_CAMERA_2.getFeatureId()) {
                GLog.d(TAG, "resolveOverriddenAppNamesInternal() " + app.getUniqueName());
                resolveAuxCameraButtonLabel(app, featureIds);
            }
            if (isRightHandDrive && sLabelResIdsRhd.containsKey(app.getFeatureId())) {
                setAppLabels(app, sLabelResIdsRhd.get(app.getFeatureId()));
            }
        });
    }

    private void resolveAuxCameraButtonLabel(R1LApplication application, int[] featureIds) {
        boolean isCameraOneAvailable = false;
        for (int featureId : featureIds) {
            if (featureId == FeatureSet.FEATURE_CAMERA_AUX_CAMERA_1.getFeatureId()) {
                isCameraOneAvailable = true;
                break;
            }
        }
        if (!isCameraOneAvailable) {
            application.setLabel(R1LApplication.loadLabel(
                    mContext, application, APP_DRAWER_CONTENT_AUX_CAMERA_1_NAME));
            application.setShortLabel(R1LApplication.loadLabel(
                    mContext, application, APP_DRAWER_CONTENT_AUX_CAMERA_1_SHORT_NAME));
        }
    }

    private void setAppLabels(R1LApplication app, Pair<String, String> labelResNames) {
        app.setLabel(R1LApplication.loadLabel(mContext, app, labelResNames.first));
        app.setShortLabel(R1LApplication.loadLabel(mContext, app, labelResNames.second));
    }

    private boolean isRightHandDrive() {
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        if (vehicleConfigManager == null) {
            GLog.d(TAG, "vehicleConfigManager is null");
            return false;
        }
        boolean isRightHandDrive = false;
        int canArch = VehicleConfig.getCANArchitecture(vehicleConfigManager);
        VCByte vcByte = new VCByte();
        if (canArch == CAN_ARCH_PNET) {
            vehicleConfigManager.getByte(PROXI_DRIVER_SIDE_PNET, vcByte);
            isRightHandDrive = vcByte.value == DRIVER_SIDE_RIGHT_CODE_PNET;
        } else if (canArch == CAN_ARCH_ALT_MI || canArch == CAN_ARCH_ALT_HI) {
            vehicleConfigManager.getByte(PROXI_DRIVER_SIDE_ATL, vcByte);
            isRightHandDrive = vcByte.value == PROXI_DRIVER_SIDE_RIGHT_CODE_ATL;
        }
        GLog.d(TAG, "CANArch=" + canArch + ", vcByte.value=" + vcByte.value +
                ", isRightHandDrive=" + isRightHandDrive);
        return isRightHandDrive;
    }
}
