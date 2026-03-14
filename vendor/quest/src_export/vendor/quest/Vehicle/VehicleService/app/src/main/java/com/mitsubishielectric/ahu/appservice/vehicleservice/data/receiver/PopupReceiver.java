/**
 * @file PopupReceiver.java
 * @brief This class receives broadcast from popup service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INTENT_EXTRA_POPUP_FALLBACK_ID_KEY;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INTENT_EXTRA_POPUP_ID_KEY;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpEventHandler;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.epb.EpbPopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.keysense.KeysensePopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class receives broadcast from popup service.
 */
public class PopupReceiver extends BroadcastReceiver {

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of EpbPopupControlmanager.
     */
    private EpbPopupControlManager mEpbPopupControlManager;

    /**
     * Variable contains reference of KeySensePopupControlManager.
     */
    private KeysensePopupControlManager mKeySensePopupControlManager;

    /**
     * @param context : Context instance.
     * @param intent  : Intent instance.
     * @brief This metod is called when any of the intent is triggered.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

        mEpbPopupControlManager = EpbPopupControlManager.getInstance();
        mKeySensePopupControlManager = KeysensePopupControlManager.getInstance();
        int popupId = intent.getIntExtra(INTENT_EXTRA_POPUP_ID_KEY, VehicleServiceConstants.PopUpId.INVALID);
        int buttonId = VehicleServiceConstants.PopupButtonId.BUTTON_ID_INVALID;

        String action = intent.getAction();
        if (action != null) {
            switch (action) {
                case ClimatePopUpConstant.PopUpIntentDetails.CLIMATE_ACTION:
                    ClimatePopUpEventHandler popUpEventHandler = ClimatePopUpEventHandler.getInstance();
                    if (popUpEventHandler != null) {
                        popUpEventHandler.handleActionData(intent);
                    }
                    break;

                case VehicleServiceConstants.PopupAction.BUTTON1_ACTION:
                    int popupFallbackStatusButton1 = intent.getIntExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY,
                        VehicleServiceConstants.PopUpId.INVALID);
                    buttonId = VehicleServiceConstants.PopupButtonId.BUTTON_ID_OK;
                    mEpbPopupControlManager.onButtonSelected(popupId, buttonId,
                        PopupManager.getInstance().getReceiptNumber(intent), popupFallbackStatusButton1);
                    break;

                case VehicleServiceConstants.PopupAction.BUTTON2_ACTION:
                    int popupFallbackStatusButton2 = intent.getIntExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY,
                        VehicleServiceConstants.PopUpId.INVALID);
                    buttonId = VehicleServiceConstants.PopupButtonId.BUTTON_ID_NO;
                    mEpbPopupControlManager.onButtonSelected(popupId, buttonId,
                        PopupManager.getInstance().getReceiptNumber(intent), popupFallbackStatusButton2);
                    break;

                case VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION:
                    int popupFallbackStatusClose = intent.getIntExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY,
                        VehicleServiceConstants.PopUpId.INVALID);
                    buttonId = VehicleServiceConstants.PopupButtonId.BUTTON_ID_CLOSE;
                    mEpbPopupControlManager.onButtonSelected(popupId, buttonId,
                        PopupManager.getInstance().getReceiptNumber(intent), popupFallbackStatusClose);
                    break;

                case VehicleServiceConstants.ACTION_KEYSENSE:
                    buttonId = intent.getIntExtra(VehicleServiceConstants.BUTTON_ACTION,
                        VehicleServiceConstants.PopupButtonId.BUTTON_ID_INVALID);
                    mKeySensePopupControlManager.onButtonSelected(popupId,
                        buttonId,
                        PopupManager.getInstance().getReceiptNumber(intent));
                    break;

                case Intent.ACTION_SEND:
                    mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
                    mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_POPUP_SERVICE_LISTENER);
                    int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
                    try {
                        boolean ret = PopupManager.getInstance().cancel(receiptNumber, true);
                        if (ret == false && receiptNumber == VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                            PopupControlManager.getInstance().cancelActivePopup();
                        }
                    } catch (RemoteException e) {
                        mLoggerInstance.warn(VehicleServiceLogId.POPUP_LISTENER_ERROR_STATUS,
                            e.getMessage());
                        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "Popup cancel failed: " + e.getMessage());
                        TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                    }
                    break;

                default:
                    mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "inside the pop up listner receiver");
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_POPUP_RECEIVER_ACTION_NULL);
        }
    }
}
