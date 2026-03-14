/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CONCIERGE_PROCESSOR_EXISTING_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class notifies all subscribers about new Concierge status if it was changed.
 */
public class ConciergeProcessor implements IConciergeProcessor {
    private final List<IConciergeProcessorListener> mListenersList = new ArrayList<>();

    private EConciergeStatus mPreviousConciergeStatus = EConciergeStatus.CONCIERGE_STATUS_SNA;

    @Override
    public void onConcierge(EConciergeStatus conciergeStatus) {
        if (mPreviousConciergeStatus != conciergeStatus) {
            for (IConciergeProcessorListener listener : mListenersList) {
                listener.onConciergeChanged(conciergeStatus);
            }
            mPreviousConciergeStatus = conciergeStatus;
        }
    }

    /**
     * Subscribe to Concierge status changes.
     * @param listener
     */
    public void subscribe(IConciergeProcessorListener listener) {
        Objects.requireNonNull(listener,
                "TBM.ConciergeProcessor: Attempt to subscribe null listener");
        if (!mListenersList.contains(listener)) {
            mListenersList.add(listener);
            listener.onConciergeChanged(mPreviousConciergeStatus);
        } else {
            MLog.w(TBM_FUNCTION_ID, CONCIERGE_PROCESSOR_EXISTING_LISTENER);
        }
    }

}
