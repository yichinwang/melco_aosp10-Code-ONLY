/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.notification.MeaaNotificationManager;
import com.android.systemui.service.statusbar.statusbarwindows.contextualtheme.ContextualThemeAnimationManager;
import com.android.systemui.service.statusbar.statusbarwindows.startupanimation.StartupAnimationManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

/**
 * Created by Stepan Tarasenko stepan.tarasenko@globallogic.com.
 */
public final class VehiclePowerServiceManagerHelper {

    public static final String LOG_TAG = VehiclePowerServiceManagerHelper.class.getSimpleName();
    private static final String VPS_TAG = VehiclePowerServiceManagerHelper.class.getCanonicalName();
    private static PlatformServicesManager.ServiceStateChangedCallback mVPMCallback;

    public static void init(Context context) {
        SysUiServiceProvider.getComponent(
                context, PlatformServicesManager.class).subscribeVPMService(mVPMCallback
                = binder -> {
            if (binder == null) {
                return;
            }
            VehiclePowerServiceManager.setBinder(binder);
            try {
                VehiclePowerServiceManager.getInstance().subscribeApp(new IVehiclePowerServiceListener.Stub() {
                    @Override
                    public void onAppStart() throws RemoteException {
                        GLog.d(LOG_TAG, "IVehiclePowerServiceListener onAppStart()");
                        try {
                            VehiclePowerServiceManager.getInstance()
                                    .startComplete(VPS_TAG);
                        } catch (RemoteException e) {
                            GLog.w(LOG_TAG, "startComplete() failed");
                        }
                    }

                    @Override
                    public void onAppRestart() throws RemoteException {
                        GLog.d(LOG_TAG, "IVehiclePowerServiceListener onAppRestart()");
                        try {
                            VehiclePowerServiceManager.getInstance()
                                    .restartCompleteApp(VPS_TAG);
                        } catch (RemoteException e) {
                            GLog.w(LOG_TAG, "restartCompleteApp() failed");
                        }
                    }

                    @Override
                    public void onAppStop() throws RemoteException {
                        GLog.d(LOG_TAG, "IVehiclePowerServiceListener onAppStop()");
                        new Handler(Looper.getMainLooper()).post(() -> {
                            MeaaNotificationManager.getInstance().removeUserNotifications();
                            StartupAnimationManager.getInstance().prepareSync();
                            ContextualThemeAnimationManager.getInstance().prepareSync();
                            try {
                                if (VehiclePowerServiceManager.getInstance() != null) {
                                    VehiclePowerServiceManager.getInstance()
                                            .stopCompleteApp(VPS_TAG);
                                } else {
                                    GLog.w(LOG_TAG, "Cannot perform" +
                                            " stopProcessingComplete()," +
                                            " VehiclePowerServiceManager == null");
                                }
                                GLog.d(LOG_TAG, "stopProcessingComplete()");
                            } catch (RemoteException e) {
                                GLog.w(LOG_TAG, "stopProcessingComplete() failed");
                            }
                        });
                    }

                    @Override
                    public void onAppResume() throws RemoteException {
                        GLog.d(LOG_TAG, "IVehiclePowerServiceListener onAppResume()");
                        try {
                            VehiclePowerServiceManager.getInstance()
                                    .resumeCompleteApp(VPS_TAG);
                        } catch (RemoteException e) {
                            GLog.w(LOG_TAG, "resumeCompleteApp() failed");
                        }
                    }
                }, VPS_TAG);
            } catch (RemoteException e) {
                GLog.w(LOG_TAG, "Request to VPM failed");
            }
        });
    }

    public static void tearDown(Context context) {
        if (mVPMCallback != null) {
            SysUiServiceProvider.getComponent(
                    context, PlatformServicesManager.class).unsubscribe(mVPMCallback);
        }
    }
}