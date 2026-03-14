/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription;

import android.os.RemoteException;
import android.os.RemoteCallbackList;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningSubscriptionControlListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_SUBSCRIBE_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_UNSUBSCRIBE_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_PROVISIONING_NOTIFIED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_PROVISIONING_NOTIFICATION_FAIL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSS_PROVISIONING_STATUS_CHANGED;


/**
 * This class notifies the listeners about Subscription Status.
 */
public final class SubscriptionStatusSubscription implements ISubscriptionStatusSubscription,
        IProvisioningSubscriptionControlListener, ISubscriptionStatusInfo {

    private final RemoteCallbackList<IFcaSubscriptionChange> mListeners;
    private final ConcurrentHashMap<ECallType, Boolean> mProvisioningStatusMap = new ConcurrentHashMap<>();

    public SubscriptionStatusSubscription(RemoteCallbackList<IFcaSubscriptionChange> inListeners) {
        mListeners = Objects.requireNonNull(inListeners,
                "TBM: SubscriptionStatusSubscription: pointer to RemoteCallbackList is null");

        initProvisioningStatusMap();
    }

    @Override
    public synchronized void subscribe(IFcaSubscriptionChange inListener) {
        if (inListener != null) {
            mListeners.register(inListener);
            MLog.i(TBM_FUNCTION_ID, SSS_SUBSCRIBE_LISTENER,
                    inListener.getClass().getSimpleName());
        }
        else {
            MLog.w(TBM_FUNCTION_ID, SSS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized void unsubscribe(IFcaSubscriptionChange inListener) {
        if (inListener != null) {
            mListeners.unregister(inListener);
            MLog.i(TBM_FUNCTION_ID, SSS_UNSUBSCRIBE_LISTENER,
                    inListener.getClass().getSimpleName());
        }
        else {
            MLog.w(TBM_FUNCTION_ID, SSS_LISTENER_NULL);
        }
    }

    @Override
    public synchronized boolean getCallProvisioningEnabled(ECallType callType) {
        return mProvisioningStatusMap.get(callType);
    }

    @Override
    public synchronized void onProvisioningChanged(boolean provisioningStatus, ECallType callType) {
        if (mProvisioningStatusMap.get(callType) != provisioningStatus) {
            MLog.i(TBM_FUNCTION_ID, SSS_PROVISIONING_STATUS_CHANGED,
                    "for " + callType.toString() + ": " + Boolean.toString(provisioningStatus));

            mProvisioningStatusMap.put(callType, provisioningStatus);
            notifyAllProvisioningListeners(provisioningStatus);
        }
    }

    private void notifyAllProvisioningListeners(boolean provisioningStatus) {
        int registeredCallbackCount = mListeners.beginBroadcast();
        for (int i = 0; i < registeredCallbackCount; i++) {
            IFcaSubscriptionChange listener = mListeners.getBroadcastItem(i);
            notifyProvisioningListener(listener, provisioningStatus);
        }
        mListeners.finishBroadcast();
    }

    private void notifyProvisioningListener(IFcaSubscriptionChange listener,
            boolean provisioningStatus) {
        try {
            listener.onCallProvisioningChanged(provisioningStatus);
            MLog.i(TBM_FUNCTION_ID, SSS_PROVISIONING_NOTIFIED,
                    listener.getClass().getSimpleName());
        }
        catch (RemoteException e) {
            logException(SSS_PROVISIONING_NOTIFICATION_FAIL, e);
        }
    }

    private void initProvisioningStatusMap() {
        for (ECallType callType : ECallType.values()) {
            mProvisioningStatusMap.put(callType, false);
        }
    }
}
