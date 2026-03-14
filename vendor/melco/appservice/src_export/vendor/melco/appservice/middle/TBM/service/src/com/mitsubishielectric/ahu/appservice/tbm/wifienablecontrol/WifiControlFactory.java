/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifienablecontrol;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.IWiFiCommandSender;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.IWiFiSsidControl;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiDisabledSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiDisabledSsidController;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiSsidController;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.IWiFiStatusHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiStatusDisabledHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiStatusDisabledListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiStatusHandler;

/**
 * This class creates objects responsible for WiFi control
 * depending on Vehicle Config parameter 'PROXI_USB_CONNECTION_PRESENT'
 */
public final class WifiControlFactory implements IWifiControlFactory {

    private final boolean mIsWifiEnabled;
    private final WiFiSsidController mWifiSsidController;
    private final WiFiStatusHandler mWiFiStatusHandler;

    public WifiControlFactory(
            boolean isWifiEnabled,
            ICpuComSender cpuComSender,
            IWiFiCommandSender wifiCommandSender,
            EArchitectureType architectureType) {
        mIsWifiEnabled = isWifiEnabled;
        mWifiSsidController = new WiFiSsidController(cpuComSender, architectureType);
        mWiFiStatusHandler = new WiFiStatusHandler(wifiCommandSender);
    }

    @Override
    public IWiFiSsidControl createWiFiSsidControl() {
        IWiFiSsidControl wifiSsidControl;
        if (mIsWifiEnabled) {
            wifiSsidControl = mWifiSsidController;
        } else {
            wifiSsidControl = new WiFiDisabledSsidController();
        }
        return wifiSsidControl;
    }

    @Override
    public IWiFiSsidChangeListener createWiFiSsidChangeListener() {
        IWiFiSsidChangeListener wiFiSsidChangeListener;
        if (mIsWifiEnabled) {
            wiFiSsidChangeListener = mWifiSsidController;
        } else {
            wiFiSsidChangeListener = new WiFiDisabledSsidChangeListener();
        }
        return wiFiSsidChangeListener;
    }

    @Override
    public IWiFiStatusProcessorListener createWiFiStatusProcessorListener() {
        IWiFiStatusProcessorListener wiFiStatusListener;
        if (mIsWifiEnabled) {
            wiFiStatusListener = mWiFiStatusHandler;
        } else {
            wiFiStatusListener = new WiFiStatusDisabledListener();
        }
        return wiFiStatusListener;
    }

    @Override
    public IWiFiStatusHandler createWiFiStatusHandler() {
        IWiFiStatusHandler wiFiStatusHandler;
        if (mIsWifiEnabled) {
            wiFiStatusHandler = mWiFiStatusHandler;
        } else {
            wiFiStatusHandler = new WiFiStatusDisabledHandler();
        }
        return wiFiStatusHandler;
    }
}
