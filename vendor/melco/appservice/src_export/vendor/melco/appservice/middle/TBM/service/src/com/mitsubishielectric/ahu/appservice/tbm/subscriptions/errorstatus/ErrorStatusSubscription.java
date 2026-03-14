/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail.IBubFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail.IGpsFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail.ISystemFailProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail.IWiFiFailProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ESS_ERROR_NOTIFYING_SUBSCRIBER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ESS_NOTIFY_SUBSCRIBERS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ESS_SUBSCRIBE_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ESS_UNSUBSCRIBE_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class implements external subscription on TBM Service's ErrorStatus notifications
 */
public final class ErrorStatusSubscription implements IErrorStatusInfo,
                                                      IErrorStatusSubscription,
                                                      IWiFiFailProcessorListener,
                                                      IBubFailProcessorListener,
                                                      IGpsFailProcessorListener,
                                                      ISosFailProcessorListener,
                                                      ISystemFailProcessorListener {
    private enum EErrorType {
        WIFI_FAIL,
        GPS_FAIL,
        SOS_FAIL,
        SYSTEM_FAIL,
        BUB_FAIL
    }

    private final RemoteCallbackList<IErrorCallBack> mListeners;
    private EFailStatus mWiFiFailStatus = EFailStatus.DEFAULT;
    private EFailStatus mGpsFailStatus = EFailStatus.DEFAULT;
    private EFailStatus mSosFailStatus = EFailStatus.DEFAULT;
    private EFailStatus mSystemFailStatus = EFailStatus.DEFAULT;
    private EBUBFailStatus mBubFailStatus = EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT;

    public ErrorStatusSubscription(RemoteCallbackList<IErrorCallBack> listeners) {
        mListeners = Objects.requireNonNull(listeners, "TBM. ErrorStatusSubscription. " +
                "RemoteCallBackList parameter is null");
    }

    @Override
    public synchronized void subscribe(IErrorCallBack listener) {
        if (listener != null) {
            mListeners.register(listener);
            for (EErrorType type : EErrorType.values()) {
                notifyListener(listener, type);
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, ESS_SUBSCRIBE_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribe(IErrorCallBack listener) {
        if (listener != null) {
            mListeners.unregister(listener);
        } else {
            MLog.w(TBM_FUNCTION_ID, ESS_UNSUBSCRIBE_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void onBubFailChange(EBUBFailStatus status) {
        MLog.i(TBM_FUNCTION_ID, ESS_NOTIFY_SUBSCRIBERS, "BUB fail status: " + status.toString());
        mBubFailStatus = status;
        notifyListenersFailStatus(EErrorType.BUB_FAIL);
    }

    @Override
    public synchronized void onGpsFailChanged(EFailStatus status) {
        MLog.i(TBM_FUNCTION_ID, ESS_NOTIFY_SUBSCRIBERS, "GPS fail status: " + status.toString());
        mGpsFailStatus = status;
        notifyListenersFailStatus(EErrorType.GPS_FAIL);
    }

    @Override
    public synchronized void onSosFailChanged(EFailStatus status) {
        MLog.i(TBM_FUNCTION_ID, ESS_NOTIFY_SUBSCRIBERS, "SOS fail status: " + status.toString());
        mSosFailStatus = status;
        notifyListenersFailStatus(EErrorType.SOS_FAIL);
    }

    @Override
    public synchronized void onSystemFailChanged(EFailStatus status) {
        MLog.i(TBM_FUNCTION_ID, ESS_NOTIFY_SUBSCRIBERS, "System fail status: " + status.toString());
        mSystemFailStatus = status;
        notifyListenersFailStatus(EErrorType.SYSTEM_FAIL);
    }

    @Override
    public synchronized void onWiFiFailChanged(EFailStatus status) {
        MLog.i(TBM_FUNCTION_ID, ESS_NOTIFY_SUBSCRIBERS, "WiFi fail status: " + status.toString());
        mWiFiFailStatus = status;
        notifyListenersFailStatus(EErrorType.WIFI_FAIL);
    }

    private void notifyListenersFailStatus(EErrorType errorType) {
        int callBackCount = mListeners.beginBroadcast();
        for (int index = 0; index < callBackCount; index++) {
            IErrorCallBack listener = mListeners.getBroadcastItem(index);
            notifyListener(listener, errorType);
        }
        mListeners.finishBroadcast();
    }

    private void notifyListener(IErrorCallBack listener, EErrorType errorType) {
        try {
            switch (errorType) {
                case WIFI_FAIL:
                    listener.onWifiFailStsChanged(mWiFiFailStatus);
                    break;
                case GPS_FAIL:
                    listener.onGpsFailStsChanged(mGpsFailStatus);
                    break;
                case SOS_FAIL:
                    listener.onEcallFailStsChanged(mSosFailStatus);
                    break;
                case SYSTEM_FAIL:
                    listener.onSystemFailStsChanged(mSystemFailStatus);
                    break;
                case BUB_FAIL:
                    listener.onBubFailStsChanged(mBubFailStatus);
                default:
                    break;
            }
        } catch (RemoteException e) {
            MLog.w(TBM_FUNCTION_ID, ESS_ERROR_NOTIFYING_SUBSCRIBER,
                    String.format("%s status: %s", errorType.toString(),
                            e.getMessage() != null ? e.getMessage() : e.toString()));
        }
    }

    @Override
    public synchronized EFailStatus getWiFiFailSts() {
        return mWiFiFailStatus;
    }

    @Override
    public synchronized EFailStatus getGPSFailSts() {
        return mGpsFailStatus;
    }

    @Override
    public synchronized EFailStatus getEcallFailSts() {
        return mSosFailStatus;
    }

    @Override
    public synchronized EFailStatus getSystemFailSts() {
        return mSystemFailStatus;
    }

    @Override
    public synchronized EBUBFailStatus getBUBFailSts() {
        return mBubFailStatus;
    }
}
