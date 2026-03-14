/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer.data;

import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.util.SparseArray;

import androidx.annotation.DrawableRes;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.HashMap;
import java.util.Map;

import hmi.common.resources.R;

import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEATS;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public final class ComfortLevelsController {

    private static final String TAG = ComfortLevelsController.class.getSimpleName();

    private static final int MAX_LEVEL_1 = 1;
    private static final int MAX_LEVEL_2 = 2;
    private static final int MAX_LEVEL_3 = 3;

    private static final String VEHICLE_MODEL = "VEHICLE_MODEL";

    private PlatformServicesManager mPlatformServicesManager;
    private IOnPAStatusChangeListener mRemoteOnPAStatusChangeListener;
    private RemoteOnPAStatusChangeListener.PAStatusChangeListener mPAStatusChangeListener;
    private IFeatureSetService mFeatureSetService;
    private VehicleConfigManager mVehicleConfigManager;
    private boolean mIsInitialized;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;

    private static final Map<String, CarLineIconsProvider> sCarLineIcons = new HashMap<>();

    static {
        final CarLineIconsProvider wlIconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.WL)
                .setVentedSeatIcons(MAX_LEVEL_1,
                        R.drawable.ic_seat_driver_vent_wl75_max1,
                        R.drawable.ic_seat_passenger_vent_wl75_max1,
                        R.drawable.ic_popup_notification_single_level_seat_driver_vent_wl75,
                        R.drawable.ic_popup_notification_single_level_seat_passenger_vent_wl75)
                .setVentedSeatIcons(MAX_LEVEL_2,
                        R.drawable.ic_seat_driver_vent_wl75_max2,
                        R.drawable.ic_seat_passenger_vent_wl75_max2,
                        R.drawable.ic_popup_notification_two_level_seat_driver_vent_wl75,
                        R.drawable.ic_popup_notification_two_level_seat_passenger_vent_wl75)
                .setVentedSeatIcons(MAX_LEVEL_3,
                        R.drawable.ic_seat_driver_vent_wl75_max3,
                        R.drawable.ic_seat_passenger_vent_wl75_max3,
                        R.drawable.ic_popup_notification_seat_driver_vent_wl75,
                        R.drawable.ic_popup_notification_seat_passenger_vent_wl75)
                .setHeatedSeatIcons(MAX_LEVEL_1,
                        R.drawable.ic_seat_driver_heat_wl75_max1,
                        R.drawable.ic_seat_passenger_heat_wl75_max1,
                        R.drawable.ic_popup_notification_single_level_seat_driver_heat_wl75,
                        R.drawable.ic_popup_notification_single_level_seat_passenger_heat_wl75)
                .setHeatedSeatIcons(MAX_LEVEL_2,
                        R.drawable.ic_seat_driver_heat_wl75_max2,
                        R.drawable.ic_seat_passenger_heat_wl75_max2,
                        R.drawable.ic_popup_notification_two_level_seat_driver_heat_wl75,
                        R.drawable.ic_popup_notification_two_level_seat_passenger_heat_wl75)
                .setHeatedSeatIcons(MAX_LEVEL_3,
                        R.drawable.ic_seat_driver_heat_wl75_max3,
                        R.drawable.ic_seat_passenger_heat_wl75_max3,
                        R.drawable.ic_popup_notification_seat_driver_heat_wl75,
                        R.drawable.ic_popup_notification_seat_passenger_heat_wl75)
                .setSteeringWheelIcons(MAX_LEVEL_1,
                        R.drawable.ic_steering_wheel_wl75_max1,
                        R.drawable.ic_popup_notification_single_level_steering_wheel_wl75)
                .setSteeringWheelIcons(MAX_LEVEL_3,
                        R.drawable.ic_steering_wheel_wl75_max3,
                        R.drawable.ic_popup_notification_steering_wheel_wl75)
                .build();

        final CarLineIconsProvider compassIconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.COMPASS)
                .setVentedSeatIcons(MAX_LEVEL_2,
                        R.drawable.ic_seat_driver_vent_552_max2,
                        R.drawable.ic_seat_passenger_vent_552_max2,
                        R.drawable.ic_popup_notification_two_level_seat_driver_vent_552,
                        R.drawable.ic_popup_notification_two_level_seat_passenger_vent_552)
                .setHeatedSeatIcons(MAX_LEVEL_2,
                        R.drawable.ic_seat_driver_heat_552_max2,
                        R.drawable.ic_seat_passenger_heat_552_max2,
                        R.drawable.ic_popup_notification_two_level_seat_driver_heat_552,
                        R.drawable.ic_popup_notification_two_level_seat_passenger_heat_552)
                .setSteeringWheelIcons(MAX_LEVEL_1,
                        R.drawable.ic_steering_wheel_552_max1,
                        R.drawable.ic_popup_notification_single_level_steering_wheel_552)
                .build();

        final CarLineIconsProvider bev500IconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.F500BEV)
                .setHeatedSeatIcons(MAX_LEVEL_1,
                        R.drawable.ic_seat_driver_heat_332bev_max1,
                        R.drawable.ic_seat_passenger_heat_332bev_max1,
                        R.drawable.ic_popup_notification_single_level_seat_driver_heat_332bev,
                        R.drawable.ic_popup_notification_single_level_seat_passenger_heat_332bev)
                .build();

        final CarLineIconsProvider djd2IconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.DJ_D2)
                        .setVentedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_vent_d2_max1,
                                R.drawable.ic_seat_passenger_vent_d2_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_vent_d2,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_vent_d2)
                        .setVentedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_vent_d2_max2,
                                R.drawable.ic_seat_passenger_vent_d2_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_vent_d2,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_vent_d2)
                        .setVentedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_vent_d2_max3,
                                R.drawable.ic_seat_passenger_vent_d2_max3,
                                R.drawable.ic_popup_notification_seat_driver_vent_d2,
                                R.drawable.ic_popup_notification_seat_passenger_vent_d2)
                        .setHeatedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_heat_d2_max1,
                                R.drawable.ic_seat_passenger_heat_d2_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_heat_d2,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_heat_d2)
                        .setHeatedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_heat_d2_max2,
                                R.drawable.ic_seat_passenger_heat_d2_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_heat_d2,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_heat_d2)
                        .setHeatedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_heat_d2_max3,
                                R.drawable.ic_seat_passenger_heat_d2_max3,
                                R.drawable.ic_popup_notification_seat_driver_heat_d2,
                                R.drawable.ic_popup_notification_seat_passenger_heat_d2)
                        .setSteeringWheelIcons(MAX_LEVEL_1, R.drawable.ic_steering_wheel_d2_max1,
                                R.drawable.ic_popup_notification_single_level_steering_wheel_d2)
                        .setSteeringWheelIcons(MAX_LEVEL_3, R.drawable.ic_steering_wheel_d2_max3,
                                R.drawable.ic_popup_notification_steering_wheel_d2)
                        .build();

        final CarLineIconsProvider dsIconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.DS)
                        .setVentedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_vent_ds_max1,
                                R.drawable.ic_seat_passenger_vent_ds_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_vent_ds,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_vent_ds)
                        .setVentedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_vent_ds_max2,
                                R.drawable.ic_seat_passenger_vent_ds_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_vent_ds,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_vent_ds)
                        .setVentedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_vent_ds_max3,
                                R.drawable.ic_seat_passenger_vent_ds_max3,
                                R.drawable.ic_popup_notification_seat_driver_vent_ds,
                                R.drawable.ic_popup_notification_seat_passenger_vent_ds)
                        .setHeatedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_heat_ds_max1,
                                R.drawable.ic_seat_passenger_heat_ds_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_heat_ds,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_heat_ds)
                        .setHeatedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_heat_ds_max2,
                                R.drawable.ic_seat_passenger_heat_ds_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_heat_ds,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_heat_ds)
                        .setHeatedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_heat_ds_max3,
                                R.drawable.ic_seat_passenger_heat_ds_max3,
                                R.drawable.ic_popup_notification_seat_driver_heat_ds,
                                R.drawable.ic_popup_notification_seat_passenger_heat_ds)
                        .setSteeringWheelIcons(MAX_LEVEL_1, R.drawable.ic_steering_wheel_ds_max1,
                                R.drawable.ic_popup_notification_single_level_steering_wheel_ds)
                        .setSteeringWheelIcons(MAX_LEVEL_3, R.drawable.ic_steering_wheel_ds_max3,
                                R.drawable.ic_popup_notification_steering_wheel_ds)
                        .build();

        final CarLineIconsProvider dtIconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.DT)
                        .setVentedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_vent_dt_max1,
                                R.drawable.ic_seat_passenger_vent_dt_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_vent_dt,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_vent_dt)
                        .setVentedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_vent_dt_max2,
                                R.drawable.ic_seat_passenger_vent_dt_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_vent_dt,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_vent_dt)
                        .setVentedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_vent_dt_max3,
                                R.drawable.ic_seat_passenger_vent_dt_max3,
                                R.drawable.ic_popup_notification_seat_driver_vent_dt,
                                R.drawable.ic_popup_notification_seat_passenger_vent_dt)
                        .setHeatedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_heat_dt_max1,
                                R.drawable.ic_seat_passenger_heat_dt_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_heat_dt,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_heat_dt)
                        .setHeatedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_heat_dt_max2,
                                R.drawable.ic_seat_passenger_heat_dt_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_heat_dt,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_heat_dt)
                        .setHeatedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_heat_dt_max3,
                                R.drawable.ic_seat_passenger_heat_dt_max3,
                                R.drawable.ic_popup_notification_seat_driver_heat_dt,
                                R.drawable.ic_popup_notification_seat_passenger_heat_dt)
                        .setSteeringWheelIcons(MAX_LEVEL_1, R.drawable.ic_steering_wheel_dt_max1,
                                R.drawable.ic_popup_notification_single_level_steering_wheel_dt)
                        .setSteeringWheelIcons(MAX_LEVEL_3, R.drawable.ic_steering_wheel_dt_max3,
                                R.drawable.ic_popup_notification_steering_wheel_dt)
                        .build();

        final CarLineIconsProvider ruIconProvider =
                CarLineIconsProvider.builderFor(VCConstants.VehicleModel.RU)
                        .setVentedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_vent_ru_max1,
                                R.drawable.ic_seat_passenger_vent_ru_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_vent_ru,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_vent_ru)
                        .setVentedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_vent_ru_max2,
                                R.drawable.ic_seat_passenger_vent_ru_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_vent_ru,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_vent_ru)
                        .setVentedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_vent_ru_max3,
                                R.drawable.ic_seat_passenger_vent_ru_max3,
                                R.drawable.ic_popup_notification_seat_driver_vent_ru,
                                R.drawable.ic_popup_notification_seat_passenger_vent_ru)
                        .setHeatedSeatIcons(MAX_LEVEL_1,
                                R.drawable.ic_seat_driver_heat_ru_max1,
                                R.drawable.ic_seat_passenger_heat_ru_max1,
                                R.drawable.ic_popup_notification_single_level_seat_driver_heat_ru,
                                R.drawable.ic_popup_notification_single_level_seat_passenger_heat_ru)
                        .setHeatedSeatIcons(MAX_LEVEL_2,
                                R.drawable.ic_seat_driver_heat_ru_max2,
                                R.drawable.ic_seat_passenger_heat_ru_max2,
                                R.drawable.ic_popup_notification_two_level_seat_driver_heat_ru,
                                R.drawable.ic_popup_notification_two_level_seat_passenger_heat_ru)
                        .setHeatedSeatIcons(MAX_LEVEL_3,
                                R.drawable.ic_seat_driver_heat_ru_max3,
                                R.drawable.ic_seat_passenger_heat_ru_max3,
                                R.drawable.ic_popup_notification_seat_driver_heat_ru,
                                R.drawable.ic_popup_notification_seat_passenger_heat_ru)
                        .setSteeringWheelIcons(MAX_LEVEL_1, R.drawable.ic_steering_wheel_ru_max1,
                                R.drawable.ic_popup_notification_single_level_steering_wheel_ru)
                        .setSteeringWheelIcons(MAX_LEVEL_3, R.drawable.ic_steering_wheel_ru_max3,
                                R.drawable.ic_popup_notification_steering_wheel_ru)
                        .build();

        sCarLineIcons.put(VCConstants.VehicleModel.WL, wlIconProvider);
        sCarLineIcons.put(VCConstants.VehicleModel.COMPASS, compassIconProvider);
        sCarLineIcons.put(VCConstants.VehicleModel.F500BEV, bev500IconProvider);
        sCarLineIcons.put(VCConstants.VehicleModel.DJ_D2, djd2IconProvider);
        sCarLineIcons.put(VCConstants.VehicleModel.DS, dsIconProvider);
        sCarLineIcons.put(VCConstants.VehicleModel.DT, dtIconProvider);
        sCarLineIcons.put(VCConstants.VehicleModel.RU, ruIconProvider);
    }

    public void init() {
        GLog.d(TAG, "onCreate()");
        mPlatformServicesManager = PlatformServicesManagerProvider.getInstance()
                .getPlatformServicesManager();

        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            GLog.d(TAG, "AppDrawerService ready");
            mAppDrawerService = appDrawerService;
            subscribeOnPAStatusChanged();
            initMaxLevels();
        };
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
    }

    public void destroy() {
        GLog.d(TAG, "onDestroy()");
        unsubscribeServices();
        mPlatformServicesManager = null;

        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
    }

    private void unsubscribeServices() {
        unsubscribeOnPAStatusChanged();
        mPlatformServicesManager.unsubscribe(mFeatureSetServiceSubscriber);
        mPlatformServicesManager.unsubscribe(mVehicleConfigServiceSubscriber);
    }

    private void subscribeOnPAStatusChanged() {
        GLog.d(TAG, "subscribeOnPAStatusChanged()");
        if (mAppDrawerService == null) {
            GLog.d(TAG, "subscribeOnPAStatusChanged() mAppDrawerService is null");
            return;
        }

        mPAStatusChangeListener = new RemoteOnPAStatusChangeListener.PAStatusChangeListener() {
            @Override
            public void onStatusChanged(int status) {
            }

            @Override
            public void onReady(boolean isReady) {
                GLog.d(TAG, "onReady() newStatus: " + isReady +
                        "; oldStatus: " + mIsInitialized);
                if (!mIsInitialized && isReady) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        subscribeFeatureSetService();
                        subscribeVehicleConfigService();
                        mIsInitialized = true;
                    });
                }
            }
        };

        mRemoteOnPAStatusChangeListener = new RemoteOnPAStatusChangeListener(mPAStatusChangeListener);
        try {
            mAppDrawerService.subscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
        } catch (RemoteException e) {
            GLog.d(TAG, "subscribeOnPAStatusChanged() failed");
        }
    }

    private void unsubscribeOnPAStatusChanged() {
        GLog.d(TAG, "unsubscribeOnPAStatusChanged()");
        if (mAppDrawerService == null) {
            GLog.d(TAG, "unsubscribeOnPAStatusChanged() mAppDrawerService is null");
            return;
        }

        try {
            mAppDrawerService.unsubscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
        } catch (RemoteException e) {
            GLog.d(TAG, "unsubscribeOnPAStatusChanged() failed");
        }
        mRemoteOnPAStatusChangeListener = null;
        mPAStatusChangeListener = null;
    }

    private void subscribeFeatureSetService() {
        GLog.d(TAG, "subscribeFeatureSetService()");
        mPlatformServicesManager.subscribeFeatureSetService(mFeatureSetServiceSubscriber);
    }

    private void subscribeVehicleConfigService() {
        GLog.d(TAG, "subscribeVehicleConfigService()");
        mPlatformServicesManager.subscribeVehicleConfigService(mVehicleConfigServiceSubscriber);
    }

    private PlatformServicesManager.ServiceStateChangedCallback mFeatureSetServiceSubscriber =
            binder -> {
                GLog.d(TAG, "subscribeFeatureSetService binder = " + binder);
                if (binder == null) {
                    return;
                }
                mFeatureSetService = IFeatureSetService.Stub.asInterface(binder);
                initMaxLevels();
            };

    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigServiceSubscriber =
            binder -> {
                GLog.d(TAG, "subscribeVehicleConfigService(): binder = " + binder);
                if (binder == null) {
                    return;
                }
                VehicleConfigManager.setReaderBinder(binder);
                mVehicleConfigManager = VehicleConfigManager.getInstance();
                initMaxLevels();
            };

    private void initMaxLevels() {
        GLog.d(TAG, "initMaxLevels(): mVehicleConfigManager = " + mVehicleConfigManager +
                "; mFeatureSetService = " + mFeatureSetService +
                "; mAppDrawerService = " + mAppDrawerService);
        if (mVehicleConfigManager == null || mFeatureSetService == null ||
                mAppDrawerService == null) {
            return;
        }

        final String vehicleModel = VehicleConfig.getVehicleModel(mVehicleConfigManager);
        GLog.d(TAG, "initMaxLevels: vehicle model = " + vehicleModel);

        final CarLineIconsProvider iconProvider = getCarIconsProvider(vehicleModel);
        if (iconProvider == null) {
            GLog.d(TAG, "initMaxLevels: there is no icons provider for " + vehicleModel);
            return;
        }

        try {
            final int driverHeatedSeatMaxLevel = mFeatureSetService
                    .getIntFeature(FEATURE_VEHICLE_DRIVER_HEATED_SEAT_WITH_LEVEL.getFeatureId());
            GLog.d(TAG, "initMaxLevels driver_heated_seat = " + driverHeatedSeatMaxLevel);

            final int passengerHeatedSeatMaxLevel = mFeatureSetService
                    .getIntFeature(FEATURE_VEHICLE_PASS_HEATED_SEAT_WITH_LEVEL.getFeatureId());
            GLog.d(TAG, "initMaxLevels passenger_heated_seat = " + passengerHeatedSeatMaxLevel);

            final int driverVentedSeatMaxLevel = mFeatureSetService
                    .getIntFeature(FEATURE_VEHICLE_DRIVER_VENTED_SEAT_WITH_LEVEL.getFeatureId());
            GLog.d(TAG, "initMaxLevels driver_vented_seat = " + driverVentedSeatMaxLevel);

            final int passengerVentedSeatMaxLevel = mFeatureSetService
                    .getIntFeature(FEATURE_VEHICLE_PASS_VENTED_SEAT_WITH_LEVEL.getFeatureId());
            GLog.d(TAG, "initMaxLevels passenger_vented_seat = " + passengerVentedSeatMaxLevel);

            final int steeringWheelMaxLevel = mFeatureSetService
                    .getIntFeature(FEATURE_VEHICLE_HEATED_STEERING_WHEEL_WITH_LEVEL.getFeatureId());
            GLog.d(TAG, "initMaxLevels heated_steering_wheel = " + steeringWheelMaxLevel);


            VehicleSeatIcons seatIcons = iconProvider
                    .getHeatedSeatIconsForMaxLevel(driverHeatedSeatMaxLevel);
            if (seatIcons != null) {
                GLog.d(TAG, "initMaxLevels: update driver_heated_seat with max level "
                        + driverHeatedSeatMaxLevel);
                mAppDrawerService.updateApplicationIconWithDrawableResIdByFeatureId(
                        FEATURE_VEHICLE_DRIVER_HEATED_SEATS.getFeatureId(), seatIcons.driverResId,
                        seatIcons.notificationDriverResId);
            } else {
                GLog.d(TAG, "initMaxLevels: there is no icon for driver_heated_seat with max level "
                        + driverHeatedSeatMaxLevel);
            }

            seatIcons = iconProvider
                    .getHeatedSeatIconsForMaxLevel(passengerHeatedSeatMaxLevel);
            if (seatIcons != null) {
                GLog.d(TAG, "initMaxLevels: update pass_heated_seat with max level "
                        + passengerHeatedSeatMaxLevel);
                mAppDrawerService.updateApplicationIconWithDrawableResIdByFeatureId(
                        FEATURE_VEHICLE_PASS_HEATED_SEATS.getFeatureId(), seatIcons.passengerResId,
                        seatIcons.notificationPassengerResId);
            } else {
                GLog.d(TAG, "initMaxLevels: there is no icon for pass_heated_seat with max level "
                        + passengerHeatedSeatMaxLevel);
            }

            seatIcons = iconProvider
                    .getVentedSeatIconsForMaxLevel(driverVentedSeatMaxLevel);
            if (seatIcons != null) {
                GLog.d(TAG, "initMaxLevels: update driver_vented_seat with max level "
                        + driverVentedSeatMaxLevel);
                mAppDrawerService.updateApplicationIconWithDrawableResIdByFeatureId(
                        FEATURE_VEHICLE_DRIVER_VENTED_SEATS.getFeatureId(), seatIcons.driverResId,
                        seatIcons.notificationDriverResId);
            } else {
                GLog.d(TAG, "initMaxLevels: there is no icon for driver_vented_seat with max level "
                        + driverVentedSeatMaxLevel);
            }

            seatIcons = iconProvider
                    .getVentedSeatIconsForMaxLevel(passengerVentedSeatMaxLevel);
            if (seatIcons != null) {
                GLog.d(TAG, "initMaxLevels: update pass_vented_seat with max level "
                        + passengerVentedSeatMaxLevel);
                mAppDrawerService.updateApplicationIconWithDrawableResIdByFeatureId(
                        FEATURE_VEHICLE_PASS_VENTED_SEATS.getFeatureId(), seatIcons.passengerResId,
                        seatIcons.notificationPassengerResId);
            } else {
                GLog.d(TAG, "initMaxLevels: there is no icon for pass_vented_seat with max level "
                        + passengerVentedSeatMaxLevel);
            }

            final VehicleWheelIcon steeringWheelIcon = iconProvider
                    .getSteeringWheelIconForMaxLevel(steeringWheelMaxLevel);

            if (steeringWheelIcon != null) {
                GLog.d(TAG, "initMaxLevels: update heated_steering_wheel with max level "
                        + steeringWheelMaxLevel);
                        mAppDrawerService.updateApplicationIconWithDrawableResIdByFeatureId(
                                FEATURE_VEHICLE_HEATED_STEERING_WHEEL.getFeatureId(), steeringWheelIcon.resId,
                                steeringWheelIcon.notificationResId);
            } else {
                GLog.d(TAG, "initMaxLevels: there is no icon for heated_steering_wheel with max level "
                        + steeringWheelMaxLevel);
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "initMaxLevels() FAILED: " + e.getMessage());
        }
    }

    private static CarLineIconsProvider getCarIconsProvider(String carModel) {
        return sCarLineIcons.get(carModel);
    }

    private static final class CarLineIconsProvider {
        private String mCarLine;
        //Driver and passenger resource ids of the vented seats icons. Key is max level.
        private final SparseArray<VehicleSeatIcons> mVentedSeatIcons = new SparseArray<>();
        //Driver and passenger resource ids of the heated seats icons. Key is max level.
        private final SparseArray<VehicleSeatIcons> mHeatedSeatIcons = new SparseArray<>();
        //Driver resource ids of the steering wheel icons. Key is max level.
        private final SparseArray<VehicleWheelIcon> mSteeringWheelIcons = new SparseArray<>();

        private CarLineIconsProvider(String carLine) {
            mCarLine = carLine;
        }

        private VehicleSeatIcons getVentedSeatIconsForMaxLevel(int maxLevel) {
            return mVentedSeatIcons.get(maxLevel);
        }

        private VehicleSeatIcons getHeatedSeatIconsForMaxLevel(int maxLevel) {
            return mHeatedSeatIcons.get(maxLevel);
        }

        private VehicleWheelIcon getSteeringWheelIconForMaxLevel(int maxLevel) {
            return mSteeringWheelIcons.get(maxLevel);
        }

        private String getCarLine() {
            return mCarLine;
        }

        private static Builder builderFor(String carLine) {
            return new CarLineIconsProvider(carLine).new Builder();
        }

        private class Builder {
            private Builder() {
            }

            private Builder setVentedSeatIcons(int maxLevel, @DrawableRes int driverResId,
                                               @DrawableRes int passengerResId,
                                               @DrawableRes int notificationDriverResId,
                                               @DrawableRes int notificationPassengerResId) {
                mVentedSeatIcons.put(maxLevel, VehicleSeatIcons.of(driverResId, passengerResId,
                        notificationDriverResId, notificationPassengerResId));
                return this;
            }

            private Builder setHeatedSeatIcons(int maxLevel, @DrawableRes int driverResId,
                                               @DrawableRes int passengerResId,
                                               @DrawableRes int notificationDriverResId,
                                               @DrawableRes int notificationPassengerResId) {
                mHeatedSeatIcons.put(maxLevel, VehicleSeatIcons.of(driverResId, passengerResId,
                        notificationDriverResId, notificationPassengerResId));
                return this;
            }

            private Builder setSteeringWheelIcons(int maxLevel, @DrawableRes int resId, @DrawableRes int notificationResId) {
                mSteeringWheelIcons.put(maxLevel, VehicleWheelIcon.of(resId, notificationResId));
                return this;
            }

            private CarLineIconsProvider build() {
                return CarLineIconsProvider.this;
            }
        }
    }

    private static class VehicleSeatIcons {
        private int driverResId;
        private int passengerResId;
        private int notificationDriverResId;
        private int notificationPassengerResId;

        private VehicleSeatIcons(int driverResId, int passengerResId,
                                 int notificationDriverResId, int notificationPassengerResId) {
            this.driverResId = driverResId;
            this.passengerResId = passengerResId;
            this.notificationDriverResId = notificationDriverResId;
            this.notificationPassengerResId = notificationPassengerResId;
        }

        private static VehicleSeatIcons of(@DrawableRes int driverResId,
                                           @DrawableRes int passengerResId,
                                           @DrawableRes int notificationDriverResId,
                                           @DrawableRes int notificationPassengerResId) {
            return new VehicleSeatIcons(driverResId, passengerResId,
                                        notificationDriverResId, notificationPassengerResId);
        }
    }

    private static class VehicleWheelIcon {
        private int resId;
        private int notificationResId;

        private VehicleWheelIcon(int resId, int notificationResId) {
            this.resId = resId;
            this.notificationResId = notificationResId;
        }

        private static VehicleWheelIcon of(@DrawableRes int resId,
                                           @DrawableRes int notificationResId) {
            return new VehicleWheelIcon(resId, notificationResId);
        }
    }
}
