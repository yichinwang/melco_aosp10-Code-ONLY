/**
 * @file IncorrectPasswordPopupTest.java
 * @brief Test class for IncorrectPasswordPopup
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

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientBasePopupHandler;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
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
@PrepareForTest({LogUtility.class, WiFiDetailsPresenter.class, Bitmap.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class IncorrectPasswordPopupTest extends TestCase {
    IncorrectPasswordPopup mIncorrectPasswordPopup;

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


        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(WiFiDetailsPresenter.getInstance()).thenReturn(sWiFiDetailsPresenter);

        mIncorrectPasswordPopup = new IncorrectPasswordPopup(mContext);


        Field pm = WifiClientBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mIncorrectPasswordPopup, iWifiClientPopupPresenter);
    }

    @Test
    public void test_show_if() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(iWifiClientPopupPresenter.showPopup(anyInt(), ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(1);
        mIncorrectPasswordPopup.show(new WifiClientData());
    }

    @Test
    public void test_show_else() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(iWifiClientPopupPresenter.showPopup(anyInt(), ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(1);
        Whitebox.setInternalState(mIncorrectPasswordPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        mIncorrectPasswordPopup.show(new WifiClientData());
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mIncorrectPasswordPopup, "mPopupServicePresenter", mock(IWifiClientPopupPresenter.class));
        mIncorrectPasswordPopup.dismissPopup();
    }

    @Test
    public void test_registerReceiver() throws Exception {
        Whitebox.setInternalState(mIncorrectPasswordPopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mIncorrectPasswordPopup, "registerReceiver");
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mIncorrectPasswordPopup, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive_if() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupReceiver connectionDelayPopUpReceiver = new IncorrectPasswordPopup.IncorrectPasswordPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.wificlientsettings.action.ACTION_OK");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupReceiver connectionDelayPopUpReceiver = new IncorrectPasswordPopup.IncorrectPasswordPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.wificlientsettings.action.UPDATE_CLOSE");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupReceiver connectionDelayPopUpReceiver = new IncorrectPasswordPopup.IncorrectPasswordPopupReceiver();
        when(mIntent.getAction()).thenReturn("");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onListViewGetView() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupListener connectionDelayPopListener = mIncorrectPasswordPopup.new IncorrectPasswordPopupListener();
        connectionDelayPopListener.onListViewGetView(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_firstIf() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupListener connectionDelayPopListener = mIncorrectPasswordPopup.new IncorrectPasswordPopupListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN, 1, 1);
    }

    @Test
    public void test_onStateChanged_secondIf() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupListener connectionDelayPopListener = mIncorrectPasswordPopup.new IncorrectPasswordPopupListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_secondElse() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupListener connectionDelayPopListener = mIncorrectPasswordPopup.new IncorrectPasswordPopupListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        IncorrectPasswordPopup.IncorrectPasswordPopupListener connectionDelayPopListener = mIncorrectPasswordPopup.new IncorrectPasswordPopupListener();
        connectionDelayPopListener.onSeekBarProgressChanged(1, 1, 1);
    }
}