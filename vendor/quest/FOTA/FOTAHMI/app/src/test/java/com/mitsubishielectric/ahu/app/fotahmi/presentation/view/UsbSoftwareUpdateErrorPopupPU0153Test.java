/**
 * @file UsbSoftwareUpdateErrorPopupPU0153Test.java
 * @brief Test class for UsbSoftwareUpdateErrorPopupPU0153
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
public class UsbSoftwareUpdateErrorPopupPU0153Test {

    UsbSoftwareUpdateErrorPopupPU0153 mUsbSoftwareUpdateErrorPopupPU0153;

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

        mUsbSoftwareUpdateErrorPopupPU0153 = new UsbSoftwareUpdateErrorPopupPU0153(mContext);


        Field pm = SoftwareUpdateBasePopupHandler.class.getDeclaredField("mPopupServicePresenter");
        pm.setAccessible(true);
        pm.set(mUsbSoftwareUpdateErrorPopupPU0153, IDriverDistractionPresenter);

        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateErrorPopupPU0153, sDriverDistractionPresenter);
    }

    @Test
    public void test_show_if() throws Exception {
        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(1);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateErrorPopupPU0153, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        when(mPopupServicePresenter.showPopup(anyInt(), ArgumentMatchers.<ExtPopupReqInfo>any(), ArgumentMatchers.<ExtPopupNotificationListener>any())).thenReturn(1);
        mUsbSoftwareUpdateErrorPopupPU0153.show(new SoftwareUpdateData());
    }

    @Test
    public void test_show_else() throws Exception {
        Whitebox.setInternalState(mUsbSoftwareUpdateErrorPopupPU0153, "mScreenSize", CommonControlConstants.ScreenSize.TEN_POINT_ONE_P);

        when(sDriverDistractionPresenter.getDriverDistractionStatus()).thenReturn(0);
        Field pm1 = SoftwareUpdateBasePopupHandler.class.getDeclaredField("sDriverDistractionPresenter");
        pm1.setAccessible(true);
        pm1.set(mUsbSoftwareUpdateErrorPopupPU0153, sDriverDistractionPresenter);
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        mUsbSoftwareUpdateErrorPopupPU0153.show(new SoftwareUpdateData());
    }

    @Test
    public void test_dismissPopup() {
        Whitebox.setInternalState(mUsbSoftwareUpdateErrorPopupPU0153, "mPopupServicePresenter", mock(ISoftwareUpdatePopupPresenter.class));
        mUsbSoftwareUpdateErrorPopupPU0153.dismissPopup();
    }

    @Test
    public void test_unRegisterReceiver_if() throws Exception {
        Whitebox.invokeMethod(mUsbSoftwareUpdateErrorPopupPU0153, "unRegisterReceiver");
    }


    @Test
    public void test_unRegisterReceiver_else() throws Exception {
        Whitebox.setInternalState(mUsbSoftwareUpdateErrorPopupPU0153, "mContext", (Object[]) null);
        Whitebox.invokeMethod(mUsbSoftwareUpdateErrorPopupPU0153, "unRegisterReceiver");
    }

    @Test
    public void test_onReceive() throws Exception {
        UsbSoftwareUpdateErrorPopupPU0153.UsbSoftwareUpdateErrorPopupPU0153Receiver usbSoftwareUpdateErrorPopupPU0152Receiver = new UsbSoftwareUpdateErrorPopupPU0153.UsbSoftwareUpdateErrorPopupPU0153Receiver();
        usbSoftwareUpdateErrorPopupPU0152Receiver.onReceive(mContext, mIntent);
    }

    @Test
    public void test_onStateChanged() throws Exception {
        UsbSoftwareUpdateErrorPopupPU0153.UsbSoftwareUpdateErrorPopupPU0153Listener usbSoftwareUpdateErrorPopupPU0152Listener = mUsbSoftwareUpdateErrorPopupPU0153.new UsbSoftwareUpdateErrorPopupPU0153Listener();
        usbSoftwareUpdateErrorPopupPU0152Listener.onStateChanged(PopupConstants.DISPLAY_STATUS_DISPOSE, 1, 1);
    }

    @Test
    public void test_showPopup_if() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setSameVersion(true);
        softwareUpdateData.setErrorMessage("1,2");
        mUsbSoftwareUpdateErrorPopupPU0153.showPopup(softwareUpdateData);
    }

    @Test
    public void test_showPopup_else() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setSameVersion(false);
        softwareUpdateData.setErrorMessage("11,22");
        mUsbSoftwareUpdateErrorPopupPU0153.showPopup(softwareUpdateData);
    }

    @Test
    public void test_showPopup_elseIf() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setSameVersion(false);
        softwareUpdateData.setErrorMessage(",");
        mUsbSoftwareUpdateErrorPopupPU0153.showPopup(softwareUpdateData);
    }

    @Test
    public void test_showPopup_elseElse() throws Exception {
        when(mPopupManager.createIntent()).thenReturn(mIntent);
        SoftwareUpdateData softwareUpdateData = new SoftwareUpdateData();
        softwareUpdateData.setSameVersion(false);
        softwareUpdateData.setErrorMessage("kk");
        mUsbSoftwareUpdateErrorPopupPU0153.showPopup(softwareUpdateData);
    }

}