/**
 * @file WifiSoftwareUpdateConfigurationPopupTest.java
 * @brief Test class for WifiSoftwareUpdateConfigurationPopup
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
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;

import com.mitsubishielectric.ahu.app.fotahmi.common.FotaAudioModeManager;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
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

public class WifiSoftwareUpdateConfigurationPopupTest extends TestCase {

    WifiSoftwareUpdateConfigurationPopup mWifiSoftwareUpdateConfigurationPopup;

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

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(PopupManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);

        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        when(ScreenResolution.getInstance(mContext)).thenReturn(mScreenResolution);
        when(PopupManager.getInstance()).thenReturn(mPopupManager);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(mPopupServicePresenter);

        mWifiSoftwareUpdateConfigurationPopup = new WifiSoftwareUpdateConfigurationPopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mWifiSoftwareUpdateConfigurationPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateConfigurationPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        when(mPopupServicePresenter.isShowing(FotaHmiConstants.POPUP_USB_SOFTWARE_UPDATE_PROGRESS)).thenReturn(true);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateConfigurationPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mWifiSoftwareUpdateConfigurationPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateConfigurationPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mWifiSoftwareUpdateConfigurationPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateConfigurationPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateConfigurationPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateConfigurationPopup.show(new SoftwareUpdateData());
    }


    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mWifiSoftwareUpdateConfigurationPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mWifiSoftwareUpdateConfigurationPopup.dismissPopup();
    }

    @Test
    public void test_onStateChanged_if() throws Exception {
        Field field = mWifiSoftwareUpdateConfigurationPopup.getClass().getDeclaredField("sOutsideTouchIntentStatus");
        field.setAccessible(true);
        field.set(mWifiSoftwareUpdateConfigurationPopup, false);
        WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateConfigurationPopup.new WifiSoftwareUpdateConfigurationPopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception {
        WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateConfigurationPopup.new WifiSoftwareUpdateConfigurationPopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW, 1, 1);
    }


    @Test
    public void test_showPopup() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateConfigurationPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateConfigurationPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateConfigurationPopup.showPopup(new SoftwareUpdateData());
    }

    @Test
    public void test_onVehicleMotionStateChanged() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateConfigurationPopup, "mDisplayStatus", PopupConstants.DISPLAY_STATUS_SHOW);
        when(mPopupManager.createIntent()).thenReturn(mIntent);

        mWifiSoftwareUpdateConfigurationPopup.onVehicleMotionStateChanged(ERestrictionState.RESTRICTED);
    }

    @Test
    public void test_onReceive_if() throws Exception {
        PackageManager packageManager = mock(PackageManager.class);
        WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver wifiSoftwareUpdateConfigurationPopupReceiver = new WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_YES");
        when(mContext.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getLaunchIntentForPackage(FotaHmiConstants.PACKAGE_WIFICLIENTSETTINGS)).thenReturn(mIntent);
        wifiSoftwareUpdateConfigurationPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_elseIf() throws Exception {
        WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver wifiSoftwareUpdateConfigurationPopupReceiver = new WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_NO");
        wifiSoftwareUpdateConfigurationPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_elseIf2() throws Exception {
        WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver wifiSoftwareUpdateConfigurationPopupReceiver = new WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_DO_NOT_SHOW_AGAIN");
        wifiSoftwareUpdateConfigurationPopupReceiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver wifiSoftwareUpdateConfigurationPopupReceiver = new WifiSoftwareUpdateConfigurationPopup.WifiSoftwareUpdateConfigurationPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_CLOSE");
        wifiSoftwareUpdateConfigurationPopupReceiver.onReceive(mContext, mIntent);
    }

}