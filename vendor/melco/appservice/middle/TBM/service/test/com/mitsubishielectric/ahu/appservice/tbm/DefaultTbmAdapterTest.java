/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.tbm.subscriptions.Subscriptions;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DefaultTbmAdapterTest {

    @Spy
    private final Subscriptions mSubscriptions = new Subscriptions();

    @Mock
    private IFcaWiFiStateChange mWiFiStateChange;

    @Mock
    private IFcaDeviceListChange mDeviceListChange;

    @Mock
    private ISosCallStateChange mSosCallStateChange;

    private DefaultTbmAdapter mTbmAdapter = new DefaultTbmAdapter();

    @Test
    public void testDefaultTbmAdapter() {
        Assert.assertFalse(mTbmAdapter.makeECall());
        Assert.assertFalse(mTbmAdapter.makeAssistCall(ECallType.TYPE_CALL_ASSIST));
        Assert.assertFalse(mTbmAdapter.makeIVACall());
        Assert.assertFalse(mTbmAdapter.startAssistCall());
        Assert.assertFalse(mTbmAdapter.startIVACall());
        Assert.assertFalse(mTbmAdapter.cancelECall());
        Assert.assertFalse(mTbmAdapter.cancelAssistCall());
        Assert.assertFalse(mTbmAdapter.cancelIVACall());
        Assert.assertFalse(mTbmAdapter.terminateECall());
        Assert.assertFalse(mTbmAdapter.terminateAssistCall());
        Assert.assertFalse(mTbmAdapter.terminateIVACall());

        Assert.assertEquals(ECallStatus.STATE_CALL_SNA, mTbmAdapter.getCallState());
        Assert.assertEquals(ECallType.TYPE_CALL_SNA, mTbmAdapter.getCallType());
        Assert.assertEquals(ELTEStatus.STATE_LTE_UNKNOWN, mTbmAdapter.getLTESts());
        Assert.assertEquals(ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA, mTbmAdapter.getSigStat());

        Assert.assertFalse(mTbmAdapter.getCallProvisioningEnabled(ECallType.TYPE_CALL_ASSIST));
        Assert.assertFalse(mTbmAdapter.registerSubscriptionChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterSubscriptionChange(null));
        Assert.assertFalse(mTbmAdapter.registerCallChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterCallChange(null));
        Assert.assertFalse(mTbmAdapter.registerSignalStatusChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterSignalStatusChange(null));
        Assert.assertFalse(mTbmAdapter.registerErrorChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterErrorChange(null));
        Assert.assertFalse(mTbmAdapter.registerWiFiStateChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterWiFiStateChange(null));
        Assert.assertFalse(mTbmAdapter.registerDeviceListChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterDeviceListChange(null));

        Assert.assertFalse(mTbmAdapter.setWifiSSID("anyString"));
        Assert.assertEquals("", mTbmAdapter.getWifiSSID());
        Assert.assertFalse(mTbmAdapter.setWifiPassword("anyPassword"));
        Assert.assertEquals("", mTbmAdapter.getWifiPassword());
        Assert.assertEquals(0, mTbmAdapter.getWifiConnectedDeviceList().length);

        Assert.assertEquals(EWifiStatus.WIFI_STS_SNA, mTbmAdapter.getWiFiSts());
        Assert.assertEquals(EFailStatus.DEFAULT, mTbmAdapter.getWiFiFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, mTbmAdapter.getGPSFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, mTbmAdapter.getEcallFailSts());
        Assert.assertEquals(EFailStatus.DEFAULT, mTbmAdapter.getSystemFailSts());
        Assert.assertEquals(EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT, mTbmAdapter.getBUBFailSts());
        Assert.assertFalse(mTbmAdapter.setWiFiOnOff(false));

        Assert.assertFalse(mTbmAdapter.registerSOSCallChange(null));
        Assert.assertFalse(mTbmAdapter.unregisterSOSCallChange(null));
        Assert.assertEquals(SOSCallType.TYPE_SOSCALL_SNA, mTbmAdapter.getSOSCallType());
        Assert.assertEquals(SOSCallStatus.STATE_SOSCALL_SNA, mTbmAdapter.getSOSCallStatus());
    }

    @Test
    public void testInitWithSubscriptions() {
        mTbmAdapter = new DefaultTbmAdapter(mSubscriptions);

        Assert.assertTrue(mTbmAdapter.registerSubscriptionChange(null));
        Assert.assertTrue(mTbmAdapter.unregisterSubscriptionChange(null));
        Assert.assertTrue(mTbmAdapter.registerCallChange(null));
        Assert.assertTrue(mTbmAdapter.unregisterCallChange(null));
        Assert.assertTrue(mTbmAdapter.registerSignalStatusChange(null));
        Assert.assertTrue(mTbmAdapter.unregisterSignalStatusChange(null));
        Assert.assertTrue(mTbmAdapter.registerErrorChange(null));
        Assert.assertTrue(mTbmAdapter.unregisterErrorChange(null));
        Assert.assertTrue(mTbmAdapter.registerWiFiStateChange(mWiFiStateChange));
        Assert.assertTrue(mTbmAdapter.unregisterWiFiStateChange(mWiFiStateChange));
        Assert.assertTrue(mTbmAdapter.registerDeviceListChange(mDeviceListChange));
        Assert.assertTrue(mTbmAdapter.unregisterDeviceListChange(mDeviceListChange));
        Assert.assertTrue(mTbmAdapter.registerSOSCallChange(mSosCallStateChange));
        Assert.assertTrue(mTbmAdapter.unregisterSOSCallChange(mSosCallStateChange));
    }
}
