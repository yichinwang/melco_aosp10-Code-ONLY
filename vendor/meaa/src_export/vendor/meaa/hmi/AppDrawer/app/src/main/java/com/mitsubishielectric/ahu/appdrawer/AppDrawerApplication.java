/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appdrawer;

import android.app.Application;

import com.mitsubishielectric.ahu.appdrawer.controllers.ScrollResetController;
import com.mitsubishielectric.ahu.appdrawer.data.ComfortLevelsController;
import com.mitsubishielectric.ahu.appdrawer.togglebutton.FeatureToggleController;
import com.mitsubishielectric.ahu.appdrawer.utils.AppDrawerNotificationManager;
import com.mitsubishielectric.ahu.appdrawer.utils.BackgroundHandler;
import com.mitsubishielectric.ahu.appdrawer.utils.ResetToDefaultHelper;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;

/**
 * Created by artur.menchenko@globallogic.com on 6/25/19.
 */
@SuppressWarnings("FieldCanBeLocal")
public class AppDrawerApplication extends Application {
    private AppDrawerNotificationManager mAppDrawerNotificationManager;
    private final ComfortLevelsController mComfortLevelsController = new ComfortLevelsController();
    private final VehiclePowerServiceManagerHelper mVehiclePowerServiceManagerHelper
            = VehiclePowerServiceManagerHelper.getInstance();
    private final DisabledAppsPopupManager mDisabledAppsPopupManager = DisabledAppsPopupManager.getInstance();
    private ResetToDefaultHelper mResetToDefaultHelper;
    private AppDrawerServiceManager mAppDrawerServiceManager;
    private final PlatformServicesManagerProvider mPlatformManagerProvider
            = PlatformServicesManagerProvider.getInstance();
    private final ScrollResetController mScrollResetController = ScrollResetController.getInstance();

    @Override
    public void onCreate() {
        super.onCreate();
        GLog.initLogdog(Logger.MEAA_APPDRAWER_FUNCTION_ID);
        GLog.d("AppDrawer", "AppDrawerApplication onCreate");
        mPlatformManagerProvider.init(getApplicationContext());
        mVehiclePowerServiceManagerHelper.init(getApplicationContext());
        mResetToDefaultHelper = new ResetToDefaultHelper(getApplicationContext());
        ServiceConnectionManager.getInstance().init(getApplicationContext());
        mAppDrawerNotificationManager = new AppDrawerNotificationManager(this);
        mComfortLevelsController.init();
        mAppDrawerServiceManager = AppDrawerServiceManager.getInstance();
        mAppDrawerServiceManager.init(getApplicationContext());
        mScrollResetController.init(getApplicationContext());
        BackgroundHandler.getInstance().init();
        FeatureToggleController.getInstance().init(getApplicationContext());
        GLog.d("AppDrawer", "AppDrawerApplication onCreate end");
    }

    public AppDrawerNotificationManager getAppDrawerNotificationManager() {
        return mAppDrawerNotificationManager;
    }
}
