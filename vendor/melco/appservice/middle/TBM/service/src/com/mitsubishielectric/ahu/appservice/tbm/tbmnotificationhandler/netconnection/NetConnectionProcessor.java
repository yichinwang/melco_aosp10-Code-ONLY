/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.netconnection;

import com.mitsubishielectric.ahu.appservice.tbm.ENetConnectionStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.NCP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * NetConnection state notifications processor implementation. It's responsibility is to provide
 * internal subscription for changes in NetConnection state notifications from V-Cpu
 */
public final class NetConnectionProcessor implements INetConnectionProcessor {
    private List<INetConnectionProcessorListener> mListenerList = new ArrayList<>();
    private ENetConnectionStatus mENetConnectionStatusPrevious =
            ENetConnectionStatus.NETCONN_STATUS_DEFAULT;

    @Override
    public void onNetConnection(ENetConnectionStatus eNetConnectionStatus) {
        Objects.requireNonNull(eNetConnectionStatus, "ENetConnectionStatus is NULL.");
        if (eNetConnectionStatus != mENetConnectionStatusPrevious) {
            for (INetConnectionProcessorListener listener : mListenerList) {
                listener.onNetConnectionChanged(eNetConnectionStatus);
            }
            mENetConnectionStatusPrevious = eNetConnectionStatus;
        }
    }

    /**
     * Subscribe to get notified when NetConnection state changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(INetConnectionProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.NetConnectionProcessor: callback provided in " +
                "subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onNetConnectionChanged(mENetConnectionStatusPrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, NCP_CONTAINS_THIS_LISTENER);
        }
    }
}
