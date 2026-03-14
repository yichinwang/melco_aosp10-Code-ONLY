/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.datatx;


import com.mitsubishielectric.ahu.appservice.tbm.EDataTXStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.DTP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * DataTx state notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in DataTx state notifications from V-Cpu
 */
public final class DataTxProcessor implements IDataTxProcessor {
    private List<IDataTxProcessorListener> mListenerList = new ArrayList<>();
    private EDataTXStatus mEDataTXStatusPrevious = EDataTXStatus.DATATX_STATUS_SNA;

    @Override
    public void onDataTx(EDataTXStatus eDataTXStatus) {
        if (eDataTXStatus != mEDataTXStatusPrevious) {
            for (IDataTxProcessorListener listener : mListenerList) {
                listener.onDataTxChanged(eDataTXStatus);
            }
            mEDataTXStatusPrevious = eDataTXStatus;
        }
    }

    /**
     * Subscribe to get notified when call state or call type changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(IDataTxProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.DataTxProcessor: callback provided in" +
                " subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onDataTxChanged(mEDataTXStatusPrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, DTP_CONTAINS_THIS_LISTENER);
        }
    }
}
