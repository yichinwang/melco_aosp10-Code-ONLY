/**
 * @file WifiSoftwareUpdateInstallDonePopupTest.java
 * @brief Test class for WifiSoftwareUpdateInstallDonePopup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Subin Suresh
 */
package com.mitsubishielectric.ahu.app.fotahmi.presentation.view;

import static org.mockito.ArgumentMatchers.anyInt;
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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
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
@PrepareForTest({LogUtility.class, Bitmap.class, AudioModeManager.class, SoftwareUpdatePopupPresenter.class, FotaUtilities.class, FotaAudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class WifiSoftwareUpdateInstallDonePopupTest extends TestCase {

    WifiSoftwareUpdateInstallDonePopup mWifiSoftwareUpdateInstallDonePopup;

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
    Resources resources;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);
        PowerMockito.mockStatic(Bitmap.class);
        PowerMockito.mockStatic(AudioModeManager.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(resources);
        when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(mPopupServicePresenter);
        when(AudioModeManager.getInstance()).thenReturn(mock(AudioModeManager.class));

        mWifiSoftwareUpdateInstallDonePopup = new WifiSoftwareUpdateInstallDonePopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mWifiSoftwareUpdateInstallDonePopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateInstallDonePopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateInstallDonePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mWifiSoftwareUpdateInstallDonePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateInstallDonePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateInstallDonePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateInstallDonePopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateInstallDonePopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mWifiSoftwareUpdateInstallDonePopup.dismissPopup();
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mWifiSoftwareUpdateInstallDonePopup, "unRegisterReceiver");
    }


    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mWifiSoftwareUpdateInstallDonePopup, "unRegisterReceiver");
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_ifIf() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_WHATS_NEW");
        WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver();
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test(expected = NullPointerException.class)
    public void test_onReceive_ifElse() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(2);
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.UPDATE_WHATS_NEW");
        WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver();
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_IfelseIf() throws Exception {
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setCategory("category");
        Field field = mWifiSoftwareUpdateInstallDonePopup.getClass().getDeclaredField("sSoftwareUpdateData");
        field.setAccessible(true);
        field.set(mWifiSoftwareUpdateInstallDonePopup, softwareUpdateData);


        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(2);
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_CLOSE");
        WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver();
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(2);
        when(mIntent.getAction()).thenReturn("elseCase");
        WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateInstallDonePopup.WifiSoftwareUpdateInstallDonePopupReceiver();
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        WifiSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateInstallDonePopup.new SoftwareUpdateInstallDonePopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_REMAIN, 1, 1);
    }

    @Test
    public void test_onStateChanged_elseIf() throws Exception {
        Field field = mWifiSoftwareUpdateInstallDonePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mWifiSoftwareUpdateInstallDonePopup, false);
        WifiSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateInstallDonePopup.new SoftwareUpdateInstallDonePopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_elseIf_else() throws Exception {
        Field field = mWifiSoftwareUpdateInstallDonePopup.getClass().getDeclaredField("sButtonActionStatus");
        field.setAccessible(true);
        field.set(mWifiSoftwareUpdateInstallDonePopup, true);
        WifiSoftwareUpdateInstallDonePopup.SoftwareUpdateInstallDonePopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateInstallDonePopup.new SoftwareUpdateInstallDonePopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifIfIf() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(mock(Bitmap.class));
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_right_bt_bg_disabled)).thenReturn(mock(Drawable.class));
        mWifiSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifIfElse() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mScreenSize", CommonControlConstants.ScreenSize.SEVEN_INCH);

        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(mock(Bitmap.class));
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_right_bt_bg_disabled)).thenReturn(mock(Drawable.class));
        mWifiSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifElseIf() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(mock(Bitmap.class));
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_right_bt_bg_active)).thenReturn(mock(Drawable.class));
        mWifiSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_ifElseElse() throws Exception {
        when(Bitmap.createBitmap(0, 0, Bitmap.Config.ARGB_8888)).thenReturn(mock(Bitmap.class));
        when(resources.getDrawable(hmi.common.resources.R.drawable.popup_generic_right_bt_bg_active)).thenReturn(mock(Drawable.class));
        mWifiSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    @Test
    public void test_onVehicleMotionStateChanged_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateInstallDonePopup, "mContext", (Object[]) null);
        mWifiSoftwareUpdateInstallDonePopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }
}