/**
 * @file        PopupReceiver.java
 * @brief       This class receives broadcast from popup service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Abhilash
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief This class receives broadcast from popup service.
 */
public class PopupReceiver extends BroadcastReceiver {

    /**
     * SystemSettingService log tag
     */
    private static final String TAG = SystemSettingServiceConstant.TAG;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private final PopupControlManager mPopupControlManager = PopupControlManager.getInstance();

    /**
     * Variable contains false value.
     */
    private boolean mReturnConstant = false;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLoggerInstance;

    /**
     * @brief Default constructor
     */
    public PopupReceiver() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
    }

    /**
     * @brief This method is called when any of the intent is triggered.
     * @param context : Context instance.
     * @param intent : Intent instance.
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null) {
            String buttonType = intent.getExtras()
                    .getString(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY);
            int popUpId = intent.getExtras().getInt("popUpId");
            int receiptNumber = mPopupControlManager.getmReceiptNumber(popUpId);
            TraceLog.log(Log.INFO, "SSS", "onReceive buttonType : " + buttonType
                    + " popUpId : " + popUpId + "receiptNumber : " + receiptNumber);
            synchronized (this) {
                mLoggerInstance.info(SystemSettingServiceLogId.POPUP_LISTENER_RECEIVE, "buttonType : " + buttonType
                        + " popUpId : " + popUpId + "receiptNumber : " + receiptNumber);
                if (intent.getAction() != null && intent.getAction().equals(Intent.ACTION_SEND)) {
                    try {
                        if (receiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                            PopupManager.getInstance().cancel(receiptNumber, true);
                            SystemSettingManager.getInstance().handleBroadcastEvent(intent);
                        } else {
                            mLoggerInstance.info(SystemSettingServiceLogId.POPUP_LISTENER_RECEIVE,
                                    "INVALID receipt number cancelling Active popup");
                            PopupControlManager.getInstance().cancelActivePopup();
                        }
                    } catch (RemoteException e) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_LISTENER_ERROR_STATUS,
                                e.getMessage());
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Intent is null");
        }
    }
}
