/**
 * @file        ShortcutProvider.java
 * @brief       Reciever Class used to retrieve shortcut updations from platform
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      SAJI S A
 */

package com.mitsubishielectric.ahu.app.phone;

import static com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.EXTRA_EXTERNAL_UPDATE;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief Reciever Class used to retrieve shortcut updations from platform
 */
public class ShortcutProvider extends AppWidgetProvider {

    /**
     * Instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);



    /**
     * Constructor of ShortcutProvider.
     */
    public ShortcutProvider() {
        super();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }


    /**
     * @brief method will trigger while shortcut related actions occured
     * @param context : The Context in which the receiver is running.
     * @param intent : The Intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        TraceLog.entryLog();
        String action = intent.getAction();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "ShortcutProvider action recieved : " + action);
        sLogUtility.info(PhoneHmiLogIds.SHORTCUT_PROVIDER_RECIEVED_ACTION, action);
        if (PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CLICKED.equals(action)) {
            PhoneShortcutManager.getInstance().shortCutClicked(context, intent);
        } else if (PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CLICKED_NO_PHONE_CONNECTED.equals(action)) {
            PhoneShortcutManager.getInstance().showAlertPopup(context, intent);
        } else if (PhoneHmiConstants.ShortcutActions.ACTION_WIDGET_CURRENT_PHONE_NOT_CONNECTED.equals(action)) {
            PhoneShortcutManager.getInstance().shortcutRejectToneAction();
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    " Shortcut action not recieved ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method will trigger while there is a need to update shortcut views
     * @param context : The Context in which the receiver is running.
     * @param appWidgetManager : AppWidgetManager instance
     * @param appWidgetIds : The appWidgetIds for which an update is needed.
     */
    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "appWidgetIds update : " + Arrays.toString(appWidgetIds));
        sLogUtility.info(PhoneHmiLogIds.WIDGET_IDS, Arrays.toString(appWidgetIds));
        PhoneShortcutManager.getInstance().updateShortCuts(appWidgetIds);
        TraceLog.exitLog();
    }

    /**
     * @brief method will trigger while shortcuts need to delete
     * @param context : The Context in which the receiver is running.
     * @param appWidgetIds : The appWidgetIds for which need to delete
     */
    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        TraceLog.entryLog();
        super.onDeleted(context, appWidgetIds);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "appWidgetIds delete : " + Arrays.toString(appWidgetIds));
        sLogUtility.info(PhoneHmiLogIds.DELETED_WIDGET_IDS, Arrays.toString(appWidgetIds));
        PhoneShortcutManager.getInstance().deleteShortCuts(appWidgetIds);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform edit mode shortcut updates.
     * @param context : context.
     * @param appWidgetManager : appwidget manager.
     * @param appWidgetId : appwidgetId.
     * @param newOptions : bundle options.
     */
    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager,
                                          int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        TraceLog.entryLog();
        Bundle bundle = appWidgetManager.getAppWidgetOptions(appWidgetId);
        boolean isExternalUpdate = bundle.getBoolean(EXTRA_EXTERNAL_UPDATE);
        sLogUtility.info(PhoneHmiLogIds.PHONE_SHORTCUT_PROVIDER_IMPL_WIDGET_OPTIONS_CHANGED,
                appWidgetId + " " + isExternalUpdate);
        if (isExternalUpdate) {
            PhoneShortcutManager.getInstance().onAppWidgetOptionsChanged(new int[]{appWidgetId});
        }
        TraceLog.exitLog();
    }
}