/**
 * @file WiFiClientSettingsReceiverTest.java
 * @brief Test class for WiFiClientSettingsReceiver
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.preference.PreferenceManager;

import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, PreferenceManager.class, Bitmap.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class WiFiClientSettingsReceiverTest extends TestCase {

    WiFiClientSettingsReceiver mWiFiClientSettingsReceiver;

    @Mock
    Context mContext;

    @Mock
    LogUtility mLogUtility;

    @Mock
    ScreenResolution mScreenResolution;

    @Mock
    PopupManager mPopupManager;

    @Mock
    Intent mIntent;

    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    IWifiClientPopupPresenter iWifiClientPopupPresenter;

    @Mock
    WifiClientSettingsActivity wifiClientSettingsActivity;

    @Mock
    PackageManager packageManager;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(PreferenceManager.class);


        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(wifiClientSettingsActivity.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage("com.mitsubishielectric.ahu.app.vehicle")).thenReturn(mIntent);
        mWiFiClientSettingsReceiver = new WiFiClientSettingsReceiver(wifiClientSettingsActivity);

    }

    @Test
    public void test_onReceive_if() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mIntent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(Const.ACTION_OTA_UPDATE_HAS_INTERRUPTED);
        when(PreferenceManager.getDefaultSharedPreferences(mContext)).thenReturn(sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        mWiFiClientSettingsReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_ifElseIf() throws Exception {
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(mIntent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.WIFI_CLIENT_EXIT_INTENT);
        when(PreferenceManager.getDefaultSharedPreferences(mContext)).thenReturn(sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        mWiFiClientSettingsReceiver.onReceive(mContext, mIntent);
    }


    @Test
    public void test_onReceive_ifElse() throws Exception {
        when(mIntent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(true);
        when(mIntent.getAction()).thenReturn("");
        mWiFiClientSettingsReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        when(mIntent.hasCategory(Const.CATEGORY_WIFI_UPDATE)).thenReturn(false);
        when(mIntent.getAction()).thenReturn("");
        mWiFiClientSettingsReceiver.onReceive(mContext, mIntent);
    }

}