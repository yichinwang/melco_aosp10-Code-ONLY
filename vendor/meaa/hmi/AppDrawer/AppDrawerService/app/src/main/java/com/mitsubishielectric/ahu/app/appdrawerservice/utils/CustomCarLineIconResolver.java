/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.app.appdrawerservice.utils;

import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.util.SparseArray;

import androidx.annotation.DrawableRes;

import com.mitsubishielectric.ahu.app.appdrawerservice.controllers.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VCConstants;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import hmi.common.resources.R;

import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_CAMERA_FORWARD_FACING;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_CAMERA_TRG_CAMERA;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_BED_LOWERING_MODE;
import static com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet.FEATURE_VEHICLE_CONTROLS;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */
public final class CustomCarLineIconResolver {
    private static final String TAG = CustomCarLineIconResolver.class.getSimpleName();
    private static final int REAR_CAMERA = 1;
    private static final int FRONT_CAMERA = 2;
    private static final int VEHICLE = 3;
    private static final int BED_LOWERING = 4;
    private static final int TRAILER_GUIDANCE = 5;

    private PlatformServicesManager mPlatformServicesManager;
    private IFeatureSetService mFeatureSetService;
    private VehicleConfigManager mVehicleConfigManager;
    private IOnPAStatusChangeListener mRemoteOnPAStatusChangeListener;
    private RemoteOnPAStatusChangeListener.PAStatusChangeListener mPAStatusChangeListener;
    private boolean mIsInitialized;

    private final Context mContext;

    private static final Map<String, CarLineIconsProvider> sCarLineIcons = new HashMap<>();

