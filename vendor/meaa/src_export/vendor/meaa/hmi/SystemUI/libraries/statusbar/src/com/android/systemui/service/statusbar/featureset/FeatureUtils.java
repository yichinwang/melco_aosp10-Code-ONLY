/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.featureset;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.RemoteException;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class FeatureUtils {

    private static final String TAG = FeatureUtils.class.getSimpleName();

    private FeatureUtils() {
    }

    public static boolean isComfortAvailable(IFeatureSetService featureSetService) {
        GLog.i(TAG, "isComfortAvailable " + featureSetService);
        if (featureSetService == null) {
            return false;
        }

        boolean result = false;
        try {
            result = featureSetService.isAvailable(FeatureSet
                    .FEATURE_VEHICLE_COMFORT.getFeatureId());
            GLog.d(TAG, "isComfortAvailable() " + result);
        } catch (RemoteException e) {
            GLog.w(TAG, "Can't use feature set service");
        }
        return result;
    }

    public static boolean isNaviAvailable(IFeatureSetService featureSetService) {
        GLog.i(TAG, "isNaviAvailable " + featureSetService);
        if (featureSetService == null) {
            return false;
        }

        boolean result = false;
        try {
            result = featureSetService.isAvailable(FeatureSet
                    .FEATURE_NAVI_NAV.getFeatureId());
            GLog.d(TAG, "isNaviAvailable() " + result);
        } catch (RemoteException e) {
            GLog.w(TAG, "Can't use feature set service");
        }
        return result;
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

    public static boolean isAlexaAvailable(final Context context) {
        GLog.d(TAG, "isAlexaAvailable " + context);
        if (context == null) {
            return false;
        }

        boolean hasAlexa;
        final String alexaPackageName =
                context.getResources().getString(R.string.meaa_statusbar_shortcut_alexa);
        PackageManager pm = context.getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(alexaPackageName, PackageManager.GET_META_DATA);
            GLog.d(TAG, "isAlexaAvailable info=" + info.versionName);
            hasAlexa = true;
        } catch (PackageManager.NameNotFoundException e) {
            hasAlexa = false;
        }
        GLog.d(TAG, "isAlexaAvailable " + hasAlexa);
        return hasAlexa;
    }
}
