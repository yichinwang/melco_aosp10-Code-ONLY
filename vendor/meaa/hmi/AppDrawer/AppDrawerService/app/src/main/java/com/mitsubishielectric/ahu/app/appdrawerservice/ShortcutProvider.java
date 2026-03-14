/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;

import java.util.Arrays;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class ShortcutProvider extends AppWidgetProvider {
    private static final String TAG = ShortcutProvider.class.getSimpleName();

    @Override
    public void onDeleted(Context context, int[] shortcutIds) {
        super.onDeleted(context, shortcutIds);
        GLog.d(TAG, "onDeleted() shortcut ids = " + Arrays.toString(shortcutIds));
        ShortcutUpdateHandler.getInstance().deleteShortcuts(shortcutIds);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] shortcutIds) {
        super.onUpdate(context, appWidgetManager, shortcutIds);
        GLog.d(TAG, "onUpdate() shortcut ids = " + Arrays.toString(shortcutIds));
        ShortcutUpdateHandler.getInstance().updateShortcuts(shortcutIds);
        ShortcutUpdateHandler.getInstance().directlyAddShortcut(shortcutIds);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int shortcutId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, shortcutId, newOptions);
        GLog.d(TAG, "onAppWidgetOptionsChanged() shortcut id = " + shortcutId);
        Bundle bundle = new Bundle(appWidgetManager.getAppWidgetOptions(shortcutId));
        boolean isExternalUpdate = bundle.getBoolean(ShortcutCommon.EXTRA_SHORTCUT_EXTERNAL_UPDATE);
        if (isExternalUpdate) {
            ShortcutUpdateHandler.getInstance().updateShortcuts(shortcutId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        Intent intentToSend = null;
        if (ShortcutProjectionHelper.ACTION_AA.equals(intent.getAction())) {
            intentToSend = new Intent();
            intentToSend.setAction(Constants.PHONE_ACTION);
            intentToSend.putExtra(Constants.BUNDLE_PROJECTION_PROFILE_TYPE, Constants.ProjectionLaunchAction.AA_SHORTCUT);
            AudioManager.getInstance().playRejectionTone(TAG);
        }
        if (ShortcutProjectionHelper.ACTION_CP.equals(intent.getAction())) {
            intentToSend = new Intent();
            intentToSend.setAction(Constants.PHONE_ACTION);
            intentToSend.putExtra(Constants.BUNDLE_PROJECTION_PROFILE_TYPE, Constants.ProjectionLaunchAction.CP_SHORTCUT);
            AudioManager.getInstance().playRejectionTone(TAG);
        }

        if (intentToSend != null) {
            GLog.d(TAG, "send intent with action=" + intentToSend.getAction());
            context.sendBroadcast(intentToSend, Constants.PHONE_PERMISSION);
        }
    }
}