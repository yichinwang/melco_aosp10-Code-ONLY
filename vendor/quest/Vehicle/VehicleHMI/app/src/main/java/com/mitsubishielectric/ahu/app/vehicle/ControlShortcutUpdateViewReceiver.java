/**
 * @file       ControlShortcutUpdateViewReceiver.java
 * @brief      ComfortShortCutUpdateReceiver class receive an action to delete.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */

package com.mitsubishielectric.ahu.app.vehicle;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.shortcut.SharedPreferenceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlShortcutOption;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;

/**
 * @brief This is the receiver class for updating shortcuts.
 */
public class ControlShortcutUpdateViewReceiver extends BroadcastReceiver {

    /**
     * Instance fo the ControlShortcutUpdateViewReceiver.
     */
    private  static ControlShortcutUpdateViewReceiver sShortcutUpdateViewReceiver;


    private boolean mIsRegistered = false;

    /**
     * @brief Method to provide the current class instance.
     * @return Current class instance.
     */
    public static ControlShortcutUpdateViewReceiver getInstance() {
        synchronized (ControlShortcutUpdateViewReceiver.class) {
            if (sShortcutUpdateViewReceiver == null) {
                sShortcutUpdateViewReceiver = new ControlShortcutUpdateViewReceiver();
            }
        }
        return sShortcutUpdateViewReceiver;
    }


    /**
     * @brief register receiver
     * @param context - Context
     * @param filter - Intent Filter
     * @return see Context.registerReceiver(BroadcastReceiver,IntentFilter)
     */
    public Intent register(Context context, IntentFilter filter) {
        try {
            return !mIsRegistered
                    ? context.registerReceiver(this, filter)
                    : null;
        } finally {
            mIsRegistered = true;
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent != null && intent.getAction() != null && intent.getAction().equals(
                VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_VIEW)) {
            String action = intent.getStringExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_UPDATE_ACTION);
            int[] appWidgetIds = intent.getIntArrayExtra(VsmServiceInterfaceConstants.KEY_WIDGET_IDS);

            if (action.equals(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_ITEM)) {
                VehicleControlShortcutOption controlShortcutOption = intent.getParcelableExtra(
                        VsmServiceInterfaceConstants.ACTION_CONTROL_SHORTCUT_LIST_ITEM);
                if (controlShortcutOption != null) {
                    ControlShortCutProvider.getInstance().updateShortcutViewStatus(context, controlShortcutOption);
                } else {
                    ControlShortCutProvider.getInstance().updateShortcutViewStatus(context,
                            new SharedPreferenceManager(context).getSavedMap());
                }
            } else if (action.equals(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_ITEM_DISABLE)) {
                Log.d("CONTROLSHORTCUT",
                        "ControlShortcutUpdateViewReceiver -> Driver distraction popup triggered");
                ControlShortCutProvider.getInstance().updateShortcutOnDriverDistraction(context,
                        new SharedPreferenceManager(context).getSavedMap());
                sendActivityFinishBroadcast(context);
            } else if (action.equals(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_ITEM_ENABLE)) {
                Log.d("CONTROLSHORTCUT", "enable shortcut when speed decreased");
                ControlShortCutProvider.getInstance().updateShortcutOnDdChanges(context,
                        new SharedPreferenceManager(context).getSavedMap());
            } else {
                TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "else in action check");
            }

            ArrayList<VehicleControlShortcutOption> shortcutControlOptions = intent
                    .getParcelableArrayListExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_LIST);
            if (shortcutControlOptions != null) {
                Log.d("CONTROLSHORTCUT", "ControlshortcutUpadteReceiver:action - " + action
                        + " Shortcut list items size " + shortcutControlOptions.size());
                if (action.equals(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_LIST)) {
                    ControlShortCutProvider.getInstance().updateShortcutViews(context, appWidgetIds,
                            shortcutControlOptions);
                } else if (action.equals(VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE_STATUS)) {
                    ControlShortCutProvider.getInstance().updateShortcutEnableStatus(context,
                            shortcutControlOptions);
                } else {
                    TraceLog.log(VehicleHmiConstants.TAG, "Invalid shortcutControlOption");
                }
            }
        }

    }

    /**
     * @brief Method to send activity finish broadcast.
     * @param context context instance.
     */
    private void sendActivityFinishBroadcast(Context context) {
        Intent activityFinishIntent = new Intent();
        activityFinishIntent.setAction(VehicleHmiConstants.ACTION_ACTIVITY_FINISH);
        context.sendBroadcast(activityFinishIntent);
    }

}

