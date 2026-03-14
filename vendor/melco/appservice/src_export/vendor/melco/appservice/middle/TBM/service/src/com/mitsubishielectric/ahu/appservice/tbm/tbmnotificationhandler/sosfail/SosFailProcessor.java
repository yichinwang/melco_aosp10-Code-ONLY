/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SFP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SFP_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * SOS fail notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in SOS fail status notifications from V-Cpu
 */
public final class SosFailProcessor implements ISosFailProcessor {
    private List<ISosFailProcessorListener> mListenerList = new ArrayList<>();
    private EFailStatus mSosFailPrevious = EFailStatus.DEFAULT;

    @Override
    public void onSosFail(EFailStatus status) {
        if (status != mSosFailPrevious) {
            MLog.i(TBM_FUNCTION_ID, SFP_STATUS_CHANGED, status.toString());
            mSosFailPrevious = status;
            for (ISosFailProcessorListener listener : mListenerList) {
                listener.onSosFailChanged(status);
            }
        }
    }

    /**
     * Subscribe to get notified when SOS fail status changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(ISosFailProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                + ": callback provided in subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onSosFailChanged(mSosFailPrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, SFP_CONTAINS_THIS_LISTENER);
        }
    }
}