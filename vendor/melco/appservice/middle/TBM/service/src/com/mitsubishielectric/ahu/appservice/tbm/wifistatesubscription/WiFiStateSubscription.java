/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.IWiFiPasswordChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_SUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFSS_UNSUBSCR_LISTENER_NULL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

import android.os.RemoteCallbackList;
import android.os.RemoteException;

public final class WiFiStateSubscription implements IWiFiStateSubscription,
        IWiFiSsidChangeListener,
        IWiFiPasswordChangeListener,
        IWiFiStatusProcessorListener {
    private final RemoteCallbackList<IFcaWiFiStateChange> mListenerList = new RemoteCallbackList<>();
    private String mWiFiSSIDLast = "";
    private EWifiStatus mLastWifiStatus = EWifiStatus.WIFI_STS_SNA;

    @Override
    public synchronized boolean subscribe(IFcaWiFiStateChange listener) {
        if (listener != null) {
            mListenerList.register(listener);
            notifyListener(listener, mWiFiSSIDLast);
            notifyListenerWifiStatusChanged(listener, mLastWifiStatus);
        } else {
            MLog.i(TBM_FUNCTION_ID, WFSS_SUBSCR_LISTENER_NULL);
            return false;
        }
        return true;
    }

    @Override
    public synchronized boolean unsubscribe(IFcaWiFiStateChange listener) {
        if (listener != null) {
            return mListenerList.unregister(listener);
        } else {
            MLog.i(TBM_FUNCTION_ID, WFSS_UNSUBSCR_LISTENER_NULL);
            return false;
        }
    }

    @Override
    public synchronized void onSsidChanged(String ssid) {
        mWiFiSSIDLast = ssid;
        notifyListeners(ssid);
    }

    @Override
    public synchronized void onPasswordChanged(String password) {
        notifyListenersPasswordChanged(password);
    }

    @Override
    public synchronized void onWiFiStatusChanged(EWifiStatus status) {
        mLastWifiStatus = status;
        notifyListenersWifiStatusChanged(status);
    }

    private void notifyListenerWifiStatusChanged(IFcaWiFiStateChange listener, EWifiStatus status) {
        try {
            listener.onWiFiStsChanged(status);
        } catch (RemoteException e) {
            logException(WFSS_EXCEPTION, e);
        }
    }

    private void notifyListenersWifiStatusChanged(EWifiStatus status) {
        int callBackCount = mListenerList.beginBroadcast();
        try {
            for (int index = 0; index < callBackCount; index++) {
                IFcaWiFiStateChange listener = mListenerList.getBroadcastItem(index);
                notifyListenerWifiStatusChanged(listener, status);
            }
        } finally {
            mListenerList.finishBroadcast();
        }
    }

    private void notifyListenerPasswordChanged(IFcaWiFiStateChange listener, String password) {
        try {
            listener.onWiFiPasswordChanged(password);
        } catch (RemoteException e) {
            logException(WFSS_EXCEPTION, e);
        }
    }

    private void notifyListenersPasswordChanged(String password) {
        int callBackCount = mListenerList.beginBroadcast();
        try {
            for (int index = 0; index < callBackCount; index++) {
                IFcaWiFiStateChange listener = mListenerList.getBroadcastItem(index);
                notifyListenerPasswordChanged(listener, password);
            }
        } finally {
            mListenerList.finishBroadcast();
        }
    }

    private void notifyListeners(String ssid) {
        int callBackCount = mListenerList.beginBroadcast();
        try {
            for (int index = 0; index < callBackCount; index++) {
                IFcaWiFiStateChange listener = mListenerList.getBroadcastItem(index);
                notifyListener(listener, ssid);
            }
        } finally {
            mListenerList.finishBroadcast();
        }
    }

    private void notifyListener(IFcaWiFiStateChange listener, String ssid) {
        try {
            listener.onWiFiSSIDChanged(ssid);
        } catch (RemoteException e) {
            logException(WFSS_EXCEPTION, e);
        }
    }
}
