/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.lib.commonappdrawer.intents;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;

import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.ACTION_CLICK_ON_APP_MANAGER_DISABLED;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.ACTION_CLICK_ON_OTA_DISABLED;

/**
 * Created by Maksym Moroz (maksym.s.moroz@globallogic.com
 */

public abstract class AppIntentBuilder {

    private static final String TAG = AppIntentBuilder.class.getSimpleName();

    public static final String IS_SEND_BROADCAST = "_is_broadcast_intent_";
    public static final String APP_LABEL = "_app_label_";
    private static final ComponentName SHORTCUT_PROVIDER_COMPONENT_NAME =
            new ComponentName("com.mitsubishielectric.ahu.app.appdrawerservice",
                    "com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutProvider");
    public static final String KEY_ERROR_CODE = "_app_drawer_error_key";

    protected abstract Intent createIntent(Context context);

    public final Intent createCommonIntent(R1LApplication application, Context context) {
        Intent intent;
        int appManagerErrorCode = application.getAppManagerErrorCode();
        if (application.isEnabled() && application.isDisabledByOta()) {
            GLog.d(TAG, "createCommonIntent: isDisabledByOta");
            intent = createActionIntent(ACTION_CLICK_ON_OTA_DISABLED, application.getLabel());
        } else if (application.isEnabled() && application.isDisabledByAppManager()
                && appManagerErrorCode != DisabledAppsPopupManager.AppCode.AVAILABLE.mAppCode) {
            GLog.d(TAG, "createCommonIntent: isDisabledByAppManager");
            intent = createAppManagerIntent(appManagerErrorCode, application.getLabel());
        } else if (application.isDisabledByTBM()) {
            GLog.d(TAG, "createCommonIntent: isDisabledByTBM");
            intent = createTBMIntent(application.getTBMEnableCode(), application.getLabel());
        } else if (application.isDisabledByAntiTheft()) {
            GLog.d(TAG, "createCommonIntent: isDisabledByAntiTheft");
            intent = createAntiTheftIntent(application.getLabel());
        } else if (!application.isEnabled()) {
            GLog.d(TAG, "createCommonIntent: createDisableIntent");
            intent = createDisableIntent(application.getLabel());
        } else if (!application.isAvailable()) {
            GLog.d(TAG, "createCommonIntent: createUnavailableIntent");
            intent = createUnavailableIntent(application.getLabel());
        } else {
            GLog.d(TAG, "createCommonIntent: intent");
            intent = createIntent(context);
        }
        return intent;
    }

    /**
     * This method call when click item is unavailable,
     * For example when CP shortcut is add to launcher, but than phone is disconnected.
     *
     * @return launch intent
     */
    protected Intent createUnavailableIntent(String label) {
        return createActionIntent(Constants.ACTION_PLAY_REJECTION_TONE, label);
    }

    /**
     * This method call when item is disabled,
     * For example in AA is disabled, but display on app drawer list
     *
     * @return launch intent
     */
    protected Intent createDisableIntent(String label) {
        return createActionIntent(Constants.ACTION_PLAY_REJECTION_TONE, label);
    }

    protected Intent createTBMIntent(int tbmEnableCode, String label) {
        Intent broadcastIntent = TBMAppsStatusHelper.getBroadcastIntent(tbmEnableCode);
        broadcastIntent.putExtra(IS_SEND_BROADCAST, true);
        broadcastIntent.putExtra(APP_LABEL, label);
        return broadcastIntent;
    }

    protected Intent createAntiTheftIntent(String label) {
        return createActionIntent(Constants.ACTION_PLAY_REJECTION_TONE, label);
    }

    protected Intent createAppManagerIntent(int appManagerErrorCode, String label) {
        Intent intent;
        if (appManagerErrorCode == DisabledAppsPopupManager.AppCode.TBM_UPDATE.mAppCode) {
            intent = new Intent(Constants.TBM_FOTA_GREY_OUT_CLICK_ACTION);
        } else {
            intent = new Intent(ACTION_CLICK_ON_APP_MANAGER_DISABLED);
            intent.putExtra(KEY_ERROR_CODE, appManagerErrorCode);
        }
        intent.putExtra(IS_SEND_BROADCAST, true);
        intent.putExtra(APP_LABEL, label);
        return intent;
    }

    private Intent createActionIntent(String action, String label) {
        Intent intent = new Intent(action);
        intent.putExtra(IS_SEND_BROADCAST, true);
        intent.putExtra(APP_LABEL, label);
        return intent;
    }

    public final PendingIntent buildPendingIntent(Context context, R1LApplication application,
                                                  Intent intentForApp) {
        int requestCode = application.getPackageName().hashCode();
        PendingIntent pendingIntent = null;

        if (intentForApp.getBooleanExtra(IS_SEND_BROADCAST, false)) {
            pendingIntent = PendingIntent.getBroadcast(context,
                    requestCode, intentForApp, PendingIntent.FLAG_UPDATE_CURRENT);
        } else if (intentForApp.resolveActivity(context.getPackageManager()) != null) {
            pendingIntent = PendingIntent.getActivity(context,
                    requestCode, intentForApp, PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            //no-op
        }
        return pendingIntent;
    }

    protected Intent createShortcutProviderIntent(String action, String label) {
        Intent intent = new Intent();
        intent.setComponent(SHORTCUT_PROVIDER_COMPONENT_NAME);
        intent.setAction(action);
        intent.putExtra(IS_SEND_BROADCAST, true);
        intent.putExtra(APP_LABEL, label);
        return intent;
    }
}
