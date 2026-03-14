/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMBP_ADD_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMBP_ADD_LISTENER_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMBP_ON_BUB_FAIL_STATUS_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * BubFailProcessor state notifications processor implementation. It's responsibility is to provide
 * internal subscription for changes in BubFail state notifications from V-Cpu
 */
public final class BubFailProcessor implements IBubFailProcessor {

    private final List<IBubFailProcessorListener> mListeners = new ArrayList<>();
    private EBUBFailStatus mCurrentStatus = EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT;

    /**
     * Bub fail status notifications processor implementation. It's responsibility is to
     * provide internal subscription for changes in Bub fail status notifications from V-Cpu
     */
    @Override
    public void onBubFail(EBUBFailStatus status) {
        if (status != mCurrentStatus) {
            MLog.i(TBM_FUNCTION_ID, TBMBP_ON_BUB_FAIL_STATUS_CHANGE,
                    String.format("from: %s to %s", mCurrentStatus.toString(), status.toString()));

            mCurrentStatus = status;

            for (IBubFailProcessorListener listener : mListeners) {
                listener.onBubFailChange(mCurrentStatus);
            }
        }
    }

    public void subscribe(IBubFailProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.BubFailProcessor: Invoke subscribe with null ptr");

        if (mListeners.contains(listener)) {
            MLog.w(TBM_FUNCTION_ID, TBMBP_ADD_LISTENER_ERROR, listener.toString());
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMBP_ADD_LISTENER, listener.toString());

            mListeners.add(listener);
            listener.onBubFailChange(mCurrentStatus);
        }
    }
}
