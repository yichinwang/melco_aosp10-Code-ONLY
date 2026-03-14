/**
 * @file UsbSoftwareUpdateAvailablePopupTest.java
 * @brief Test class for UsbSoftwareUpdateAvailablePopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaAudioModeManager;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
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
@PrepareForTest({LogUtility.class, Bitmap.class, SoftwareUpdatePopupPresenter.class, FotaUtilities.class, FotaAudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class UsbSoftwareUpdateAvailablePopupTest {

    UsbSoftwareUpdateAvailablePopup mUsbSoftwareUpdateAvailablePopup;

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
    ISoftwareUpdatePopupPresenter IDriverDistractionPresenter;

    @Mock
    com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.IDriverDistractionPresenter sDriverDistractionPresenter;

    @Mock
    ISoftwareUpdatePopupPresenter mPopupServicePresenter;

    @Mock
    FotaAudioModeManager fotaAudioModeManager;

    @Mock
    Resources resources;

    @Before
    public void setUp() throws Exception {


        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(FotaAudioModeManager.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);
        PowerMockito.mockStatic(FotaUtilities.class);
        PowerMockito.mockStatic(Bitmap.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(resources);
        when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(mPopupServicePresenter);
        when(FotaAudioModeManager.getInstance()).thenReturn(fotaAudioModeManager);
        when(FotaUtilities.getResourceString(ArgumentMatchers.<Context>any(), anyString())).thenReturn("string");

        mUsbSoftwareUpdateAvailablePopup = new UsbSoftwareUpdateAvailablePopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mUsbSoftwareUpdateAvailablePopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mUsbSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mUsbSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup() throws Exception {
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mUsbSoftwareUpdateAvailablePopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mUsbSoftwareUpdateAvailablePopup.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifIf() throws Exception {
        Drawable drawable = mock(Drawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled)).thenReturn(drawable);
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mUsbSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifElse() throws Exception {
        Drawable drawable = mock(Drawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled)).thenReturn(drawable);
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mUsbSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_convertToBitmap() throws Exception {
        Bitmap bitmap = mock(Bitmap.class);
        bitmap.setHeight(100);
        bitmap.setWidth(450);
        bitmap.setConfig(Bitmap.Config.ARGB_8888);
        when(Bitmap.createBitmap(450, 100, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);

        mUsbSoftwareUpdateAvailablePopup.convertToBitmap(mock(Drawable.class), 450, 100);
    }

    @Test
    public void test_onVehicleMotionStateChanged_elseIf() throws Exception {
        Drawable drawable = mock(Drawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_active)).thenReturn(drawable);
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mUsbSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_elseElse() throws Exception {
        Drawable drawable = mock(Drawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_active)).thenReturn(drawable);
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mUsbSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_else() throws Exception {
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mContext", (Object[]) null);
        mUsbSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mUsbSoftwareUpdateAvailablePopup, "unRegisterReceiver");
    }


    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mUsbSoftwareUpdateAvailablePopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mUsbSoftwareUpdateAvailablePopup, "unRegisterReceiver");
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_ifIfIf() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_NOW");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_ifIfElse() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_NOW");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_if_elseIf() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_CLOSE");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_if_else() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("else");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        Field field = mUsbSoftwareUpdateAvailablePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mUsbSoftwareUpdateAvailablePopup, false);
        UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupListener usbSoftwareUpdateAvailablePopupListener = mUsbSoftwareUpdateAvailablePopup.new UsbSoftwareUpdateAvailablePopupListener();
        usbSoftwareUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        Field field = mUsbSoftwareUpdateAvailablePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mUsbSoftwareUpdateAvailablePopup, true);
        UsbSoftwareUpdateAvailablePopup.UsbSoftwareUpdateAvailablePopupListener usbSoftwareUpdateAvailablePopupListener = mUsbSoftwareUpdateAvailablePopup.new UsbSoftwareUpdateAvailablePopupListener();
        usbSoftwareUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_connectToAudioModeBinder() throws Exception {
        Whitebox.invokeMethod(mUsbSoftwareUpdateAvailablePopup, "connectToAudioModeBinder");
    }


}