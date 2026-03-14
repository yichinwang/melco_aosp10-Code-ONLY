/**
 * @file       ComfortShortCutUpdateReceiver.java
 * @brief      ComfortShortCutUpdateReceiver class receive an action to delete.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortShortcutEventHandler;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

public class ComfortShortCutUpdateReceiver extends BroadcastReceiver {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    /**
     * Instance of Handler
     */
    private Handler mHandler = new Handler();



    /**
     * @brief This method is called when the BroadcastReceiver is receiving an Intent broadcast.
     * @param context The Context in which the receiver is running.
     * @param intent The Intent being received.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null && intent.getAction() != null && intent.getAction().equals(
                ComfortSeatInterfaceConstants.ACTION_SHORTCUT_UPDATE)) {

            int updateAction = intent.getIntExtra(ComfortSeatInterfaceConstants.KEY_SHORTCUT_ACTION,
                    ComfortSeatInterfaceConstants.INVALID_VALUE);

            if (updateAction == ComfortSeatInterfaceConstants.ShortcutAction.DELETE
                    || updateAction == ComfortSeatInterfaceConstants.ShortcutAction.UPDATE) {

                int[] appWidgetIds = intent.getIntArrayExtra(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS);
                if (appWidgetIds.length > 0) {
                    TraceLog.log(Log.INFO, "Deleted widget id = ", "deleted Id"
                            + Arrays.toString(appWidgetIds));
                    if (updateAction == ComfortSeatInterfaceConstants.ShortcutAction.DELETE) {
                        mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_DELETE);
                        ComfortSeatServiceManager.getInstance().deleteComfortShortCut(appWidgetIds);
                    } else {

                        int comfortId = intent.getIntExtra(ComfortSeatInterfaceConstants.KEY_COMFORT_ID,
                                -1);
                        if (comfortId != ComfortSeatInterfaceConstants.INVALID_VALUE) {
                            mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_SERVICE_SHORTCUT_UPDATE);
                            ComfortSeatServiceManager.getInstance().updateShortcutWidgetId(comfortId, appWidgetIds[0]);
                        }
                    }
                }

            } else if (updateAction == ComfortSeatInterfaceConstants.ShortcutAction.CLICK) {
                AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

                int comfortId = intent.getIntExtra(ComfortSeatInterfaceConstants.SHORTCUT_FEATURE_ID,
                        ComfortSeatInterfaceConstants.INVALID_VALUE);
                int comfortShortcutId = intent.getIntExtra(ComfortSeatInterfaceConstants.SHORTCUT_WIDGET_ID,
                        ComfortSeatInterfaceConstants.INVALID_VALUE);
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "pressed" + comfortId);
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        "comfortShortcutId : " + comfortShortcutId);
                boolean seatWorkingStatus = ComfortSeatServiceManager.getInstance().getComfortSeatWorkingCondition();
                mLoggerInstance.info(ComfortSeatServiceLogId.COMFORT_SEAT_WORKING_CONDITION, seatWorkingStatus);
                if (seatWorkingStatus) {
                    audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    ComfortShortcutEventHandler.getInstance().handleComfortShortCutClick(comfortId);
                } else {
                    audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }

            } else if (updateAction == ComfortSeatInterfaceConstants.ShortcutAction.LIST_REQUEST) {
                int[] appWidgetIds = intent.getIntArrayExtra(ComfortSeatInterfaceConstants.KEY_WIDGET_IDS);
                ComfortSeatServiceManager.getInstance().updateAppWidgetIds(appWidgetIds);
                ComfortSeatServiceManager.getInstance().updateInitialListToHmi();
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        " Comfort Shortcut Receiver get whole list from service");
            } else {
                TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                        " Comfort Shortcut Receiver Invalid Action ");
            }
        }
    }


}
