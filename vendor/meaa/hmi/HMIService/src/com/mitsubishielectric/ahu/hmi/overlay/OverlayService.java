/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.overlay;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.om.IOverlayManager;
import android.content.om.OverlayInfo;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.UserHandle;
import android.app.ActivityManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class OverlayService extends Service {
    private static final String TAG = OverlayService.class.getSimpleName();

    private final ThemeManagerService mThemeManagerService = new ThemeManagerService();
    private final IOverlayManager mOverlayManager = IOverlayManager.Stub.
            asInterface(ServiceManager.getService(Context.OVERLAY_SERVICE));

    @Override
    public IBinder onBind(Intent intent) {
        return mThemeManagerService;
    }

    private class ThemeManagerService extends IMeaaThemeManagerService.Stub {

        @Override
        public void enableTheme(String themePackageName, int userId) {
            try {
                userId = handleIncomingUser(userId);
                GLog.d(TAG, "enableTheme " + themePackageName + "; userId = " + userId);
                mOverlayManager.setEnabled(themePackageName, true, userId);
                if (userId != UserHandle.USER_SYSTEM) {
                    mOverlayManager.setEnabled(themePackageName, true, UserHandle.USER_SYSTEM);
                }
            } catch (RemoteException e) {
                GLog.d(TAG, "error to enable " + themePackageName, e);
            }
        }

        @Override
        public void enableThemeExclusive(String themePackageName, int userId) {
            try {
                userId = handleIncomingUser(userId);
                GLog.d(TAG, "enableThemeExclusive " + themePackageName + "; userId = " + userId);
                mOverlayManager.setEnabledExclusive(themePackageName, true, userId);
                if (userId != UserHandle.USER_SYSTEM) {
                    mOverlayManager.setEnabledExclusive(themePackageName, true, UserHandle.USER_SYSTEM);
                }
            } catch (RemoteException e) {
                GLog.d(TAG, "error to enable " + themePackageName, e);
            }
        }

        @Override
        public void disableTheme(String themePackageName, int userId) {
            try {
                userId = handleIncomingUser(userId);
                GLog.d(TAG, "disableTheme " + themePackageName + "; userId = " + userId);
                mOverlayManager.setEnabled(themePackageName, false, userId);
                if (userId != UserHandle.USER_SYSTEM) {
                    mOverlayManager.setEnabled(themePackageName, false, UserHandle.USER_SYSTEM);
                }
            } catch (RemoteException e) {
                GLog.d(TAG, "error to disable " + themePackageName, e);
            }
        }

        @Override
        public void setThemePriority(String themePackageName, String themeParentPackageName, int userId) {
            try {
                userId = handleIncomingUser(userId);
                GLog.d(TAG, "setThemePriority " + themePackageName +
                        "; parentPackage = " + themeParentPackageName + "; userId = " + userId);
                mOverlayManager.setPriority(themePackageName, themeParentPackageName, userId);
                if (userId != UserHandle.USER_SYSTEM) {
                    mOverlayManager.setPriority(themePackageName, themeParentPackageName, UserHandle.USER_SYSTEM);
                }
            } catch (RemoteException e) {
                GLog.d(TAG, "error to setPriority package " + themePackageName + " parentPackageName " +
                        themeParentPackageName, e);
            }
        }

        @Override
        public List<String> getActiveThemes(String targetPackage, int userId) {
            final List<String> activeThemes = new ArrayList<>();
            GLog.d(TAG, "getActiveThemes " + targetPackage + "; userId = " + userId);
            final List<OverlayInfo> overlayInfos = getOverlayInfosForTarget(targetPackage,
                    handleIncomingUser(userId));
            for (OverlayInfo overlayInfo : overlayInfos) {
                if (overlayInfo.isEnabled()) {
                    activeThemes.add(overlayInfo.packageName);
                }
            }
            return activeThemes;
        }

        @Override
        public List<String> getAllThemesInSystem(String targetPackage, int userId) {
            final List<String> result = new ArrayList<>();
            GLog.d(TAG, "getAllThemesInSystem " + targetPackage + "; userId = " + userId);
            final List<OverlayInfo> overlayInfos = getOverlayInfosForTarget(targetPackage,
                    handleIncomingUser(userId));

            for (OverlayInfo overlayInfo : overlayInfos) {
                result.add(overlayInfo.packageName);
            }

            return result;
        }

        private List<OverlayInfo> getOverlayInfosForTarget(String targetPackage, int userId) {
            final List<OverlayInfo> overlayInfos = new ArrayList<>();
            try {
                final List<OverlayInfo> overlayInfosForTarget = mOverlayManager
                        .getOverlayInfosForTarget(targetPackage, handleIncomingUser(userId));

                GLog.d(TAG, "getOverlayInfosForTarget: " + targetPackage +
                        "; userId = " + userId + "; overlays number = "
                        + overlayInfosForTarget.size());

                if (overlayInfosForTarget != null) {
                    overlayInfosForTarget.forEach(overlayInfo -> {
                        GLog.d(TAG, "getOverlayInfosForTarget: " + overlayInfo);
                    });
                    overlayInfos.addAll(overlayInfosForTarget);
                }
            } catch (RemoteException e) {
                GLog.d(TAG, "error to getOverlayInfosForTarget " + targetPackage, e);
            }

            return overlayInfos;
        }
    }

    private int handleIncomingUser(int userId) {
        return userId == UserHandle.USER_CURRENT ? ActivityManager.getCurrentUser() : userId;
    }
}
