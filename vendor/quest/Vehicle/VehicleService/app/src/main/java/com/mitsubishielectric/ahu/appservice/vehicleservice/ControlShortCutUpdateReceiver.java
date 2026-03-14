/**
 * @file ControlShortCutUpdateReceiver.java
 * @brief ControlShortCutUpdateReceiver is a Receiver class to
 *     perform different opeartions on shortcut created.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants.TAG;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.VehicleControlServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Arrays;

public class ControlShortCutUpdateReceiver extends BroadcastReceiver {

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);


    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent != null && intent.getAction() != null && intent.getAction().equals(
            VsmServiceInterfaceConstants.ACTION_SHORTCUT_UPDATE)) {

            if (intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION, -1)
                == VsmServiceInterfaceConstants.ShortcutAction.DELETE
                || intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION, -1)
                    == VsmServiceInterfaceConstants.ShortcutAction.UPDATE) {
                int[] appWidgetIds = intent.getIntArrayExtra(VsmServiceInterfaceConstants.KEY_WIDGET_IDS);
                if (appWidgetIds.length > 0) {
                    TraceLog.log(TAG, "deleted Id" + Arrays.toString(appWidgetIds));
                    if (intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION, -1)
                        == VsmServiceInterfaceConstants.ShortcutAction.DELETE) {
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_SHORTCUT_DELETE);
                        VehicleControlServiceManager.getInstance().deleteShortCut(appWidgetIds);
                    } else if (intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION, -1)
                        == VsmServiceInterfaceConstants.ShortcutAction.UPDATE) {
                        TraceLog.log(Log.WARN, "ShortcutUpdateReceiver:", "Update Action");
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_CONTROLS_SERVICE_SHORTCUT_UPDATE);
                        int controlId = intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_CONTROL_ID,
                            INVALID_INT_VALUE);
                        if (controlId != INVALID_INT_VALUE) {
                            VehicleControlServiceManager.getInstance().updateControlWidgetId(
                                appWidgetIds[0], controlId);
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "Type not handled ");
                    }
                }
            }
            if (intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_ACTION, -1)
                == VsmServiceInterfaceConstants.ShortcutAction.CLICK_ON_UPDATE) {
                int controlId = intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_CONTROL_ID,
                    VehicleServiceConstants.INVALID_RECEIPT_NUMBER);
                int controlShortcutId = intent.getIntExtra(VsmServiceInterfaceConstants.KEY_SHORTCUT_WIDGET_ID,
                    VehicleServiceConstants.INVALID_RECEIPT_NUMBER);
                TraceLog.log(Log.WARN, "ControlShortcutUpdateReceiver:", "Control Id:" + controlId + "shortcut Id:"
                    + controlShortcutId);
                if (controlId != INVALID_INT_VALUE) {
                    //VehicleControlServiceManager.getInstance().updateShortcutItemStatus(controlId);
                }

            }

        }

    }

}

