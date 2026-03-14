/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifienablecontrol;

import static org.hamcrest.core.IsInstanceOf.instanceOf;
import static org.junit.Assert.assertThat;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender.IWiFiCommandSender;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiDisabledSsidChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiDisabledSsidController;
import com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol.WiFiSsidController;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiStatusDisabledHandler;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiStatusDisabledListener;
import com.mitsubishielectric.ahu.appservice.tbm.wifistatushandler.WiFiStatusHandler;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class WifiControlFactoryTest {

    @Mock
    private ICpuComSender mCpuComSenderMock;

    @Mock
    private IWiFiCommandSender mWifiCommandSenderMock;

    private WifiControlFactory mFactory;

    @Test
    public void createWiFiSsidControl() {
        createFactory(true);
        assertThat(mFactory.createWiFiSsidControl(), instanceOf(WiFiSsidController.class));
    }

    @Test
    public void createDisabledWiFiSsidControl() {
        createFactory(false);
        assertThat(mFactory.createWiFiSsidControl(), instanceOf(WiFiDisabledSsidController.class));
    }

    @Test
    public void createWiFiSsidChangeListener() {
        createFactory(true);
        assertThat(mFactory.createWiFiSsidChangeListener(), instanceOf(WiFiSsidController.class));
    }

    @Test
    public void createDisabledWiFiSsidChangeListener() {
        createFactory(false);
        assertThat(mFactory.createWiFiSsidChangeListener(), instanceOf(WiFiDisabledSsidChangeListener.class));
    }

    @Test
    public void createWiFiStatusHandler() {
        createFactory(true);
        assertThat(mFactory.createWiFiStatusHandler(), instanceOf(WiFiStatusHandler.class));
    }

    @Test
    public void createDisabledWiFiStatusHandler() {
        createFactory(false);
        assertThat(mFactory.createWiFiStatusHandler(), instanceOf(WiFiStatusDisabledHandler.class));
    }

    @Test
    public void createWiFiStatusProcessorListener() {
        createFactory(true);
        assertThat(mFactory.createWiFiStatusProcessorListener(), instanceOf(WiFiStatusHandler.class));
    }

    @Test
    public void createDisabledWiFiStatusProcessorListener() {
        createFactory(false);
        assertThat(mFactory.createWiFiStatusProcessorListener(), instanceOf(WiFiStatusDisabledListener.class));
    }

    private void createFactory(boolean wifiEnabled) {
        mFactory = new WifiControlFactory(wifiEnabled, mCpuComSenderMock,
                mWifiCommandSenderMock, EArchitectureType.ATL_MI);
    }
}
