/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IAssistCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IECallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.IIVACallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.Subscriptions;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.callstate.ICurrentCallInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.IErrorStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.errorstatus.IErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.ISignalStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.signalstatus.ISignalStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate.ISosCallStateProvider;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.soscallstate.ISosCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusInfo;
import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.subscription.ISubscriptionStatusSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.wificonnecteddeviceliststorage.IWiFiConnectedDeviceInfo;
import com.mitsubishielectric.ahu.appservice.tbm.wifipassword.IWiFiPasswordHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.IWiFiSsidControl;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription.IWiFiStateSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.IWiFiStatusHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiReqStorage;

/**
 * ITbmService implementation
 */
public class TbmServiceAdapter extends ITbmService.Stub {
    private final ICallStateSubscription mCallSubscription;
    private final ICurrentCallInfo mCurrentCallInfo;
    private final ISignalStatusSubscription mSignalSubscription;
    private final ISubscriptionStatusSubscription mSubscriptionSubscription;
    private final ISubscriptionStatusInfo mSubscriptionStatusInfo;
    private final IErrorStatusSubscription mErrorSubscription;
    private final IErrorStatusInfo mErrorStatusInfo;
    private final IAssistCallHandler mACallHandler;
    private final IECallHandler mECallHandler;
    private final IWiFiConnectedDeviceInfo mWiFiConnectedDeviceInfo;
    private final IWiFiSsidControl mWiFiSsidControl;
    private final IWiFiStateSubscription mWiFiStateSubscription;
    private final ISignalStatusInfo mSignalStatusInfo;
    private final IIVACallHandler mIVACallHandler;
    private final IWiFiPasswordHandler mWiFiPasswordHandler;
    private final IWiFiStatusHandler mWiFiStatusHandler;
    private final ISosCallStateSubscription mSosCallStateSubscription;
    private final ISosCallStateProvider mSosCallStateProvider;

    public TbmServiceAdapter(Subscriptions subscriptions,
                             IAssistCallHandler aCallHandler,
                             IECallHandler eCallHandler,
                             IWiFiSsidControl wiFiSsidControl,
                             IWiFiPasswordHandler wifiPasswordHandler,
                             IWiFiStatusHandler wifiStatusHandler,
                             IIVACallHandler ivaCallHandler) {
        mCallSubscription = subscriptions.getCallStateSubscription();
        mCurrentCallInfo = subscriptions.getCurrentCallInfo();
        mSignalSubscription = subscriptions.getSignalStatusSubscription();
        mSubscriptionSubscription = subscriptions.getSubscriptionStatusSubscription();
        mSubscriptionStatusInfo = subscriptions.getSubscriptionStatusInfo();
        mErrorSubscription = subscriptions.getErrorStatusSubscription();
        mErrorStatusInfo = subscriptions.getErrorStatusInfo();
        mACallHandler = aCallHandler;
        mECallHandler = eCallHandler;
        mWiFiConnectedDeviceInfo = subscriptions.getWiFiConnectedDeviceListSubscription();
        mWiFiSsidControl = wiFiSsidControl;
        mWiFiStateSubscription = subscriptions.getWiFiStateSubscription();
        mWiFiPasswordHandler = wifiPasswordHandler;
        mWiFiStatusHandler = wifiStatusHandler;
        mSignalStatusInfo = subscriptions.getSignalStatusInfo();
        mIVACallHandler = ivaCallHandler;
        mSosCallStateSubscription = subscriptions.getSosCallStateSubscription();
        mSosCallStateProvider = subscriptions.getSosCallStateProvider();
    }

    @Override
    public boolean makeECall() {
        return mECallHandler.makeECall();
    }

    @Override
    public boolean cancelECall() {
        return mECallHandler.cancelECall();
    }

    @Override
    public boolean terminateECall() {
        return mECallHandler.terminateECall();
    }

    @Override
    public boolean makeAssistCall(ECallType callType) {
        return mACallHandler.makeAssistCall(callType);
    }

    @Override
    public boolean startAssistCall() {
        return mACallHandler.startAssistCall();
    }

    @Override
    public boolean cancelAssistCall() {
        return mACallHandler.cancelAssistCall();
    }

    @Override
    public boolean terminateAssistCall() {
        return mACallHandler.terminateAssistCall();
    }

    @Override
    public boolean makeIVACall() {
        return mIVACallHandler.makeIVACall();
    }

    @Override
    public boolean startIVACall() {
        return mIVACallHandler.startIVACall();
    }

    @Override
    public boolean cancelIVACall() {
        return mIVACallHandler.cancelIVACall();
    }

    @Override
    public boolean terminateIVACall() {
        return mIVACallHandler.terminateIVACall();
    }

    @Override
    public ECallStatus getCallState() {
        return mCurrentCallInfo.getCallStatus();
    }

    @Override
    public ECallType getCallType() {
        return mCurrentCallInfo.getCallType();
    }

    @Override
    public ELTEStatus getLTESts() {
        return mSignalStatusInfo.getLteStatus();
    }

    @Override
    public ESignalStrength getSigStat() {
        return mSignalStatusInfo.getSignalStrengthStatus();
    }

