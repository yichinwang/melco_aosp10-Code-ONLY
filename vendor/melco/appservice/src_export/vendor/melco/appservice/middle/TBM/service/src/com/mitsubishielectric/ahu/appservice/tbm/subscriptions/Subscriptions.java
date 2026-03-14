/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.subscriptions;

import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.tbm.audiomodemanagercontrol.IAudioModeManagerController;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.CallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICurrentCallInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.ErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.IErrorStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.ISignalStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.SignalStatusSubsctiption;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate.ISosCallStateProvider;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate.SosCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.SubscriptionStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateSubscriptionControlListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningSubscriptionControlListener;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.OneTimeTimer;
import com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage.WiFiConnectedDeviceListStorage;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription.WiFiStateSubscription;

import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * This class is intended to create all classes in unit and manage their dependencies
 */
public final class Subscriptions {

    private static final int POOL_SIZE = 1;
    private static final long TIMEOUT = 100L;

    private final CallStateSubscription mCallStateSubscription;
    private final SignalStatusSubsctiption mSignalStatusSubscription;
    private final SubscriptionStatusSubscription mSubscriptionStatusSubscription;
    private final ErrorStatusSubscription mErrorStatusSubscription;
    private final SosCallStateSubscription mSosCallStateSubscription;

    private final WiFiStateSubscription mWiFiStateSubscription;
    private final WiFiConnectedDeviceListStorage mWiFiConnectedDeviceListStorage;

    public Subscriptions() {
        OneTimeTimer timer = new OneTimeTimer(new ScheduledThreadPoolExecutor(POOL_SIZE));
        mCallStateSubscription = new CallStateSubscription(new RemoteCallbackList<>(),
                timer, TIMEOUT, TimeUnit.MILLISECONDS);
        mSignalStatusSubscription = new SignalStatusSubsctiption(new RemoteCallbackList<>());
        mSubscriptionStatusSubscription =
                new SubscriptionStatusSubscription(new RemoteCallbackList<>());
        mErrorStatusSubscription = new ErrorStatusSubscription(new RemoteCallbackList<>());
        mSosCallStateSubscription = new SosCallStateSubscription(new RemoteCallbackList<>());

        mWiFiStateSubscription = new WiFiStateSubscription();
        mWiFiConnectedDeviceListStorage =
                new WiFiConnectedDeviceListStorage(new RemoteCallbackList<>());
    }

    public ICallStateSubscription getCallStateSubscription() {
        return mCallStateSubscription;
    }

    public ICurrentCallInfo getCurrentCallInfo() {
        return mCallStateSubscription;
    }

    public ICallStateSubscriptionControlListener getCallStateControl() {
        return mCallStateSubscription;
    }

    public SignalStatusSubsctiption getSignalStatusSubscription() {
        return mSignalStatusSubscription;
    }

    public ISignalStatusInfo getSignalStatusInfo() {
        return mSignalStatusSubscription;
    }

    public ISubscriptionStatusSubscription getSubscriptionStatusSubscription() {
        return mSubscriptionStatusSubscription;
    }

    public ISubscriptionStatusInfo getSubscriptionStatusInfo() {
        return mSubscriptionStatusSubscription;
    }

    public IProvisioningSubscriptionControlListener getProvisioningControl() {
        return mSubscriptionStatusSubscription;
    }

    public ErrorStatusSubscription getErrorStatusSubscription() {
        return mErrorStatusSubscription;
    }

    public IErrorStatusInfo getErrorStatusInfo() {
        return mErrorStatusSubscription;
    }

    public SosCallStateSubscription getSosCallStateSubscription() {
        return mSosCallStateSubscription;
    }

    public ISosCallStateProvider getSosCallStateProvider() {
        return mSosCallStateSubscription;
    }

    public WiFiStateSubscription getWiFiStateSubscription() {
        return mWiFiStateSubscription;
    }

    public WiFiConnectedDeviceListStorage getWiFiConnectedDeviceListSubscription() {
        return mWiFiConnectedDeviceListStorage;
    }

    public void subscribeAmmNotificator(IAudioModeManagerController audioModeManagerController) {
        mCallStateSubscription.subscribeAmmNotificator(audioModeManagerController);
    }
}
