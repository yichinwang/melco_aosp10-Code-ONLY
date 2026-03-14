/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifienablecontrol;

import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifissid.IWiFiSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wifistatus.IWiFiStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.IWiFiSsidControl;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.IWiFiStatusHandler;

/**
 * This interface represents factory which creates objects that are responsible
 * for WiFi connection related request handling
 */
public interface IWifiControlFactory {

    /**
     * create WiFi SSID controller
     */
    IWiFiSsidControl createWiFiSsidControl();

    /**
     * create WiFi SSID change listener
     */
    IWiFiSsidChangeListener createWiFiSsidChangeListener();

    /**
     * create WiFi status listener
     */
    IWiFiStatusProcessorListener createWiFiStatusProcessorListener();

    /**
     * create WiFi status handler
     */
    IWiFiStatusHandler createWiFiStatusHandler();
}
