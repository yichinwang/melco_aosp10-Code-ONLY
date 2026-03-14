/**
 * @file WifiSoftwareUpdateFoundNoTbmPopupTest.java
 * @brief Test class for WifiSoftwareUpdateFoundNoTbmPopup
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
public class WifiSoftwareUpdateFoundNoTbmPopupTest extends TestCase {


    WifiSoftwareUpdateFoundNoTbmPopup mWifiSoftwareUpdateFoundNoTbmPopup;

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

        mWifiSoftwareUpdateFoundNoTbmPopup = new WifiSoftwareUpdateFoundNoTbmPopup(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mWifiSoftwareUpdateFoundNoTbmPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateFoundNoTbmPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateFoundNoTbmPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mWifiSoftwareUpdateFoundNoTbmPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateFoundNoTbmPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateFoundNoTbmPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateFoundNoTbmPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_showPopup_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateFoundNoTbmPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateFoundNoTbmPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setUpdateDetails(null);
        mWifiSoftwareUpdateFoundNoTbmPopup.showPopup(softwareUpdateData);
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mWifiSoftwareUpdateFoundNoTbmPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mWifiSoftwareUpdateFoundNoTbmPopup.dismissPopup();
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mWifiSoftwareUpdateFoundNoTbmPopup, "unRegisterReceiver");
    }


    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateFoundNoTbmPopup, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mWifiSoftwareUpdateFoundNoTbmPopup, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive_if() throws Exception {
        WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.YES");
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_elseIf() throws Exception {
        WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver();
        when(mIntent.getAction()).thenReturn("com.softwareupdate.action.ACTION_CLOSE");
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onReceive_else() throws Exception {
        WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver usbSoftwareUpdateErrorPopupPU0152Receiver = new WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupReceiver();
        when(mIntent.getAction()).thenReturn("else");
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged() throws Exception {
        WifiSoftwareUpdateFoundNoTbmPopup.WifiSoftwareUpdateFoundNoTbmPopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateFoundNoTbmPopup.new WifiSoftwareUpdateFoundNoTbmPopupListener();
        Field field = mWifiSoftwareUpdateFoundNoTbmPopup.getClass().getDeclaredField("sIsButtonClicked");
        field.setAccessible(true);
        field.set(mWifiSoftwareUpdateFoundNoTbmPopup, false);
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_onVehicleMotionStateChanged() throws Exception {
        mWifiSoftwareUpdateFoundNoTbmPopup.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

}