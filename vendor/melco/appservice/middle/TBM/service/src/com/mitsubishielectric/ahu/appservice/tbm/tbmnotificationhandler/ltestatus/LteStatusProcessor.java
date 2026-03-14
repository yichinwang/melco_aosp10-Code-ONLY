/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMLSP_ADD_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMLSP_ADD_LISTENER_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMLSP_ON_LTE_STATUS_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class LteStatusProcessor implements ILteStatusProcessor {

    private List<ILteStatusProcessorListener> mListeners = new ArrayList<>();
    private ELTEStatus mCurrentStatus = ELTEStatus.STATE_LTE_UNKNOWN;

    /**
     * LTE state notifications processor implementation. It's responsibility is to provide internal
     * subscription for changes in LTE state notifications from V-Cpu
     */
    @Override
    public void onLteStatus(ELTEStatus lteStatus) {
        if (lteStatus != mCurrentStatus) {
            MLog.i(TBM_FUNCTION_ID, TBMLSP_ON_LTE_STATUS_CHANGE,
                String.format("from: %s to %s", mCurrentStatus.toString(), lteStatus.toString()));
            mCurrentStatus = lteStatus;

            for (ILteStatusProcessorListener listener : mListeners) {
                listener.onLteStatusChanged(mCurrentStatus);
            }
        }
    }

    public void subscribe(ILteStatusProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.LteStatusProcessor: Invoke subscribe with null ptr");

        if (mListeners.contains(listener)) {
            MLog.w(TBM_FUNCTION_ID, TBMLSP_ADD_LISTENER_ERROR, listener.toString());
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMLSP_ADD_LISTENER, listener.toString());

            mListeners.add(listener);
            listener.onLteStatusChanged(mCurrentStatus);
        }
    }
}
