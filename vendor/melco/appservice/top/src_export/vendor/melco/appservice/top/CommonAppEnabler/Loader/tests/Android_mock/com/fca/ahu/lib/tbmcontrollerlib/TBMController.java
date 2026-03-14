/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.tbmcontrollerlib;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.fca.uconnect.managers.ITBMController;

public final class TBMController implements ITBMController {

    public TBMController(IFcaTbmControlService serviceConnection) {
    }

	@Override
    public String getManagerVersion() {
        return "1";
    }

	@Override
    public boolean setWiFiOnOff(boolean wifi) {
		return false;
	}

	@Override
    public boolean getPrivacyMode() {
		return false;
	}

	@Override
    public boolean setPrivacyMode(boolean privacyMode) {
		return false;
	}

	@Override
    public String getWiFiSSID() {
		return null;
	}

	@Override
    public boolean setWiFiSSID(final String WiFiSSID) {
		return false;
	}

	@Override
    public String getWiFiPassword() {
		return null;
	}

	@Override
    public boolean setWiFiPassword(final String Password) {
		return false;
	}

	@Override
    public String[] getWiFiConnectedDeviceList() {
		return null;
	}

	@Override
    public boolean tbmReset(final int Reset_Type){
		return false;
	}

	@Override
    public boolean makeAssistCall(final int Call_Type){
		return false;
	}

	@Override
    public boolean makeEcall() {
		return false;
	}

	@Override
    public boolean makeIVAcall() {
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
    public int getCallState() {
		return -1;
	}

	@Override
    public int getCallType() {
		return -1;
	}

	@Override
    public int getWiFiSts() {
		return -1;
	}

	@Override
    public int getLTESts() {
		return -1;
	}

	@Override
    public int  getSigStat() {
		return -1;
	}

	@Override
    public boolean getConciergeEnabled() {
		return false;
	}

	@Override
    public boolean getCallProvisioningEnabled(final int Call_Type){
		return false;
	}

	@Override
    public boolean getWiFiFailSts() {
		return false;
	}

	@Override
    public int getBUBFailSts() {
		return -1;
	}

	@Override
    public boolean getGPSFailSts() {
		return false;
	}

	@Override
    public boolean getEcallFailSts() {
		return false;
	}

	@Override
    public boolean getSystemFailSts() {
		return false;
	}

	@Override
    public boolean registerResetCallback(final FcaResetCallBack callBack) {
		return false;
	}

	@Override
    public boolean unregisterResetCallback(final FcaResetCallBack callBack) {
		return false;
	}

	@Override
    public boolean registerWiFiStateChange(final FcaWiFiStateChange fcaWiFiStateChange) {
		return false;
	}

	@Override
    public boolean unregisterWiFiStateChange(final FcaWiFiStateChange fcaWiFiStateChange) {
		return false;
	}

	@Override
    public boolean registerPrivacyModeChange(final FcaPrivacyModeChange fcaPrivacyModeChange) {
		return false;
	}

	@Override
    public boolean unregisterPrivacyModeChange(final FcaPrivacyModeChange fcaPrivacyModeChange) {
		return false;
	}

	@Override
    public boolean registerSignalStatusChange(final FcaSignalStatusChange fcaSignalStatusChange) {
		return false;
	}

	@Override
    public boolean unregisterSignalStatusChange(final FcaSignalStatusChange fcaSignalStatusChange) {
		return false;
	}

	@Override
    public boolean registerDeviceListChange(final FcaDeviceListChange fcaDeviceListChange) {
		return false;
	}

	@Override
    public boolean unregisterDeviceListChange(final FcaDeviceListChange fcaDeviceListChange) {
		return false;
	}

	@Override
    public boolean registerCallChange(final FcaCallStateChange fcaCallStateChange) {
		return false;
	}

	@Override
    public boolean unregisterCallChange(final FcaCallStateChange fcaCallStateChange) {
		return false;
	}

	@Override
    public boolean registerSubscriptionChange(final FcaSubscriptionChange subscriptionChange) {
		return false;
	}

	@Override
    public boolean unregisterSubscriptionChange(final FcaSubscriptionChange subscriptionChange) {
		return false;
	}

	@Override
    public boolean registerErrorChange(final ErrorCallBack errorCallBack) {
		return false;
	}

	@Override
    public boolean unregisterErrorChange(final ErrorCallBack errorCallBack) {
		return false;
	}   
}