    static {
        final CarLineIconsProvider wlIconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.WL)
                .setIconSelector(FRONT_CAMERA, R.drawable.camera_front_wl_selector,
                        R.drawable.ic_popup_notification_camera_front)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_wl75_selector,
                        R.drawable.ic_popup_notification_vehicle_wl75)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.WL, wlIconProvider);

        final CarLineIconsProvider compassIconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.COMPASS)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_552_selector,
                        R.drawable.ic_popup_notification_vehicle_552)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.COMPASS, compassIconProvider);

        final CarLineIconsProvider dtIconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.DT)
                .setIconSelector(BED_LOWERING, R.drawable.ic_bed_lowering_dt_level,
                        R.drawable.ic_popup_notification_bed_lowering_dt)
                .setIconSelector(TRAILER_GUIDANCE, R.drawable.ic_trailer_reverse_guidance_dt_selector,
                        R.drawable.ic_popup_notification_trailer_reverse_guidance_dt)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_dt_selector,
                        R.drawable.ic_popup_notification_vehicle_dt)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.DT, dtIconProvider);

        final CarLineIconsProvider d2IconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.DJ_D2)
                .setIconSelector(BED_LOWERING, R.drawable.ic_bed_lowering_dt_level,
                        R.drawable.ic_popup_notification_bed_lowering_d2)
                .setIconSelector(TRAILER_GUIDANCE, R.drawable.ic_trailer_reverse_guidance_d2_selector,
                        R.drawable.ic_popup_notification_trailer_reverse_guidance_d2)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_d2_selector,
                        R.drawable.ic_popup_notification_vehicle_d2)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.DJ_D2, d2IconProvider);

        final CarLineIconsProvider dsIconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.DS)
                .setIconSelector(BED_LOWERING, R.drawable.ic_bed_lowering_dt_level,
                        R.drawable.ic_popup_notification_bed_lowering_ds)
                .setIconSelector(TRAILER_GUIDANCE, R.drawable.ic_trailer_reverse_guidance_ds_selector,
                        R.drawable.ic_popup_notification_trailer_reverse_guidance_ds)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_ds_selector,
                        R.drawable.ic_popup_notification_vehicle_ds)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.DS, dsIconProvider);

        final CarLineIconsProvider ruIconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.RU)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_ru_selector,
                        R.drawable.ic_popup_notification_vehicle_ru)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.RU, ruIconProvider);

        final CarLineIconsProvider promasterIconProvider = CarLineIconsProvider
                .builderFor(VCConstants.VehicleModel.Promaster)
                .setIconSelector(VEHICLE, R.drawable.ic_vehicle_637_selector,
                        R.drawable.ic_popup_notification_vehicle_637)
                .build();
        sCarLineIcons.put(VCConstants.VehicleModel.Promaster, promasterIconProvider);
    }

    public CustomCarLineIconResolver(Context context, PlatformServicesManager platformService) {
        GLog.d(TAG, "onCreate()");
        mContext = context;
        mPlatformServicesManager = platformService;
        subscribeOnPAStatusChanged();
    }

    public void destroy() {
        GLog.d(TAG, "onDestroy()");
        unsubscribeServices();
    }

    private void unsubscribeServices() {
        unsubscribeOnPAStatusChanged();
        mPlatformServicesManager.unsubscribe(mFeatureSetServiceSubscriber);
        mPlatformServicesManager.unsubscribe(mVehicleConfigServiceSubscriber);
    }

    private void subscribeOnPAStatusChanged() {
        GLog.d(TAG, "subscribeOnPAStatusChanged()");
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
        PersonalAccountManager.getInstance()
                .subscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
    }

    private void unsubscribeOnPAStatusChanged() {
        GLog.d(TAG, "unsubscribeOnPAStatusChanged()");
        PersonalAccountManager.getInstance()
                .unsubscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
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
            };

    private PlatformServicesManager.ServiceStateChangedCallback mVehicleConfigServiceSubscriber =
            binder -> {
                GLog.d(TAG, "subscribeVehicleConfigService(): binder = " + binder);
                if (binder == null) {
                    return;
                }
                VehicleConfigManager.setReaderBinder(binder);
                mVehicleConfigManager = VehicleConfigManager.getInstance();
            };

    public List<R1LApplication> resolveOverriddenAppImages(List<R1LApplication> applicationList) {
        GLog.d(TAG, "resolveOverriddenAppImages(): mVehicleConfigManager = " +
                mVehicleConfigManager + " mFeatureSetService = " + mFeatureSetService);
        Optional<CarLineIconsProvider> carLineIconsProviderOptional = getCarLineIconsProvider();
        carLineIconsProviderOptional.ifPresent(carLineIconsProvider ->
                applicationList.forEach(application ->
                        resolveOverriddenAppImagesInternal(application, carLineIconsProvider)));
        return applicationList;
    }

    private void resolveOverriddenAppImagesInternal(R1LApplication application,
                                                    CarLineIconsProvider carLineIconsProvider) {
        if (mVehicleConfigManager == null || mFeatureSetService == null) {
            return;
        }
        if (application.getFeatureId() == FEATURE_CAMERA_FORWARD_FACING.getFeatureId()) {
            updateIconSelector(carLineIconsProvider, FRONT_CAMERA, application);
        } else if (application.getFeatureId() == FEATURE_VEHICLE_CONTROLS.getFeatureId()) {
            updateIconSelector(carLineIconsProvider, VEHICLE, application);
        } else if (application.getFeatureId() == FEATURE_VEHICLE_BED_LOWERING_MODE.getFeatureId()) {
            updateIconSelector(carLineIconsProvider, BED_LOWERING, application);
        } else if (application.getFeatureId() == FEATURE_CAMERA_TRG_CAMERA.getFeatureId()) {
            updateIconSelector(carLineIconsProvider, TRAILER_GUIDANCE, application);
        }
    }

    private Optional<CarLineIconsProvider> getCarLineIconsProvider() {
        final String vehicleModel = VehicleConfig.getVehicleModel(mVehicleConfigManager);
        GLog.d(TAG, " vehicle model = " + vehicleModel);
        final CarLineIconsProvider iconProvider = getCarIconsProvider(vehicleModel);
        if (iconProvider == null) {
            GLog.d(TAG, "there is no icons provider for " + vehicleModel);
            return Optional.empty();
        }
        return Optional.of(iconProvider);
    }

    private void updateIconSelector(CarLineIconsProvider iconProvider, int customIconType, R1LApplication application) {
        SelectorIcon iconSelector = iconProvider.getIconSelector(customIconType);
        SelectorIcon iconNotificationSelector = iconProvider.getIconNotificationPopupSelector(customIconType);
        if (iconSelector != null) {
            final Resources resources = mContext.getResources();
            GLog.d(TAG, "update icon selector for icon type " + customIconType + " with selector " + iconSelector);
            String resName = resources.getResourceEntryName(iconSelector.mSelectorId);
            application.setImageRes(resName);

            String resNotificationName = resources.getResourceEntryName(iconNotificationSelector.mSelectorId);
            application.setImageNotificationRes(resNotificationName);
        } else {
            GLog.d(TAG, "there is no icon selector icon type " + customIconType);
        }
    }

    private static CarLineIconsProvider getCarIconsProvider(String carModel) {
        return sCarLineIcons.get(carModel);
    }

    private static final class CarLineIconsProvider {
        private String mCarLine;
        private final SparseArray<SelectorIcon> mSelectorIcons = new SparseArray<>();
        private final SparseArray<SelectorIcon> mNotificationPopupSelectorIcons = new SparseArray<>();

        private CarLineIconsProvider(String carLine) {
            mCarLine = carLine;
        }

        private SelectorIcon getIconSelector(int type) {
            return mSelectorIcons.get(type);
        }

        private SelectorIcon getIconNotificationPopupSelector(int type) {
            return mNotificationPopupSelectorIcons.get(type);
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

            private Builder setIconSelector(int type, @DrawableRes int selectorId,
                                            @DrawableRes int notificationIconId) {
                mSelectorIcons.put(type, SelectorIcon.of(selectorId));
                mNotificationPopupSelectorIcons.put(type, SelectorIcon.of(notificationIconId));
                return this;
            }

            private CustomCarLineIconResolver.CarLineIconsProvider build() {
                return CustomCarLineIconResolver.CarLineIconsProvider.this;
            }
        }
    }

    private static class SelectorIcon {
        private int mSelectorId;

        private SelectorIcon(int selectorId) {
            mSelectorId = selectorId;
        }

        private static SelectorIcon of(@DrawableRes int selectorId) {
            return new SelectorIcon(selectorId);
        }
    }
}
