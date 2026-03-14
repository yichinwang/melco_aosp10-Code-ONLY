/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifistatesubscription;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.EWifiStatus;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaWiFiStateChange;
import com.mitsubishielectric.ahu.appservice.tbm.TbmService;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class WiFiStateSubscriptionTest {

    private final String mTargetSSID = "Some_Fancy_SSID";
    private final EWifiStatus mTargetWifiStatus = EWifiStatus.WIFI_STS_ON;

    private WiFiStateSubscription mWiFiStateSubscription;

    @Mock
    IFcaWiFiStateChange mListenerMock1;

    @Mock
    IFcaWiFiStateChange mListenerMock2;

    @Before
    public void setUp() throws Exception {
        mWiFiStateSubscription = new WiFiStateSubscription();
    }

    @Test
    public void subscribe() throws RemoteException {
        mWiFiStateSubscription.onSsidChanged(mTargetSSID);
        mWiFiStateSubscription.onWiFiStatusChanged(mTargetWifiStatus);
        boolean isSubscribed = mWiFiStateSubscription.subscribe(mListenerMock1);
        assert (isSubscribed);
        verify(mListenerMock1, times(1)).onWiFiSSIDChanged(mTargetSSID);
    }

    @Test
    public void subscribeNull() throws RemoteException {
        mWiFiStateSubscription.onSsidChanged(mTargetSSID);
        mWiFiStateSubscription.onWiFiStatusChanged(mTargetWifiStatus);
        boolean isSubscribed = mWiFiStateSubscription.subscribe(null);
        assertFalse(isSubscribed);
        verify(mListenerMock1, times(0)).onWiFiSSIDChanged(mTargetSSID);
    }

    @Test
    public void unsubscribe() throws RemoteException {
        mWiFiStateSubscription.onSsidChanged(mTargetSSID);
        mWiFiStateSubscription.onWiFiStatusChanged(mTargetWifiStatus);
        mWiFiStateSubscription.subscribe(mListenerMock1);
        boolean isUnSubscribed = mWiFiStateSubscription.unsubscribe(mListenerMock1);
        assertTrue(isUnSubscribed);
        verify(mListenerMock1, times(1)).onWiFiSSIDChanged(mTargetSSID);
    }

    @Test
    public void unsubscribeFalse() throws RemoteException {
        mWiFiStateSubscription.onSsidChanged(mTargetSSID);
        mWiFiStateSubscription.onWiFiStatusChanged(mTargetWifiStatus);
        mWiFiStateSubscription.subscribe(mListenerMock1);
        boolean isUnSubscribed = mWiFiStateSubscription.unsubscribe(mListenerMock2);
        assert (!isUnSubscribed);
        verify(mListenerMock1, times(1)).onWiFiSSIDChanged(mTargetSSID);
    }

    @Test
    public void unsubscribeNull() throws RemoteException {
        mWiFiStateSubscription.onSsidChanged(mTargetSSID);
        mWiFiStateSubscription.onWiFiStatusChanged(mTargetWifiStatus);
        mWiFiStateSubscription.subscribe(mListenerMock1);
        boolean isUnSubscribed = mWiFiStateSubscription.unsubscribe(null);
        assert (!isUnSubscribed);
        verify(mListenerMock1, times(1)).onWiFiSSIDChanged(mTargetSSID);
    }

    @Test
    public void testOnPasswordChanged() throws RemoteException {
        mWiFiStateSubscription.onPasswordChanged("testPass");
        mWiFiStateSubscription.subscribe(mListenerMock1);
        verify(mListenerMock1, times(0)).onWiFiPasswordChanged("testPass");
        mWiFiStateSubscription.onPasswordChanged("newPassword");
        verify(mListenerMock1, times(1)).onWiFiPasswordChanged("newPassword");
    }

    @Test
    public void testOnWifiStatusChanged() throws RemoteException {
        mWiFiStateSubscription.onWiFiStatusChanged(EWifiStatus.WIFI_STS_ON);
        mWiFiStateSubscription.subscribe(mListenerMock1);
        verify(mListenerMock1, times(1)).onWiFiStsChanged(EWifiStatus.WIFI_STS_ON);
        mWiFiStateSubscription.onWiFiStatusChanged(EWifiStatus.WIFI_STS_OFF);
        verify(mListenerMock1, times(1)).onWiFiStsChanged(EWifiStatus.WIFI_STS_OFF);
    }

    @Test
    public void testOnWifiSsidChanged() throws RemoteException {
        mWiFiStateSubscription.onSsidChanged(mTargetSSID);
        mWiFiStateSubscription.subscribe(mListenerMock1);
        verify(mListenerMock1, times(1)).onWiFiSSIDChanged(mTargetSSID);
        mWiFiStateSubscription.onSsidChanged("someNewSSID");
        verify(mListenerMock1, times(1)).onWiFiSSIDChanged("someNewSSID");
    }
}
