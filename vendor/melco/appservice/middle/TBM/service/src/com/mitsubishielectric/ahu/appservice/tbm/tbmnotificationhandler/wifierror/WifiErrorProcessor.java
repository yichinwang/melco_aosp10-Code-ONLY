/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifierror;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_ERROR_REASON_TIMEOUT;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_ERROR_REASON_UNEXPECTED_FRAME;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WF_ERROR_REASON_UNKNOWN;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class WifiErrorProcessor implements IWifiErrorProcessor {

    @Override
    public void onWifiError(EWifiErrorReason reason) {
        switch (reason) {
            case TIMEOUT:
                MLog.w(TBM_FUNCTION_ID, WF_ERROR_REASON_TIMEOUT);
                break;
            case NON_EXPECTED_FRAME:
                MLog.w(TBM_FUNCTION_ID, WF_ERROR_REASON_UNEXPECTED_FRAME);
                break;
            default:
                MLog.w(TBM_FUNCTION_ID, WF_ERROR_REASON_UNKNOWN);
                break;
        }
    }
}
