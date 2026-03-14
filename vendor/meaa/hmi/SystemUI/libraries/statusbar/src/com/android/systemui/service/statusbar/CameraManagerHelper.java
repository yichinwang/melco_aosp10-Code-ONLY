/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import com.android.systemui.R;
import com.android.systemui.service.statusbar.model.StatusBarShortcut;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

public final class CameraManagerHelper {


    private static final String TAG = CameraManagerHelper.class.getSimpleName();

    private static final int PRIORITY_TOP = FeatureSet.FEATURE_CAMERA_VEHICLE_CAMERAS.getFeatureId();
    private static final int PRIORITY_1ST = FeatureSet.FEATURE_CAMERA_SURROUND_VIEW_CAMERA.getFeatureId();
    private static final int PRIORITY_2ND = FeatureSet.FEATURE_CAMERA_BACKUPCAM.getFeatureId();

    private CameraManagerHelper() {
    }


    /**
     * Provides all shortcuts with Camera shortcut that filtered by priority
     * @param statusBarShortcutArrayList all available shortcuts
     * @return filtered shortcuts
     */
    public static ArrayList<StatusBarShortcut> filterShortcuts(ArrayList<StatusBarShortcut> statusBarShortcutArrayList) {

        final ArrayList<StatusBarShortcut> statusBarShortcutArrayListResult = new ArrayList<>();
        statusBarShortcutArrayListResult.addAll(statusBarShortcutArrayList);

        GLog.i(TAG, "filterShortcuts start  = " + statusBarShortcutArrayListResult.size());

        statusBarShortcutArrayListResult.
                forEach(statusBarShortcut -> GLog.i(TAG, "print result  = "
                        + statusBarShortcut.getPackageName()
                        + " feature " + statusBarShortcut.getFeatureId()));

        Optional<StatusBarShortcut> optional = statusBarShortcutArrayListResult.stream().
                filter(statusBarShortcut -> statusBarShortcut.getFeatureId() == PRIORITY_TOP).
                findFirst();

        if (!optional.isPresent()) {
            if (statusBarShortcutArrayListResult.stream().anyMatch(statusBarShortcut ->
                    statusBarShortcut.getFeatureId() == PRIORITY_1ST)) {
                statusBarShortcutArrayListResult.removeIf(statusBarShortcut ->
                        statusBarShortcut.getFeatureId() == PRIORITY_2ND);
            }
        } else {
            statusBarShortcutArrayListResult.removeIf(statusBarShortcut ->
                    (statusBarShortcut.getFeatureId() == PRIORITY_1ST
                            || statusBarShortcut.getFeatureId() == PRIORITY_2ND));
        }

        GLog.i(TAG, "filterShortcuts end  = " + statusBarShortcutArrayListResult.size());

        statusBarShortcutArrayListResult.
                forEach(statusBarShortcut -> GLog.i(TAG, "print result  = "
                        + statusBarShortcut.getPackageName()
                        + " feature " + statusBarShortcut.getFeatureId()));


        return statusBarShortcutArrayListResult;
    }

    public static boolean isCamerasShortcut(Context context, StatusBarShortcut statusBarShortcut) {
        if (statusBarShortcut == null) {
            return false;
        }
        String uniqueId = statusBarShortcut.getUniqueId();
        return isCamerasShortcut(context, uniqueId);
    }

    public static boolean isCamerasShortcut(Context context, final String uniqueId) {
        if (TextUtils.isEmpty(uniqueId)) {
            return false;
        }
        return uniqueId.equals(context
                .getString(R.string.meaa_statusbar_shortcut_cameras)) ||
                uniqueId.equals(context
                        .getString(R.string.meaa_statusbar_shortcut_vehicle_cameras));
    }

    /**
     * Provides alternative uniqueId if the configuration is changed
     * @param context
     * @param removedUniqueId uniqueId of removed shortcut
     * @return  alternative uniqueId
     */
    public static String getValidShortcutUniqueId(Context context, final String removedUniqueId) {
        if (removedUniqueId == null) {
            return null;
        }
        String result = null;
        if (removedUniqueId.equals(context
                .getString(R.string.meaa_statusbar_shortcut_cameras))) {
            result = context
                    .getString(R.string.meaa_statusbar_shortcut_vehicle_cameras);
        }

        if (removedUniqueId.equals(context
                .getString(R.string.meaa_statusbar_shortcut_vehicle_cameras))) {
            result = context
                    .getString(R.string.meaa_statusbar_shortcut_cameras);
        }

        return result;
    }

    public static Intent buildLaunchIntent(Context context, StatusBarShortcut statusBarShortcut) {
        GLog.d(TAG, "buildLaunchIntent for shortcut=" + statusBarShortcut);

        Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(
                statusBarShortcut.getPackageName());

        if (launchIntent != null &&
                statusBarShortcut.getExtra() != null) {
            final String extras = statusBarShortcut.getExtra().getKey();
            final int value = statusBarShortcut.getExtra().getIntValue();
            if (PRIORITY_TOP == statusBarShortcut.getFeatureId()) {
                //Vehicle tab
                launchIntent.putExtra(extras, true);
            } else {
                //Camera app
                if (value != -1 && value != 0) {
                    launchIntent.putExtra(extras, value);
                }
            }
        }
        GLog.d(TAG, "buildLaunchIntent launchIntent=" + launchIntent);
        return launchIntent;
    }

}
