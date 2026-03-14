/**
 * @file WifiSoftwareUpdateAvailablePopupTest.java
 * @brief Test class for WifiSoftwareUpdateAvailablePopup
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
import android.graphics.drawable.BitmapDrawable;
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
@PrepareForTest({LogUtility.class, Bitmap.class, SoftwareUpdatePopupPresenter.class, FotaUtilities.class, FotaAudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class WifiSoftwareUpdateAvailablePopupTest extends TestCase {


    WifiSoftwareUpdateAvailablePopup mWifiSoftwareUpdateAvailablePopup;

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

        mWifiSoftwareUpdateAvailablePopup = new WifiSoftwareUpdateAvailablePopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mWifiSoftwareUpdateAvailablePopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mWifiSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateAvailablePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup_ifIf() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateAvailablePopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup_ifElse() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateAvailablePopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateAvailablePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateAvailablePopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mWifiSoftwareUpdateAvailablePopup.dismissPopup();
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifIf() throws Exception {
        Drawable drawable = mock(Drawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_disabled)).thenReturn(drawable);
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mWifiSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifElse() throws Exception {
        Drawable drawable = mock(BitmapDrawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.bg_pill_button_left_disabled)).thenReturn(drawable);
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.SEVEN_INCH);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mWifiSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_elseElse() throws Exception {
        Drawable drawable = mock(Drawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_left_bt_bg_active)).thenReturn(drawable);
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mWifiSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_else() throws Exception {
        Drawable drawable = mock(BitmapDrawable.class);
        when(resources.getDrawable(hmi.common.resources.R.drawable.bg_pill_button_left_dark)).thenReturn( drawable);
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mScreenSize", CommonControlConstants.ScreenSize.SEVEN_INCH);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        Bitmap bitmap = mock(Bitmap.class);
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(bitmap);
        mWifiSoftwareUpdateAvailablePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }


    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mWifiSoftwareUpdateAvailablePopup, "unRegisterReceiver");
    }


    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateAvailablePopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mWifiSoftwareUpdateAvailablePopup, "unRegisterReceiver");
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_ifIfIf() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_NOW");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_ifIfElse() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.SCHEDULE_UPDATE");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_if_elseIf() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_NOW");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_if_else() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver usbSoftwareUpdateAvailablePopupReceiver = new WifiSoftwareUpdateAvailablePopup.WifiSoftwareUpdateAvailablePopupReceiver();
        when(mIntent.getAction()).thenReturn("else");
        usbSoftwareUpdateAvailablePopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        Field field = mWifiSoftwareUpdateAvailablePopup.getClass().getDeclaredField("sOutsideTouchIntentStatus");
        field.setAccessible(true);
        field.set(mWifiSoftwareUpdateAvailablePopup, false);
        WifiSoftwareUpdateAvailablePopup.SoftwareUpdateViaWifiUpdateAvailablePopupListener usbSoftwareUpdateAvailablePopupListener = mWifiSoftwareUpdateAvailablePopup.new SoftwareUpdateViaWifiUpdateAvailablePopupListener();
        usbSoftwareUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {
        WifiSoftwareUpdateAvailablePopup.SoftwareUpdateViaWifiUpdateAvailablePopupListener usbSoftwareUpdateAvailablePopupListener = mWifiSoftwareUpdateAvailablePopup.new SoftwareUpdateViaWifiUpdateAvailablePopupListener();
        usbSoftwareUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        WifiSoftwareUpdateAvailablePopup.SoftwareUpdateViaWifiUpdateAvailablePopupListener usbSoftwareUpdateAvailablePopupListener = mWifiSoftwareUpdateAvailablePopup.new SoftwareUpdateViaWifiUpdateAvailablePopupListener();
        usbSoftwareUpdateAvailablePopupListener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN, 1, 1);
    }
}