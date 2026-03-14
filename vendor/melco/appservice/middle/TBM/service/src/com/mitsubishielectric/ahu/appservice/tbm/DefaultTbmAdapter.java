/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.Subscriptions;

public class DefaultTbmAdapter extends ITbmService.Stub {

    private Subscriptions mSubscriptions;

    public DefaultTbmAdapter() {
    }

    public DefaultTbmAdapter(Subscriptions subscriptions) {
        mSubscriptions = subscriptions;
    }

    @Override
    public boolean makeECall() {
        return false;
    }

    @Override
    public boolean makeAssistCall(ECallType callType) {
        return false;
    }

    @Override
    public boolean makeIVACall() {
        return false;
    }

    @Override
    public boolean startAssistCall() {
        return false;
    }

    @Override
    public boolean startIVACall() {
        return false;
    }

    @Override
    public boolean cancelECall() {
        return false;
    }

    @Override
    public boolean cancelAssistCall() {
        return false;
    }

    @Override
    public boolean cancelIVACall() {
        return false;
    }

    @Override
    public boolean terminateECall() {
        return false;
    }

    @Override
    public boolean terminateAssistCall() {
        return false;
    }

    @Override
    public boolean terminateIVACall() {
        return false;
    }

    @Override
    public ECallStatus getCallState() {
        return ECallStatus.STATE_CALL_SNA;
    }

    @Override
    public ECallType getCallType() {
        return ECallType.TYPE_CALL_SNA;
    }

    @Override
    public ELTEStatus getLTESts() {
        return ELTEStatus.STATE_LTE_UNKNOWN;
    }

    @Override
    public ESignalStrength getSigStat() {
        return ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA;
    }

    @Override
    public boolean getCallProvisioningEnabled(ECallType callType) {
        return false;
    }

    @Override
    public boolean registerSubscriptionChange(IFcaSubscriptionChange subscriptionChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getSubscriptionStatusSubscription().subscribe(subscriptionChange);
            result = true;
        }
        return result;
    }

    @Override
    public boolean registerCallChange(IFcaCallStateChange fcaCallStateChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getCallStateSubscription().subscribe(fcaCallStateChange);
            result = true;
        }
        return result;
    }

    @Override
    public boolean unregisterSubscriptionChange(IFcaSubscriptionChange subscriptionChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getSubscriptionStatusSubscription().unsubscribe(subscriptionChange);
            result = true;
        }
        return result;
    }

    @Override
    public boolean unregisterCallChange(IFcaCallStateChange fcaCallStateChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getCallStateSubscription().unsubscribe(fcaCallStateChange);
            result = true;
        }
        return result;
    }

    @Override
    public boolean registerSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getSignalStatusSubscription().subscribe(fcaSignalStatusChange);
            result = true;
        }
        return result;
    }

    @Override
    public boolean unregisterSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getSignalStatusSubscription().unsubscribe(fcaSignalStatusChange);
            result = true;
        }
        return result;
    }

    @Override
    public boolean registerErrorChange(IErrorCallBack errorCallBack) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getErrorStatusSubscription().subscribe(errorCallBack);
            result = true;
        }
        return result;
    }

    @Override
    public boolean unregisterErrorChange(IErrorCallBack errorCallBack) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            mSubscriptions.getErrorStatusSubscription().unsubscribe(errorCallBack);
            result = true;
        }
        return result;
    }

    @Override
    public String getWifiSSID() {
        return "";
    }

    @Override
    public boolean setWifiSSID(String wifiSSID) {
        return false;
    }

    @Override
    public boolean registerWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            result = mSubscriptions.getWiFiStateSubscription().subscribe(fcaWiFiStateChange);
        }
        return result;
    }

    @Override
    public boolean unregisterWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            result = mSubscriptions.getWiFiStateSubscription().unsubscribe(fcaWiFiStateChange);
        }
        return result;
    }

    @Override
    public String getWifiPassword() {
        return "";
    }

    @Override
    public boolean setWifiPassword(String password) {
        return false;
    }

    @Override
    public String[] getWifiConnectedDeviceList() {
        return new String[0];
    }

    @Override
    public boolean registerDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            result = mSubscriptions.getWiFiConnectedDeviceListSubscription()
                    .subscribe(fcaDeviceListChange);
        }
        return result;
    }

    @Override
    public boolean unregisterDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            result = mSubscriptions.getWiFiConnectedDeviceListSubscription()
                    .unsubscribe(fcaDeviceListChange);
        }
        return result;
    }

    @Override
    public EWifiStatus getWiFiSts() {
        return EWifiStatus.WIFI_STS_SNA;
    }

    @Override
    public boolean setWiFiOnOff(boolean wifi) {
        return false;
    }

    @Override
    public EFailStatus getWiFiFailSts() {
        return EFailStatus.DEFAULT;
    }

    @Override
    public EFailStatus getGPSFailSts() {
        return EFailStatus.DEFAULT;
    }

    @Override
    public EFailStatus getEcallFailSts() {
        return EFailStatus.DEFAULT;
    }

    @Override
    public EFailStatus getSystemFailSts() {
        return EFailStatus.DEFAULT;
    }

    @Override
    public EBUBFailStatus getBUBFailSts() {
        return EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT;
    }

    @Override
    public SOSCallType getSOSCallType() {
        return SOSCallType.TYPE_SOSCALL_SNA;
    }

    @Override
    public SOSCallStatus getSOSCallStatus() {
        return SOSCallStatus.STATE_SOSCALL_SNA;
    }

    @Override
    public boolean registerSOSCallChange(ISosCallStateChange sosCallStateChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            result = mSubscriptions.getSosCallStateSubscription().subscribe(sosCallStateChange);
        }
        return result;
    }

    @Override
    public boolean unregisterSOSCallChange(ISosCallStateChange sosCallStateChange) {
        boolean result = false;
        if (isSubscriptionsInit()) {
            result = mSubscriptions.getSosCallStateSubscription().unsubscribe(sosCallStateChange);
        }
        return result;
    }

    private boolean isSubscriptionsInit() {
        return mSubscriptions != null;
    }
}
