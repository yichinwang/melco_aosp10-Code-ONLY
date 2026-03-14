/**
 * @file PopupReceiver.java
 * @brief This class receives the broadcast from the popup service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.app.antitheft.data.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief PopupReceiver class receives the broadcast from the popup service.
 */
public class PopupReceiver extends BroadcastReceiver {

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Constructor to initialize the instance
     */
    public PopupReceiver() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals(Intent.ACTION_SEND)) {

            int receiptNumber = PopupManager.getInstance().getReceiptNumber(intent);
            mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPRECEIVER_INSIDE_POPUP_LISTNER,
                    "inside the pop up listner receiver & receiptNumber : " + receiptNumber);

            try {
                boolean isCancelled = PopupManager.getInstance().cancel(receiptNumber, true);

                if (!isCancelled) {
                    isCancelled = PopupManager.getInstance().cancel(PopupControlManager.getInstance()
                            .getReceiptNumber(), true);
                    mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPRECEIVER_INSIDE_POPUP_LISTNER,
                            "inside the pop up listner receiver & cancel status :" + isCancelled);

                }

            } catch (RemoteException e) {
                mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_POPUPRECEIVER_POPUP_CANCEL_FAILED);
                TraceLog.exceptionLog("Popup cancel failed", e);
            }
        }
    }
}
