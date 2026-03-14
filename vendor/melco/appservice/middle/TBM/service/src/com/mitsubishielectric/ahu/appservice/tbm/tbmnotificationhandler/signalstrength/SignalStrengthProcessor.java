/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength;

import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Signal strength notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in signal strength notifications from V-Cpu
 */
public final class SignalStrengthProcessor implements ISignalStrengthProcessor {

    private List<ISignalStrengthProcessorListener> mListenerList = new ArrayList<>();
    private ESignalStrength mSignalStrengthPrevious = ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA;

    @Override
    public void onSignalStrength(ESignalStrength signalStrength) {
        if (signalStrength != mSignalStrengthPrevious) {
            for (ISignalStrengthProcessorListener listener : mListenerList) {
                listener.onSignalStrengthChanged(signalStrength);
            }
            mSignalStrengthPrevious = signalStrength;
        }
    }

    /**
     * Subscribe to get notified when signal strength changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(ISignalStrengthProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM." + this.getClass().getSimpleName()
                               + ": callback provided in subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onSignalStrengthChanged(mSignalStrengthPrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, SSP_CONTAINS_THIS_LISTENER);
        }
    }
}
