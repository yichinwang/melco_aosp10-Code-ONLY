/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SFP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SYSFP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Fail state notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in fail state notifications from V-Cpu
 */
public final class SystemFailProcessor implements ISystemFailProcessor {
    private List<ISystemFailProcessorListener> mListenerList = new ArrayList<>();
    private EFailStatus mEFailStatusPrevious = EFailStatus.DEFAULT;

    @Override
    public void onSystemFail(EFailStatus eFailStatus) {
        Objects.requireNonNull(eFailStatus, "EFailStatus is NULL");
        if (eFailStatus != mEFailStatusPrevious) {
            for (ISystemFailProcessorListener listener : mListenerList) {
                listener.onSystemFailChanged(eFailStatus);
            }
            mEFailStatusPrevious = eFailStatus;
        }
    }

    /**
     * Subscribe to get notified when fail state changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(ISystemFailProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.SystemFailProcessor: callback provided in" +
                " subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onSystemFailChanged(mEFailStatusPrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, SYSFP_CONTAINS_THIS_LISTENER);
        }
    }
}
