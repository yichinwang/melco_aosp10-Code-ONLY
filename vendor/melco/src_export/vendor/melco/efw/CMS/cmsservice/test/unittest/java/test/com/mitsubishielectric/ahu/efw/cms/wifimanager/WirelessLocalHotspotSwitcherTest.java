package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.DISABLING;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.ENABLING;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.RETRIEVE_WLAN_TIME_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.any;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsImpl;

public class WirelessLocalHotspotSwitcherTest extends BaseLogCompareTest {

    private WifiManager wifiManager;
    private WirelessLocalHotspotSwitcher mSwitcher;

    @Override
    public MockCmsImpl getService() {
        return super.getService();
    }

    public void testStartLocalHotspot() {
        mSwitcher.start(new WifiConfiguration());
        verify(wifiManager, ONCE).startSoftAp(any(WifiConfiguration.class));
    }

    public void testStartLocalHotspotWhenStateIsEnabled() {
        mSwitcher.start(new WifiConfiguration());
        mSwitcher.start(new WifiConfiguration());
        verify(wifiManager,ONCE).startSoftAp(any(WifiConfiguration.class));
    }

    public void testStartLocalHotspotWhenError() {
        doAnswer(i -> false).when(wifiManager).startSoftAp(any());
        assertEquals(DISABLED, mSwitcher.getState());

        mSwitcher.start(new WifiConfiguration());

        verify(wifiManager,ONCE).startSoftAp(any(WifiConfiguration.class));
        assertEquals(DISABLED, mSwitcher.getState());
    }

    public void testForceDisableIfStopLocalHotspotError() {
        doAnswer(i -> false).when(wifiManager).stopSoftAp();

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        mSwitcher.onEvent(wifiIntent);

        assertEquals(ENABLED, mSwitcher.getState());

        mSwitcher.stop();
        assertEquals(DISABLED, mSwitcher.getState());
    }

    public void testStopLocalHotspot() {
        mSwitcher.start(new WifiConfiguration());
        verify(wifiManager, ONCE).startSoftAp(any(WifiConfiguration.class));
        assertEquals(ENABLING, mSwitcher.getState());

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        mSwitcher.onEvent(wifiIntent);

        mSwitcher.stop();
        verify(wifiManager, ONCE).stopSoftAp();
        assertEquals(DISABLING, mSwitcher.getState());

        wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_DISABLED);
        mSwitcher.onEvent(wifiIntent);

        assertEquals(DISABLED, mSwitcher.getState());
    }

    public void testFailedLocalHotspot() {
        mSwitcher.start(new WifiConfiguration());
        verify(wifiManager, ONCE).startSoftAp(any(WifiConfiguration.class));
        assertEquals(ENABLING, mSwitcher.getState());

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
        mSwitcher.onEvent(wifiIntent);

        assertEquals(DISABLED, mSwitcher.getState());
    }

    public void testRejectStartIfStateIsNotStable() {
        generateApStateChanged(WifiManager.WIFI_AP_STATE_ENABLED);

        mSwitcher.stop();
        assertEquals(DISABLING, mSwitcher.getState());

        mSwitcher.start(new WifiConfiguration());
        assertEquals(DISABLING, mSwitcher.getState());

        //process wait start
        generateApStateChanged(WifiManager.WIFI_AP_STATE_DISABLED);
        assertEquals(ENABLING, mSwitcher.getState());
    }

    public void testRejectStopIfStateIsNotStable() {
        mSwitcher.start(new WifiConfiguration());
        assertEquals(ENABLING, mSwitcher.getState());

        mSwitcher.stop();
        assertEquals(ENABLING, mSwitcher.getState());

        //process wait stop
        generateApStateChanged(WifiManager.WIFI_AP_STATE_ENABLED);
        assertEquals(DISABLING, mSwitcher.getState());
    }

    public void testSwitcherStateOnAppStart() {
        generateApStateChanged(WifiManager.WIFI_AP_STATE_ENABLED);
        assertEquals(ENABLED, mSwitcher.getState());

        mSwitcher.onAppStart();
        assertEquals(DISABLED, mSwitcher.getState());
    }


    public void generateApStateChanged(int apState) {
        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, apState);
        mSwitcher.onEvent(wifiIntent);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        wifiManager = getWifiManager();
        doAnswer(i -> true).when(wifiManager).startSoftAp(any());
        doAnswer(i -> true).when(wifiManager).stopSoftAp();

        mSwitcher = getWirelessLocalHotspotSwitcher();

        SharedPreferences.Editor editor = getContext().getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 500);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();
    }
}
