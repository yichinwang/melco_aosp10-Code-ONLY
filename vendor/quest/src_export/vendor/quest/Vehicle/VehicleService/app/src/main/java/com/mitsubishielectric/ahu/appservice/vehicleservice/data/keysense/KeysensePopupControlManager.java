/**
 * @file KeysensePopupControlManager.java
 * @brief This class handles popup handling logic for keysense popup.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Gayathri V
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.keysense;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

public class KeysensePopupControlManager implements IKeysensePopupCallback {

    /**
     * Variable to hold instance of EpbPopupControlManager
     */
    private static KeysensePopupControlManager sKeySensePopupControlManager;

    /**
     * Variable to hold instance of LogUtility
     */
    private final LogUtility mLoggerInstance;

    /**
     * Default Constructor
     */
    private KeysensePopupControlManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        TraceLog.exitLog();
    }

    @Override
    public void onButtonSelected(int popupId, int buttonId, int receiptNo) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_ON_BUTTON_SELECTED,
                new Integer[]{buttonId, receiptNo, popupId});
        VsmServiceManager vsmServiceManager = VsmServiceManager.getInstance();
        switch (buttonId) {
            case VehicleServiceConstants.PopupButtonId.BUTTON_ID_OK:
                hidePopup(receiptNo);
                if (popupId == VehicleServiceConstants.PopUpId.CONFIRM_KEYSENSE_POPUP) {
                    vsmServiceManager.handleKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN);
                } else if (popupId == VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN) {
                    vsmServiceManager.notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETTINGS,
                        VsmServiceConstants.DEFAULT_VALUE);
                } else if (popupId == VehicleServiceConstants.PopUpId.POPUP_CONFIRM_PIN_SETUP) {
                    vsmServiceManager.handleKeySensePopup(VsmServiceInterfaceConstants.Kind.KEY_SENSE);
                } else {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_KEY_SENSE_POPUP_ID, popupId);
                }
                break;
            case VehicleServiceConstants.PopupButtonId.BUTTON_ID_CLOSE:
                if (popupId == VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN) {
                    vsmServiceManager.notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETTINGS,
                        VsmServiceConstants.DEFAULT_VALUE);
                }
                hidePopup(receiptNo);
                break;
            default:
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_EPB_INVALID_ACTION);
        }
    }


    /**
     * @brief Method to hide active popup
     * @param receiptNo Popup receipt number
     */
    private void hidePopup(int receiptNo) {
        try {
            boolean ret = PopupManager.getInstance().cancel(receiptNo, true);
            if (!ret && receiptNo == VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {

                PopupControlManager.getInstance().cancelActivePopup();
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId.POPUP_LISTENER_ERROR_STATUS,
                    e.getMessage());
            TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
        }
    }

    /**
     * @brief Method to get static instance of EpbPopupControlManager.
     * @return EpbPopupControlManager : Instance of EpbPopupControlManager.
     */
    public static KeysensePopupControlManager getInstance() {
        TraceLog.entryLog();
        if (sKeySensePopupControlManager == null) {
            synchronized (KeysensePopupControlManager.class) {
                sKeySensePopupControlManager = new KeysensePopupControlManager();
            }
        }
        TraceLog.exitLog();
        return sKeySensePopupControlManager;
    }
}