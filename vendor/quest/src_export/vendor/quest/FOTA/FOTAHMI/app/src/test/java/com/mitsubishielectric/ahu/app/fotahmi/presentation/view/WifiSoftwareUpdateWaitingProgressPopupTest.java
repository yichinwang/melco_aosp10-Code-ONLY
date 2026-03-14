/**
 * @file WifiSoftwareUpdateWaitingProgressPopupTest.java
 * @brief Test class for WifiSoftwareUpdateWaitingProgressPopup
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
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaHmiConstants;
import com.mitsubishielectric.ahu.app.fotahmi.common.FotaUtilities;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateBasePopupHandler;
import com.mitsubishielectric.ahu.app.fotahmi.domain.model.SoftwareUpdateData;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.ISoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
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
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, Bitmap.class, SoftwareUpdatePopupPresenter.class, FotaUtilities.class, FotaAudioModeManager.class, ScreenResolution.class, PopupManager.class, ExtSrvManager.class})
public class WifiSoftwareUpdateWaitingProgressPopupTest extends TestCase {

    WifiSoftwareUpdateWaitingProgressPopup mWifiSoftwareUpdateWaitingProgressPopup;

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

        mWifiSoftwareUpdateWaitingProgressPopup = new WifiSoftwareUpdateWaitingProgressPopup(mContext);



        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mWifiSoftwareUpdateWaitingProgressPopup, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateWaitingProgressPopup, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateWaitingProgressPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mWifiSoftwareUpdateWaitingProgressPopup.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateWaitingProgressPopup, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mWifiSoftwareUpdateWaitingProgressPopup, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mWifiSoftwareUpdateWaitingProgressPopup.show(new SoftwareUpdateData());
    }


    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mWifiSoftwareUpdateWaitingProgressPopup, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mWifiSoftwareUpdateWaitingProgressPopup.dismissPopup();
    }


    @Test
    public void test_onStateChanged_if() throws Exception{
        WifiSoftwareUpdateWaitingProgressPopup.WifiSoftwareUpdateWaitingProgressPopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateWaitingProgressPopup.new WifiSoftwareUpdateWaitingProgressPopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE,1,1);
    }

    @Test
    public void test_onStateChanged_else() throws Exception{
        WifiSoftwareUpdateWaitingProgressPopup.WifiSoftwareUpdateWaitingProgressPopupListener usbSoftwareUpdateErrorPopupPU0152Listener = mWifiSoftwareUpdateWaitingProgressPopup.new WifiSoftwareUpdateWaitingProgressPopupListener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_SHOW,1,1);
    }

    @Test
    public void test_setDisplayPosition() throws Exception {
        Whitebox.setInternalState(mWifiSoftwareUpdateWaitingProgressPopup, "mScreenSize", CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        mWifiSoftwareUpdateWaitingProgressPopup.setDisplayPosition();
    }
}