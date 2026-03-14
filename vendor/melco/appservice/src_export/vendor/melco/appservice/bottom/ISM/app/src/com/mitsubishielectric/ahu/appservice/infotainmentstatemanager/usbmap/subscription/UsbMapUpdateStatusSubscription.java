/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.UMUSS_NOTIFY_LISTENER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.UMUSS_SUBSCRIBE_LISTENER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.UMUSS_UNSUBSCRIBE_LISTENER_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IUsbMapUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor.IUsbMapRequestStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** This class is responsible for notify external listeners about usb map status */
public final class UsbMapUpdateStatusSubscription
        implements IUsbMapUpdateStatusSubscription, IUsbMapRequestStatusProcessorListener {

    private RemoteCallbackList<IUsbMapUpdateListener> mListeners;
    private EUsbMapUpdate mCurrentStatus = EUsbMapUpdate.NOT_AVAILABLE;

    public UsbMapUpdateStatusSubscription(RemoteCallbackList<IUsbMapUpdateListener> listeners) {
        mListeners =
                Objects.requireNonNull(
                        listeners,
                        "ISM.UsbMapUpdateStatusSubscription:" + "listeners should be not null");
        notifyAllListeners(mCurrentStatus);
    }

    @Override
    public synchronized void onUsbMapRequestStatusChanged(EUsbMapUpdate status) {
        mCurrentStatus = status;
        notifyAllListeners(status);
    }

    @Override
    public synchronized EUsbMapUpdate getUsbMapStatus() {
        return mCurrentStatus;
    }

    @Override
    public synchronized void subscribeUsbMapUpdateStatus(IUsbMapUpdateListener listener) {
        if (listener != null) {
            mListeners.register(listener);
            notifyListener(listener, mCurrentStatus);
        } else {
            MLog.w(ISM_FUNCTION_ID, UMUSS_SUBSCRIBE_LISTENER_EXCEPTION);
        }
    }

    @Override
    public synchronized void subscribeUsbMapUpdateStatusWoNotification(
            IUsbMapUpdateListener listener) {
        if (listener != null) {
            mListeners.register(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, UMUSS_SUBSCRIBE_LISTENER_EXCEPTION);
        }
    }

    @Override
    public synchronized void unsubscribeUsbMapUpdateStatus(IUsbMapUpdateListener listener) {
        if (listener != null) {
            mListeners.unregister(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, UMUSS_UNSUBSCRIBE_LISTENER_EXCEPTION);
        }
    }

    private void notifyListener(IUsbMapUpdateListener listener, EUsbMapUpdate status) {
        try {
            listener.onUsbMapChanged(status);
        } catch (RemoteException e) {
            logException(UMUSS_NOTIFY_LISTENER_EXCEPTION, e);
        }
    }

    private void notifyAllListeners(EUsbMapUpdate status) {
        int listenerCount = mListeners.beginBroadcast();

        try {
            for (int i = 0; i < listenerCount; ++i) {
                notifyListener(mListeners.getBroadcastItem(i), status);
            }
        } finally {
            mListeners.finishBroadcast();
        }
    }
}
