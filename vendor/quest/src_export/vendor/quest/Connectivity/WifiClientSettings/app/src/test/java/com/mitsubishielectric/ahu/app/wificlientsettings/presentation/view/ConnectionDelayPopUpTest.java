/**
 * @file ConnectionDelayPopUpTest.java
 * @brief Test class for ConnectionDelayPopUp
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
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWifiClientPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
@PrepareForTest({LogUtility.class, Bitmap.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class ConnectionDelayPopUpTest {

    ConnectionDelayPopUp mConnectionDelayPopUp;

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


    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);


        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));

        mConnectionDelayPopUp = new ConnectionDelayPopUp(mContext);


        Field pm = WifiClientBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mConnectionDelayPopUp, iWifiClientPopupPresenter);
    }

    @Test
    public void test_show_if() {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(iWifiClientPopupPresenter.showPopup(anyInt(), ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(1);
        mConnectionDelayPopUp.show(new WifiClientData());
    }

    @Test
    public void test_show_else() {
        mConnectionDelayPopUp.show(null);
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mConnectionDelayPopUp, "mPopupServicePresenter", mock(IWifiClientPopupPresenter.class));
        mConnectionDelayPopUp.dismissPopup();
    }

    @Test
    public void test_registerReceiver() throws Exception {
        Whitebox.setInternalState(mConnectionDelayPopUp, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mConnectionDelayPopUp, "registerReceiver");
    }

    @Test
    public void test_unRegisterReceiver() throws Exception {
        Whitebox.invokeMethod(mConnectionDelayPopUp, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive() throws Exception {
        ConnectionDelayPopUp.ConnectionDelayPopUpReceiver connectionDelayPopUpReceiver = new ConnectionDelayPopUp.ConnectionDelayPopUpReceiver();
        when(mIntent.getAction()).thenReturn("com.wificlientsettings.action.CLOSE_BUTTON");
        connectionDelayPopUpReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onListViewGetView() throws Exception {
        ConnectionDelayPopUp.ConnectionDelayPopListener connectionDelayPopListener = mConnectionDelayPopUp.new ConnectionDelayPopListener();
        connectionDelayPopListener.onListViewGetView(1, 1, 1);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        ConnectionDelayPopUp.ConnectionDelayPopListener connectionDelayPopListener = mConnectionDelayPopUp.new ConnectionDelayPopListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        ConnectionDelayPopUp.ConnectionDelayPopListener connectionDelayPopListener = mConnectionDelayPopUp.new ConnectionDelayPopListener();
        connectionDelayPopListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onSeekBarProgressChanged() throws Exception {
        ConnectionDelayPopUp.ConnectionDelayPopListener connectionDelayPopListener = mConnectionDelayPopUp.new ConnectionDelayPopListener();
        connectionDelayPopListener.onSeekBarProgressChanged(1, 1, 1);
    }


}