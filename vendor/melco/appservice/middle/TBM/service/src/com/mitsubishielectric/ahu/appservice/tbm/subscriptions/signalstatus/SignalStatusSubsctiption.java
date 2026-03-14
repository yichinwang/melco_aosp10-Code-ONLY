/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ESignalStrength;
import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSignalStatusChange;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus.ILteStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.signalstrength.ISignalStrengthProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_ERROR_NOTIFYING_SUBSCRIBER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_NOTIFY_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_ON_LTE_STATUS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_ON_SIGNAL_STRENGTH_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_ON_WIFI_STATUS_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_SUBSCRIBE_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_UNSUBSCRIBE_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * This class implements external subscription on TBM Service's NetConnection, Wifi,
 * LTE, DataTX notifications
 */
public final class SignalStatusSubsctiption implements ILteStatusProcessorListener,
        ISignalStrengthProcessorListener, ISignalStatusSubscription,
        ISignalStatusInfo {
    private final RemoteCallbackList<IFcaSignalStatusChange> mListeners;
    private EWifiStatus mEWifiStatus = EWifiStatus.WIFI_STS_SNA;
    private ELTEStatus mELTEStatus = ELTEStatus.STATE_LTE_UNKNOWN;
    private ESignalStrength mESignalStrength = ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA;

    public SignalStatusSubsctiption(RemoteCallbackList<IFcaSignalStatusChange> listeners) {
        mListeners = Objects.requireNonNull(listeners,
                "RemoteCallbackList<IFcaSignalStatusChange> is NULL.");
    }

    @Override
    public void subscribe(IFcaSignalStatusChange listener) {
        if (listener != null) {
            mListeners.register(listener);
            notifyNewListener(listener);
        } else {
            MLog.w(TBM_FUNCTION_ID, SSS_SUBSCRIBE_LISTENER_NULL);
        }
    }

    @Override
    public void unsubscribe(IFcaSignalStatusChange listener) {
        if (listener != null) {
            mListeners.unregister(listener);
        } else {
            MLog.w(TBM_FUNCTION_ID, SSS_UNSUBSCRIBE_LISTENER_NULL);
        }
    }

    @Override
    public void onLteStatusChanged(ELTEStatus lteStatus) {
        if (null != lteStatus) {
            mELTEStatus = lteStatus;
            StatusNotifier statusNotifier = (listener) -> {
                listener.onLTEStatusChanged(mELTEStatus);
                MLog.i(TBM_FUNCTION_ID, SSS_NOTIFY_LISTENER, listener.
                        hashCode(), "ELTEStatus." + mELTEStatus.toString());
            };

            notifyListeners(statusNotifier);
        } else {
            MLog.w(TBM_FUNCTION_ID, SSS_ON_LTE_STATUS_NULL);
        }
    }

    @Override
    public void onSignalStrengthChanged(ESignalStrength eSignalStrength) {
        if (null != eSignalStrength) {
            mESignalStrength = eSignalStrength;
            StatusNotifier statusNotifier = (listener) -> {
                listener.onSigStatChanged(mESignalStrength);
                MLog.i(TBM_FUNCTION_ID, SSS_NOTIFY_LISTENER, listener.
                        hashCode(), "ESignalStrength." + mESignalStrength.toString());
            };
            notifyListeners(statusNotifier);
        } else {
            MLog.w(TBM_FUNCTION_ID, SSS_ON_SIGNAL_STRENGTH_NULL);
        }
    }

    private synchronized void notifyListeners(StatusNotifier statusNotifier) {
        int callBackCount = mListeners.beginBroadcast();
        for(int index = 0; index < callBackCount; ++index) {
            IFcaSignalStatusChange listener = mListeners.getBroadcastItem(index);
            try {
                statusNotifier.statusChanged(listener);
            } catch (RemoteException e) {
                logException(SSS_ERROR_NOTIFYING_SUBSCRIBER, e);
            }
        }
        mListeners.finishBroadcast();
    }

    private void notifyNewListener(IFcaSignalStatusChange listener) {
        try {
            listener.onLTEStatusChanged(mELTEStatus);
        } catch (RemoteException e) {
            logException(SSS_ERROR_NOTIFYING_SUBSCRIBER, e);
        }
        try {
            listener.onSigStatChanged(mESignalStrength);
        } catch (RemoteException e) {
            logException(SSS_ERROR_NOTIFYING_SUBSCRIBER, e);
        }
    }

    @Override
    public ELTEStatus getLteStatus() {
        return mELTEStatus;
    }

    @Override
    public ESignalStrength getSignalStrengthStatus() {
        return mESignalStrength;
    }

    interface StatusNotifier {
        void statusChanged(IFcaSignalStatusChange listener) throws RemoteException;
    }
}
