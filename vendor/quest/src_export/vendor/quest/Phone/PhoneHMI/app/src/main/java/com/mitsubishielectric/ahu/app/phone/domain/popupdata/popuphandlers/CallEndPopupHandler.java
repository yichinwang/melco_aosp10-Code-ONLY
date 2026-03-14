/**
 * @file      CallEndPopupHandler.java
 * @brief     Closes TransferAndStartProjectionPopupHandler when call ends
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Joshua Gomez
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/**
 * Closes TransferAndStartProjectionPopupHandler when call ends
 */
public class CallEndPopupHandler {
    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility
            .PONE_HMI_FUNCTION_ID);

    /**
     * @brief Constructor of {@link CallEndPopupHandler}
     */
    public CallEndPopupHandler() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Checks and cancels all active call transfer popups
     */
    public void checkCallTransferPopups() {
        TraceLog.entryLog();
        HashMap<Integer, TransferAndStartProjectionPopupHandler> receiptInstanceMap
                = TransferAndStartProjectionPopupHandler.getReceiptInstanceMap();
        Set<Integer> receiptList = receiptInstanceMap.keySet();
        if (!receiptList.isEmpty()) {
            Iterator iterator = receiptList.iterator();
            Integer receipt = (Integer) iterator.next();
            if (receipt != null) {

                //fix for CACDF-44050
                TransferAndStartProjectionPopupHandler transferAndStartProjectionPopupHandler
                        = receiptInstanceMap.get(receipt);
                transferAndStartProjectionPopupHandler.cancelPopupAndStartProjection(receipt);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.PHONE_CALL_END_POPUP_HANDLER_RECEIPT_NULL);
            }
        }

        TraceLog.exitLog();
    }
}
