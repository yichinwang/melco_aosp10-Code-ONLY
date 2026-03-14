/**
 * @file WifiClientSettingsDriverDistractionPopupTest.java
 * @brief Test class for WifiClientSettingsDriverDistractionPopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsAudioModeManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientBasePopupHandler;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WifiClientPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, WifiClientPopupPresenter.class, WifiClientSettingsAudioModeManager.class, WiFiDetailsPresenter.class, Bitmap.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class WifiClientSettingsDriverDistractionPopupTest extends TestCase {

    WifiClientSettingsDriverDistractionPopup mWifiClientSettingsDriverDistractionPopup;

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
    IWiFiDetailsPresenter sWiFiDetailsPresenter;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(WiFiDetailsPresenter.class);
        PowerMockito.mockStatic(WifiClientSettingsAudioModeManager.class);
        PowerMockito.mockStatic(WifiClientPopupPresenter.class);


        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(WiFiDetailsPresenter.getInstance()).thenReturn(sWiFiDetailsPresenter);
        when(WifiClientSettingsAudioModeManager.getInstance()).thenReturn(mock(WifiClientSettingsAudioModeManager.class));
        when(WifiClientPopupPresenter.getInstance()).thenReturn(iWifiClientPopupPresenter);
        mWifiClientSettingsDriverDistractionPopup = new WifiClientSettingsDriverDistractionPopup(mContext);


        Field pm = WifiClientBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mWifiClientSettingsDriverDistractionPopup, iWifiClientPopupPresenter);
    }

    @Test
    public void test_show_if() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(iWifiClientPopupPresenter.showPopup(anyInt(), ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(1);
        mWifiClientSettingsDriverDistractionPopup.show(new WifiClientData());
    }

    @Test
    public void test_showPopup_if() {
        Whitebox.setInternalState(mWifiClientSettingsDriverDistractionPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(iWifiClientPopupPresenter.showPopup(anyInt(), ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(1);
        mWifiClientSettingsDriverDistractionPopup.showPopup(new WifiClientData());
    }

    @Test
    public void test_dismissPopup_ifIf() throws Exception {
        when(iWifiClientPopupPresenter.dismissPopup(WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION)).thenReturn(true);
        Whitebox.setInternalState(mWifiClientSettingsDriverDistractionPopup, "mPopupServicePresenter", iWifiClientPopupPresenter);
        mWifiClientSettingsDriverDistractionPopup.dismissPopup();
    }

    @Test
    public void test_dismissPopup_ifElse() throws Exception {
        when(iWifiClientPopupPresenter.dismissPopup(WifiClientSettingsHmiConstants.POPUP_WC_DRIVER_DISTRACTION)).thenReturn(false);
        Whitebox.setInternalState(mWifiClientSettingsDriverDistractionPopup, "mPopupServicePresenter", iWifiClientPopupPresenter);
        mWifiClientSettingsDriverDistractionPopup.dismissPopup();
    }

    @Test
    public void test_dismissPopup_else() throws Exception {
        Whitebox.setInternalState(mWifiClientSettingsDriverDistractionPopup, "mPopupServicePresenter", (Object[]) null);
        mWifiClientSettingsDriverDistractionPopup.dismissPopup();
    }

    @Test
    public void test_registerReceiver() throws Exception {
        Whitebox.setInternalState(mWifiClientSettingsDriverDistractionPopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mWifiClientSettingsDriverDistractionPopup, "registerReceiver");
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mWifiClientSettingsDriverDistractionPopup, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive_if() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupReceiver connectionDelayPopUpReceiver = new WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.wificlientsettings.action.UPDATE_CLOSE");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_elseIf() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupReceiver connectionDelayPopUpReceiver = new WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.wificlientsettings.action.ACTION_LAYOUT");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupReceiver connectionDelayPopUpReceiver = new WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupReceiver();
        when(mIntent.getAction()).thenReturn("");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onListViewGetView() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupListener connectionDelayPopListener = mWifiClientSettingsDriverDistractionPopup.new WifiClientSettingsDriverDistractionPopupListener();
        connectionDelayPopListener.onListViewGetView(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupListener connectionDelayPopListener = mWifiClientSettingsDriverDistractionPopup.new WifiClientSettingsDriverDistractionPopupListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupListener connectionDelayPopListener = mWifiClientSettingsDriverDistractionPopup.new WifiClientSettingsDriverDistractionPopupListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_secondElse() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupListener connectionDelayPopListener = mWifiClientSettingsDriverDistractionPopup.new WifiClientSettingsDriverDistractionPopupListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }


    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        WifiClientSettingsDriverDistractionPopup.WifiClientSettingsDriverDistractionPopupListener connectionDelayPopListener = mWifiClientSettingsDriverDistractionPopup.new WifiClientSettingsDriverDistractionPopupListener();
        connectionDelayPopListener.onSeekBarProgressChanged(1, 1, 1);
    }
}