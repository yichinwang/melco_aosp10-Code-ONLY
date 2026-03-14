/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.theme;

import android.os.UserHandle;

import com.mitsubishielectric.ahu.hmi.MeaaHMI;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;
import com.mitsubishielectric.ahu.thememanager.MeaaThemeManagerService;
import com.mitsubishielectric.ahu.thememanager.ThemeManagerServiceConnector;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class ThemeHMI extends MeaaHMI {
    private static final String TAG = ThemeHMI.class.getSimpleName();

    private MeaaThemeManagerService mMeaaThemeManagerService;
    private VehicleConfigManager mVehicleConfigManager;
    @Override
    public void start() {
        GLog.i(TAG, "start " + this);

        PlatformServicesManager platformServicesManager = new PlatformServicesManager(mContext);
        platformServicesManager.subscribeVehicleConfigService(binder -> {
            GLog.i(TAG, "subscribeVehicleConfigService " + binder);
            if (binder != null) {
                VehicleConfigManager.setReaderBinder(binder);
                mVehicleConfigManager = VehicleConfigManager.getInstance();
                setupTheme();
            } else {
                mVehicleConfigManager = null;
            }
        });
        ThemeManagerServiceConnector.getInstance(mContext).connect(mConnector);
    }

    private void setupTheme() {
        GLog.i(TAG, "setupTheme: VehicleConfigManager " + mVehicleConfigManager +
                " ThemeManagerService " + mMeaaThemeManagerService);
        if (mVehicleConfigManager == null || mMeaaThemeManagerService == null) {
            return;
        }

        GLog.i(TAG, "setupTheme themes = " + mMeaaThemeManagerService
                .getAllThemesInTheSystem().size());

        int vcSpecialPkgId = VehicleConfig.getSpecialPackages(mVehicleConfigManager);
        int brand = VehicleConfig.getVehicleBrand(mVehicleConfigManager);
        int market = VehicleConfig.getMarketArea(mVehicleConfigManager);
        int vehicleLine = VehicleConfig.getVehicleLine(mVehicleConfigManager);
        String vehicle = VehicleConfig.getVehicleModel(mVehicleConfigManager);

        GLog.i(TAG, "onVehicleConfigInitialized brand = " + brand +
                " market =  " + market +
                " vehicleLine =  " + vehicleLine +
                " vehicle =  " + vehicle + " mMeaaThemeManagerService=" + mMeaaThemeManagerService +
                " vcByteSpecialVp =  " + vcSpecialPkgId
        );
        enableTheme(vcSpecialPkgId, brand);
    }

    private void enableTheme(int specialPkgId, int brand) {
        GLog.i(TAG, "enableTheme specialPkg= " + specialPkgId + ",brand = " + brand);
        final List<MeaaTheme> allThemes = mMeaaThemeManagerService.getAllThemesInTheSystem();

        MeaaTheme setupTheme = null;

        List<MeaaTheme> meaaThemeBySpPkgList = allThemes.stream().
                filter(meaaTheme -> specialPkgId == meaaTheme.getVcSpecialPkgId()).collect(Collectors.toList());
        if (meaaThemeBySpPkgList != null && !meaaThemeBySpPkgList.isEmpty()) {
            int count = meaaThemeBySpPkgList.size();
            setupTheme = meaaThemeBySpPkgList.get(0);
            if (count > 1) {
                //Case if multiple themes with the same specialPkgId
                for (MeaaTheme theme : meaaThemeBySpPkgList) {
                    if (brand == theme.getBrandConfiguration()) {
                        GLog.i(TAG, "enableTheme found theme with brand, meaaTheme= " + setupTheme);
                        setupTheme = theme;
                        break;
                    }
                }
            }
        } else {
            GLog.d(TAG, "enableTheme no themes for specialPkg= " + specialPkgId + ",brand = " + brand);
        }
        if (setupTheme != null) {
            mMeaaThemeManagerService.enableTheme(setupTheme);
            GLog.i(TAG, "enableTheme pkgId=" + setupTheme.getVcSpecialPkgId() +
                    ", brand=" + setupTheme.getBrandConfiguration());
        } else {
            GLog.i(TAG, "enableTheme, not found default theme");
        }
    }

    private final ThemeManagerServiceConnector.Connection mConnector = new ThemeManagerServiceConnector.Connection() {
        @Override
        public void onServiceConnected(MeaaThemeManagerService meaaThemeManagerService) {
            GLog.i(TAG, "onServiceConnected " + meaaThemeManagerService);
            mMeaaThemeManagerService = meaaThemeManagerService;
            setupTheme();
        }

        @Override
        public void onServiceDisconnected() {
            GLog.i(TAG, "onServiceDisconnected ");
            mMeaaThemeManagerService = null;
        }
    };

    public void onUserChanged(int newUserId) {
        GLog.d(TAG, "onUserChanged userId = " + newUserId);
        if (newUserId != UserHandle.USER_SYSTEM) {
            setupTheme();
        }
    }
}