    @Override
    public boolean getCallProvisioningEnabled(ECallType callType) {
        return mSubscriptionStatusInfo.getCallProvisioningEnabled(callType);
    }

    @Override
    public boolean registerSubscriptionChange(IFcaSubscriptionChange subscriptionChange) {
        mSubscriptionSubscription.subscribe(subscriptionChange);
        return true;
    }

    @Override
    public boolean unregisterSubscriptionChange(IFcaSubscriptionChange subscriptionChange) {
        mSubscriptionSubscription.unsubscribe(subscriptionChange);
        return true;
    }

    @Override
    public boolean registerCallChange(IFcaCallStateChange fcaCallStateChange) {
        mCallSubscription.subscribe(fcaCallStateChange);
        return true;
    }

    @Override
    public boolean unregisterCallChange(IFcaCallStateChange fcaCallStateChange) {
        mCallSubscription.unsubscribe(fcaCallStateChange);
        return true;
    }

    @Override
    public boolean registerSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) {
        mSignalSubscription.subscribe(fcaSignalStatusChange);
        return true;
    }

    @Override
    public boolean unregisterSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) {
        mSignalSubscription.unsubscribe(fcaSignalStatusChange);
        return true;
    }

    @Override
    public boolean registerErrorChange(IErrorCallBack errorCallBack) {
        mErrorSubscription.subscribe(errorCallBack);
        return true;
    }

    @Override
    public boolean unregisterErrorChange(IErrorCallBack errorCallBack) {
        mErrorSubscription.unsubscribe(errorCallBack);
        return true;
    }

    @Override
    public String getWifiSSID() {
        return mWiFiSsidControl.getWifiSSID();
    }

    @Override
    public boolean setWifiSSID(String wifiSSID) {
        return mWiFiSsidControl.setWifiSSID(wifiSSID);
    }

    @Override
    public boolean registerWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) {
        return mWiFiStateSubscription.subscribe(fcaWiFiStateChange);
    }

    @Override
    public boolean unregisterWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) {
        return mWiFiStateSubscription.unsubscribe(fcaWiFiStateChange);
    }

    @Override
    public String getWifiPassword() {
        return mWiFiPasswordHandler.getPassword();
    }

    @Override
    public boolean setWifiPassword(String password) {
        return mWiFiPasswordHandler.setPassword(password);
    }

    @Override
    public String[] getWifiConnectedDeviceList() {
        return mWiFiConnectedDeviceInfo.getWifiConnectedDeviceList();
    }

    @Override
    public boolean registerDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) {
        return mWiFiConnectedDeviceInfo.subscribe(fcaDeviceListChange);
    }

    @Override
    public boolean unregisterDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) {
        return mWiFiConnectedDeviceInfo.unsubscribe(fcaDeviceListChange);
    }

    @Override
    public EWifiStatus getWiFiSts() {
        return mWiFiStatusHandler.getWifiStatus();
    }

    @Override
    public boolean setWiFiOnOff(boolean wifi) {
        WiFiReqStorage.setWiFiReq(wifi);
        return mWiFiStatusHandler.setWiFiOnOff(wifi);
    }

    /**
     * Return current fail status of Wifi.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    @Override
    public EFailStatus getWiFiFailSts() {
        return mErrorStatusInfo.getWiFiFailSts();
    }

    /**
     * Return current fail status of GPS.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    @Override
    public EFailStatus getGPSFailSts() {
        return mErrorStatusInfo.getGPSFailSts();
    }

    /**
     * Return current fail status of emergency call.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    @Override
    public EFailStatus getEcallFailSts() {
        return mErrorStatusInfo.getEcallFailSts();
    }

    /**
     * Return current fail status of system.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
     */
    @Override
    public EFailStatus getSystemFailSts() {
        return mErrorStatusInfo.getSystemFailSts();
    }

    /**
     * Return current fail status of BUB.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus}
     */
    @Override
    public EBUBFailStatus getBUBFailSts() {
        return mErrorStatusInfo.getBUBFailSts();
    }

    /**
     * Returns current SOS Call Type.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.SOSCallType}
     */
    @Override
    public SOSCallType getSOSCallType() {
        return mSosCallStateProvider.getSosCallType();
    }

    /**
     * Returns current SOS Call Status.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus}
     */
    @Override
    public SOSCallStatus getSOSCallStatus() {
        return mSosCallStateProvider.getSosCallStatus();
    }

    /**
     * Subscribe listener for notifying SOSCallType/SOSCallStatus change.
     *
     * @param sosCallStateChange {@link ISosCallStateChange}
     * @return true if subscription is success, false otherwise
     */
    @Override
    public boolean registerSOSCallChange(ISosCallStateChange sosCallStateChange) {
        return mSosCallStateSubscription.subscribe(sosCallStateChange);
    }

    /**
     * Unsubscribe listener from SOSCallType/SOSCallStatus change notification.
     *
     * @param sosCallStateChange {@link ISosCallStateChange}
     * @return true if unsubscription is success, false otherwise
     */
    @Override
    public boolean unregisterSOSCallChange(ISosCallStateChange sosCallStateChange) {
        return mSosCallStateSubscription.unsubscribe(sosCallStateChange);
    }
}
