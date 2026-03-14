/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.model;

import android.content.Context;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutUpdatesListenerWrapper;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class DependencyInitializer {
    public static final String TAG = DependencyInitializer.class.getSimpleName();

    private final Context mContext;
    private final PlatformServicesManager mPlatformServicesManager;
    private final LauncherServiceProxy mLauncherServiceProxy;
    private final ShortcutUpdatesListenerWrapper mShortcutUpdatesListenerWrapper;
    private final HomePagesManager mHomePagesManager = HomePagesManager.getInstance();
    private final VehiclePowerServiceManagerHelper mVehiclePowerServiceManagerHelper =
            VehiclePowerServiceManagerHelper.getInstance();
    private final HomePagesHolder mHomePagesHolder;

    public DependencyInitializer(Context context,
                                 PlatformServicesManager platformServicesManager,
                                 LauncherServiceProxy launcherServiceProxy,
                                 ShortcutUpdatesListenerWrapper shortcutUpdatesListenerWrapper,
                                 HomePagesHolder homePagesHolder) {
        mContext = context;
        mPlatformServicesManager = platformServicesManager;
        mLauncherServiceProxy = launcherServiceProxy;
        mShortcutUpdatesListenerWrapper = shortcutUpdatesListenerWrapper;
        mHomePagesHolder = homePagesHolder;
    }

    public void initComponents() {
        GLog.d(TAG, "initComponents()");
        ScreenDiagonal.init(mContext);
        LauncherExtServiceManager.getInstance().init(mPlatformServicesManager);
        mLauncherServiceProxy.init();
        UndoRemovePageActionManager.getInstance().init(mContext);
        ReorderPagesActionManager.getInstance().init(mContext);
        GLog.d(TAG, "initialize HomePageManager");
        mHomePagesManager.init(mContext, mLauncherServiceProxy, mShortcutUpdatesListenerWrapper,
                mHomePagesHolder);
        mVehiclePowerServiceManagerHelper.init(mContext);
    }
}
