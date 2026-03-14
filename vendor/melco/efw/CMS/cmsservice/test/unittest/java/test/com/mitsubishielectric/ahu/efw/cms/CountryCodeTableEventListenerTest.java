/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.RETRIEVE_WLAN_TIME_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUBSTITUTE_COUNTRY_CODE_TABLE_NAME;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_ENABLED;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.FileObserver;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;

import org.junit.Test;

import java.io.File;

public class CountryCodeTableEventListenerTest extends BaseLogCompareTest {
    @Test
    public void testOnEventWifiApEnabled() {
        CmsContext context = getContext();
        mockWlanDrvState();
        WifiManager wifiService = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);

        ConnectionManagementServiceImpl cms = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> WIFI_AP_STATE_ENABLED).when(wifiService).getWifiApState();

        SharedPreferences prefs = mock(SharedPreferences.class);
        doAnswer(i -> "/data/user/0/com.mitsubishielectric.ahu.efw.cms/")
                .when(prefs).getString(anyString(), anyString());
        IWifiManager cmsWifiManager =  getContext().getLocalService(IWifiManager.class);
        cmsWifiManager.startWirelessLocalHotspot(new WifiConfiguration());

        CountryCodeTableEventListener mEventListener = new CountryCodeTableEventListener(context,
                cms);
        CountryCodeTableListener mListener = new CountryCodeTableListener(mEventListener, context);

        File file = new File(DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH
                + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);
        mListener.startObserving();
        mEventListener.onEvent(FileObserver.CLOSE_WRITE, file);
        mListener.stopObserving();

        verify(cmsWifiManager, ONCE).stopWirelessLocalHotspot();
        verify(cms, ONCE).setupWifiApWithMode(anyInt(), any());
    }

    public void testOnEventWifiApDisabled() {
        CmsContext context = getContext();
        mockWlanDrvState();
        WifiManager wifiService = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);

        ConnectionManagementServiceImpl cms = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> WIFI_AP_STATE_DISABLED).when(wifiService).getWifiApState();

        SharedPreferences prefs = mock(SharedPreferences.class);
        doAnswer(i -> "/data/user/0/com.mitsubishielectric.ahu.efw.cms/")
                .when(prefs).getString(anyString(), anyString());
        CountryCodeTableEventListener mEventListener = new CountryCodeTableEventListener(context,
                cms);
        CountryCodeTableListener mListener = new CountryCodeTableListener(mEventListener, context);

        File file = new File(DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH
                + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);
        mListener.startObserving();
        mEventListener.onEvent(FileObserver.CLOSE_WRITE, file);
        mListener.stopObserving();

        verify(cms, never()).stopWifiAp();
        verify(cms, never()).setupWifiApWithMode(anyInt(), any());
    }

    public void testOnEventIncorrectPath() {
        CmsContext context = getContext();
        mockWlanDrvState();
        WifiManager wifiService = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);

        ConnectionManagementServiceImpl cms = mock(ConnectionManagementServiceImpl.class);
        doAnswer(i -> WIFI_AP_STATE_ENABLED).when(wifiService).getWifiApState();

        SharedPreferences prefs = mock(SharedPreferences.class);
        doAnswer(i -> "/data/user/0/com.mitsubishielectric.ahu.efw.cms/")
                .when(prefs).getString(anyString(), anyString());
        CountryCodeTableEventListener mEventListener = new CountryCodeTableEventListener(context,
                cms);
        CountryCodeTableListener mListener = new CountryCodeTableListener(mEventListener, context);

        File file = new File(DEFAULT_COUNTRY_CODE_TABLE_ROOT_PATH
                + SUBSTITUTE_COUNTRY_CODE_TABLE_NAME);
        mListener.startObserving();
        file.delete();
        mListener.stopObserving();

        verify(cms, never()).stopWifiAp();
        verify(cms, never()).setupWifiApWithMode(anyInt(), any());
    }

    private void mockWlanDrvState() {
        SharedPreferences.Editor editor = getContext().getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 500);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();
    }
}
